package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.CropSquare
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.HorizontalRule
import androidx.compose.material.icons.rounded.InstallDesktop
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Web
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BuiltInAppType
import com.example.model.DesktopWindow
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.OndemandVideo
import androidx.compose.material.icons.rounded.PermMedia
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material.icons.rounded.ViewSidebar
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import kotlin.math.roundToInt

fun appIconFor(type: BuiltInAppType): ImageVector = when (type) {
    BuiltInAppType.BROWSER -> Icons.Rounded.Language
    BuiltInAppType.YOUTUBE -> Icons.Rounded.PlayCircle
    BuiltInAppType.POKI_GAMES -> Icons.Rounded.SportsEsports
    BuiltInAppType.BGAMES -> Icons.Rounded.SportsEsports
    BuiltInAppType.NETFLIX -> Icons.Rounded.Movie
    BuiltInAppType.INSTAGRAM -> Icons.Rounded.PhotoCamera
    BuiltInAppType.BLENDER_3D -> Icons.Rounded.ViewInAr
    BuiltInAppType.MX_PLAYER -> Icons.Rounded.PlayCircle
    BuiltInAppType.PRIME_VIDEO -> Icons.Rounded.OndemandVideo
    BuiltInAppType.MEDIA_HUB -> Icons.Rounded.PermMedia
    BuiltInAppType.HTTPS_PLUGINS -> Icons.Rounded.Lock
    BuiltInAppType.AURORA_CORE -> Icons.Rounded.AutoAwesome
    BuiltInAppType.AURORA_WRITER -> Icons.Rounded.Description
    BuiltInAppType.AURORA_SHEET -> Icons.Rounded.TableChart
    BuiltInAppType.AURORA_TASKS -> Icons.Rounded.CheckCircle
    BuiltInAppType.AURORA_TOOLS -> Icons.Rounded.Build
    BuiltInAppType.APP_STORE -> Icons.Rounded.Storefront
    BuiltInAppType.FILES -> Icons.Rounded.Folder
    BuiltInAppType.CODE_STUDIO -> Icons.Rounded.Code
    BuiltInAppType.APP_INSTALLER -> Icons.Rounded.InstallDesktop
    BuiltInAppType.SETTINGS -> Icons.Rounded.Settings
    BuiltInAppType.TERMINAL -> Icons.Rounded.Terminal
    BuiltInAppType.MONITOR -> Icons.Rounded.MonitorHeart
    BuiltInAppType.CALCULATOR -> Icons.Rounded.Apps
    BuiltInAppType.PAINT -> Icons.Rounded.Apps
    BuiltInAppType.NOTES -> Icons.Rounded.Apps
    BuiltInAppType.CLOCK -> Icons.Rounded.Apps
    BuiltInAppType.CALENDAR -> Icons.Rounded.Apps
    BuiltInAppType.ARCADE -> Icons.Rounded.Apps
    BuiltInAppType.FEATURE_HUB -> Icons.Rounded.Apps
    BuiltInAppType.PACKAGE_INSPECTOR -> Icons.Rounded.InstallDesktop
    BuiltInAppType.WEB_APP -> Icons.Rounded.Web
    BuiltInAppType.CODE_APP -> Icons.Rounded.Apps
}

