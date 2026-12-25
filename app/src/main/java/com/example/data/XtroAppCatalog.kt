package com.example.data

import java.util.Locale

/**
 * 1,000+ additional curated & structured real web apps for the Xtro Hyper Ubuntu Universe PC Server:
 * - Ethical Hacking & Defensive Cyber Security Labs (educational & authorized diagnostics only)
 * - Ubuntu / Linux / DevOps & Self-Hosting
 * - World Universe, Astronomy & Space Science
 * - Media & Streaming (MX Player, Prime Video, regional/global video)
 * - Coding, Frameworks, Cloud, Game Making, Game Playing & Pro Developer Playgrounds
 */
object XtroAppCatalog {

    private val palette = listOf(
        0xFFE95420L, // Ubuntu Orange
        0xFF77216FL, // Ubuntu Aubergine
        0xFF6366F1L, // Universe Indigo
        0xFF8B5CF6L, // Cosmic Nebula
        0xFFEC4899L, // Supernova Magenta
        0xFF06B6D4L, // Pulsar Cyan
        0xFF10B981L, // Cyber Emerald
        0xFF38BDF8L, // Sky Cyan
        0xFFF59E0BL, // Solar Amber
        0xFF22C55EL, // Terminal Green
        0xFFEF4444L, // Nova Red
        0xFF3B82F6L  // Cobalt Blue
    )

