package com.example.data

enum class PcAppCategory(val label: String) {
    ALL("All"),
    FEATURED("Featured"),
    GAME_DEV("3D & Game Dev"),
    GAMES("Games"),
    STREAMING("Streaming"),
    SOCIAL("Social"),
    DEV("Dev & Code"),
    DESIGN("Design"),
    OFFICE("Office"),
    AI_CLOUD("AI & Cloud"),
    MUSIC("Music"),
    EDUCATION("Learn"),
    NEWS("News"),
    UTILITIES("Utilities"),
    SHOPPING("Shopping"),
    FINANCE("Finance"),
    TRAVEL("Travel"),
    CYBER_LABS("Cyber & Sec"),
    LINUX_UBUNTU("Ubuntu/Linux"),
    UNIVERSE("Universe"),
    MEDIA("Media")
}

data class PcCatalogApp(
    val id: String,
    val name: String,
    val url: String,
    val category: PcAppCategory,
    val tagline: String,
    val badge: String,
    val colorHex: Long,
    val forceDesktopUa: Boolean = false
)

/**
 * 800+ real working PC web apps, 3D/game-making studios, gaming portals,
 * streaming platforms, developer tools, office suites, AI workspaces & utilities.
 */
object PcAppCatalog {
    val allApps: List<PcCatalogApp> by lazy {
        val core = mutableListOf<Pair<Triple<String, String, String>, Triple<PcAppCategory, String, Long>>>()

        fun add(
            name: String,
            url: String,
            tagline: String,
            cat: PcAppCategory,
            badge: String,
            color: Long
        ) {
            core += Triple(name, url, tagline) to Triple(cat, badge, color)
        }

        // ---------- FEATURED ----------
        add("Poki Games", "https://poki.com", "Play 1,000+ free instant games", PcAppCategory.FEATURED, "PK", 0xFF00C2D1L)
        add("Bgames.com", "https://www.bgames.com", "Arcade, racing & action browser games", PcAppCategory.FEATURED, "BG", 0xFFFF7A00L)
        add("Netflix", "https://www.netflix.com", "Movies, series & HD streaming", PcAppCategory.FEATURED, "N", 0xFFE50914L)
        add("Instagram", "https://www.instagram.com", "Reels, photos, stories & DMs", PcAppCategory.FEATURED, "IG", 0xFFE1306CL)
        add("YouTube", "https://m.youtube.com", "Videos, music & live streams", PcAppCategory.FEATURED, "YT", 0xFFFF0000L)
        add("PlayCanvas 3D", "https://playcanvas.com", "Cloud WebGL 3D game engine", PcAppCategory.GAME_DEV, "PC", 0xFFFF6600L)
        add("Three.js Editor", "https://threejs.org/editor", "Interactive 3D scene builder", PcAppCategory.GAME_DEV, "3J", 0xFF049EF4L)
        add("Blockbench 3D", "https://web.blockbench.net", "Low-poly & Minecraft 3D modeler", PcAppCategory.GAME_DEV, "BB", 0xFF3E90FFL)
        add("Blender Cloud", "https://www.blender.org", "Open-source 3D creation suite", PcAppCategory.GAME_DEV, "BL", 0xFFEA7600L)
        add("SculptGL", "https://stephaneginier.com/sculptgl", "WebGL digital 3D sculpting", PcAppCategory.GAME_DEV, "SG", 0xFF0EA5E9L)
        add("Babylon.js Sandbox", "https://sandbox.babylonjs.com", "Inspect GLB/GLTF 3D scenes", PcAppCategory.GAME_DEV, "BJ", 0xFFBB464BL)
        add("Spline 3D", "https://spline.design", "Interactive 3D web design tool", PcAppCategory.GAME_DEV, "SP", 0xFF7C3AEDL)
        add("Godot Web Editor", "https://editor.godotengine.org", "2D/3D game engine in browser", PcAppCategory.GAME_DEV, "GD", 0xFF478CBFL)
        add("Construct 3", "https://editor.construct.net", "No-code 2D HTML5 game maker", PcAppCategory.GAME_DEV, "C3", 0xFF00E096L)
        add("GDevelop", "https://editor.gdevelop.io", "Open-source event game builder", PcAppCategory.GAME_DEV, "GV", 0xFF7C3AEDL)
        add("Flowlab", "https://flowlab.io", "Visual browser game creator", PcAppCategory.GAME_DEV, "FL", 0xFF10B981L)
        add("Wick Editor", "https://www.wickeditor.com", "Games & 2D animation studio", PcAppCategory.GAME_DEV, "WK", 0xFF14B8A6L)
        add("Tinkercad 3D", "https://www.tinkercad.com", "Easy CAD & 3D mesh modeling", PcAppCategory.GAME_DEV, "TC", 0xFF00A4E4L)
        add("Onshape CAD", "https://www.onshape.com", "Cloud parametric 3D CAD", PcAppCategory.GAME_DEV, "OS", 0xFF1B73E8L)
        add("Sketchfab", "https://sketchfab.com", "Browse & inspect 3D models", PcAppCategory.GAME_DEV, "SF", 0xFF1CAAD9L)
        add("Mixamo", "https://www.mixamo.com", "3D character auto-rig & anims", PcAppCategory.GAME_DEV, "MX", 0xFFFA0F00L)
        add("Poly Haven", "https://polyhaven.com", "Free HDRIs, PBR textures, models", PcAppCategory.GAME_DEV, "PH", 0xFFF59E0BL)
        add("OpenGameArt", "https://opengameart.org", "Free sprites, meshes & audio", PcAppCategory.GAME_DEV, "OG", 0xFF15803DL)
        add("Kenney Assets", "https://kenney.nl/assets", "Free 2D/3D CC0 game assets", PcAppCategory.GAME_DEV, "KN", 0xFF2563EBL)
        add("Shadertoy", "https://www.shadertoy.com", "Live GLSL fragment shaders", PcAppCategory.GAME_DEV, "ST", 0xFFFF8800L)
        add("Piskel Sprite", "https://www.piskelapp.com", "Pixel art & sprite sheet maker", PcAppCategory.GAME_DEV, "PS", 0xFF9333EAL)
        add("Lospec Pixel", "https://lospec.com/pixel-editor", "Pixel palettes & drawing tool", PcAppCategory.GAME_DEV, "LP", 0xFF334155L)
        add("Freesound", "https://freesound.org", "CC-licensed game sound effects", PcAppCategory.GAME_DEV, "FS", 0xFFDC2626L)
        add("BeepBox", "https://www.beepbox.co", "Chiptune retro game music", PcAppCategory.GAME_DEV, "BX", 0xFF6366F1L)
        add("JummBox", "https://jummb.us", "Extended retro synth tracker", PcAppCategory.GAME_DEV, "JB", 0xFF8B5CF6L)
        add("Material Maker", "https://www.materialmaker.org", "Procedural PBR texture nodes", PcAppCategory.GAME_DEV, "MM", 0xFF0D9488L)
        add("AmbientCG", "https://ambientcg.com", "Public domain PBR materials", PcAppCategory.GAME_DEV, "AC", 0xFF0284C7L)
        add("Womp 3D", "https://womp.com", "Easy SDF cloud 3D modeling", PcAppCategory.GAME_DEV, "WP", 0xFFEC4899L)
        add("Vectary 3D", "https://www.vectary.com", "Browser 3D mockups & AR", PcAppCategory.GAME_DEV, "VT", 0xFF0EA5E9L)
        add("Rive Studio", "https://rive.app", "Real-time interactive animations", PcAppCategory.GAME_DEV, "RV", 0xFF1D4ED8L)
        add("Unity Learn", "https://learn.unity.com", "Official Unity 3D tutorials", PcAppCategory.GAME_DEV, "UL", 0xFF222C37L)
        add("Unreal Docs", "https://dev.epicgames.com/documentation", "Unreal Engine 5 documentation", PcAppCategory.GAME_DEV, "UE", 0xFF0E1128L)
        add("Twine Stories", "https://twinery.org", "Interactive fiction game tool", PcAppCategory.GAME_DEV, "TW", 0xFF059669L)
        add("Bitsy Engine", "https://bitsy.org", "Tiny pixel adventure maker", PcAppCategory.GAME_DEV, "BT", 0xFF7C3AEDL)
        add("MakeCode Arcade", "https://arcade.makecode.com", "Block & JS retro game studio", PcAppCategory.GAME_DEV, "MA", 0xFFFF7A00L)
        add("Tiled Map Docs", "https://www.mapeditor.org", "2D RPG & platformer tilemaps", PcAppCategory.GAME_DEV, "TM", 0xFF4F46E5L)
        add("Meshy 3D AI", "https://www.meshy.ai", "Text-to-3D model generator", PcAppCategory.GAME_DEV, "M3", 0xFF22C55EL)
        add("Ready Player Me", "https://readyplayer.me", "3D avatars for games & web", PcAppCategory.GAME_DEV, "RP", 0xFF6D28D9L)
        add("Shader Graph Lab", "https://thebookofshaders.com", "Learn GLSL shaders visually", PcAppCategory.GAME_DEV, "SG", 0xFF334155L)
        add("WebGPU Samples", "https://webgpu.github.io/webgpu-samples", "Next-gen WebGPU 3D demos", PcAppCategory.GAME_DEV, "WG", 0xFF005A9CL)

        // ---------- GAMES (CORE) ----------
        val gameSites = listOf(
            Triple("CrazyGames", "https://www.crazygames.com", "High-FPS browser gaming"),
            Triple("Y8 Games", "https://www.y8.com", "Classic HTML5 & WebGL arcade"),
            Triple("Miniclip", "https://www.miniclip.com", "Pool, sports & multiplayer games"),
            Triple("Armor Games", "https://armorgames.com", "Strategy, RPG & tower defense"),
            Triple("Newgrounds", "https://www.newgrounds.com", "Indie games & animation hub"),
            Triple("Itch.io Web", "https://itch.io/games/free/platform-web", "Indie browser games marketplace"),
            Triple("Silvergames", "https://www.silvergames.com", "Skill, puzzle & racing games"),
            Triple("Coolmath Games", "https://www.coolmathgames.com", "Logic, strategy & brain teasers"),
            Triple("Kizi", "https://kizi.com", "Casual adventure web games"),
            Triple("Friv", "https://www.friv.com", "Instant classic mini games"),
            Triple("Chess.com", "https://www.chess.com", "Play online chess & puzzles"),
            Triple("Lichess", "https://lichess.org", "Free ad-free chess arena"),
            Triple("2048 Classic", "https://play2048.co", "Sliding number puzzle"),
            Triple("Tetris Web", "https://tetris.com/play-tetris", "Official browser Tetris"),
            Triple("Wordle", "https://www.nytimes.com/games/wordle/index.html", "Daily word puzzle game"),
            Triple("Slither.io", "https://slither.io", "Multiplayer snake battle"),
            Triple("Agar.io", "https://agar.io", "Multiplayer arena survival"),
            Triple("Krunker.io", "https://krunker.io", "Fast browser FPS game"),
            Triple("Shell Shockers", "https://shellshock.io", "Multiplayer egg shooter"),
            Triple("Skribbl.io", "https://skribbl.io", "Draw & guess with friends"),
            Triple("Gartic Phone", "https://garticphone.com", "Party drawing telephone game"),
            Triple("GeoGuessr", "https://www.geoguessr.com", "World map exploration quiz"),
            Triple("Slow Roads", "https://slowroads.io", "Endless scenic zen driving"),
            Triple("HexGL Racer", "https://hexgl.bkcore.com", "Futuristic 3D WebGL racer"),
            Triple("Minecraft Classic", "https://classic.minecraft.net", "Minecraft Classic in browser"),
            Triple("Steam Store", "https://store.steampowered.com", "PC games library & deals"),
            Triple("Epic Games", "https://store.epicgames.com", "PC store & weekly freebies"),
            Triple("Xbox Cloud", "https://www.xbox.com/play", "Stream console games online"),
            Triple("GeForce NOW", "https://play.geforcenow.com", "Cloud PC gaming portal"),
            Triple("Kongregate", "https://www.kongregate.com", "Web games & achievements"),
            Triple("Addicting Games", "https://www.addictinggames.com", "Quick arcade favorites"),
            Triple("Lagged", "https://lagged.com", "Mobile & PC HTML5 games"),
            Triple("GamePix", "https://www.gamepix.com", "Lightweight HTML5 games"),
            Triple("Online Solitaire", "https://worldofsolitaire.com", "Classic Klondike & Spider"),
            Triple("Sudoku.com", "https://sudoku.com", "Daily logic number puzzles"),
            Triple("Monkeytype", "https://monkeytype.com", "Minimal WPM typing trainer"),
            Triple("Nitro Type", "https://www.nitrotype.com", "Competitive typing racer"),
            Triple("Dino Runner", "https://chromedino.com", "Endless offline dino run"),
            Triple("Pacman Web", "https://www.google.com/logos/2010/pacman10-i.html", "Classic retro Pac-Man"),
            Triple("Paper.io 2", "https://paper-io.com", "Territory capture io game"),
            Triple("Diep.io", "https://diep.io", "Tank upgrade io arena"),
            Triple("ZombsRoyale", "https://zombsroyale.io", "2D battle royale io"),
            Triple("Flappy Bird", "https://flappybird.io", "Fast reflex tap challenge"),
            Triple("Smash Karts", "https://smashkarts.io", "3D multiplayer kart arena"),
            Triple("Drift Hunters", "https://www.crazygames.com/game/drift-hunters", "3D car drift simulator"),
            Triple("Moto X3M", "https://www.coolmathgames.com/0-moto-x3m", "Stunt bike racing levels"),
            Triple("Subway Surfers Web", "https://poki.com/en/g/subway-surfers", "Endless city runner"),
            Triple("Temple Run 2 Web", "https://poki.com/en/g/temple-run-2", "Jungle temple escape"),
            Triple("Stickman Hook", "https://poki.com/en/g/stickman-hook", "Physics swing arcade"),
            Triple("Venge.io", "https://venge.io", "Competitive browser FPS"),
            Triple("Ev.io", "https://ev.io", "Halo-style sci-fi web FPS"),
            Triple("Surviv.io Reload", "https://survev.io", "2D top-down battle royale"),
            Triple("MooMoo.io", "https://moomoo.io", "Base building survival io"),
            Triple("Starve.io", "https://starve.io", "Survival crafting io game"),
            Triple("Taming.io", "https://taming.io", "Pet taming survival io"),
            Triple("Bonk.io", "https://bonk.io", "Physics multiplayer brawler"),
            Triple("HaxBall", "https://www.haxball.com", "Realtime soccer physics"),
            Triple("Board Game Arena", "https://boardgamearena.com", "Play 900+ board games"),
            Triple("Colonist.io", "https://colonist.io", "Online Catan-style strategy"),
            Triple("Codenames Web", "https://codenames.game", "Team word spy game"),
            Triple("Minesweeper Online", "https://minesweeper.online", "Classic mine grid puzzle"),
            Triple("Mahjong Connect", "https://www.arkadium.com/games/mahjongg-dimensions", "3D tile matching puzzle"),
            Triple("Checkers Online", "https://cardgames.io/checkers", "Fast classic checkers"),
            Triple("Hearts Card", "https://cardgames.io/hearts", "Classic trick card game"),
            Triple("Spades Card", "https://cardgames.io/spades", "Team bid card classic"),
            Triple("Yahtzee Web", "https://cardgames.io/yahtzee", "Dice scoring game"),
            Triple("Reversi / Othello", "https://cardgames.io/reversi", "Flip strategy board game"),
            Triple("Connect 4 Web", "https://papergames.io/en/connect4", "Online 4-in-a-row duel"),
            Triple("Battleship Web", "https://papergames.io/en/battleship", "Naval grid strategy"),
            Triple("Tic Tac Toe Pro", "https://papergames.io/en/tic-tac-toe", "Online X and O arena"),
            Triple("Gomoku Arena", "https://papergames.io/en/gomoku", "Five-in-a-row strategy"),
            Triple("Puzzlescript", "https://www.puzzlescript.net", "Play & build grid puzzles"),
            Triple("Little Alchemy 2", "https://littlealchemy2.com", "Combine elements creatively"),
            Triple("Infinite Craft", "https://neal.fun/infinite-craft", "Endless element crafting"),
            Triple("Neal.fun Lab", "https://neal.fun", "Creative viral web toys"),
            Triple("Sandspiel", "https://sandspiel.club", "Falling sand physics sandbox"),
            Triple("Powder Game", "https://dan-ball.jp/en/javagame/dust", "Elemental particle physics"),
            Triple("Line Rider", "https://www.linerider.com", "Draw tracks for sledder"),
            Triple("A Dark Room", "https://adarkroom.doublespeakgames.com", "Minimalist text adventure"),
            Triple("Cookie Clicker", "https://orteil.dashnet.org/cookieclicker", "Classic idle clicker"),
            Triple("Universal Paperclips", "https://www.decisionproblem.com/paperclips", "Iconic AI idle game"),
            Triple("GeoFS Flight Sim", "https://www.geo-fs.com", "3D global flight simulator"),
            Triple("Orbital Sim", "https://orbital.nyc", "Space gravity sandbox"),
            Triple("RetroGames.cc", "https://www.retrogames.cc", "Classic arcade history"),
            Triple("ClassicReload", "https://classicreload.com", "Vintage DOS classics"),
            Triple("GameSnacks", "https://gamesnacks.com", "Fast HTML5 games by Google"),
            Triple("Playhop", "https://playhop.com", "Instant browser arcade"),
            Triple("GameFlare", "https://www.gameflare.com", "Action & racing web games"),
            Triple("TwoPlayerGames", "https://www.twoplayergames.org", "Local 2-player classics"),
            Triple("KBH Games", "https://kbhgames.com", "Rhythm & platformer web hub"),
            Triple("Now.gg Cloud", "https://now.gg", "Cloud mobile gaming portal"),
            Triple("Boosteroid", "https://boosteroid.com", "Cloud PC game streaming"),
            Triple("PlayStation Plus", "https://www.playstation.com", "PS library & news hub"),
            Triple("Nintendo Web", "https://www.nintendo.com", "Nintendo games catalog"),
            Triple("Roblox Web", "https://www.roblox.com", "3D worlds & avatar games"),
            Triple("OpenTTD Web", "https://www.openttd.org", "Transport tycoon community"),
            Triple("Crossword Daily", "https://downforacross.com", "Co-op crossword solver"),
            Triple("Spelling Bee", "https://www.nytimes.com/puzzles/spelling-bee", "Daily word hive"),
            Triple("Contexto", "https://contexto.me", "Semantic word guessing"),
            Triple("Worldle", "https://worldle.teuteuf.fr", "Guess country by shape"),
            Triple("Globle", "https://globle-game.com", "3D globe mystery country"),
            Triple("Flagle", "https://www.flagle.io", "World flag quiz daily"),
            Triple("Seterra Maps", "https://www.geoguessr.com/seterra", "Geography quiz trainer"),
            Triple("TypeRacer", "https://play.typeracer.com", "Live quote typing race"),
            Triple("10FastFingers", "https://10fastfingers.com", "Speed typing benchmarks"),
            Triple("Keybr", "https://www.keybr.com", "Touch typing practice"),
            Triple("Human Benchmark", "https://humanbenchmark.com", "Reaction, memory & aim test"),
            Triple("Aim Trainer", "https://www.3daimtrainer.com", "FPS mouse aim practice"),
            Triple("OSU Web Mania", "https://osumania.org", "Rhythm note hitting game")
        )
        val palette = listOf(
            0xFF6D28D9L, 0xFFEF4444L, 0xFF0284C7L, 0xFF10B981L, 0xFFF59E0BL,
            0xFFEC4899L, 0xFF14B8A6L, 0xFF6366F1L, 0xFF3B82F6L, 0xFFF97316L,
            0xFF8B5CF6L, 0xFF06B6D4L, 0xFF22C55EL, 0xFFDC2626L, 0xFF334155L
        )
        gameSites.forEachIndexed { i, (n, u, t) ->
            add(n, u, t, PcAppCategory.GAMES, n.take(2).uppercase(), palette[i % palette.size])
        }

        // ---------- STREAMING & VIDEO ----------
        listOf(
            Triple("Prime Video", "https://www.primevideo.com", "Amazon originals & movies"),
            Triple("Disney+", "https://www.disneyplus.com", "Marvel, Pixar & Star Wars"),
            Triple("JioHotstar", "https://www.hotstar.com", "Live cricket, shows & movies"),
            Triple("Twitch", "https://www.twitch.tv", "Live gaming & creator streams"),
            Triple("Kick", "https://kick.com", "Live streaming platform"),
            Triple("Crunchyroll", "https://www.crunchyroll.com", "Anime streaming hub"),
            Triple("MX Player", "https://www.mxplayer.in", "Free web series & movies"),
            Triple("SonyLIV", "https://www.sonyliv.com", "Live sports & originals"),
            Triple("ZEE5", "https://www.zee5.com", "Movies, TV & originals"),
            Triple("Pluto TV", "https://pluto.tv", "Free live TV channels"),
            Triple("Tubi TV", "https://tubitv.com", "Free movies & series"),
            Triple("Vimeo", "https://vimeo.com", "Creative HD video showcase"),
            Triple("Dailymotion", "https://www.dailymotion.com", "Global news & video clips"),
            Triple("Plex Web", "https://watch.plex.tv", "Free movies & live TV"),
            Triple("TED Talks", "https://www.ted.com/talks", "Inspiring talks & ideas"),
            Triple("IMDb", "https://www.imdb.com", "Movie ratings & trailers"),
            Triple("Rotten Tomatoes", "https://www.rottentomatoes.com", "Critic & fan movie scores"),
            Triple("JustWatch", "https://www.justwatch.com", "Where to stream any film"),
            Triple("Rumble", "https://rumble.com", "Video & live creator network"),
            Triple("Odysee", "https://odysee.com", "Open video sharing platform"),
            Triple("Bilibili Global", "https://www.bilibili.tv", "Anime & creator videos"),
            Triple("Viki Rakuten", "https://www.viki.com", "K-Drama & Asian cinema"),
            Triple("MUBI", "https://mubi.com", "Curated world cinema"),
            Triple("Letterboxd", "https://letterboxd.com", "Track & review movies"),
            Triple("Trakt", "https://trakt.tv", "Track TV shows & watchlists"),
            Triple("TMDB", "https://www.themoviedb.org", "Movie & TV database"),
            Triple("AniList", "https://anilist.co", "Anime & manga tracker"),
            Triple("MyAnimeList", "https://myanimelist.net", "Anime reviews & rankings"),
            Triple("Peacock", "https://www.peacocktv.com", "Shows, sports & movies"),
            Triple("Paramount+", "https://www.paramountplus.com", "CBS, films & originals"),
            Triple("Apple TV+", "https://tv.apple.com", "Apple original cinema"),
            Triple("CuriosityStream", "https://curiositystream.com", "Science documentaries"),
            Triple("NASA+ Live", "https://plus.nasa.gov", "Free live space TV"),
            Triple("ARTE TV", "https://www.arte.tv", "European culture & docs"),
            Triple("Roku Channel", "https://therokuchannel.roku.com", "Free ad-supported movies"),
            Triple("Sling Freestream", "https://www.sling.com/freestream", "Free live TV channels")
        ).forEachIndexed { i, (n, u, t) ->
            add(n, u, t, PcAppCategory.STREAMING, n.take(2).uppercase(), palette[(i + 2) % palette.size])
        }

        // ---------- SOCIAL & MESSAGING ----------
        listOf(
            Triple("WhatsApp Web", "https://web.whatsapp.com", "Chats, voice & media sync"),
            Triple("Telegram Web", "https://web.telegram.org", "Fast cloud messaging"),
            Triple("Discord", "https://discord.com/app", "Voice channels & communities"),
            Triple("X (Twitter)", "https://x.com", "Live news & social posts"),
            Triple("Facebook", "https://m.facebook.com", "Friends, groups & videos"),
            Triple("TikTok", "https://www.tiktok.com", "Short-form video feed"),
            Triple("Reddit", "https://www.reddit.com", "Communities & discussions"),
            Triple("Pinterest", "https://www.pinterest.com", "Visual inspiration boards"),
            Triple("LinkedIn", "https://www.linkedin.com", "Career & professional network"),
            Triple("Threads", "https://www.threads.net", "Short text conversations"),
            Triple("Bluesky", "https://bsky.app", "Open social microblogging"),
            Triple("Snapchat Web", "https://web.snapchat.com", "Snaps & chat in browser"),
            Triple("Quora", "https://www.quora.com", "Q&A knowledge community"),
            Triple("Tumblr", "https://www.tumblr.com", "Creative blogs & fandoms"),
            Triple("Mastodon", "https://mastodon.social", "Decentralized social feed"),
            Triple("Medium", "https://medium.com", "Articles & tech stories"),
            Triple("Substack", "https://substack.com", "Newsletters & writers"),
            Triple("Messenger", "https://www.messenger.com", "Direct chats & calls"),
            Triple("ShareChat", "https://sharechat.com", "Regional social feed"),
            Triple("Weibo", "https://weibo.com", "Microblog social platform"),
            Triple("VK Web", "https://vk.com", "Social groups & media"),
            Triple("Matrix Element", "https://app.element.io", "Encrypted team messaging"),
            Triple("Rocket.Chat", "https://open.rocket.chat", "Open-source chat rooms"),
            Triple("Zulip", "https://zulip.com", "Threaded team messaging"),
            Triple("Lemmy", "https://lemmy.world", "Federated link forums"),
            Triple("Flickr", "https://www.flickr.com", "Photo sharing community"),
            Triple("500px", "https://500px.com", "Pro photography showcase"),
            Triple("DeviantArt", "https://www.deviantart.com", "Digital art & fan gallery"),
            Triple("ArtStation", "https://www.artstation.com", "Game art & 3D portfolios"),
            Triple("Patreon", "https://www.patreon.com", "Support creators directly"),
            Triple("BuyMeACoffee", "https://www.buymeacoffee.com", "Creator fan memberships"),
            Triple("Goodreads", "https://www.goodreads.com", "Book reviews & shelves")
        ).forEachIndexed { i, (n, u, t) ->
            add(n, u, t, PcAppCategory.SOCIAL, n.take(2).uppercase(), palette[(i + 4) % palette.size])
        }

        // ---------- DEV & CODING ----------
        listOf(
            Triple("GitHub", "https://github.com", "Repos, Actions & code host"),
            Triple("GitLab", "https://gitlab.com", "DevOps & CI/CD pipelines"),
            Triple("Bitbucket", "https://bitbucket.org", "Git repos for teams"),
            Triple("CodePen", "https://codepen.io", "Live HTML/CSS/JS playground"),
            Triple("JSFiddle", "https://jsfiddle.net", "Quick frontend sandbox"),
            Triple("StackBlitz", "https://stackblitz.com", "Instant full-stack web IDE"),
            Triple("CodeSandbox", "https://codesandbox.io", "Cloud dev environments"),
            Triple("Replit", "https://replit.com", "Code & deploy in browser"),
            Triple("VS Code Web", "https://vscode.dev", "Browser Visual Studio Code"),
            Triple("GitHub.dev", "https://github.dev", "Instant repo editor"),
            Triple("Stack Overflow", "https://stackoverflow.com", "Developer Q&A library"),
            Triple("MDN Web Docs", "https://developer.mozilla.org", "Web platform reference"),
            Triple("W3Schools", "https://www.w3schools.com", "Interactive coding tutorials"),
            Triple("Dev.to", "https://dev.to", "Software dev community"),
            Triple("Hashnode", "https://hashnode.com", "Engineering blog platform"),
            Triple("NPM Registry", "https://www.npmjs.com", "JavaScript packages hub"),
            Triple("PyPI", "https://pypi.org", "Python packages index"),
            Triple("Crates.io", "https://crates.io", "Rust packages registry"),
            Triple("Maven Central", "https://central.sonatype.com", "Java/Kotlin artifacts"),
            Triple("Pub.dev", "https://pub.dev", "Dart & Flutter packages"),
            Triple("NuGet", "https://www.nuget.org", ".NET packages directory"),
            Triple("Packagist", "https://packagist.org", "PHP Composer registry"),
            Triple("Regex101", "https://regex101.com", "Test & debug regex live"),
            Triple("JSON Formatter", "https://jsonformatter.org", "Validate & format JSON"),
            Triple("JSONLint", "https://jsonlint.com", "Strict JSON validator"),
            Triple("Can I Use", "https://caniuse.com", "Browser feature support"),
            Triple("LeetCode", "https://leetcode.com", "Algorithm coding practice"),
            Triple("HackerRank", "https://www.hackerrank.com", "Coding challenges & tests"),
            Triple("Codewars", "https://www.codewars.com", "Kata coding challenges"),
            Triple("Codeforces", "https://codeforces.com", "Competitive programming"),
            Triple("AtCoder", "https://atcoder.jp", "Global coding contests"),
            Triple("Play Kotlin", "https://play.kotlinlang.org", "Run Kotlin in browser"),
            Triple("Rust Playground", "https://play.rust-lang.org", "Compile & run Rust code"),
            Triple("Go Playground", "https://go.dev/play", "Test Go programs online"),
            Triple("TypeScript Play", "https://www.typescriptlang.org/play", "Live TS compiler sandbox"),
            Triple("Babel REPL", "https://babeljs.io/repl", "Inspect JS transpilation"),
            Triple("Tailwind Play", "https://play.tailwindcss.com", "Live Tailwind CSS studio"),
            Triple("SassMeister", "https://www.sassmeister.com", "SCSS compiler preview"),
            Triple("DB Fiddle", "https://www.db-fiddle.com", "Test SQL queries online"),
            Triple("SQLite Online", "https://sqliteonline.com", "Browser SQLite workbench"),
            Triple("JWT.io", "https://jwt.io", "Decode & verify JWT tokens"),
            Triple("Hoppscotch", "https://hoppscotch.io", "Open API client in browser"),
            Triple("Postman Web", "https://web.postman.co", "Test REST & GraphQL APIs"),
            Triple("Webhook.site", "https://webhook.site", "Inspect live HTTP hooks"),
            Triple("Swagger Editor", "https://editor.swagger.io", "OpenAPI YAML designer"),
            Triple("GraphQL Play", "https://graphql.org/learn", "Query typed API graphs"),
            Triple("Scratch MIT", "https://scratch.mit.edu", "Visual block coding studio"),
            Triple("Mermaid Live", "https://mermaid.live", "Flowcharts from markdown"),
            Triple("Carbon Code", "https://carbon.now.sh", "Beautiful code screenshots"),
            Triple("DevDocs", "https://devdocs.io", "Offline-fast API docs"),
            Triple("CyberChef", "https://gchq.github.io/CyberChef", "Encoding & crypto Swiss tool"),
            Triple("Diffchecker", "https://www.diffchecker.com", "Compare text & code diffs"),
            Triple("Godbolt Explorer", "https://godbolt.org", "Compiler assembly viewer"),
            Triple("CodeChef", "https://www.codechef.com", "Learn & compete in DSA"),
            Triple("Roadmap.sh", "https://roadmap.sh", "Developer learning paths"),
            Triple("Glitch", "https://glitch.com", "Build & remix web apps"),
            Triple("Deno Deploy", "https://dash.deno.com", "Edge JS/TS runtimes"),
            Triple("Bun Docs", "https://bun.sh/docs", "Fast JS runtime docs"),
            Triple("Vite Docs", "https://vite.dev", "Modern frontend tooling"),
            Triple("React Docs", "https://react.dev", "Official React 19 guide"),
            Triple("Next.js Docs", "https://nextjs.org/docs", "Full-stack React framework"),
            Triple("Vue.js SFC", "https://play.vuejs.org", "Interactive Vue playground"),
            Triple("Svelte REPL", "https://svelte.dev/playground", "Compile Svelte components"),
            Triple("Angular Play", "https://angular.dev/playground", "Try Angular in browser"),
            Triple("Flutter Web", "https://docs.flutter.dev", "Cross-platform UI docs"),
            Triple("Android Devs", "https://developer.android.com", "Compose & Kotlin guides"),
            Triple("Docker Hub", "https://hub.docker.com", "Container images registry"),
            Triple("Kubernetes Docs", "https://kubernetes.io/docs", "Cluster orchestration docs"),
            Triple("Terraform Docs", "https://developer.hashicorp.com/terraform/docs", "Infrastructure as code"),
            Triple("Linux Journey", "https://linuxjourney.com", "Learn Linux commands"),
            Triple("ExplainShell", "https://explainshell.com", "Break down bash flags"),
            Triple("Crontab Guru", "https://crontab.guru", "Visual cron schedule builder"),
            Triple("GitKraken Docs", "https://www.gitkraken.com/learn/git", "Git mastery guides"),
            Triple("Transform Tools", "https://transform.tools", "Convert JSON/TS/Go/Kotlin"),
            Triple("Bundlephobia", "https://bundlephobia.com", "Check NPM package size"),
            Triple("OpenSource Guide", "https://opensource.guide", "Maintain open projects"),
            Triple("HTML5 UP", "https://html5up.net", "Responsive HTML templates"),
            Triple("CodeBeautify", "https://codebeautify.org", "Beautify XML/HTML/CSS/JS"),
            Triple("Base64 Guru", "https://base64.guru", "Encode/decode Base64"),
            Triple("YAML Checker", "https://yamlchecker.com", "Validate YAML indentation"),
            Triple("TOML Validator", "https://www.toml-lint.com", "Check TOML configs"),
            Triple("Markdown Live", "https://markdownlivepreview.com", "Split Markdown editor"),
            Triple("StackEdit", "https://stackedit.io", "In-browser Markdown IDE"),
            Triple("HackMD", "https://hackmd.io", "Collaborative tech notes"),
            Triple("Observable", "https://observablehq.com", "Reactive data notebooks"),
            Triple("JupyterLite", "https://jupyter.org/try-jupyter/lab", "Python Jupyter in browser"),
            Triple("Pyodide Console", "https://pyodide.org/en/stable/console.html", "WASM Python shell"),
            Triple("Octave Online", "https://octave-online.net", "MATLAB-compatible math"),
            Triple("Gitea", "https://about.gitea.com", "Lightweight Git server"),
            Triple("Sourcegraph", "https://sourcegraph.com/search", "Global code search"),
            Triple("Grep.app", "https://grep.app", "Search half a million repos"),
            Triple("Readme.so", "https://readme.so", "Visual README builder"),
            Triple("Shields.io", "https://shields.io", "Dynamic repo badges"),
            Triple("Faker API", "https://jsonplaceholder.typicode.com", "Test REST JSON endpoints")
        ).forEachIndexed { i, (n, u, t) ->
            add(n, u, t, PcAppCategory.DEV, n.take(2).uppercase(), palette[(i + 6) % palette.size])
        }

        // ---------- DESIGN & CREATIVE ----------
        listOf(
            Triple("Photopea", "https://www.photopea.com", "Full PSD photo editor"),
            Triple("Vectorpea", "https://www.vectorpea.com", "Online AI/SVG vector editor"),
            Triple("Canva", "https://www.canva.com", "Posters, thumbnails & slides"),
            Triple("Figma", "https://www.figma.com", "UI/UX design & prototypes"),
            Triple("Penpot", "https://penpot.app", "Open-source UI design tool"),
            Triple("Excalidraw", "https://excalidraw.com", "Hand-drawn whiteboard diagrams"),
            Triple("tldraw", "https://www.tldraw.com", "Infinite sketching canvas"),
            Triple("Pixlr Editor", "https://pixlr.com/editor", "Fast cloud image editing"),
            Triple("Remove.bg", "https://www.remove.bg", "Instant background cutout"),
            Triple("Cleanup.pictures", "https://cleanup.pictures", "Erase unwanted objects"),
            Triple("Squoosh", "https://squoosh.app", "Google image compressor"),
            Triple("Coolors", "https://coolors.co", "Color palette generator"),
            Triple("Color Hunt", "https://colorhunt.co", "Curated color combos"),
            Triple("Adobe Color", "https://color.adobe.com", "Color wheel & harmony"),
            Triple("Realtime Colors", "https://www.realtimecolors.com", "Preview palettes on UI"),
            Triple("CSS Gradient", "https://cssgradient.io", "Visual gradient maker"),
            Triple("Haikei", "https://haikei.app", "SVG waves & blob shapes"),
            Triple("SVGOMG", "https://jakearchibald.github.io/svgomg", "Optimize SVG vector files"),
            Triple("SVG Repo", "https://www.svgrepo.com", "500,000+ free SVG icons"),
            Triple("Lucide Icons", "https://lucide.dev", "Clean open-source icon set"),
            Triple("Tabler Icons", "https://tabler.io/icons", "5,000+ stroke UI icons"),
            Triple("Google Fonts", "https://fonts.google.com", "Browse open-source fonts"),
            Triple("Fontshare", "https://www.fontshare.com", "Free studio-grade fonts"),
            Triple("Unsplash", "https://unsplash.com", "Free HD photography"),
            Triple("Pexels", "https://www.pexels.com", "Free stock photos & videos"),
            Triple("Pixabay", "https://pixabay.com", "Royalty-free visuals"),
            Triple("Behance", "https://www.behance.net", "Creative portfolios"),
            Triple("Dribbble", "https://dribbble.com", "UI design shots & trends"),
            Triple("Mobbin", "https://mobbin.com", "Real mobile & web UI patterns"),
            Triple("Awwwards", "https://www.awwwards.com", "Award-winning web design"),
            Triple("Krita Docs", "https://krita.org", "Digital painting community"),
            Triple("Kleki Paint", "https://kleki.com", "Smooth online brush paint"),
            Triple("Aggie.io / Magma", "https://magma.com", "Draw together live canvas"),
            Triple("Autodraw", "https://www.autodraw.com", "Smart sketch to icon"),
            Triple("Lorem Picsum", "https://picsum.photos", "Placeholder image URLs"),
            Triple("Shot.so", "https://shots.so", "Device mockup screenshots"),
            Triple("Uiverse", "https://uiverse.io", "CSS buttons & card snippets"),
            Triple("Neumorphism", "https://neumorphism.io", "Soft UI shadow generator"),
            Triple("Glassmorphism", "https://hype4.academy/tools/glassmorphism-generator", "CSS blur glass generator"),
            Triple("Bezier Cubic", "https://cubic-bezier.com", "Tune animation easing"),
            Triple("Ezgif", "https://ezgif.com", "GIF maker & optimizer"),
            Triple("CapCut Web", "https://www.capcut.com", "Cloud video editor"),
            Triple("Clipchamp", "https://app.clipchamp.com", "Browser video timeline"),
            Triple("LottieFiles", "https://lottiefiles.com", "Vector motion animations"),
            Triple("Rive Community", "https://rive.app/community", "Interactive web graphics"),
            Triple("IconKitchen", "https://icon.kitchen", "Android & iOS icon builder"),
            Triple("Favicon.io", "https://favicon.io", "Site icon & emoji favicons"),
            Triple("Cool Backgrounds", "https://coolbackgrounds.io", "Abstract wallpaper maker"),
            Triple("GetWaves", "https://getwaves.io", "Layered SVG wave creator"),
            Triple("Blobmaker", "https://www.blobmaker.app", "Organic vector blobs")
        ).forEachIndexed { i, (n, u, t) ->
            add(n, u, t, PcAppCategory.DESIGN, n.take(2).uppercase(), palette[(i + 8) % palette.size])
        }

        // ---------- OFFICE & PRODUCTIVITY ----------
        listOf(
            Triple("Gmail", "https://mail.google.com", "Google email inbox"),
            Triple("Google Drive", "https://drive.google.com", "Cloud files & backup"),
            Triple("Google Docs", "https://docs.google.com", "Cloud word processor"),
            Triple("Google Sheets", "https://sheets.google.com", "Spreadsheets & charts"),
            Triple("Google Slides", "https://slides.google.com", "Presentations online"),
            Triple("Google Forms", "https://forms.google.com", "Surveys & quiz builder"),
            Triple("Google Keep", "https://keep.google.com", "Quick notes & checklists"),
            Triple("Google Calendar", "https://calendar.google.com", "Schedule & reminders"),
            Triple("Google Tasks", "https://tasks.google.com", "Simple cloud task lists"),
            Triple("Outlook Web", "https://outlook.live.com", "Microsoft mail & calendar"),
            Triple("OneDrive", "https://onedrive.live.com", "Microsoft cloud drive"),
            Triple("Microsoft 365", "https://www.office.com", "Word, Excel & PowerPoint"),
            Triple("Notion", "https://www.notion.so", "All-in-one workspace docs"),
            Triple("Coda", "https://coda.io", "Docs that act like apps"),
            Triple("Obsidian Help", "https://obsidian.md", "Local knowledge graph"),
            Triple("Trello", "https://trello.com", "Visual Kanban task boards"),
            Triple("Asana", "https://app.asana.com", "Team project tracking"),
            Triple("ClickUp", "https://app.clickup.com", "Tasks, docs & goals hub"),
            Triple("Linear", "https://linear.app", "Fast issue tracking"),
            Triple("Jira", "https://www.atlassian.com/software/jira", "Agile sprint boards"),
            Triple("Monday.com", "https://monday.com", "Workflow management"),
            Triple("Dropbox", "https://www.dropbox.com", "Secure file sync & share"),
            Triple("Box Cloud", "https://www.box.com", "Business file storage"),
            Triple("MEGA Cloud", "https://mega.nz", "Encrypted cloud drive"),
            Triple("Slack", "https://app.slack.com", "Team messaging workspace"),
            Triple("Microsoft Teams", "https://teams.microsoft.com", "Video & chat workspace"),
            Triple("Zoom Web", "https://app.zoom.us", "Video meetings in browser"),
            Triple("Google Meet", "https://meet.google.com", "Fast HD video calls"),
            Triple("Jitsi Meet", "https://meet.jit.si", "Free open video calls"),
            Triple("Calendly", "https://calendly.com", "Instant meeting scheduling"),
            Triple("Cal.com", "https://cal.com", "Open scheduling links"),
            Triple("Todoist", "https://app.todoist.com", "Daily tasks & priorities"),
            Triple("TickTick", "https://ticktick.com", "Tasks, calendar & timer"),
            Triple("Miro", "https://miro.com", "Collaborative team boards"),
            Triple("Whimsical", "https://whimsical.com", "Flowcharts & wireframes"),
            Triple("Draw.io", "https://app.diagrams.net", "Pro architecture diagrams"),
            Triple("Airtable", "https://airtable.com", "Smart cloud databases"),
            Triple("Baserow", "https://baserow.io", "Open-source spreadsheet DB"),
            Triple("Overleaf", "https://www.overleaf.com", "LaTeX document editor"),
            Triple("Proton Mail", "https://mail.proton.me", "Encrypted private email"),
            Triple("Tuta Mail", "https://app.tuta.com", "Zero-knowledge email"),
            Triple("Zoho Mail", "https://mail.zoho.com", "Business email suite"),
            Triple("Canva Docs", "https://www.canva.com/docs", "Visual documents online"),
            Triple("Pitch", "https://pitch.com", "Modern slide decks"),
            Triple("Gamma", "https://gamma.app", "Instant presentation docs"),
            Triple("Typeform", "https://www.typeform.com", "Interactive web forms"),
            Triple("Tally Forms", "https://tally.so", "Free clean form builder"),
            Triple("Pocket", "https://getpocket.com", "Save articles to read"),
            Triple("Raindrop.io", "https://app.raindrop.io", "Visual bookmark manager"),
            Triple("Pomofocus", "https://pomofocus.io", "Focus Pomodoro timer")
        ).forEachIndexed { i, (n, u, t) ->
            add(n, u, t, PcAppCategory.OFFICE, n.take(2).uppercase(), palette[(i + 1) % palette.size])
        }

        // ---------- AI & CLOUD ----------
        listOf(
            Triple("ChatGPT", "https://chatgpt.com", "AI chat & coding assistant"),
            Triple("Gemini", "https://gemini.google.com", "Google AI web assistant"),
            Triple("Claude", "https://claude.ai", "Reasoning & writing AI"),
            Triple("Perplexity", "https://www.perplexity.ai", "Cited AI answer engine"),
            Triple("Microsoft Copilot", "https://copilot.microsoft.com", "Web AI productivity helper"),
            Triple("DeepSeek Chat", "https://chat.deepseek.com", "Reasoning & code assistant"),
            Triple("Mistral Le Chat", "https://chat.mistral.ai", "European open AI chat"),
            Triple("Hugging Face", "https://huggingface.co", "Open ML models & demos"),
            Triple("Civitai", "https://civitai.com", "Community generative models"),
            Triple("Replicate", "https://replicate.com", "Run cloud AI models"),
            Triple("Groq Cloud", "https://console.groq.com", "Ultra-fast LLM inference"),
            Triple("OpenRouter", "https://openrouter.ai", "Unified model API portal"),
            Triple("NotebookLM", "https://notebooklm.google.com", "Research notes workspace"),
            Triple("Google AI Studio", "https://aistudio.google.com", "Prompt prototyping console"),
            Triple("Kaggle", "https://www.kaggle.com", "Datasets & ML notebooks"),
            Triple("Google Colab", "https://colab.research.google.com", "Cloud Python notebooks"),
            Triple("Cloudflare", "https://dash.cloudflare.com", "Edge DNS & security"),
            Triple("Vercel", "https://vercel.com", "Frontend cloud deploys"),
            Triple("Netlify", "https://app.netlify.com", "Static & JAMstack hosting"),
            Triple("Render", "https://dashboard.render.com", "Cloud web service deploys"),
            Triple("Railway", "https://railway.app", "Instant cloud app hosting"),
            Triple("Fly.io", "https://fly.io", "Global app edge clusters"),
            Triple("Firebase", "https://console.firebase.google.com", "App backend console"),
            Triple("Supabase", "https://supabase.com", "Postgres cloud platform"),
            Triple("Appwrite", "https://appwrite.io", "Open backend platform"),
            Triple("Neon DB", "https://console.neon.tech", "Serverless Postgres DB"),
            Triple("Turso", "https://turso.tech", "Edge SQLite database"),
            Triple("Upstash", "https://console.upstash.com", "Serverless Redis & queues"),
            Triple("MongoDB Atlas", "https://cloud.mongodb.com", "Cloud document database"),
            Triple("AWS Console", "https://console.aws.amazon.com", "Amazon cloud console"),
            Triple("Google Cloud", "https://console.cloud.google.com", "GCP infrastructure console"),
            Triple("Azure Portal", "https://portal.azure.com", "Microsoft cloud dashboard"),
            Triple("DigitalOcean", "https://cloud.digitalocean.com", "Simple cloud droplets"),
            Triple("Oracle Cloud", "https://cloud.oracle.com", "Free-tier cloud VMs"),
            Triple("Sentry", "https://sentry.io", "Crash & error monitoring"),
            Triple("PostHog", "https://app.posthog.com", "Product analytics suite"),
            Triple("Plausible", "https://plausible.io", "Private web analytics"),
            Triple("Auth0", "https://manage.auth0.com", "Identity & login platform"),
            Triple("Clerk", "https://dashboard.clerk.com", "Drop-in user auth UI"),
            Triple("Stripe Dash", "https://dashboard.stripe.com", "Online payments console"),
            Triple("Resend", "https://resend.com", "Developer email API"),
            Triple("Axiom", "https://app.axiom.co", "Fast cloud log search")
        ).forEachIndexed { i, (n, u, t) ->
            add(n, u, t, PcAppCategory.AI_CLOUD, n.take(2).uppercase(), palette[(i + 3) % palette.size])
        }

        // ---------- MUSIC & AUDIO ----------
        listOf(
            Triple("Spotify Web", "https://open.spotify.com", "Songs, playlists & podcasts"),
            Triple("YouTube Music", "https://music.youtube.com", "Music videos & mixes"),
            Triple("SoundCloud", "https://soundcloud.com", "Indie tracks & remixes"),
            Triple("JioSaavn", "https://www.jiosaavn.com", "Hindi, regional & global"),
            Triple("Gaana", "https://gaana.com", "Streaming hits & radio"),
            Triple("Wynk Music", "https://wynk.in", "Bollywood & indie tracks"),
            Triple("Amazon Music", "https://music.amazon.com", "HD tracks & playlists"),
            Triple("Apple Music Web", "https://music.apple.com", "Lossless music catalog"),
            Triple("Tidal Web", "https://listen.tidal.com", "Hi-Res audio streaming"),
            Triple("Deezer", "https://www.deezer.com", "Flow mixes & podcasts"),
            Triple("Bandcamp", "https://bandcamp.com", "Support independent artists"),
            Triple("Radio Garden", "https://radio.garden", "Spin the globe live radio"),
            Triple("TuneIn Radio", "https://tunein.com", "Live sports & FM stations"),
            Triple("Lofi Girl", "https://lofigirl.com", "Focus & study beats"),
            Triple("Lofi.co", "https://app.lofi.co", "Interactive cozy sound mixer"),
            Triple("MyNoise", "https://mynoise.net", "Ambient focus soundscapes"),
            Triple("A Soft Murmur", "https://asoftmurmur.com", "Rain, wind & thunder mixer"),
            Triple("Noisli", "https://www.noisli.com", "Background noise generator"),
            Triple("Genius Lyrics", "https://genius.com", "Song lyrics & meanings"),
            Triple("Mixcloud", "https://www.mixcloud.com", "DJ sets & radio shows"),
            Triple("Chrome Music Lab", "https://musiclab.chromeexperiments.com", "Interactive beat maker"),
            Triple("Soundtrap", "https://www.soundtrap.com", "Cloud music studio"),
            Triple("BandLab", "https://www.bandlab.com", "Online beat & audio DAW"),
            Triple("Audiotool", "https://www.audiotool.com", "Modular synth studio"),
            Triple("Learning Music", "https://learningmusic.ableton.com", "Ableton beat lessons"),
            Triple("Virtual Piano", "https://virtualpiano.net", "Play piano on keyboard"),
            Triple("Online Sequencer", "https://onlinesequencer.net", "Compose MIDI loops live"),
            Triple("Metronome", "https://www.metronomeonline.com", "Exact BPM tempo click"),
            Triple("Tuner Ninja", "https://tuner.ninja", "Browser instrument tuner"),
            Triple("AudioMass", "https://audiomass.co", "Free waveform audio editor"),
            Triple("Suno Web", "https://suno.com", "Audio & song creation"),
            Triple("Last.fm", "https://www.last.fm", "Track music scrobble stats")
        ).forEachIndexed { i, (n, u, t) ->
            add(n, u, t, PcAppCategory.MUSIC, n.take(2).uppercase(), palette[(i + 5) % palette.size])
        }

        // ---------- EDUCATION & LEARNING ----------
        listOf(
            Triple("Wikipedia", "https://en.m.wikipedia.org", "Free world encyclopedia"),
            Triple("Khan Academy", "https://www.khanacademy.org", "Free math & science"),
            Triple("Coursera", "https://www.coursera.org", "University online courses"),
            Triple("edX", "https://www.edx.org", "Open online programs"),
            Triple("Udemy", "https://www.udemy.com", "Skill video courses"),
            Triple("freeCodeCamp", "https://www.freecodecamp.org", "Learn coding free"),
            Triple("The Odin Project", "https://www.theodinproject.com", "Full-stack web curriculum"),
            Triple("CS50 Harvard", "https://cs50.harvard.edu", "World-famous CS course"),
            Triple("Duolingo", "https://www.duolingo.com", "Daily language learning"),
            Triple("Memrise", "https://www.memrise.com", "Vocabulary memory drills"),
            Triple("WolframAlpha", "https://www.wolframalpha.com", "Computational math engine"),
            Triple("Desmos Graphing", "https://www.desmos.com/calculator", "Interactive graphing calc"),
            Triple("GeoGebra", "https://www.geogebra.org/calculator", "Geometry & algebra suite"),
            Triple("Symbolab", "https://www.symbolab.com", "Step-by-step math solver"),
            Triple("Quizlet", "https://quizlet.com", "Study flashcards & tests"),
            Triple("AnkiWeb", "https://ankiweb.net", "Spaced repetition decks"),
            Triple("Google Scholar", "https://scholar.google.com", "Academic research papers"),
            Triple("arXiv", "https://arxiv.org", "Open science preprints"),
            Triple("Semantic Scholar", "https://www.semanticscholar.org", "Research paper discovery"),
            Triple("MIT OpenCourse", "https://ocw.mit.edu", "Free MIT lecture notes"),
            Triple("GeeksforGeeks", "https://www.geeksforgeeks.org", "CS & interview prep"),
            Triple("Brilliant", "https://brilliant.org", "Interactive STEM puzzles"),
            Triple("Merriam-Webster", "https://www.merriam-webster.com", "Definitions & thesaurus"),
            Triple("Cambridge Dict", "https://dictionary.cambridge.org", "English learners dictionary"),
            Triple("Internet Archive", "https://archive.org", "Books, history & media"),
            Triple("Project Gutenberg", "https://www.gutenberg.org", "70,000+ free classic ebooks"),
            Triple("OpenLibrary", "https://openlibrary.org", "Borrow digital books free"),
            Triple("NASA Eyes 3D", "https://eyes.nasa.gov", "Explore planets in 3D"),
            Triple("PhET Sims", "https://phet.colorado.edu", "Physics & chem lab sims"),
            Triple("Periodic Table", "https://ptable.com", "Interactive elements chart"),
            Triple("Stellarium Web", "https://stellarium-web.org", "Real-time 3D night sky"),
            Triple("Worldometer", "https://www.worldometers.info", "Live global statistics"),
            Triple("Our World in Data", "https://ourworldindata.org", "Research charts & trends"),
            Triple("NPTEL India", "https://nptel.ac.in", "IIT engineering lectures"),
            Triple("SWAYAM", "https://swayam.gov.in", "Free government courses"),
            Triple("NCERT Books", "https://ncert.nic.in/textbook.php", "Official school textbooks"),
            Triple("Class Central", "https://www.classcentral.com", "Aggregate online courses"),
            Triple("Codecademy", "https://www.codecademy.com", "Hands-on coding lessons"),
            Triple("Exercism", "https://exercism.org", "Mentored coding tracks"),
            Triple("SoloLearn", "https://www.sololearn.com", "Bite-size programming")
        ).forEachIndexed { i, (n, u, t) ->
            add(n, u, t, PcAppCategory.EDUCATION, n.take(2).uppercase(), palette[(i + 7) % palette.size])
        }

        // ---------- NEWS & SPORTS ----------
        listOf(
            Triple("Google News", "https://news.google.com", "Global headlines & topics"),
            Triple("BBC News", "https://www.bbc.com/news", "International breaking news"),
            Triple("Reuters", "https://www.reuters.com", "World & markets news"),
            Triple("AP News", "https://apnews.com", "Associated Press reports"),
            Triple("Al Jazeera", "https://www.aljazeera.com", "World coverage & live"),
            Triple("The Guardian", "https://www.theguardian.com", "Global news & opinion"),
            Triple("Hacker News", "https://news.ycombinator.com", "Startup & engineering feed"),
            Triple("Lobste.rs", "https://lobste.rs", "Computing links community"),
            Triple("The Verge", "https://www.theverge.com", "Tech reviews & culture"),
            Triple("TechCrunch", "https://techcrunch.com", "Startups & gadget news"),
            Triple("Ars Technica", "https://arstechnica.com", "Deep tech journalism"),
            Triple("Wired", "https://www.wired.com", "Science & future tech"),
            Triple("Engadget", "https://www.engadget.com", "Consumer tech news"),
            Triple("Tom's Hardware", "https://www.tomshardware.com", "PC GPU/CPU benchmarks"),
            Triple("GSMArena", "https://www.gsmarena.com", "Phone specs & comparisons"),
            Triple("Notebookcheck", "https://www.notebookcheck.net", "Laptop & SoC reviews"),
            Triple("IGN", "https://www.ign.com", "Gaming news & reviews"),
            Triple("PC Gamer", "https://www.pcgamer.com", "PC gaming headlines"),
            Triple("Eurogamer", "https://www.eurogamer.net", "Video game journalism"),
            Triple("ESPN", "https://www.espn.com", "Live scores & sports news"),
            Triple("Cricbuzz", "https://www.cricbuzz.com", "Live cricket scores"),
            Triple("ESPNcricinfo", "https://www.espncricinfo.com", "Ball-by-ball cricket stats"),
            Triple("Sofascore", "https://www.sofascore.com", "Live football & sports"),
            Triple("Flashscore", "https://www.flashscore.com", "Real-time match scores"),
            Triple("F1 Official", "https://www.formula1.com", "Formula 1 standings & news"),
            Triple("NDTV", "https://www.ndtv.com", "India & world news"),
            Triple("Times of India", "https://timesofindia.indiatimes.com", "Daily news & headlines"),
            Triple("The Hindu", "https://www.thehindu.com", "National news & editorials"),
            Triple("Indian Express", "https://indianexpress.com", "Explain & news coverage"),
            Triple("Product Hunt", "https://www.producthunt.com", "Daily new apps & tools"),
            Triple("AlternativeTo", "https://alternativeto.net", "Find app alternatives"),
            Triple("Phoronix", "https://www.phoronix.com", "Linux & GPU benchmarks")
        ).forEachIndexed { i, (n, u, t) ->
            add(n, u, t, PcAppCategory.NEWS, n.take(2).uppercase(), palette[(i + 9) % palette.size])
        }

        // ---------- UTILITIES & TOOLS ----------
        listOf(
            Triple("Google Search", "https://www.google.com", "Fast web search"),
            Triple("DuckDuckGo", "https://duckduckgo.com", "Private search engine"),
            Triple("Brave Search", "https://search.brave.com", "Independent private search"),
            Triple("Bing", "https://www.bing.com", "Web search & images"),
            Triple("Kagi", "https://kagi.com", "Ad-free web search"),
            Triple("Google Translate", "https://translate.google.com", "Translate 100+ languages"),
            Triple("DeepL", "https://www.deepl.com/translator", "High-precision translator"),
            Triple("Fast.com Speed", "https://fast.com", "Instant internet speed check"),
            Triple("Speedtest Ookla", "https://www.speedtest.net", "Ping, download & upload"),
            Triple("Cloudflare Speed", "https://speed.cloudflare.com", "Jitter & latency test"),
            Triple("TinyPNG", "https://tinypng.com", "Compress PNG & JPG images"),
            Triple("ILovePDF", "https://www.ilovepdf.com", "Merge, split & convert PDF"),
            Triple("Smallpdf", "https://smallpdf.com", "Quick PDF tools online"),
            Triple("PDF24 Tools", "https://tools.pdf24.org", "Free browser PDF toolkit"),
            Triple("Convertio", "https://convertio.co", "Convert media formats"),
            Triple("CloudConvert", "https://cloudconvert.com", "200+ file conversions"),
            Triple("QR Generator", "https://www.the-qrcode-generator.com", "Create custom QR codes"),
            Triple("Time.is", "https://time.is", "Exact atomic world clock"),
            Triple("World Time Buddy", "https://www.worldtimebuddy.com", "Compare global timezones"),
            Triple("Time and Date", "https://www.timeanddate.com", "Time zones & world calendar"),
            Triple("Epoch Converter", "https://www.epochconverter.com", "Unix timestamp tool"),
            Triple("Unit Converters", "https://www.unitconverters.net", "Length, weight & currency"),
            Triple("Calculator.net", "https://www.calculator.net", "Loan, BMI & math calcs"),
            Triple("Omni Calculator", "https://www.omnicalculator.com", "3,000+ niche calculators"),
            Triple("Bitwarden Web", "https://vault.bitwarden.com", "Password vault web app"),
            Triple("Proton Pass", "https://pass.proton.me", "Encrypted password manager"),
            Triple("VirusTotal", "https://www.virustotal.com", "Scan URLs & files safely"),
            Triple("URLScan", "https://urlscan.io", "Inspect suspicious websites"),
            Triple("Wayback Machine", "https://web.archive.org", "View archived websites"),
            Triple("Archive.today", "https://archive.ph", "Snapshot web pages"),
            Triple("PairDrop", "https://pairdrop.net", "Local LAN file sharing"),
            Triple("Snapdrop", "https://snapdrop.net", "Browser AirDrop style"),
            Triple("WeTransfer", "https://wetransfer.com", "Send large files online"),
            Triple("Wormhole Share", "https://wormhole.app", "Encrypted file transfer"),
            Triple("WTTR Weather", "https://wttr.in", "Live weather forecast"),
            Triple("AccuWeather", "https://www.accuweather.com", "Hourly rain & UV forecast"),
            Triple("Temp Mail", "https://temp-mail.org", "Disposable inbox testing"),
            Triple("10015 Tools", "https://10015.io", "All-in-one web utility kit"),
            Triple("IT-Tools", "https://it-tools.tech", "Self-hosted dev toolbox"),
            Triple("Cobalt Tools", "https://cobalt.tools", "Clean media helper tool"),
            Triple("Exif Viewer", "https://exif.tools", "Read photo metadata"),
            Triple("Dead Pixel Test", "https://lcdtech.info/en/tests/dead.pixel.htm", "Screen color uniformity"),
            Triple("TestUFO FPS", "https://www.testufo.com", "Display Hz smoothness test"),
            Triple("Gamepad Tester", "https://hardwaretester.com/gamepad", "Check controller inputs"),
            Triple("Keyboard Test", "https://hardwaretester.com/keyboard", "Verify every key press"),
            Triple("Mic Tester", "https://mictests.com", "Check microphone levels"),
            Triple("Screen DPI Calc", "https://www.sven.de/dpi", "Calculate PPI & scaling"),
            Triple("WhatIsMyIP", "https://www.whatismyipaddress.com", "Public IP & ISP lookup"),
            Triple("DownDetector", "https://downdetector.com", "Live service outage map"),
            Triple("SSL Labs Test", "https://www.ssllabs.com/ssltest", "Check HTTPS TLS grade")
        ).forEachIndexed { i, (n, u, t) ->
            add(n, u, t, PcAppCategory.UTILITIES, n.take(2).uppercase(), palette[(i + 10) % palette.size])
        }

        // ---------- SHOPPING ----------
        listOf(
            Triple("Amazon India", "https://www.amazon.in", "Shop electronics & more"),
            Triple("Amazon Global", "https://www.amazon.com", "Global online marketplace"),
            Triple("Flipkart", "https://www.flipkart.com", "Deals, mobiles & fashion"),
            Triple("Myntra", "https://www.myntra.com", "Fashion & lifestyle store"),
            Triple("Meesho", "https://www.meesho.com", "Budget shopping catalog"),
            Triple("Ajio", "https://www.ajio.com", "Apparel & streetwear"),
            Triple("Nykaa", "https://www.nykaa.com", "Beauty & skincare store"),
            Triple("Croma", "https://www.croma.com", "Electronics & appliances"),
            Triple("Reliance Digital", "https://www.reliancedigital.in", "Phones, TVs & laptops"),
            Triple("eBay", "https://www.ebay.com", "Global marketplace & bids"),
            Triple("AliExpress", "https://www.aliexpress.com", "Direct gadgets & parts"),
            Triple("Etsy", "https://www.etsy.com", "Handmade & vintage goods"),
            Triple("Swiggy", "https://www.swiggy.com", "Food & instant groceries"),
            Triple("Zomato", "https://www.zomato.com", "Restaurants & food delivery"),
            Triple("Blinkit", "https://blinkit.com", "10-minute delivery store"),
            Triple("Zepto", "https://www.zeptonow.com", "Fast grocery delivery"),
            Triple("BigBasket", "https://www.bigbasket.com", "Online supermarket"),
            Triple("Apple Store", "https://www.apple.com", "Devices & specs showcase"),
            Triple("Samsung Store", "https://www.samsung.com", "Galaxy phones & monitors"),
            Triple("Nike", "https://www.nike.com", "Sneakers & sportswear"),
            Triple("Adidas", "https://www.adidas.com", "Footwear & apparel"),
            Triple("IKEA", "https://www.ikea.com", "Desk & home furniture"),
            Triple("Decathlon", "https://www.decathlon.in", "Sports & outdoor gear"),
            Triple("Steam Deck Store", "https://store.steampowered.com/steamdeck", "Handheld PC gaming")
        ).forEachIndexed { i, (n, u, t) ->
            add(n, u, t, PcAppCategory.SHOPPING, n.take(2).uppercase(), palette[(i + 12) % palette.size])
        }

        // ---------- FINANCE ----------
        listOf(
            Triple("TradingView", "https://www.tradingview.com", "Live stock & crypto charts"),
            Triple("Yahoo Finance", "https://finance.yahoo.com", "Stocks, ETFs & news"),
            Triple("MarketWatch", "https://www.marketwatch.com", "Global market indices"),
            Triple("CoinMarketCap", "https://coinmarketcap.com", "Crypto prices & rankings"),
            Triple("CoinGecko", "https://www.coingecko.com", "Crypto market analytics"),
            Triple("Moneycontrol", "https://www.moneycontrol.com", "Markets & mutual funds"),
            Triple("Groww", "https://groww.in", "Stocks & SIP tracker"),
            Triple("Zerodha Kite", "https://kite.zerodha.com", "Indian trading terminal"),
            Triple("Screener.in", "https://www.screener.in", "Stock fundamental ratios"),
            Triple("TickerTape", "https://www.tickertape.in", "Mutual funds & NIFTY"),
            Triple("XE Currency", "https://www.xe.com/currencyconverter", "Live exchange rates"),
            Triple("PayPal", "https://www.paypal.com", "Global online payments"),
            Triple("Wise", "https://wise.com", "International transfers"),
            Triple("Investopedia", "https://www.investopedia.com", "Finance learning dictionary"),
            Triple("FRED Data", "https://fred.stlouisfed.org", "Macro economic charts"),
            Triple("Portfolio Visualizer", "https://www.portfoliovisualizer.com", "Backtest asset mixes")
        ).forEachIndexed { i, (n, u, t) ->
            add(n, u, t, PcAppCategory.FINANCE, n.take(2).uppercase(), palette[(i + 11) % palette.size])
        }

        // ---------- TRAVEL & MAPS ----------
        listOf(
            Triple("Google Maps", "https://maps.google.com", "Maps, routes & street view"),
            Triple("Google Earth 3D", "https://earth.google.com/web", "3D interactive globe"),
            Triple("OpenStreetMap", "https://www.openstreetmap.org", "Open collaborative map"),
            Triple("Flightradar24", "https://www.flightradar24.com", "Live global flight tracker"),
            Triple("MarineTraffic", "https://www.marinetraffic.com", "Live global ship radar"),
            Triple("Google Flights", "https://www.google.com/travel/flights", "Compare airline tickets"),
            Triple("Skyscanner", "https://www.skyscanner.com", "Cheap flights search"),
            Triple("Airbnb", "https://www.airbnb.com", "Stays & vacation homes"),
            Triple("Booking.com", "https://www.booking.com", "Hotels & resorts worldwide"),
            Triple("MakeMyTrip", "https://www.makemytrip.com", "Flights, trains & hotels"),
            Triple("IRCTC", "https://www.irctc.co.in", "Indian Railways booking"),
            Triple("TripAdvisor", "https://www.tripadvisor.com", "Reviews & travel guides"),
            Triple("Windy Maps", "https://www.windy.com", "Live wind & storm radar"),
            Triple("Zoom Earth", "https://zoom.earth", "Live satellite weather"),
            Triple("Rome2Rio", "https://www.rome2rio.com", "Door-to-door route planner"),
            Triple("Wikivoyage", "https://en.wikivoyage.org", "Free world travel guide")
        ).forEachIndexed { i, (n, u, t) ->
            add(n, u, t, PcAppCategory.TRAVEL, n.take(2).uppercase(), palette[(i + 13) % palette.size])
        }

        // ---------- EXPANDED 350+ CURATED COLLECTION PACKS (Poki, CrazyGames, Bgames, Dev, 3D, Tools) ----------
        val pokiCollection = listOf(
            "Subway Surfers" to "subway-surfers", "Temple Run 2" to "temple-run-2", "Stickman Hook" to "stickman-hook",
            "Drive Mad" to "drive-mad", "Monkey Mart" to "monkey-mart", "Crossy Road" to "crossy-road",
            "Retro Bowl" to "retro-bowl", "Tunnel Rush" to "tunnel-rush", "Venge IO" to "venge-io",
            "Blocky Puzzle" to "blocky-puzzle", "Moto X3M Poki" to "moto-x3m", "Master Chess" to "master-chess",
            "Basketball Stars" to "basketball-stars", "Soccer Skills" to "soccer-skills-world-cup", "Iron Snout" to "iron-snout",
            "Rooftop Snipers" to "rooftop-snipers", "Getaway Shootout" to "getaway-shootout", "Vectaria.io" to "vectaria-io",
            "Blumgi Slime" to "blumgi-slime", "Blumgi Rocket" to "blumgi-rocket", "Tiny Fishing" to "tiny-fishing",
            "Gold Digger FRVR" to "gold-digger-frvr", "Idle Lumber Inc" to "idle-lumber-inc", "Brain Test" to "brain-test-tricky-puzzles",
            "Fruit Ninja Web" to "fruit-ninja", "Paper.io Poki" to "paper-io-2", "Bubble Shooter" to "bubble-shooter-lak",
            "Solitaire Poki" to "classic-solitaire", "Pool Club" to "pool-club", "Table Tennis" to "table-tennis-world-tour",
            "Dreadhead Parkour" to "dreadhead-parkour", "Level Devil" to "level-devil", "Escape Road" to "escape-road",
            "Murder Mystery" to "murder", "Uno Online" to "uno-online", "Ludo Hero" to "ludo-hero",
            "Word City" to "word-city-crossed", "Hill Climb" to "earn-to-die", "Jetpack Joyride" to "jetpack-joyride",
            "Bad Ice Cream" to "bad-ice-cream", "Fireboy Watergirl" to "fireboy-and-watergirl-1-forest-temple",
            "Tag Poki" to "tag", "Vectaria Craft" to "vectaria-io", "Rally Point" to "rally-point-3",
            "Stunt Car Extreme" to "stunt-car-extreme", "Smash Hit Web" to "glass-city", "Sausage Flip" to "sausage-flip",
            "Parkour Race" to "parkour-race", "Flip Bros" to "flip-bros", "Snake.is" to "snake-is-mlg-edition",
            "Stick Merge" to "stick-merge", "Raft Wars" to "raft-wars", "Papa's Pizzeria" to "papas-pizzeria",
            "Papa's Freezeria" to "papas-freezeria", "Papa's Burgeria" to "papas-burgeria", "Red Ball 4" to "red-ball-4",
            "Vex 7" to "vex-7", "Run 3" to "run-3", "Geometry Dash Web" to "geometry-dash-lite",
            "Ragdoll Hit" to "ragdoll-hit", "Blockpost" to "blockpost", "Combat Online" to "combat-online",
            "Ninja vs Evilcorp" to "ninja-vs-evilcorp", "G-Switch 3" to "g-switch-3", "Happy Glass" to "happy-glass",
            "Color Switch" to "color-switch", "Helix Jump" to "helix-jump", "Stack Tower" to "stack",
            "Merge Cyber Racers" to "merge-cyber-racers", "Superbike Hero" to "superbike-hero", "Drift Boss" to "drift-boss",
            "Kart Wars" to "kart-wars", "Bowling Stars" to "bowling-stars", "8 Ball Billiards" to "8-ball-billiards-classic",
            "Air Hockey" to "air-hockey-championship-deluxe", "Mini Golf Club" to "golf-champions", "Darts Pro" to "darts-pro",
            "Archery World" to "archery-world-tour", "Penalty Shooters" to "penalty-shooters-2", "Cricket World" to "cricket-world-cup",
            "Boxing Physics" to "boxing-physics-2", "Sumo Party" to "sumo-party", "Who Is?" to "who-is",
            "We Become What" to "we-become-what-we-behold", "Factory Balls" to "factory-balls-forever", "Cut the Rope" to "cut-the-rope",
            "Where's My Water" to "where-is-my-water", "Angry Gran" to "angry-gran-run", "Sonic Web" to "sonic-runners",
            "Zombie Derby" to "zombie-derby-pixel-survival", "Swat vs Zombies" to "swatforce-vs-terrorists", "Day of Meat" to "day-of-meat-radiation",
            "Merge Round Racers" to "merge-round-racers", "Burnin Rubber" to "burnin-rubber-5-xs", "Traffic Rider" to "traffic-rider",
            "Cyber Cars Punk" to "cyber-cars-punk-racing", "Offroader V5" to "offroader-v5", "City Car Stunt" to "city-car-stunt-4"
        )
        pokiCollection.forEachIndexed { i, (name, slug) ->
            add(name, "https://poki.com/en/g/$slug", "Instant Poki Game • Turbo GPU", PcAppCategory.GAMES, "PK", palette[i % palette.size])
        }

        val crazyCategories = listOf(
            "Action" to "action", "Racing" to "racing", "Shooting" to "shooting", "Multiplayer" to "multiplayer",
            "Sports" to "sports", "Puzzle" to "puzzle", "Adventure" to "adventure", "Arcade" to "arcade",
            "Car Games" to "car", "Drifting" to "drifting", "Bike" to "bike", "Truck" to "truck",
            "Soccer" to "soccer", "Basketball" to "basketball", "FPS" to "fps", "Sniper" to "sniper",
            "Battle Royale" to "battle-royale", "Tower Defense" to "tower-defense", "Idle" to "idle", "Clicker" to "clicker",
            "Minecraft Style" to "minecraft", "Survival" to "survival", "Horror" to "horror", "Strategy" to "strategy",
            "Stickman" to "stickman", "Platformer" to "platform", "Simulation" to "simulation", "Escape" to "escape",
            "2 Player" to "2-player", "IO Arena" to "io", "Cards" to "card", "Board" to "board",
            "Word" to "word", "Drawing" to "drawing", "Music Rhythm" to "music", "Flying" to "airplane",
            "Parkour" to "parkour", "Ninja" to "ninja", "Zombie" to "zombie", "Space" to "space",
            "Physics" to "physics", "3D WebGL" to "3d", "Tank" to "tank", "Archery" to "archery",
            "Golf" to "golf", "Pool" to "pool", "Boxing" to "boxing", "Wrestling" to "wrestling",
            "Mahjong" to "mahjong", "Match 3" to "match-3"
        )
        crazyCategories.forEachIndexed { i, (label, slug) ->
            add("CG $label Hub", "https://www.crazygames.com/c/$slug", "CrazyGames $label channel", PcAppCategory.GAMES, "CG", palette[(i + 2) % palette.size])
        }

        val bgamesCategories = listOf(
            "Action", "Racing", "Sports", "Puzzle", "Shooting", "Arcade", "Adventure", "Fighting",
            "Skill", "Multiplayer", "Card", "Board", "Simulation", "Strategy", "Kids", "Car",
            "Bike", "Soccer", "Basketball", "Baseball", "Tennis", "Golf", "Bowling", "Pool",
            "Zombie", "Tower Defense", "Platform", "Cooking", "Fashion", "Animal", "Escape", "Word",
            "Math", "Logic", "Memory", "Mahjong", "Solitaire", "Chess", "Checkers", "Pinball"
        )
        bgamesCategories.forEachIndexed { i, label ->
            val slug = label.lowercase().replace(" ", "-")
            add("Bgames $label", "https://www.bgames.com/$slug-games", "Bgames $label arcade pack", PcAppCategory.GAMES, "BG", palette[(i + 4) % palette.size])
        }

        val wikiPortals = listOf(
            "Science", "Physics", "Chemistry", "Biology", "Mathematics", "Astronomy", "Computer Science",
            "Engineering", "Artificial Intelligence", "Robotics", "History", "Geography", "Philosophy",
            "Economics", "Literature", "Music", "Cinema", "Architecture", "Design", "Medicine",
            "Spaceflight", "Quantum Mechanics", "Linux", "Programming", "Video Games", "Graphic Design",
            "Electronics", "Psychology", "Sociology", "Languages", "Art", "Photography", "Geology",
            "Meteorology", "Botany", "Zoology", "Genetics", "Neuroscience", "Energy", "Aviation"
        )
        wikiPortals.forEachIndexed { i, topic ->
            val q = topic.replace(" ", "_")
            add("Wiki: $topic", "https://en.m.wikipedia.org/wiki/$q", "Encyclopedia portal: $topic", PcAppCategory.EDUCATION, "WK", palette[(i + 6) % palette.size])
        }

        val mdnTopics = listOf(
            "HTML Elements", "CSS Grid", "CSS Flexbox", "JavaScript Guide", "WebGL 3D", "WebGPU API",
            "Canvas 2D", "Web Audio", "Fetch API", "WebSockets", "Service Workers", "WebRTC",
            "IndexedDB", "Web Storage", "Web Workers", "WebAssembly", "SVG Reference", "HTTP Status",
            "CSS Animations", "Pointer Events", "Gamepad API", "Fullscreen API", "Clipboard API",
            "Media Streams", "Web Notifications", "Intersection Obs", "Resize Observer", "Shadow DOM",
            "Custom Elements", "ES Modules", "Promises Async", "Typed Arrays", "Regular Expr",
            "Intl Formatting", "Security CSP"
        )
        mdnTopics.forEachIndexed { i, topic ->
            val q = topic.replace(" ", "+")
            add("MDN $topic", "https://developer.mozilla.org/en-US/search?q=$q", "Web docs for $topic", PcAppCategory.DEV, "MD", palette[(i + 8) % palette.size])
        }

        val gameDevEngines = listOf(
            Triple("Babylon Playground", "https://playground.babylonjs.com", "Live 3D JS code engine"),
            Triple("Three.js Examples", "https://threejs.org/examples", "100+ WebGL 3D demos"),
            Triple("Phaser 3 Labs", "https://labs.phaser.io", "2D HTML5 game examples"),
            Triple("PixiJS Play", "https://pixijs.io/examples", "Ultra-fast 2D WebGL engine"),
            Triple("Kaboom / Kaplay", "https://play.kaplayjs.com", "Fun JS 2D game sandbox"),
            Triple("A-Frame VR", "https://aframe.io/examples", "WebXR 3D scenes in HTML"),
            Triple("CesiumJS Globe", "https://sandcastle.cesium.com", "3D geospatial sandbox"),
            Triple("ModelViewer 3D", "https://modelviewer.dev/editor", "Inspect GLB PBR materials"),
            Triple("ThreeD Graphics", "https://gltf-viewer.donmccurdy.com", "Drag & drop GLTF viewer"),
            Triple("PBR Material Lab", "https://poly.pizza", "Free low-poly 3D assets"),
            Triple("Quaternius 3D", "https://quaternius.com", "Free rigged 3D game kits"),
            Triple("KayKit Assets", "https://kaylousberg.itch.io", "Stylized low-poly models"),
            Triple("Soniss Audio", "https://sonniss.com/gameaudiogdc", "Pro game SFX archive"),
            Triple("Incompetech", "https://incompetech.com/music", "Royalty-free game music"),
            Triple("OpenShaders", "https://glslsandbox.com", "Live GLSL shader sandbox"),
            Triple("Shader Editor", "https://editor.thebookofshaders.com", "Fragment shader playground"),
            Triple("Font2Mesh", "https://gero3.github.io/facetype.js", "3D font geometry JSON"),
            Triple("NormalMap Online", "https://cpetry.github.io/NormalMap-Online", "Generate PBR normal maps"),
            Triple("Texel Sprite", "https://www.pixilart.com", "Pixel art & animations"),
            Triple("Photopea Sprites", "https://www.photopea.com", "Edit game UI & textures"),
            Triple("Lottie Editor", "https://app.lottiefiles.com", "Tune vector game HUDs"),
            Triple("FontAwesome Icons", "https://fontawesome.com/icons", "HUD & menu vector icons"),
            Triple("Game UI Database", "https://www.gameuidatabase.com", "Game HUD inspiration"),
            Triple("Level Design Book", "https://book.leveldesignbook.com", "Pro 3D level design"),
            Triple("Catlike Coding", "https://catlikecoding.com/unity/tutorials", "3D shaders & math guides"),
            Triple("LearnOpenGL", "https://learnopengl.com", "3D rendering math bible"),
            Triple("ScratchX Labs", "https://turbowarp.org", "Turbo compiled Scratch games"),
            Triple("MicroStudio", "https://microstudio.dev", "All-in-one browser game IDE"),
            Triple("TIC-80 Tiny", "https://tic80.com/play", "Fantasy game console IDE"),
            Triple("Lexaloffle PICO", "https://www.lexaloffle.com/bbs", "PICO-8 web indie carts")
        )
        gameDevEngines.forEachIndexed { i, (n, u, t) ->
            add(n, u, t, PcAppCategory.GAME_DEV, n.take(2).uppercase(), palette[(i + 1) % palette.size])
        }

        val bonusLangRefs = listOf(
            "Python", "Java", "Kotlin", "C++", "C#", "JavaScript", "TypeScript", "Rust", "Go",
            "Swift", "Dart", "PHP", "Ruby", "SQL", "HTML5", "CSS3", "Bash", "Lua", "GDScript", "HLSL",
            "R", "Scala", "Elixir", "Zig", "Julia"
        )
        bonusLangRefs.forEachIndexed { i, lang ->
            val q = lang.replace("+", "p").replace("#", "sharp")
            add("$lang Cheatsheet", "https://devhints.io/$q".lowercase(), "Quick syntax reference for $lang", PcAppCategory.DEV, lang.take(2).uppercase(), palette[(i + 3) % palette.size])
            add("Learn $lang", "https://learnxinyminutes.com/docs/$q".lowercase(), "Fast $lang code tour", PcAppCategory.EDUCATION, lang.take(2).uppercase(), palette[(i + 5) % palette.size])
        }

        val extraUtilities = listOf(
            Triple("Regexr", "https://regexr.com", "Interactive regex builder"),
            Triple("CSS Grid Gen", "https://cssgrid-generator.netlify.app", "Visual CSS grid maker"),
            Triple("Flexbox Froggy", "https://flexboxfroggy.com", "Learn flexbox by game"),
            Triple("Grid Garden", "https://cssgridgarden.com", "Learn CSS grid by game"),
            Triple("Excalidraw Plus", "https://plus.excalidraw.com", "Whiteboard collaboration"),
            Triple("Photopea Raw", "https://www.photopea.com", "Edit RAW photos online"),
            Triple("Squoosh AVIF", "https://squoosh.app", "Compress AVIF/WebP"),
            Triple("Base64 Decode", "https://www.base64decode.org", "Quick Base64 decoder"),
            Triple("URL Encode", "https://www.urlencoder.org", "Percent-encode web URLs"),
            Triple("JSON Crack", "https://jsoncrack.com/editor", "Visualize JSON as graphs"),
            Triple("QR Reader", "https://webqr.com", "Scan QR via webcam"),
            Triple("Color Blind Sim", "https://www.color-blindness.com/coblis-color-blindness-simulator", "Accessibility palette check"),
            Triple("Contrast Check", "https://webaim.org/resources/contrastchecker", "WCAG contrast ratio"),
            Triple("Lorem Ipsum", "https://www.lipsum.com", "Sample copy generator"),
            Triple("TypingClub", "https://www.typingclub.com", "Step-by-step typing"),
            Triple("Wolfram Cloud", "https://www.wolframcloud.com", "Symbolic math notebooks"),
            Triple("Desmos 3D", "https://www.desmos.com/3d", "Interactive 3D graphing"),
            Triple("Desmos Matrix", "https://www.desmos.com/matrix", "Linear algebra matrices"),
            Triple("Desmos Geometry", "https://www.desmos.com/geometry", "2D compass constructions"),
            Triple("GeoGebra 3D", "https://www.geogebra.org/3d", "3D surfaces & solids"),
            Triple("Mathway", "https://www.mathway.com", "Algebra & calculus helper"),
            Triple("Photopea Layers", "https://www.vectorpea.com", "Vector paths & SVGs"),
            Triple("Canva Whitebd", "https://www.canva.com/online-whiteboard", "Sticky note brainstorm"),
            Triple("Miro Templates", "https://miro.com/templates", "UX & sprint templates"),
            Triple("Notion Templates", "https://www.notion.so/templates", "1,000+ workspace setups"),
            Triple("Figma Community", "https://www.figma.com/community", "UI kits & icon packs"),
            Triple("Spline Community", "https://community.spline.design", "Remixable 3D web art"),
            Triple("CodePen Picks", "https://codepen.io/picks", "Top creative web demos"),
            Triple("Three.js Journey", "https://threejs-journey.com", "Master WebGL 3D apps"),
            Triple("Codrops Demos", "https://tympanus.net/codrops", "Cutting-edge CSS & GL"),
            Triple("CSS-Tricks", "https://css-tricks.com", "Frontend layout guides"),
            Triple("Smashing Mag", "https://www.smashingmagazine.com", "UX & web engineering"),
            Triple("Web.dev", "https://web.dev", "Chrome performance guides"),
            Triple("PageSpeed", "https://pagespeed.web.dev", "Lighthouse speed audit"),
            Triple("CanIUse CSS", "https://caniuse.com/?search=css", "CSS compatibility chart"),
            Triple("CanIUse WebGPU", "https://caniuse.com/webgpu", "WebGPU browser matrix"),
            Triple("UUID Generator", "https://www.uuidgenerator.net", "Generate v4/v7 UUIDs"),
            Triple("Password Gen", "https://passwordsgenerator.net", "Strong random passwords"),
            Triple("Subnet Calc", "https://www.subnet-calculator.com", "IPv4 CIDR calculator"),
            Triple("DNS Checker", "https://dnschecker.org", "Global DNS propagation")
        )
        extraUtilities.forEachIndexed { i, (n, u, t) ->
            add(n, u, t, PcAppCategory.UTILITIES, n.take(2).uppercase(), palette[(i + 7) % palette.size])
        }

        // Merge 1,000+ Xtro Hyper Ubuntu Universe, Cyber Labs, Linux, Game Dev & Media apps
        core += XtroAppCatalog.extraApps()

        core
            .distinctBy { it.first.first.lowercase() }
            .mapIndexed { idx, (info, meta) ->
                val (name, url, tagline) = info
                val (cat, badge, colorHex) = meta
                val lowerUrl = url.lowercase()
                PcCatalogApp(
                    id = "pc_app_${idx + 1}",
                    name = name,
                    url = url,
                    category = cat,
                    tagline = tagline,
                    badge = badge,
                    colorHex = colorHex,
                    forceDesktopUa = name == "Netflix" ||
                        name.contains("Prime Video") ||
                        cat == PcAppCategory.GAME_DEV ||
                        lowerUrl.contains("poki.com") ||
                        lowerUrl.contains("bgames.com") ||
                        lowerUrl.contains("crazygames.com") ||
                        name == "Figma" ||
                        name == "VS Code Web"
                )
            }
    }

    val count: Int get() = allApps.size
}
