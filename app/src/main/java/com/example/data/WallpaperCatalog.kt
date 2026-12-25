package com.example.data

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R

enum class WallpaperCategory(val label: String) {
    ALL("All (1,150+)"),
    LIVE("Live"),
    IMAGE_1K("1K Art"),
    SPACE("Space"),
    AURORA("Aurora"),
    CYBER("Cyber"),
    LUXURY("Luxury"),
    MINIMAL("Minimal"),
    GEOMETRIC("Geo"),
    SUNSET("Sunset"),
    OCEAN("Ocean"),
    GAMING("Gaming"),
    STUDIO_3D("3D Studio"),
    UNIVERSE("Universe")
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
    LIVE_GALAXY_SPIRAL,
    LIVE_WORMHOLE,
    LIVE_COSMIC_DUST,
    LIVE_PULSAR_NEBULA,
    LIVE_AURORA_X_CURTAIN,
    LIVE_AURORA_SILK_GRID,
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
    private val primaryPaletteNames = listOf(
        "Solar", "Arctic", "Nebula", "Emerald", "Crimson", "Frost", "Sunset", "Teal",
        "Rose", "Lime", "Indigo", "Plasma", "Bronze", "Silver", "Ocean", "Amber",
        "Blender", "Poki", "Sapphire", "Violet", "Coral", "Mint", "Gold", "Ruby",
        "Titan", "Cobalt", "Cyber", "Orchid", "Copper", "Jade", "Garnet", "Horizon"
    )

    private val hueStops = listOf(
        Color(0xFFF5B942), Color(0xFF38BDF8), Color(0xFFA78BFA), Color(0xFF10B981),
        Color(0xFFEF4444), Color(0xFF7DD3FC), Color(0xFFFB923C), Color(0xFF14B8A6),
        Color(0xFFFB7185), Color(0xFFA3E635), Color(0xFF6366F1), Color(0xFFE879F9),
        Color(0xFFD97706), Color(0xFFCBD5E1), Color(0xFF0284C7), Color(0xFFFBBF24),
        Color(0xFFEA7600), Color(0xFF00E5FF), Color(0xFF2563EB), Color(0xFF7C3AED),
        Color(0xFFF43F5E), Color(0xFF34D399), Color(0xFFEAB308), Color(0xFFDC2626),
        Color(0xFF94A3B8), Color(0xFF1D4ED8), Color(0xFF22D3EE), Color(0xFFC084FC),
        Color(0xFFB45309), Color(0xFF059669), Color(0xFFBE123C), Color(0xFF0EA5E9)
    )