@Composable
fun DesktopWindowFrame(
    window: DesktopWindow,
    isActive: Boolean,
    isDarkMode: Boolean,
    windowOpacity: Float,
    cornerRadiusDp: Int = 14,
    desktopWidthDp: Float,
    desktopHeightDp: Float,
    onFocus: () -> Unit,
    onClose: () -> Unit,
    onMinimize: () -> Unit,
    onToggleMaximize: () -> Unit,
    onSnapLeft: () -> Unit = {},
    onSnapRight: () -> Unit = {},
    onMoveDelta: (dxDp: Float, dyDp: Float) -> Unit,
    onResizeDelta: (dwDp: Float, dhDp: Float) -> Unit,
    isUbuntuStyle: Boolean = false,
    isAuroraStyle: Boolean = false,
    onToggleAlwaysOnTop: () -> Unit = {},
    content: @Composable () -> Unit
) {
    if (window.isMinimized) return

    val density = LocalDensity.current
    val xPx = with(density) { (if (window.isMaximized) 0f else window.xDp).dp.toPx() }.roundToInt()
    val yPx = with(density) { (if (window.isMaximized) 0f else window.yDp).dp.toPx() }.roundToInt()
    val wDp = if (window.isMaximized) desktopWidthDp else window.widthDp.coerceAtMost(desktopWidthDp)
    val hDp = if (window.isMaximized) desktopHeightDp else window.heightDp.coerceAtMost(desktopHeightDp)

    val surfaceBase = when {
        isAuroraStyle && isDarkMode -> Color(0xFF060B1D)
        isUbuntuStyle && isDarkMode -> Color(0xFF0E0819)
        isDarkMode -> Color(0xFF0C1220)
        else -> Color(0xFFF8FAFC)
    }
    val barBase = when {
        isAuroraStyle && isDarkMode -> Color(0xFF0C1430)
        isUbuntuStyle && isDarkMode -> Color(0xFF1A102B)
        isDarkMode -> Color(0xFF131C30)
        else -> Color(0xFFE2E8F0)
    }
    val borderCol = when {
        window.alwaysOnTop -> Color(0xFF2EE6A6).copy(alpha = 0.9f)
        isActive && isAuroraStyle -> Color(0xFF00E5FF).copy(alpha = 0.85f)
        isActive -> MaterialTheme.colorScheme.primary.copy(alpha = 0.78f)
        isAuroraStyle -> Color(0xFF9D4EDD).copy(alpha = 0.42f)
        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
    }

    Surface(
        shape = if (window.isMaximized) RoundedCornerShape(0.dp) else RoundedCornerShape(cornerRadiusDp.dp),
        color = surfaceBase.copy(alpha = windowOpacity),
        border = BorderStroke(if (isActive) 1.5.dp else 1.dp, borderCol),
        shadowElevation = if (isActive) 20.dp else 8.dp,
        modifier = Modifier
            .offset { IntOffset(xPx, yPx) }
            .width(wDp.dp)
            .height(hDp.dp)
            .pointerInput(window.id) {
                detectTapGestures(onPress = {
                    onFocus()
                    tryAwaitRelease()
                })
            }
            .testTag("window_${window.appType.name.lowercase()}")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Draggable Windows 11-inspired Acrylic Title Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(38.dp)
                        .background(barBase.copy(alpha = if (isActive) 0.96f else 0.84f))
                        .pointerInput(window.id, window.isMaximized) {
                            detectDragGestures(
                                onDragStart = { onFocus() },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    if (!window.isMaximized) {
                                        val dx = dragAmount.x / density.density
                                        val dy = dragAmount.y / density.density
                                        onMoveDelta(dx, dy)
                                    }
                                }
                            )
                        }
                        .padding(start = 10.dp, end = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .weight(1f)
                            .pointerInput(window.id) {
                                detectTapGestures(
                                    onTap = { onFocus() },
                                    onDoubleTap = { onToggleMaximize() }
                                )
                            }
                    ) {
                        if (!window.customIconUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = window.customIconUrl,
                                contentDescription = window.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(20.dp).clip(RoundedCornerShape(5.dp))
                            )
                        } else {
                            NvocAppLogo(type = window.appType, size = 20.dp)
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = window.title,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (isAuroraStyle || window.alwaysOnTop) {
                            IconButton(onClick = onToggleAlwaysOnTop) {
                                Icon(
                                    imageVector = Icons.Rounded.PushPin,
                                    contentDescription = if (window.alwaysOnTop) "Unpin Window" else "Always on Top",
                                    tint = if (window.alwaysOnTop) Color(0xFF2EE6A6) else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                        IconButton(onClick = onSnapLeft) {
                            Icon(
                                imageVector = Icons.Rounded.ViewSidebar,
                                contentDescription = "Snap Left",
                                tint = MaterialTheme.colorScheme.secondary.copy(alpha = 0.85f),
                                modifier = Modifier.size(15.dp)
                            )
                        }
                        IconButton(onClick = onSnapRight) {
                            Icon(
                                imageVector = Icons.Rounded.Apps,
                                contentDescription = "Snap Right",
                                tint = MaterialTheme.colorScheme.secondary.copy(alpha = 0.85f),
                                modifier = Modifier.size(15.dp)
                            )
                        }
                        IconButton(
                            onClick = onMinimize,
                            modifier = Modifier.testTag("window_minimize_${window.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.HorizontalRule,
                                contentDescription = "Minimize",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        IconButton(
                            onClick = onToggleMaximize,
                            modifier = Modifier.testTag("window_maximize_${window.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CropSquare,
                                contentDescription = if (window.isMaximized) "Restore" else "Maximize",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                        IconButton(
                            onClick = onClose,
                            modifier = Modifier.testTag("window_close_${window.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close",
                                tint = Color(0xFFFB7185),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                // Window Body
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    content()
                }
            }

            // Bottom-Right Resize Grip (when not maximized)
            if (!window.isMaximized) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(26.dp)
                        .pointerInput(window.id) {
                            detectDragGestures(
                                onDragStart = { onFocus() },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    val dw = dragAmount.x / density.density
                                    val dh = dragAmount.y / density.density
                                    onResizeDelta(dw, dh)
                                }
                            )
                        },
                    contentAlignment = Alignment.BottomEnd
                ) {
                    Box(
                        modifier = Modifier
                            .padding(5.dp)
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.55f))
                    )
                }
            }
        }
    }
}
