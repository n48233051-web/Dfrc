package com.example.data

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R

enum class WallpaperCategory(val label: String) {
    ALL("All"),
    LIVE("Live"),
    IMAGE_1K("1K Art"),
    SPACE("Space"),
    AURORA("Aurora"),
    CYBER("Cyber"),
    LUXURY("Luxury"),
    MINIMAL("Minimal"),
    GEOMETRIC("Geo"),
    SUNSET("Sunset"),
    OCEAN("Ocean")
}

enum class WallpaperEngine {
    STATIC_DRAWABLE,
    CUSTOM_PHOTO,
    LIVE_BLACK_HOLE,
    LIVE_CYBER_GRID,
    LIVE_STARFIELD,
    LIVE_AURORA,
    LIVE_MATRIX_RAIN,
    LIVE_SOLAR_RINGS,
    LIVE_HEX_PULSE,
    LIVE_NEBULA_DRIFT,
    PROC_RADIAL_HORIZON,
    PROC_DIAGONAL_SILK,
    PROC_MOUNTAIN_LAYERS,
    PROC_PRISM_WAVES,
    PROC_ORBIT_RINGS,
    PROC_DUAL_GLOW,
    PROC_MESH_GRID
}

data class WallpaperSpec(
    val id: String,
    val title: String,
    val category: WallpaperCategory,
    val engine: WallpaperEngine,
    val primaryColor: Color = Color(0xFFF5B942),
    val secondaryColor: Color = Color(0xFF22D3EE),
    val bgTop: Color = Color(0xFF070B16),
    val bgBottom: Color = Color(0xFF020408),
    val seed: Int = 0,
    @DrawableRes val resId: Int? = null
) {
    val isLive: Boolean
        get() = engine.name.startsWith("LIVE_")
}

object WallpaperCatalog {
    private val colorThemes: List<Triple<String, Color, Color>> = listOf(
        Triple("Solar Gold", Color(0xFFF5B942), Color(0xFF22D3EE)),
        Triple("Deep Sapphire", Color(0xFF3B82F6), Color(0xFF06B6D4)),
        Triple("Nebula Violet", Color(0xFFA78BFA), Color(0xFFEC4899)),
        Triple("Emerald Glow", Color(0xFF10B981), Color(0xFF34D399)),
        Triple("Crimson Dawn", Color(0xFFEF4444), Color(0xFFF59E0B)),
        Triple("Arctic Frost", Color(0xFF38BDF8), Color(0xFFE0F2FE)),
        Triple("Sunset Ember", Color(0xFFFB923C), Color(0xFFF43F5E)),
        Triple("Midnight Teal", Color(0xFF14B8A6), Color(0xFF6366F1)),
        Triple("Rose Quartz", Color(0xFFFB7185), Color(0xFFA855F7)),
        Triple("Cyber Lime", Color(0xFFA3E635), Color(0xFF22D3EE)),
        Triple("Royal Indigo", Color(0xFF6366F1), Color(0xFFF59E0B)),
        Triple("Plasma Pink", Color(0xFFE879F9), Color(0xFF38BDF8)),
        Triple("Bronze Dusk", Color(0xFFD97706), Color(0xFF92400E)),
        Triple("Silver Slate", Color(0xFFCBD5E1), Color(0xFF38BDF8)),
        Triple("Ocean Abyss", Color(0xFF0284C7), Color(0xFF2DD4BF)),
        Triple("Amber Void", Color(0xFFFBBF24), Color(0xFFDC2626))
    )