    val allWallpapers: List<WallpaperSpec> by lazy {
        buildList(1200) {
            // 3 Bundled 1K generated raster artworks
            add(WallpaperSpec("img_blackhole", "Black Hole 1K", WallpaperCategory.IMAGE_1K, WallpaperEngine.STATIC_DRAWABLE, Color(0xFFF5B942), Color(0xFF22D3EE), resId = R.drawable.img_wall_blackhole))
            add(WallpaperSpec("img_nebula", "Aurora Glass 1K", WallpaperCategory.IMAGE_1K, WallpaperEngine.STATIC_DRAWABLE, Color(0xFF38BDF8), Color(0xFFF5B942), resId = R.drawable.img_wall_nebula))
            add(WallpaperSpec("img_lion_core", "Lion Core 1K", WallpaperCategory.IMAGE_1K, WallpaperEngine.STATIC_DRAWABLE, Color(0xFFF5B942), Color(0xFFA78BFA), resId = R.drawable.img_wall_lion_core))

            // 8 Classic Live Animated Wallpapers + 40 vibrant live variants = 48 Live Wallpapers!
            val liveEngines = listOf(
                WallpaperEngine.LIVE_BLACK_HOLE to "Singularity",
                WallpaperEngine.LIVE_CYBER_GRID to "Cyber Grid",
                WallpaperEngine.LIVE_STARFIELD to "Starfield",
                WallpaperEngine.LIVE_AURORA to "Aurora",
                WallpaperEngine.LIVE_MATRIX_RAIN to "Matrix Rain",
                WallpaperEngine.LIVE_SOLAR_RINGS to "Solar Rings",
                WallpaperEngine.LIVE_HEX_PULSE to "Hex Pulse",
                WallpaperEngine.LIVE_NEBULA_DRIFT to "Nebula Drift"
            )
            add(WallpaperSpec("live_blackhole", "Spinning Singularity", WallpaperCategory.LIVE, WallpaperEngine.LIVE_BLACK_HOLE, Color(0xFFF5B942), Color(0xFF22D3EE)))
            add(WallpaperSpec("live_grid", "Pulse Cyber Grid", WallpaperCategory.LIVE, WallpaperEngine.LIVE_CYBER_GRID, Color(0xFF22D3EE), Color(0xFFA78BFA)))
            add(WallpaperSpec("live_stars", "Warp Starfield", WallpaperCategory.LIVE, WallpaperEngine.LIVE_STARFIELD, Color(0xFFF8FAFC), Color(0xFF38BDF8)))
            add(WallpaperSpec("live_aurora", "Liquid Aurora", WallpaperCategory.LIVE, WallpaperEngine.LIVE_AURORA, Color(0xFF34D399), Color(0xFF38BDF8)))
            add(WallpaperSpec("live_matrix", "Matrix Rain", WallpaperCategory.LIVE, WallpaperEngine.LIVE_MATRIX_RAIN, Color(0xFF22C55E), Color(0xFF34D399)))
            add(WallpaperSpec("live_solar", "Solar Rings", WallpaperCategory.LIVE, WallpaperEngine.LIVE_SOLAR_RINGS, Color(0xFFF5B942), Color(0xFFFB7185)))
            add(WallpaperSpec("live_hex", "Hex Cyber Mesh", WallpaperCategory.LIVE, WallpaperEngine.LIVE_HEX_PULSE, Color(0xFF22D3EE), Color(0xFF6366F1)))
            add(WallpaperSpec("live_drift", "Nebula Drift", WallpaperCategory.LIVE, WallpaperEngine.LIVE_NEBULA_DRIFT, Color(0xFFA78BFA), Color(0xFFF5B942)))
            // Signature World Universe Live Wallpapers for Xtro Hyper Ubuntu Server
            add(WallpaperSpec("live_universe_galaxy", "Xtro Spiral Galaxy", WallpaperCategory.UNIVERSE, WallpaperEngine.LIVE_GALAXY_SPIRAL, Color(0xFF8B5CF6), Color(0xFF06B6D4), Color(0xFF050411), Color(0xFF010105), 401))
            add(WallpaperSpec("live_universe_wormhole", "Quantum Wormhole", WallpaperCategory.UNIVERSE, WallpaperEngine.LIVE_WORMHOLE, Color(0xFF6366F1), Color(0xFFEC4899), Color(0xFF04020D), Color(0xFF010105), 402))
            add(WallpaperSpec("live_universe_dust", "Cosmic Stardust", WallpaperCategory.UNIVERSE, WallpaperEngine.LIVE_COSMIC_DUST, Color(0xFF06B6D4), Color(0xFFE95420), Color(0xFF060412), Color(0xFF020107), 403))
            add(WallpaperSpec("live_universe_pulsar", "Pulsar Nebula X", WallpaperCategory.UNIVERSE, WallpaperEngine.LIVE_PULSAR_NEBULA, Color(0xFFEC4899), Color(0xFF22D3EE), Color(0xFF070211), Color(0xFF020106), 404))
            add(WallpaperSpec("live_ubuntu_cosmos", "Ubuntu Cosmos Orange", WallpaperCategory.UNIVERSE, WallpaperEngine.LIVE_GALAXY_SPIRAL, Color(0xFFE95420), Color(0xFF77216F), Color(0xFF140718), Color(0xFF040208), 405))
            // Signature AURORA PC (AURORA X) Live Glass Wallpapers
            add(WallpaperSpec("live_aurora_x", "Aurora X Curtain", WallpaperCategory.AURORA, WallpaperEngine.LIVE_AURORA_X_CURTAIN, Color(0xFF00E5FF), Color(0xFF9D4EDD), Color(0xFF040714), Color(0xFF02030A), 450))
            add(WallpaperSpec("live_aurora_silk", "Aurora X Horizon", WallpaperCategory.AURORA, WallpaperEngine.LIVE_AURORA_SILK_GRID, Color(0xFF2EE6A6), Color(0xFF9D4EDD), Color(0xFF040914), Color(0xFF020309), 451))
            add(WallpaperSpec("live_aurora_royal", "Aurora X Royal", WallpaperCategory.AURORA, WallpaperEngine.LIVE_AURORA_X_CURTAIN, Color(0xFF9D4EDD), Color(0xFFFF5C8A), Color(0xFF070516), Color(0xFF020209), 452))
            add(WallpaperSpec("live_aurora_mint", "Aurora X Polar Mint", WallpaperCategory.AURORA, WallpaperEngine.LIVE_AURORA_SILK_GRID, Color(0xFF2EE6A6), Color(0xFF00E5FF), Color(0xFF030B14), Color(0xFF010408), 453))

            val universeEngines = listOf(
                WallpaperEngine.LIVE_GALAXY_SPIRAL to "Spiral Galaxy",
                WallpaperEngine.LIVE_WORMHOLE to "Wormhole Gate",
                WallpaperEngine.LIVE_COSMIC_DUST to "Stardust Field",
                WallpaperEngine.LIVE_PULSAR_NEBULA to "Pulsar Core"
            )
            val universeNames = listOf(
                "Andromeda", "Orion", "Carina", "Cygnus", "Kepler", "Vega",
                "Supernova", "Quasar", "Event Horizon", "Draco", "Lyra"
            )
            universeEngines.forEachIndexed { ueIdx, (eng, engLabel) ->
                universeNames.forEachIndexed { ni, uName ->
                    val pIdx = (ueIdx * 5 + ni * 3) % hueStops.size
                    val sIdx = (pIdx + 9) % hueStops.size
                    add(
                        WallpaperSpec(
                            id = "univ_${ueIdx}_$ni",
                            title = "$uName $engLabel",
                            category = WallpaperCategory.UNIVERSE,
                            engine = eng,
                            primaryColor = hueStops[pIdx],
                            secondaryColor = hueStops[sIdx],
                            bgTop = Color(0xFF050412),
                            bgBottom = Color(0xFF010105),
                            seed = 500 + ueIdx * 30 + ni
                        )
                    )
                }
            }

            var seed = 100
            liveEngines.forEachIndexed { eIdx, (eng, label) ->
                for (v in 0 until 5) {
                    val pIdx = (eIdx * 4 + v * 3) % hueStops.size
                    val sIdx = (pIdx + 7 + v) % hueStops.size
                    add(
                        WallpaperSpec(
                            id = "live_var_${eIdx}_$v",
                            title = "${primaryPaletteNames[pIdx]} $label Live",
                            category = WallpaperCategory.LIVE,
                            engine = eng,
                            primaryColor = hueStops[pIdx],
                            secondaryColor = hueStops[sIdx],
                            seed = seed++
                        )
                    )
                }
            }

            // 1,120+ Crisp 1K Procedural Wallpapers (7 engines × 32 primary × 5 secondary combos = 1,120)
            val enginesWithMeta = listOf(
                Triple(WallpaperEngine.PROC_RADIAL_HORIZON, WallpaperCategory.SPACE, "Horizon"),
                Triple(WallpaperEngine.PROC_DIAGONAL_SILK, WallpaperCategory.MINIMAL, "Silk"),
                Triple(WallpaperEngine.PROC_MOUNTAIN_LAYERS, WallpaperCategory.SUNSET, "Peaks"),
                Triple(WallpaperEngine.PROC_PRISM_WAVES, WallpaperCategory.AURORA, "Waves"),
                Triple(WallpaperEngine.PROC_ORBIT_RINGS, WallpaperCategory.LUXURY, "Orbit"),
                Triple(WallpaperEngine.PROC_DUAL_GLOW, WallpaperCategory.OCEAN, "Glow"),
                Triple(WallpaperEngine.PROC_MESH_GRID, WallpaperCategory.CYBER, "Mesh")
            )
            enginesWithMeta.forEach { (eng, baseCat, suffix) ->
                primaryPaletteNames.forEachIndexed { pIdx, pName ->
                    val c1 = hueStops[pIdx]
                    for (variant in 0 until 5) {
                        val sIdx = (pIdx + 5 + variant * 6) % hueStops.size
                        val c2 = hueStops[sIdx]
                        val cat = when {
                            variant == 3 && eng == WallpaperEngine.PROC_MESH_GRID -> WallpaperCategory.GAMING
                            variant == 4 && eng == WallpaperEngine.PROC_ORBIT_RINGS -> WallpaperCategory.STUDIO_3D
                            variant == 2 && eng == WallpaperEngine.PROC_MESH_GRID -> WallpaperCategory.GEOMETRIC
                            else -> baseCat
                        }
                        val darkTop = Color(
                            red = (c1.red * 0.16f + 0.02f).coerceIn(0f, 1f),
                            green = (c1.green * 0.16f + 0.03f).coerceIn(0f, 1f),
                            blue = (c1.blue * 0.20f + 0.05f).coerceIn(0f, 1f)
                        )
                        val darkBot = Color(
                            red = (c2.red * 0.10f + 0.01f).coerceIn(0f, 1f),
                            green = (c2.green * 0.10f + 0.02f).coerceIn(0f, 1f),
                            blue = (c2.blue * 0.14f + 0.03f).coerceIn(0f, 1f)
                        )
                        add(
                            WallpaperSpec(
                                id = "wp_${eng.name.lowercase()}_${pIdx}_$variant",
                                title = "$pName $suffix #${variant + 1}",
                                category = cat,
                                engine = eng,
                                primaryColor = c1,
                                secondaryColor = c2,
                                bgTop = darkTop,
                                bgBottom = darkBot,
                                seed = seed++
                            )
                        )
                    }
                }
            }
        }
    } // Total = 3 + 48 + 1120 = 1,171 distinct wallpapers!

    val count: Int get() = allWallpapers.size

    fun findById(id: String): WallpaperSpec =
        allWallpapers.firstOrNull { it.id == id } ?: allWallpapers.first()
}
