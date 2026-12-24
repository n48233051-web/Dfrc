package com.example.data

import androidx.compose.ui.graphics.Color

enum class CursorCategory(val label: String) {
    ALL("All (360+)"),
    CLASSIC("Classic"),
    NEON("Neon"),
    COSMIC("Cosmic"),
    GAMING("Gaming"),
    GLASS("Glass"),
    LUXURY("Luxury"),
    GEOMETRIC("Blade"),
    ORBS("Orbs"),
    RETRO("Pixel"),
    BLENDER_3D("3D / Pro"),
    CYBER("Cyber"),
    PLASMA("Plasma"),
    LION("Lion Core")
}

enum class CursorShapeKind {
    CLASSIC_ARROW,
    SLEEK_DART,
    HOLLOW_DELTA,
    CROSSHAIR_PRO,
    SNIPER_RING,
    DIAMOND_POINT,
    PLASMA_ORB,
    NOVA_STAR,
    KATANA_TIP,
    PIXEL_ARROW,
    RING_DOT,
    HEX_POINTER,
    BLACK_HOLE_CORE,
    LION_CLAW
}

data class CursorSpec(
    val id: String,
    val name: String,
    val category: CursorCategory,
    val shape: CursorShapeKind,
    val fillColor: Color,
    val strokeColor: Color,
    val glowColor: Color,
    val hasGlow: Boolean = false
)

object CursorCatalog {
    // 26 vibrant, high-contrast PC cursor color palettes
    private val palettes: List<Triple<String, Color, Color>> = listOf(
        Triple("Solar Gold", Color(0xFFF5B942), Color(0xFFFFF3C4)),
        Triple("Arctic White", Color(0xFFFFFFFF), Color(0xFF0F172A)),
        Triple("Obsidian", Color(0xFF111827), Color(0xFFFFFFFF)),
        Triple("Event Cyan", Color(0xFF22D3EE), Color(0xFFE0F2FE)),
        Triple("Electric Blue", Color(0xFF3B82F6), Color(0xFFDBEAFE)),
        Triple("Nebula Violet", Color(0xFFA78BFA), Color(0xFFF3E8FF)),
        Triple("Matrix Green", Color(0xFF34D399), Color(0xFFD1FAE5)),
        Triple("Crimson Nova", Color(0xFFFB7185), Color(0xFFFFE4E6)),
        Triple("Plasma Pink", Color(0xFFE879F9), Color(0xFFFAE8FF)),
        Triple("Sunset Coral", Color(0xFFFB923C), Color(0xFFFFEDD5)),
        Triple("Laser Lime", Color(0xFFA3E635), Color(0xFFECFCCB)),
        Triple("Ice Teal", Color(0xFF2DD4BF), Color(0xFFCCFBF1)),
        Triple("Ruby Red", Color(0xFFEF4444), Color(0xFFFEE2E2)),
        Triple("Royal Indigo", Color(0xFF6366F1), Color(0xFFE0E7FF)),
        Triple("Blender Orange", Color(0xFFEA7600), Color(0xFFFFEDD5)),
        Triple("Poki Aqua", Color(0xFF00E5FF), Color(0xFFECFEFF)),
        Triple("Chrome Silver", Color(0xFFE2E8F0), Color(0xFF0F172A)),
        Triple("Cyber Yellow", Color(0xFFFDE047), Color(0xFF111827)),
        Triple("Deep Sapphire", Color(0xFF1D4ED8), Color(0xFFBFDBFE)),
        Triple("Ultraviolet", Color(0xFF7C3AED), Color(0xFFEDE9FE)),
        Triple("Acid Mint", Color(0xFF10B981), Color(0xFFECFDF5)),
        Triple("Hot Magenta", Color(0xFFEC4899), Color(0xFFFCE7F3)),
        Triple("Titanium", Color(0xFF94A3B8), Color(0xFFF8FAFC)),
        Triple("Copper Glow", Color(0xFFD97706), Color(0xFFFEF3C7)),
        Triple("Neon Sky", Color(0xFF38BDF8), Color(0xFFF0F9FF)),
        Triple("Void Purple", Color(0xFF9333EA), Color(0xFFF3E8FF))
    )

    val allCursors: List<CursorSpec> by lazy {
        buildList(370) {
            var idx = 1
            val groups = listOf(
                Triple(CursorCategory.CLASSIC, CursorShapeKind.CLASSIC_ARROW, "Classic"),
                Triple(CursorCategory.NEON, CursorShapeKind.SLEEK_DART, "Neon"),
                Triple(CursorCategory.COSMIC, CursorShapeKind.BLACK_HOLE_CORE, "Singularity"),
                Triple(CursorCategory.COSMIC, CursorShapeKind.NOVA_STAR, "Nova"),
                Triple(CursorCategory.GAMING, CursorShapeKind.CROSSHAIR_PRO, "Crosshair"),
                Triple(CursorCategory.GAMING, CursorShapeKind.SNIPER_RING, "Sniper"),
                Triple(CursorCategory.GLASS, CursorShapeKind.HOLLOW_DELTA, "Glass"),
                Triple(CursorCategory.LUXURY, CursorShapeKind.DIAMOND_POINT, "Diamond"),
                Triple(CursorCategory.LION, CursorShapeKind.LION_CLAW, "Lion Claw"),
                Triple(CursorCategory.GEOMETRIC, CursorShapeKind.KATANA_TIP, "Katana"),
                Triple(CursorCategory.BLENDER_3D, CursorShapeKind.HEX_POINTER, "3D Hex"),
                Triple(CursorCategory.PLASMA, CursorShapeKind.PLASMA_ORB, "Plasma"),
                Triple(CursorCategory.CYBER, CursorShapeKind.RING_DOT, "Cyber Ring"),
                Triple(CursorCategory.RETRO, CursorShapeKind.PIXEL_ARROW, "Pixel")
            )
            groups.forEach { (cat, shape, prefix) ->
                palettes.forEach { (pName, fill, stroke) ->
                    val effectiveFill = if (cat == CursorCategory.GLASS) fill.copy(alpha = 0.34f) else fill
                    val hasGlow = cat in setOf(
                        CursorCategory.NEON,
                        CursorCategory.COSMIC,
                        CursorCategory.PLASMA,
                        CursorCategory.LUXURY,
                        CursorCategory.LION,
                        CursorCategory.CYBER,
                        CursorCategory.BLENDER_3D
                    )
                    add(
                        CursorSpec(
                            id = "cur_${cat.name.lowercase()}_$idx",
                            name = "$prefix $pName",
                            category = cat,
                            shape = shape,
                            fillColor = effectiveFill,
                            strokeColor = stroke,
                            glowColor = fill,
                            hasGlow = hasGlow
                        )
                    )
                    idx++
                }
            }
        }
    } // 14 * 26 = 364 distinct cursors!

    val count: Int get() = allCursors.size

    fun findById(id: String): CursorSpec =
        allCursors.firstOrNull { it.id == id } ?: allCursors.first()
}