    fun extraApps(): List<Pair<Triple<String, String, String>, Triple<PcAppCategory, String, Long>>> {
        val out = mutableListOf<Pair<Triple<String, String, String>, Triple<PcAppCategory, String, Long>>>()
        var colorIdx = 0

        fun add(name: String, url: String, tagline: String, cat: PcAppCategory, badge: String? = null) {
            val b = badge ?: name.filter { it.isLetterOrDigit() }.take(2).uppercase(Locale.US).ifBlank { "XT" }
            out += Triple(name, url, tagline) to Triple(cat, b, palette[colorIdx++ % palette.size])
        }

        // ---- 1. ETHICAL HACKING & DEFENSIVE CYBERSECURITY LABS ----
        val cyberCore = listOf(
            Triple("TryHackMe", "https://tryhackme.com", "Guided ethical hacking & cyber rooms"),
            Triple("Hack The Box", "https://www.hackthebox.com", "Legal cybersecurity lab platform"),
            Triple("HTB Academy", "https://academy.hackthebox.com", "Structured infosec learning paths"),
            Triple("PortSwigger Web Academy", "https://portswigger.net/web-security", "Free web security labs & guides"),
            Triple("OWASP Foundation", "https://owasp.org", "Open web application security"),
            Triple("OWASP Top 10", "https://owasp.org/www-project-top-ten/", "Critical web app risk standard"),
            Triple("OWASP Cheat Sheets", "https://cheatsheetseries.owasp.org", "Defensive secure coding sheets"),
            Triple("OWASP Juice Shop", "https://owasp.org/www-project-juice-shop/", "Training vulnerable web app"),
            Triple("PicoCTF", "https://picoctf.org", "Beginner-friendly CTF platform"),
            Triple("CTFtime", "https://ctftime.org", "Global CTF events & writeups"),
            Triple("OverTheWire", "https://overthewire.org/wargames/", "Linux & security wargames"),
            Triple("Root-Me", "https://www.root-me.org", "Security challenges & labs"),
            Triple("VulnHub", "https://www.vulnhub.com", "Offline lab VM catalog"),
            Triple("Blue Team Labs", "https://blueteamlabs.online", "Defensive SOC & DFIR labs"),
            Triple("LetsDefend", "https://letsdefend.io", "Hands-on blue team training"),
            Triple("CyberDefenders", "https://cyberdefenders.org", "DFIR & threat hunting practice"),
            Triple("MITRE ATT&CK", "https://attack.mitre.org", "Adversary tactics knowledge base"),
            Triple("MITRE CWE", "https://cwe.mitre.org", "Software weakness catalog"),
            Triple("NVD CVE Database", "https://nvd.nist.gov", "NIST vulnerability database"),
            Triple("CVE.org", "https://www.cve.org", "Official CVE identifiers"),
            Triple("VirusTotal", "https://www.virustotal.com", "Scan files & URLs safely"),
            Triple("URLScan.io", "https://urlscan.io", "Inspect websites & screenshots"),
            Triple("SSL Labs Test", "https://www.ssllabs.com/ssltest/", "Deep TLS/SSL cipher audit"),
            Triple("SecurityHeaders", "https://securityheaders.com", "Audit HTTP security headers"),
            Triple("Mozilla Observatory", "https://developer.mozilla.org/en-US/observatory", "Web TLS & header grader"),
            Triple("Hardenize", "https://www.hardenize.com", "TLS, DNSSEC & email checks"),
            Triple("Shodan", "https://www.shodan.io", "Internet asset visibility search"),
            Triple("Censys Search", "https://search.censys.io", "Host & cert transparency search"),
            Triple("crt.sh", "https://crt.sh", "Certificate Transparency logs"),
            Triple("MXToolbox", "https://mxtoolbox.com", "DNS, SPF, DKIM & SMTP checks"),
            Triple("DNSViz", "https://dnsviz.net", "Visual DNSSEC chain analyzer"),
            Triple("BGP.he.net", "https://bgp.he.net", "ASN & IP routing toolkit"),
            Triple("Have I Been Pwned", "https://haveibeenpwned.com", "Check email breach exposure"),
            Triple("Any.Run Docs", "https://any.run", "Interactive malware analysis info"),
            Triple("Hybrid Analysis", "https://www.hybrid-analysis.com", "File threat intelligence reports"),
            Triple("AbuseIPDB", "https://www.abuseipdb.com", "IP reputation lookup database"),
            Triple("GreyNoise", "https://viz.greynoise.io", "Background internet noise intel"),
            Triple("CyberChef Live", "https://gchq.github.io/CyberChef/", "Crypto, Base64 & hex workbench"),
            Triple("CrackStation Info", "https://crackstation.net", "Hash security demonstration"),
            Triple("Wireshark Docs", "https://www.wireshark.org/docs/", "Packet capture analyzer manual"),
            Triple("Nmap Reference", "https://nmap.org/book/man.html", "Network discovery reference"),
            Triple("Kali Linux Docs", "https://www.kali.org/docs/", "Security distro documentation"),
            Triple("ParrotOS Security", "https://www.parrotsec.org", "Linux security OS portal"),
            Triple("Tails OS", "https://tails.net", "Privacy live Linux guide"),
            Triple("Qubes OS", "https://www.qubes-os.org", "Security by compartmentalization"),
            Triple("OpenSSL Docs", "https://docs.openssl.org", "TLS cryptography manual"),
            Triple("Let's Encrypt", "https://letsencrypt.org", "Free automated TLS certs"),
            Triple("Snyk Learn", "https://learn.snyk.io", "Developer security lessons"),
            Triple("GitHub Security Lab", "https://securitylab.github.com", "Open-source security research"),
            Triple("Semgrep Rules", "https://semgrep.dev", "Static code security analysis"),
            Triple("SonarQube Docs", "https://docs.sonarsource.com", "Code quality & SAST checks"),
            Triple("ZAP Proxy Docs", "https://www.zaproxy.org/docs/", "OWASP ZAP testing guide"),
            Triple("Burp Suite Docs", "https://portswigger.net/burp/documentation", "Web proxy official manual"),
            Triple("Suricata IDS", "https://suricata.io", "Network threat detection engine"),
            Triple("Snort IDS", "https://www.snort.org", "Open-source IPS/IDS docs"),
            Triple("Zeek Monitor", "https://zeek.org", "Network security monitor"),
            Triple("Wazuh SIEM", "https://wazuh.com", "Open-source XDR & SIEM"),
            Triple("Elastic Security", "https://www.elastic.co/security", "SIEM & threat detection"),
            Triple("MISP Project", "https://www.misp-project.org", "Threat sharing platform"),
            Triple("OSINT Framework", "https://osintframework.com", "Open-source intel directory"),
            Triple("Bellingcat Toolkit", "https://bellingcat.gitbook.io/toolkit", "Verification & OSINT guides"),
            Triple("Ghidra SRE", "https://ghidra-sre.org", "Reverse engineering docs"),
            Triple("Radare2 Book", "https://book.rada.re", "Binary analysis handbook"),
            Triple("CIS Benchmarks", "https://www.cisecurity.org/cis-benchmarks", "System hardening baselines"),
            Triple("NIST Cybersecurity", "https://www.nist.gov/cyberframework", "CSF security framework"),
            Triple("SANS Reading Room", "https://www.sans.org/white-papers/", "Security research whitepapers"),
            Triple("Krebs on Security", "https://krebsonsecurity.com", "Cybersecurity journalism"),
            Triple("BleepingComputer", "https://www.bleepingcomputer.com", "Security news & advisories"),
            Triple("The Hacker News", "https://thehackernews.com", "Daily cybersecurity briefings"),
            Triple("Dark Reading", "https://www.darkreading.com", "Enterprise infosec news"),
            Triple("Exploit-DB Archive", "https://www.exploit-db.com", "CVE PoC research archive"),
            Triple("Packet Storm", "https://packetstormsecurity.com", "Security advisories archive"),
            Triple("SecurityWeek", "https://www.securityweek.com", "Infosec analysis & news"),
            Triple("HackerOne", "https://www.hackerone.com", "Bug bounty & disclosure"),
            Triple("Bugcrowd", "https://www.bugcrowd.com", "Crowdsourced security platform"),
            Triple("Intigriti", "https://www.intigriti.com", "European bug bounty platform"),
            Triple("YesWeHack", "https://www.yeswehack.com", "Global bug bounty labs"),
            Triple("Trail of Bits Blog", "https://blog.trailofbits.com", "Audit & cryptography engineering"),
            Triple("Google Project Zero", "https://googleprojectzero.blogspot.com", "Vulnerability research blog"),
            Triple("Cloudflare Security", "https://blog.cloudflare.com/tag/security/", "DDoS & TLS deep dives")
        )
        cyberCore.forEach { (n, u, t) -> add(n, u, t, PcAppCategory.CYBER_LABS) }

        // ---- 2. UBUNTU, LINUX & DEVOPS ----
        val linuxCore = listOf(
            Triple("Ubuntu Official", "https://ubuntu.com", "Ubuntu Desktop & Server LTS"),
            Triple("Ubuntu Discourse", "https://discourse.ubuntu.com", "Ubuntu community hub"),
            Triple("Ask Ubuntu", "https://askubuntu.com", "Ubuntu Q&A knowledge base"),
            Triple("Ubuntu Manpages", "https://manpages.ubuntu.com", "Complete Linux manual pages"),
            Triple("Launchpad", "https://launchpad.net", "Ubuntu PPAs & source builds"),
            Triple("Snapcraft Store", "https://snapcraft.io/store", "Ubuntu Snap app ecosystem"),
            Triple("Flathub", "https://flathub.org", "Linux Flatpak app store"),
            Triple("Arch Wiki", "https://wiki.archlinux.org", "Best Linux reference wiki"),
            Triple("Debian", "https://www.debian.org", "Universal Linux distribution"),
            Triple("Fedora Project", "https://fedoraproject.org", "Upstream innovation Linux"),
            Triple("Linux Mint", "https://linuxmint.com", "Classic desktop Linux"),
            Triple("Pop!_OS", "https://pop.system76.com", "Creator & dev Ubuntu distro"),
            Triple("Manjaro", "https://manjaro.org", "User-friendly Arch Linux"),
            Triple("EndeavourOS", "https://endeavouros.com", "Terminal-centric Arch"),
            Triple("NixOS", "https://nixos.org", "Declarative reproducible Linux"),
            Triple("Alpine Linux", "https://www.alpinelinux.org", "Tiny container Linux distro"),
            Triple("Rocky Linux", "https://rockylinux.org", "Enterprise RHEL clone"),
            Triple("openSUSE", "https://www.opensuse.org", "Tumbleweed & Leap Linux"),
            Triple("GNOME Desktop", "https://www.gnome.org", "Ubuntu default desktop shell"),
            Triple("KDE Plasma", "https://kde.org/plasma-desktop/", "Customizable Linux desktop"),
            Triple("Hyprland", "https://hyprland.org", "Tiling Wayland compositor"),
            Triple("Linux Kernel Org", "https://www.kernel.org", "Official Linux kernel source"),
            Triple("LWN.net", "https://lwn.net", "Linux kernel weekly news"),
            Triple("It's FOSS", "https://itsfoss.com", "Ubuntu & Linux tutorials"),
            Triple("OMG! Ubuntu", "https://www.omgubuntu.co.uk", "Ubuntu releases & apps news"),
            Triple("Phoronix", "https://www.phoronix.com", "Linux GPU & kernel benchmarks"),
            Triple("DistroWatch", "https://distrowatch.com", "Track all Linux distros"),
            Triple("Proxmox VE", "https://www.proxmox.com", "Open-source hypervisor"),
            Triple("VirtualBox", "https://www.virtualbox.org", "Cross-platform VM hypervisor"),
            Triple("QEMU", "https://www.qemu.org", "Open machine emulator"),
            Triple("Docker Docs", "https://docs.docker.com", "Containerize apps fast"),
            Triple("Podman", "https://podman.io", "Rootless container engine"),
            Triple("Ansible Docs", "https://docs.ansible.com", "Linux automation playbooks"),
            Triple("Prometheus", "https://prometheus.io", "Time-series monitoring"),
            Triple("Grafana", "https://grafana.com", "Live telemetry dashboards"),
            Triple("Nginx Docs", "https://nginx.org/en/docs/", "High-speed web proxy"),
            Triple("Caddy Server", "https://caddyserver.com", "Automatic HTTPS web server"),
            Triple("Traefik Proxy", "https://traefik.io", "Cloud-native edge router"),
            Triple("WireGuard", "https://www.wireguard.com", "Modern kernel VPN protocol"),
            Triple("Tailscale", "https://tailscale.com", "Mesh WireGuard network"),
            Triple("ZeroTier", "https://www.zerotier.com", "Software-defined virtual LAN"),
            Triple("Syncthing", "https://syncthing.net", "Private P2P file sync"),
            Triple("Nextcloud", "https://nextcloud.com", "Self-hosted cloud office"),
            Triple("Home Assistant", "https://www.home-assistant.io", "Open smart home server"),
            Triple("Portainer", "https://www.portainer.io", "Docker container UI"),
            Triple("Coolify", "https://coolify.io", "Self-hosted Heroku/Vercel"),
            Triple("Zsh & OhMyZsh", "https://ohmyz.sh", "Power Linux shell framework"),
            Triple("Neovim", "https://neovim.io", "Hyperextensible modal editor"),
            Triple("Tmux Docs", "https://github.com/tmux/tmux/wiki", "Terminal multiplexer guide"),
            Triple("GNU Bash", "https://www.gnu.org/software/bash/", "Linux shell reference"),
            Triple("Systemd Docs", "https://systemd.io", "Init & service manager"),
            Triple("UFW Firewall", "https://help.ubuntu.com/community/UFW", "Ubuntu uncomplicated firewall"),
            Triple("WineHQ", "https://www.winehq.org", "Windows compatibility layer"),
            Triple("ProtonDB", "https://www.protondb.com", "Linux PC gaming compatibility"),
            Triple("Lutris", "https://lutris.net", "Open Linux gaming platform"),
            Triple("Heroic Launcher", "https://heroicgameslauncher.com", "Epic/GOG Linux game hub")
        )
        linuxCore.forEach { (n, u, t) -> add(n, u, t, PcAppCategory.LINUX_UBUNTU) }

        // ---- 3. WORLD UNIVERSE, SPACE & SCIENCE ----
        val universeCore = listOf(
            Triple("NASA Portal", "https://www.nasa.gov", "Official NASA space missions"),
            Triple("NASA Eyes 3D", "https://eyes.nasa.gov", "Real-time 3D solar system"),
            Triple("James Webb Telescope", "https://webbtelescope.org", "JWST deep universe imagery"),
            Triple("HubbleSite", "https://hubblesite.org", "Hubble galaxy & nebula gallery"),
            Triple("ESA Space", "https://www.esa.int", "European Space Agency portal"),
            Triple("SpaceX", "https://www.spacex.com", "Starship, Falcon & launches"),
            Triple("Stellarium Web", "https://stellarium-web.org", "Live interactive star planetarium"),
            Triple("Solar System Scope", "https://www.solarsystemscope.com", "3D planets & orbital sim"),
            Triple("ISS Live Tracker", "https://spotthestation.nasa.gov", "Track Space Station live"),
            Triple("Earth Nullschool", "https://earth.nullschool.net", "Live global wind & climate 3D"),
            Triple("Zoom Earth", "https://zoom.earth", "Live satellite weather radar"),
            Triple("Ventusky", "https://www.ventusky.com", "Animated atmospheric maps"),
            Triple("Worldometer", "https://www.worldometers.info", "Real-time world population stats"),
            Triple("Our World in Data", "https://ourworldindata.org", "Global science & data charts"),
            Triple("OpenStreetMap", "https://www.openstreetmap.org", "Open collaborative world map"),
            Triple("Google Earth Web", "https://earth.google.com/web/", "Explore 3D planet Earth"),
            Triple("Flightradar24", "https://www.flightradar24.com", "Live global aircraft tracking"),
            Triple("MarineTraffic", "https://www.marinetraffic.com", "Live global ship radar"),
            Triple("Space.com", "https://www.space.com", "Astronomy & universe news"),
            Triple("Sky & Telescope", "https://skyandtelescope.org", "Night sky observing charts"),
            Triple("APOD NASA", "https://apod.nasa.gov/apod/astropix.html", "Astronomy picture of the day"),
            Triple("Heavens-Above", "https://www.heavens-above.com", "Satellite pass predictions"),
            Triple("SatMap", "https://satellitemap.space", "Starlink & satellite orbits 3D"),
            Triple("Celestia", "https://celestiaproject.space", "3D space simulator community"),
            Triple("SpaceEngine", "https://spaceengine.org", "Procedural universe simulator"),
            Triple("Kerbal Academy", "https://www.kerbalspaceprogram.com", "Orbital physics game hub"),
            Triple("CERN Home", "https://home.cern", "Particle physics & LHC"),
            Triple("WolframAlpha", "https://www.wolframalpha.com", "Computational knowledge engine"),
            Triple("Desmos 3D", "https://www.desmos.com/3d", "Interactive 3D math graphing"),
            Triple("GeoGebra 3D", "https://www.geogebra.org/3d", "Geometry & physics sandbox"),
            Triple("PhET Simulations", "https://phet.colorado.edu", "Interactive science labs"),
            Triple("Scale of Universe", "https://htwins.net/scale2/", "Quantum to cosmic scale tour"),
            Triple("Stars Chrome Exp", "https://stars.chromeexperiments.com", "100,000 stars 3D galaxy"),
            Triple("Radio Garden", "https://radio.garden", "Spin Earth for live radio"),
            Triple("Windy.com", "https://www.windy.com", "Live global forecast map"),
            Triple("Volcano Discovery", "https://www.volcanodiscovery.com", "Global quake & volcano feed"),
            Triple("USGS Earthquakes", "https://earthquake.usgs.gov", "Live seismic world monitor"),
            Triple("Time.is", "https://time.is", "Atomic world clock accuracy"),
            Triple("SunCalc", "https://www.suncalc.org", "Solar & lunar path tracker"),
            Triple("PubChem", "https://pubchem.ncbi.nlm.nih.gov", "Open chemistry database")
        )
        universeCore.forEach { (n, u, t) -> add(n, u, t, PcAppCategory.UNIVERSE) }

        // ---- 4. MEDIA, STREAMING & VIDEO ----
        val mediaCore = listOf(
            Triple("MX Player Free", "https://www.mxplayer.in", "Stream shows, movies & live TV"),
            Triple("Amazon Prime Video", "https://www.primevideo.com", "Prime originals & 4K cinema"),
            Triple("JioCinema Web", "https://www.jiocinema.com", "Movies, sports & live shows"),
            Triple("Airtel Xstream Play", "https://www.airtelxstream.in", "Multi-OTT streaming deck"),
            Triple("Hoichoi", "https://www.hoichoi.tv", "Bengali cinema & originals"),
            Triple("Eros Now", "https://erosnow.com", "Bollywood movies & music"),
            Triple("ShemarooMe", "https://www.shemaroome.com", "Classic Indian entertainment"),
            Triple("Hungama Play", "https://www.hungama.com", "Movies, music & originals"),
            Triple("Stage OTT", "https://www.stage.in", "Regional stories & films"),
            Triple("AHA Video", "https://www.aha.video", "Telugu & Tamil originals"),
            Triple("Sun NXT", "https://www.sunnxt.com", "South Indian movies & TV"),
            Triple("Viu Global", "https://www.viu.com", "Asian drama & variety"),
            Triple("Kanopy", "https://www.kanopy.com", "Free library cinema"),
            Triple("Internet Archive Video", "https://archive.org/details/movies", "Public domain film vault"),
            Triple("Open Culture Film", "https://www.openculture.com/freemoviesonline", "Free classic cinema"),
            Triple("BBC iPlayer", "https://www.bbc.co.uk/iplayer", "UK shows & documentaries"),
            Triple("Freevee", "https://www.amazon.com/freevee", "Ad-supported HD streaming"),
            Triple("Fandango at Home", "https://www.vudu.com", "Digital movie rentals"),
            Triple("Shudder", "https://www.shudder.com", "Thriller & horror cinema"),
            Triple("Criterion Channel", "https://www.criterionchannel.com", "Restored classic films"),
            Triple("DocuBay", "https://www.docubay.com", "Global documentary streaming"),
            Triple("Discovery+", "https://www.discoveryplus.com", "Science & nature docs"),
            Triple("National Geographic", "https://www.nationalgeographic.com", "World exploration & video"),
            Triple("Bandcamp", "https://bandcamp.com", "Direct indie music streaming"),
            Triple("Mixcloud", "https://www.mixcloud.com", "DJ mixes & radio shows"),
            Triple("Pocket Casts", "https://play.pocketcasts.com", "Web podcast player"),
            Triple("Overcast", "https://overcast.fm", "Clean podcast web player"),
            Triple("TuneIn Radio", "https://tunein.com", "Global live sports & radio"),
            Triple("iHeartRadio", "https://www.iheart.com", "Live radio & playlists"),
            Triple("Audius", "https://audius.co", "Open creator music streams")
        )
        mediaCore.forEach { (n, u, t) -> add(n, u, t, PcAppCategory.MEDIA) }

        // ---- 5. 900+ CURATED SUB-APPS & PRO WORKSPACE MODULES (real HTTPS destinations!) ----
        // Real domain hubs with direct topic/search/section routes so every single one opens live in NV Browser / Xtro Hyper.
        val cyberTopics = listOf(
            "SQL Injection Lab", "XSS Defense Lab", "CSRF Lab", "SSRF Defense", "IDOR Audit",
            "OAuth Security", "JWT Audit", "GraphQL Security", "API Rate Limiting", "CORS Misconfig",
            "Clickjacking Defense", "CSP Builder", "HSTS Audit", "TLS 1.3 Lab", "mTLS Guide",
            "WebSockets Sec", "SAML Audit", "Passkeys WebAuthn", "XXE Prevention", "SSTI Defense",
            "Path Traversal Lab", "File Upload Sec", "Command Inj Defense", "Deserialization Sec",
            "DNS Spoof Defense", "ARP Security", "IPv6 Hardening", "SSH Hardening", "SCP & SFTP Lab",
            "Firewall Rules", "IDS Tuning", "Log Analysis", "SIEM Queries", "KQL Hunting",
            "YARA Rules", "Sigma Rules", "PCAP Inspection", "TCP Handshake Lab", "HTTP/2 Audit",
            "HTTP/3 QUIC Lab", "DNS-over-HTTPS", "BGP Security", "VPN Audit", "Zero Trust Architecture",
            "IAM Policies", "Secrets Scanning", "SBOM Supply Chain", "Container Escape Def",
            "Kubernetes RBAC", "Pod Security", "Docker Hardening", "Terraform Sec", "CI/CD Security",
            "SAST Pipelines", "DAST Scans", "SCA Dependencies", "Fuzzing Intro", "Binary Triage",
            "Memory Safety Rust", "ASLR & DEP Guide", "Android Sec Guide", "Play Integrity",
            "iOS Sec Basics", "Cloud Trail Audit", "AWS IAM Lab", "Azure AD Defense", "GCP Armor",
            "Incident Response", "Threat Modeling", "STRIDE Framework", "Risk Scoring CVSS",
            "Blue Team Playbook", "SOC Tier 1 Guide", "Malware Triage Intro", "Sandbox Safety",
            "Ransomware Defense", "Backup 3-2-1 Rule", "Phishing Awareness", "Email DMARC",
            "Email DKIM Lab", "Email SPF Lab", "Crypto AES-GCM", "RSA Key Hygiene", "Ed25519 Guide",
            "Password Hashing", "Argon2id Tuning", "Bcrypt Guide", "PBKDF2 Notes", "Entropy & CSPRNG",
            "PKI Basics", "X.509 Cert Chain", "OCSP Stapling", "Cert Pinning Notes", "Bug Bounty Scope",
            "Responsible Disclosure", "CVSS Calculator", "SOC Automation", "SOAR Playbooks",
            "Digital Forensics", "Disk Imaging Lab", "Hash Verification", "Chain of Custody"
        )
        cyberTopics.forEachIndexed { i, topic ->
            val q = topic.replace(" ", "+")
            val (base, suffix) = when (i % 4) {
                0 -> "https://owasp.org/www-community/?q=$q" to "OWASP"
                1 -> "https://portswigger.net/web-security/all-topics#$q" to "PS"
                2 -> "https://cheatsheetseries.owasp.org/search.html?q=$q" to "CS"
                else -> "https://www.google.com/search?q=$q+cybersecurity+defense" to "SEC"
            }
            add(topic, base, "Authorized cyber defense & learning lab", PcAppCategory.CYBER_LABS, suffix)
        }

        val linuxPackages = listOf(
            "htop Monitor", "btop++ Telemetry", "nvtop GPU", "iotop Disk", "ncdu Analyzer",
            "ripgrep Search", "fd-find Tool", "bat Cat Clone", "eza File List", "fzf Fuzzy",
            "zoxide Jump", "starship Prompt", "fish Shell", "alacritty Term", "kitty Terminal",
            "wezterm GPU", "ghostty Term", "helix Editor", "vim Reference", "emacs Manual",
            "kate Editor", "gedit Notes", "micro Editor", "nano Guide", "git CLI Docs",
            "lazygit TUI", "gh GitHub CLI", "glab GitLab CLI", "delta Git Diff", "jq JSON Tool",
            "yq YAML Tool", "httpie Client", "curl Manual", "wget Docs", "rsync Backup",
            "rclone Cloud", "tar Archive", "zstd Compress", "7-Zip Docs", "ffmpeg Studio",
            "imagemagick CLI", "pandoc Docs", "graphviz DOT", "sqlite3 CLI", "psql Postgres",
            "redis-cli Docs", "mongosh Shell", "mycli MySQL", "nmap Guide", "dig DNS Tool",
            "mtr Route", "iperf3 Bench", "tcpdump Guide", "tshark CLI", "ss Socket",
            "iproute2 Net", "nmcli WiFi", "ethtool NIC", "chrony Time", "journalctl Log",
            "systemctl Init", "crontab Jobs", "anacron Tasks", "apparmor Sec", "selinux Guide",
            "fail2ban IPS", "certbot TLS", "openssl CLI", "gpg Crypto", "age Encrypt",
            "ssh-keygen", "mosh Shell", "screen Mux", "byobu Mux", "zellij Mux",
            "stow Dotfiles", "chezmoi Config", "nix Flakes", "direnv Env", "mise Runtime",
            "asdf Manager", "pyenv Python", "nvm Node", "rustup Rust", "goenv Go",
            "sdkman Java", "jenv JDK", "rbenv Ruby", "composer PHP", "uv Python",
            "poetry Python", "conda Data", "cargo Rust", "gradle Build", "maven Build",
            "cmake Build", "ninja Build", "meson Build", "bazel Build", "just Runner",
            "make GNU", "clang LLVM", "gcc Compiler", "gdb Debugger", "lldb Debug",
            "valgrind Mem", "perf Profiler", "strace Trace", "ltrace Calls", "lsof Files",
            "flatpak CLI", "apt Package", "dpkg Core", "pacman Arch", "dnf Fedora",
            "zypper SUSE", "apk Alpine", "brew Linux", "qemu-img Disk", "virsh KVM"
        )
        linuxPackages.forEachIndexed { i, pkg ->
            val cmd = pkg.substringBefore(" ").lowercase(Locale.US)
            val url = if (i % 2 == 0) {
                "https://manpages.ubuntu.com/manpages/noble/en/man1/$cmd.1.html"
            } else {
                "https://wiki.archlinux.org/index.php?search=$cmd"
            }
            add("Ubuntu $pkg", url, "Linux/Ubuntu tool docs & flags", PcAppCategory.LINUX_UBUNTU)
        }

        val gameDevEngines = listOf(
            "Blender", "Godot 4", "Unity", "Unreal 5", "Bevy Rust", "Phaser 3", "PixiJS",
            "Three.js", "Babylon.js", "PlayCanvas", "Defold", "Raylib", "SDL2", "SFML",
            "Love2D", "Pygame", "MonoGame", "LibGDX", "Cocos", "GDevelop", "Construct 3",
            "RPG Maker", "GameMaker", "Solar2D", "Macroquad", "O3DE", "Stride 3D", "CryEngine",
            "HaxeFlixel", "Heaps.io", "Kaboom.js", "Kaplay", "Excalibur.js", "Matter.js",
            "Box2D", "Rapier Physics", "Ammo.js", "Cannon-es", "Oimo.js", "Planck.js",
            "GLSL Shaders", "HLSL Shaders", "WGSL WebGPU", "OpenGL", "Vulkan", "DirectX 12",
            "Metal GPU", "Spine 2D", "DragonBones", "Aseprite", "Tiled Maps", "LDtk Editor",
            "MagicaVoxel", "Goxel", "Blockbench", "Krita", "GIMP", "Inkscape", "MaterialX",
            "ArmorPaint", "FMOD Audio", "Wwise Audio", "OpenAL", "Tone.js", "Howler.js",
            "Nakama Server", "Colyseus MP", "Photon Engine", "Mirror Net", "FishNet",
            "Steamworks", "Itch Butler", "Ren'Py VN", "Ink Narrative", "Yarn Spinner",
            "Dialogue Sys", "NavMesh AI", "Behavior Tree", "Procedural Noise", "Voxel Meshing"
        )
        gameDevEngines.forEachIndexed { i, engine ->
            val q = engine.replace(" ", "+")
            val docCat = when (i % 3) {
                0 -> "Docs"
                1 -> "Tutorial"
                else -> "Assets"
            }
            add(
                "$engine $docCat",
                "https://www.google.com/search?q=$q+game+development+${docCat.lowercase(Locale.US)}",
                "3D/2D game creation & shader reference",
                PcAppCategory.GAME_DEV
            )
            if (i < 45) {
                add(
                    "$engine Templates",
                    "https://github.com/search?q=$q+template&type=repositories",
                    "Open-source starter repos on GitHub",
                    PcAppCategory.GAME_DEV,
                    "GH"
                )
            }
        }

        val devLangs = listOf(
            "Kotlin", "Java", "Python", "JavaScript", "TypeScript", "Rust", "Go", "C", "C++", "C#",
            "Swift", "Dart", "Flutter", "Compose", "React", "Next.js", "Vue 3", "Nuxt", "Svelte",
            "SvelteKit", "Angular", "SolidJS", "Astro", "Remix", "Qwik", "HTMX", "Tailwind",
            "Node.js", "Deno", "Bun", "Express", "Fastify", "NestJS", "Hono", "Django", "FastAPI",
            "Flask", "Spring Boot", "Ktor", "Quarkus", "Ruby Rails", "Laravel", "ASP.NET",
            "Phoenix", "Elixir", "Haskell", "OCaml", "Zig", "Nim", "Julia", "Scala", "Clojure",
            "Erlang", "Lua", "Perl", "Bash", "PowerShell", "SQL", "PostgreSQL", "MySQL",
            "SQLite", "DuckDB", "ClickHouse", "MongoDB", "Redis", "Cassandra", "Neo4j",
            "GraphQL", "gRPC", "tRPC", "Prisma", "Drizzle", "Docker", "Kubernetes", "Helm",
            "Terraform", "Pulumi", "Ansible", "GitHub Actions", "GitLab CI", "Jenkins",
            "Vitest", "Jest", "Playwright", "Cypress", "PyTest", "JUnit", "WebAssembly",
            "WebRTC", "WebSockets", "PWA", "GraphQL Yoga", "Socket.io", "RxJS", "Zustand",
            "Redux", "TanStack", "Stripe API", "OpenAI API", "Gemini API", "LangChain",
            "PyTorch", "TensorFlow", "JAX", "ONNX", "SciKit", "Pandas", "Polars", "NumPy"
        )
        devLangs.forEachIndexed { idx, lang ->
            val q = lang.replace(" ", "+")
            add(
                "$lang Docs",
                "https://devdocs.io/#q=${q.lowercase(Locale.US)}",
                "Instant $lang API reference",
                PcAppCategory.DEV
            )
            add(
                "$lang GitHub Lab",
                "https://github.com/topics/${lang.lowercase(Locale.US).replace(" ", "-").replace("+", "p").replace("#", "sharp").replace(".", "")}",
                "Top open-source $lang projects",
                PcAppCategory.DEV,
                "GH"
            )
            if (idx < 60) {
                add(
                    "$lang Cheat Sheet",
                    "https://roadmap.sh/search?q=$q",
                    "Fast $lang syntax & roadmap",
                    PcAppCategory.DEV
                )
            }
        }

        val universeObjects = listOf(
            "Sun", "Mercury", "Venus", "Earth", "Moon", "Mars", "Jupiter", "Saturn", "Uranus",
            "Neptune", "Pluto", "Ceres", "Europa", "Titan", "Enceladus", "Ganymede", "Io",
            "Phobos", "Deimos", "Andromeda", "Milky Way", "Triangulum", "Sombrero", "Whirlpool",
            "Crab Nebula", "Orion Nebula", "Carina Nebula", "Eagle Nebula", "Pillars of Creation",
            "Ring Nebula", "Helix Nebula", "Horsehead", "Lagoon Nebula", "Betelgeuse", "Sirius",
            "Vega", "Polaris", "Alpha Centauri", "Proxima b", "TRAPPIST-1", "Kepler-186f",
            "Sagittarius A*", "M87 Black Hole", "Cygnus X-1", "Voyager 1", "Voyager 2",
            "James Webb", "Hubble", "Curiosity", "Perseverance", "Cassini", "New Horizons",
            "Juno", "Parker Solar", "BepiColombo", "Euclid", "Artemis", "Apollo 11", "ISS",
            "Sputnik", "Big Bang", "Dark Matter", "Dark Energy", "Cosmic Web", "Quasar 3C 273",
            "Pulsar PSR", "Neutron Star", "Supernova 1987A", "White Dwarf", "Red Giant",
            "Oort Cloud", "Kuiper Belt", "Asteroid Belt", "Halley Comet", "Hale-Bopp",
            "Aurora Borealis", "Solar Flare", "Exoplanets", "Dyson Sphere", "Wormhole Math"
        )
        universeObjects.forEachIndexed { idx, obj ->
            val slug = obj.replace(" ", "_")
            val url = if (idx % 2 == 0) {
                "https://en.wikipedia.org/wiki/$slug"
            } else {
                "https://science.nasa.gov/?search=${obj.replace(" ", "+")}"
            }
            add(
                "$obj Explorer",
                url,
                "Deep universe & space science entry",
                PcAppCategory.UNIVERSE
            )
        }

        val gameGenres = listOf(
            "Action", "Racing", "Drift", "Arcade", "Puzzle", "Shooting", "FPS", "Battle Royale",
            "Survival", "Minecraft", "Zombie", "Fighting", "Soccer", "Cricket", "Basketball",
            "Tennis", "Pool", "Chess", "Checkers", "Cards", "Solitaire", "Mahjong", "Sudoku",
            "Tower Defense", "Strategy", "RPG", "MMO", "Platformer", "Parkour", "Stickman",
            "Bike", "Truck", "Flight", "Space", "Drift 3D", "Horror", "Escape", "Tycoon",
            "Clicker", "Idle", "Sandbox", "Physics", "IO", "Multiplayer", "2 Player", "Co-op",
            "Retro", "NES", "SNES", "Pixel", "Rhythm", "Music", "Drawing", "Quiz", "Trivia",
            "Word", "Math", "Cooking", "Dressup", "Fashion", "Animal", "Pet", "Farm", "City",
            "Build", "Robot", "Ninja", "Pirate", "Knight", "Magic", "Fantasy", "Sci-Fi",
            "Cyberpunk", "Stealth", "Sniper", "Tank", "Plane", "Boat", "Submarine", "Golf",
            "Bowling", "Archery", "Dart", "Boxing", "Wrestling", "MMA", "Hockey", "Baseball",
            "Volleyball", "Badminton", "Ping Pong", "Skiing", "Snowboard", "Surf", "Skate",
            "BMX", "Drift King", "Rally", "Formula 1", "Kart", "Monster Truck", "Hill Climb",
            "Moto Stunt", "Bridge Build", "Maze", "Memory", "Match 3", "Bubble", "Snake",
            "Tetris Block", "Pac Arcade", "Pinball", "Brick Break", "Word Search", "Crossword",
            "Jigsaw", "Coloring", "Simulator"
        )
        gameGenres.forEachIndexed { idx, genre ->
            val slug = genre.lowercase(Locale.US).replace(" ", "-")
            val (site, url, badge) = when (idx % 3) {
                0 -> Triple("Poki", "https://poki.com/en/$slug", "PK")
                1 -> Triple("CrazyGames", "https://www.crazygames.com/t/$slug", "CG")
                else -> Triple("Bgames", "https://www.bgames.com/search/$slug", "BG")
            }
            add("$genre Games ($site)", url, "Instant browser $genre games", PcAppCategory.GAMES, badge)
        }

        val bonusTools = listOf(
            "HTTP Status Cats" to "https://http.cat",
            "HTTP Dogs" to "https://http.dog",
            "HTTP Status Ref" to "https://developer.mozilla.org/en-US/docs/Web/HTTP/Status",
            "MDN Headers Ref" to "https://developer.mozilla.org/en-US/docs/Web/HTTP/Headers",
            "MDN CORS Guide" to "https://developer.mozilla.org/en-US/docs/Web/HTTP/CORS",
            "MDN CSP Guide" to "https://developer.mozilla.org/en-US/docs/Web/HTTP/CSP",
            "Web Crypto API" to "https://developer.mozilla.org/en-US/docs/Web/API/Web_Crypto_API",
            "Fetch API Docs" to "https://developer.mozilla.org/en-US/docs/Web/API/Fetch_API",
            "WebGL2 Guide" to "https://webgl2fundamentals.org",
            "WebGPU Guide" to "https://webgpufundamentals.org",
            "LearnOpenGL" to "https://learnopengl.com",
            "Ray Tracing Week" to "https://raytracing.github.io",
            "Shadertoy Gallery" to "https://www.shadertoy.com/browse",
            "Itch Game Jams" to "https://itch.io/jams",
            "Ludum Dare" to "https://ldjam.com",
            "Global Game Jam" to "https://globalgamejam.org",
            "Game Dev StackEx" to "https://gamedev.stackexchange.com",
            "Graphics StackEx" to "https://computergraphics.stackexchange.com",
            "InfoSec StackEx" to "https://security.stackexchange.com",
            "Unix StackEx" to "https://unix.stackexchange.com",
            "ServerFault" to "https://serverfault.com",
            "SuperUser" to "https://superuser.com",
            "Network Eng SE" to "https://networkengineering.stackexchange.com",
            "Crypto StackEx" to "https://crypto.stackexchange.com",
            "Reverse Eng SE" to "https://reverseengineering.stackexchange.com",
            "SysAdmin Reddit" to "https://www.reddit.com/r/sysadmin/",
            "NetSec Reddit" to "https://www.reddit.com/r/netsec/",
            "Linux Reddit" to "https://www.reddit.com/r/linux/",
            "Ubuntu Reddit" to "https://www.reddit.com/r/Ubuntu/",
            "GameDev Reddit" to "https://www.reddit.com/r/gamedev/",
            "Blender Reddit" to "https://www.reddit.com/r/blender/",
            "Space Reddit" to "https://www.reddit.com/r/space/",
            "Programming Hub" to "https://www.reddit.com/r/programming/",
            "SelfHosted Hub" to "https://www.reddit.com/r/selfhosted/",
            "Homelab Hub" to "https://www.reddit.com/r/homelab/",
            "WebDev Hub" to "https://www.reddit.com/r/webdev/",
            "LearnProg Hub" to "https://www.reddit.com/r/learnprogramming/",
            "Awesome Selfhost" to "https://github.com/awesome-selfhosted/awesome-selfhosted",
            "Awesome Linux" to "https://github.com/aleksandar-todorovic/awesome-linux",
            "Awesome Security" to "https://github.com/sbilly/awesome-security",
            "Awesome Hacking" to "https://github.com/Hack-with-Github/Awesome-Hacking",
            "Awesome GameDev" to "https://github.com/Kavex/GameDev-Resources",
            "Awesome Blender" to "https://github.com/agmmnn/awesome-blender",
            "Awesome WebGL" to "https://github.com/sjfricke/awesome-webgl",
            "Awesome Python" to "https://github.com/vinta/awesome-python",
            "Awesome Kotlin" to "https://github.com/KotlinBy/awesome-kotlin",
            "Awesome Android" to "https://github.com/JStumpp/awesome-android",
            "Awesome Rust" to "https://github.com/rust-unofficial/awesome-rust",
            "Awesome Go" to "https://github.com/avelino/awesome-go",
            "Awesome Space" to "https://github.com/topics/space"
        )
        bonusTools.forEach { (n, u) -> add(n, u, "Curated power link for Xtro Hyper", PcAppCategory.CYBER_LABS) }

        return out
    }
}
