package com.example.data

import androidx.compose.ui.graphics.Color

enum class CursorCategory(val label: String) {
    ALL("All"),
    CLASSIC("Classic"),
    NEON("Neon"),
    COSMIC("Cosmic"),
    GAMING("Gaming"),
    GLASS("Glass"),
    LUXURY("Luxury"),
    GEOMETRIC("Blade"),
    ORBS("Orbs"),
    RETRO("Pixel")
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
    private val palettes: List<Triple<String, Color, Color>> = listOf(
        Triple("Solar Gold", Color(0xFFF5B942), Color(0xFFFFF3C4)),
        Triple("Arctic White", Color(0xFFFFFFFF), Color(0xFF0F172A)),
        Triple("Obsidian Black", Color(0xFF111827), Color(0xFFFFFFFF)),
        Triple("Event Cyan", Color(0xFF22D3EE), Color(0xFFE0F2FE)),
        Triple("Electric Blue", Color(0xFF3B82F6), Color(0xFFDBEAFE)),
        Triple("Nebula Violet", Color(0xFFA78BFA), Color(0xFFF3E8FF)),
        Triple("Matrix Emerald", Color(0xFF34D399), Color(0xFFD1FAE5)),
        Triple("Crimson Nova", Color(0xFFFB7185), Color(0xFFFFE4E6)),
        Triple("Plasma Magenta", Color(0xFFE879F9), Color(0xFFFAE8FF)),
        Triple("Sunset Coral", Color(0xFFFB923C), Color(0xFFFFEDD5)),
        Triple("Laser Lime", Color(0xFFA3E635), Color(0xFFECFCCB)),
        Triple("Ice Teal", Color(0xFF2DD4BF), Color(0xFFCCFBF1)),
        Triple("Ruby Red", Color(0xFFEF4444), Color(0xFFFEE2E2)),
        Triple("Royal Indigo", Color(0xFF6366F1), Color(0xFFE0E7FF))
    )

    val allCursors: List<CursorSpec> = buildList {
        var idx = 1
        // 1. Classic Arrows (14)
        palettes.forEach { (label, fill, stroke) ->
            add(CursorSpec("cur_classic_$idx", "Classic $label", CursorCategory.CLASSIC, CursorShapeKind.CLASSIC_ARROW, fill, stroke, fill, false))
            idx++
        }
        // 2. Neon Darts (14)
        palettes.forEach { (label, fill, stroke) ->
            add(CursorSpec("cur_neon_$idx", "Neon Dart $label", CursorCategory.NEON, CursorShapeKind.SLEEK_DART, fill, Color.White, fill, true))
            idx++
        }
        // 3. Cosmic Black Hole & Star (14)
        palettes.forEachIndexed { i, (label, fill, _) ->
            val shape = if (i % 2 == 0) CursorShapeKind.BLACK_HOLE_CORE else CursorShapeKind.NOVA_STAR
            add(CursorSpec("cur_cosmic_$idx", "Cosmic $label", CursorCategory.COSMIC, shape, fill, Color.White, fill, true))
            idx++
        }
        // 4. Gaming Crosshairs & Snipers (14)
        palettes.forEachIndexed { i, (label, fill, _) ->
            val shape = if (i % 2 == 0) CursorShapeKind.CROSSHAIR_PRO else CursorShapeKind.SNIPER_RING
            add(CursorSpec("cur_game_$idx", "Aim $label", CursorCategory.GAMING, shape, fill, Color.White, fill, i % 3 == 0))
            idx++
        }
        // 5. Glass Hollow Deltas (14)
        palettes.forEach { (label, fill, _) ->
            add(CursorSpec("cur_glass_$idx", "Glass $label", CursorCategory.GLASS, CursorShapeKind.HOLLOW_DELTA, fill.copy(alpha = 0.28f), fill, fill, true))
            idx++
        }
        // 6. Luxury Gold/Metal Claws & Diamonds (14)
        palettes.forEachIndexed { i, (label, fill, _) ->
            val shape = if (i % 2 == 0) CursorShapeKind.LION_CLAW else CursorShapeKind.DIAMOND_POINT
            add(CursorSpec("cur_lux_$idx", "Royal $label", CursorCategory.LUXURY, shape, fill, Color(0xFFFEF3C7), fill, true))
            idx++
        }
        // 7. Geometric Blades & Hex (14)
        palettes.forEachIndexed { i, (label, fill, _) ->
            val shape = if (i % 2 == 0) CursorShapeKind.KATANA_TIP else CursorShapeKind.HEX_POINTER
            add(CursorSpec("cur_geo_$idx", "Blade $label", CursorCategory.GEOMETRIC, shape, fill, Color.White, fill, false))
            idx++
        }
        // 8. Orbs & Reticles (14)
        palettes.forEachIndexed { i, (label, fill, _) ->
            val shape = if (i % 2 == 0) CursorShapeKind.PLASMA_ORB else CursorShapeKind.RING_DOT
            add(CursorSpec("cur_orb_$idx", "Orb $label", CursorCategory.ORBS, shape, fill, Color.White, fill, true))
            idx++
        }
        // 9. Retro Pixel Arrows (14)
        palettes.forEach { (label, fill, stroke) ->
            add(CursorSpec("cur_px_$idx", "Pixel $label", CursorCategory.RETRO, CursorShapeKind.PIXEL_ARROW, fill, stroke, fill, false))
            idx++
        }
    } // Total = 9 * 14 = 126 distinct cursors!

    val count: Int get() = allCursors.size

    fun findById(id: String): CursorSpec =
        allCursors.firstOrNull { it.id == id } ?: allCursors.first()
}
