package com.example.data

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import java.io.File
import java.io.RandomAccessFile
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.zip.ZipFile

sealed class InspectedPackage {
    data class ApkInfo(
        val fileName: String,
        val filePath: String,
        val fileSizeBytes: Long,
        val sha256Short: String,
        val packageName: String?,
        val appLabel: String?,
        val versionName: String?,
        val versionCode: Long?,
        val minSdk: Int?,
        val targetSdk: Int?,
        val entryCount: Int,
        val isInstalledOnDevice: Boolean
    ) : InspectedPackage()

    data class ExeInfo(
        val fileName: String,
        val filePath: String,
        val fileSizeBytes: Long,
        val sha256Short: String,
        val isValidMz: Boolean,
        val isValidPe: Boolean,
        val architecture: String,
        val subsystem: String,
        val sectionCount: Int,
        val compiledAt: String
    ) : InspectedPackage()
}

/**
 * Pure static metadata & header inspector for .apk and .exe files.
 * Never loads, executes, or evaluates external DEX/SO/native code.
 */
object NvocBinaryInspector {

    fun inspectApk(context: Context, file: File): InspectedPackage.ApkInfo {
        val sha = sha256Short(file)
        val pm = context.packageManager
        val pkgInfo = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageArchiveInfo(file.absolutePath, PackageManager.PackageInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageArchiveInfo(file.absolutePath, 0)
            }
        }.getOrNull()

        val appInfo = pkgInfo?.applicationInfo?.apply {
            sourceDir = file.absolutePath
            publicSourceDir = file.absolutePath
        }
        val appLabel = appInfo?.let { runCatching { pm.getApplicationLabel(it).toString() }.getOrNull() }
        val pkgName = pkgInfo?.packageName
        val versionCode = pkgInfo?.let {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) it.longVersionCode
            else {
                @Suppress("DEPRECATION")
                it.versionCode.toLong()
            }
        }
        val entryCount = runCatching { ZipFile(file).use { it.size() } }.getOrDefault(0)
        val installedOnDevice = pkgName != null && runCatching {
            pm.getLaunchIntentForPackage(pkgName) != null
        }.getOrDefault(false)

        return InspectedPackage.ApkInfo(
            fileName = file.name,
            filePath = file.absolutePath,
            fileSizeBytes = file.length(),
            sha256Short = sha,
            packageName = pkgName,
            appLabel = appLabel,
            versionName = pkgInfo?.versionName,
            versionCode = versionCode,
            minSdk = appInfo?.minSdkVersion,
            targetSdk = appInfo?.targetSdkVersion,
            entryCount = entryCount,
            isInstalledOnDevice = installedOnDevice
        )
    }

    fun inspectExe(file: File): InspectedPackage.ExeInfo {
        val sha = sha256Short(file)
        var isMz = false
        var isPe = false
        var arch = "Unknown"
        var subsystem = "Unknown"
        var sections = 0
        var compiledAt = "Unknown"

        runCatching {
            RandomAccessFile(file, "r").use { raf ->
                if (raf.length() >= 64) {
                    val b0 = raf.readUnsignedByte()
                    val b1 = raf.readUnsignedByte()
                    isMz = (b0 == 0x4D && b1 == 0x5A) // 'M', 'Z'
                    if (isMz) {
                        raf.seek(0x3C)
                        val peOffset = readUInt32LE(raf)
                        if (peOffset in 0x40..(raf.length() - 28)) {
                            raf.seek(peOffset)
                            val sig = ByteArray(4)
                            raf.readFully(sig)
                            isPe = sig[0] == 'P'.code.toByte() &&
                                sig[1] == 'E'.code.toByte() &&
                                sig[2] == 0.toByte() &&
                                sig[3] == 0.toByte()
                            if (isPe) {
                                val machine = readUInt16LE(raf)
                                sections = readUInt16LE(raf)
                                val timestamp = readUInt32LE(raf)
                                // Skip PointerToSymbolTable (4) + NumberOfSymbols (4)
                                raf.skipBytes(8)
                                val optionalSize = readUInt16LE(raf)
                                // Skip Characteristics (2)
                                raf.skipBytes(2)

                                arch = when (machine) {
                                    0x014C -> "x86 (32-bit Intel)"
                                    0x8664 -> "x64 (AMD64 64-bit)"
                                    0xAA64 -> "ARM64 (AArch64)"
                                    0x01C0, 0x01C4 -> "ARM (32-bit)"
                                    0x0200 -> "Intel Itanium (IA-64)"
                                    else -> "Machine 0x${machine.toString(16).uppercase()}"
                                }

                                if (timestamp > 0L && timestamp < 4_102_444_800L) {
                                    val fmt = SimpleDateFormat("yyyy-MM-dd HH:mm 'UTC'", Locale.US)
                                    compiledAt = fmt.format(Date(timestamp * 1000L))
                                }

                                if (optionalSize >= 70) {
                                    val optStart = raf.filePointer
                                    val optMagic = readUInt16LE(raf)
                                    val subsysOffset = if (optMagic == 0x20B) 68L else 68L
                                    if (optStart + subsysOffset + 2 <= raf.length()) {
                                        raf.seek(optStart + subsysOffset)
                                        subsystem = when (readUInt16LE(raf)) {
                                            1 -> "Native Driver"
                                            2 -> "Windows GUI App"
                                            3 -> "Windows Console (CLI)"
                                            9 -> "Windows CE GUI"
                                            10 -> "EFI Application"
                                            else -> "Windows Subsystem"
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        return InspectedPackage.ExeInfo(
            fileName = file.name,
            filePath = file.absolutePath,
            fileSizeBytes = file.length(),
            sha256Short = sha,
            isValidMz = isMz,
            isValidPe = isPe,
            architecture = arch,
            subsystem = subsystem,
            sectionCount = sections,
            compiledAt = compiledAt
        )
    }

    private fun readUInt16LE(raf: RandomAccessFile): Int {
        val lo = raf.readUnsignedByte()
        val hi = raf.readUnsignedByte()
        return lo or (hi shl 8)
    }

    private fun readUInt32LE(raf: RandomAccessFile): Long {
        val b0 = raf.readUnsignedByte().toLong()
        val b1 = raf.readUnsignedByte().toLong()
        val b2 = raf.readUnsignedByte().toLong()
        val b3 = raf.readUnsignedByte().toLong()
        return b0 or (b1 shl 8) or (b2 shl 16) or (b3 shl 24)
    }

    private fun sha256Short(file: File): String {
        val md = MessageDigest.getInstance("SHA-256")
        var total = 0L
        val cap = 16L * 1024L * 1024L
        val buf = ByteArray(8192)
        runCatching {
            file.inputStream().use { ins ->
                var r = ins.read(buf)
                while (r != -1 && total < cap) {
                    md.update(buf, 0, r)
                    total += r
                    r = ins.read(buf)
                }
            }
        }
        return md.digest().take(8).joinToString("") { "%02X".format(it) }
    }
}