    val allWallpapers: List<WallpaperSpec> = buildList {
        // 3 Bundled 1K generated raster artworks
        add(WallpaperSpec("img_blackhole", "Black Hole 1K", WallpaperCategory.IMAGE_1K, WallpaperEngine.STATIC_DRAWABLE, Color(0xFFF5B942), Color(0xFF22D3EE), resId = R.drawable.img_wall_blackhole))
        add(WallpaperSpec("img_nebula", "Aurora Glass 1K", WallpaperCategory.IMAGE_1K, WallpaperEngine.STATIC_DRAWABLE, Color(0xFF38BDF8), Color(0xFFF5B942), resId = R.drawable.img_wall_nebula))
        add(WallpaperSpec("img_lion_core", "Lion Core 1K", WallpaperCategory.IMAGE_1K, WallpaperEngine.STATIC_DRAWABLE, Color(0xFFF5B942), Color(0xFFA78BFA), resId = R.drawable.img_wall_lion_core))

        // 8 Live Animated Wallpapers
        add(WallpaperSpec("live_blackhole", "Spinning Singularity", WallpaperCategory.LIVE, WallpaperEngine.LIVE_BLACK_HOLE, Color(0xFFF5B942), Color(0xFF22D3EE)))
        add(WallpaperSpec("live_grid", "Pulse Cyber Grid", WallpaperCategory.LIVE, WallpaperEngine.LIVE_CYBER_GRID, Color(0xFF22D3EE), Color(0xFFA78BFA)))
        add(WallpaperSpec("live_stars", "Warp Starfield", WallpaperCategory.LIVE, WallpaperEngine.LIVE_STARFIELD, Color(0xFFF8FAFC), Color(0xFF38BDF8)))
        add(WallpaperSpec("live_aurora", "Liquid Aurora", WallpaperCategory.LIVE, WallpaperEngine.LIVE_AURORA, Color(0xFF34D399), Color(0xFF38BDF8)))
        add(WallpaperSpec("live_matrix", "Matrix Rain", WallpaperCategory.LIVE, WallpaperEngine.LIVE_MATRIX_RAIN, Color(0xFF22C55E), Color(0xFF34D399)))
        add(WallpaperSpec("live_solar", "Solar Rings", WallpaperCategory.LIVE, WallpaperEngine.LIVE_SOLAR_RINGS, Color(0xFFF5B942), Color(0xFFFB7185)))
        add(WallpaperSpec("live_hex", "Hex Cyber Mesh", WallpaperCategory.LIVE, WallpaperEngine.LIVE_HEX_PULSE, Color(0xFF22D3EE), Color(0xFF6366F1)))
        add(WallpaperSpec("live_drift", "Nebula Drift", WallpaperCategory.LIVE, WallpaperEngine.LIVE_NEBULA_DRIFT, Color(0xFFA78BFA), Color(0xFFF5B942)))

        // 112 Procedural 1K Crisp Art Wallpapers (7 engines × 16 color palettes = 112)
        // Total = 3 + 8 + 112 = 123 wallpapers + Custom Photo Picker!
        val enginesWithCats = listOf(
            Triple(WallpaperEngine.PROC_RADIAL_HORIZON, WallpaperCategory.SPACE, "Horizon"),
            Triple(WallpaperEngine.PROC_DIAGONAL_SILK, WallpaperCategory.MINIMAL, "Silk"),
            Triple(WallpaperEngine.PROC_MOUNTAIN_LAYERS, WallpaperCategory.SUNSET, "Peaks"),
            Triple(WallpaperEngine.PROC_PRISM_WAVES, WallpaperCategory.AURORA, "Waves"),
            Triple(WallpaperEngine.PROC_ORBIT_RINGS, WallpaperCategory.LUXURY, "Orbit"),
            Triple(WallpaperEngine.PROC_DUAL_GLOW, WallpaperCategory.OCEAN, "Glow"),
            Triple(WallpaperEngine.PROC_MESH_GRID, WallpaperCategory.CYBER, "Mesh")
        )
        var s = 10
        enginesWithCats.forEach { (eng, cat, suffix) ->
            colorThemes.forEachIndexed { cIdx, (cName, c1, c2) ->
                val resolvedCat = when {
                    eng == WallpaperEngine.PROC_MESH_GRID && cIdx % 2 == 0 -> WallpaperCategory.GEOMETRIC
                    else -> cat
                }
                val darkTop = Color(
                    red = (c1.red * 0.14f + 0.02f).coerceIn(0f, 1f),
                    green = (c1.green * 0.14f + 0.03f).coerceIn(0f, 1f),
                    blue = (c1.blue * 0.18f + 0.06f).coerceIn(0f, 1f)
                )
                val darkBot = Color(
                    red = (c2.red * 0.09f + 0.01f).coerceIn(0f, 1f),
                    green = (c2.green * 0.09f + 0.02f).coerceIn(0f, 1f),
                    blue = (c2.blue * 0.12f + 0.03f).coerceIn(0f, 1f)
                )
                add(
                    WallpaperSpec(
                        id = "proc_${eng.name.lowercase()}_$cIdx",
                        title = "$cName $suffix",
                        category = resolvedCat,
                        engine = eng,
                        primaryColor = c1,
                        secondaryColor = c2,
                        bgTop = darkTop,
                        bgBottom = darkBot,
                        seed = s++
                    )
                )
            }
        }
    }

    val count: Int get() = allWallpapers.size

    fun findById(id: String): WallpaperSpec =
        allWallpapers.firstOrNull { it.id == id } ?: allWallpapers.first()
}
