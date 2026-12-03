package com.example.domain

import androidx.compose.ui.graphics.Color

// --- Emoticon Bubbles for strictly faceless hijabi characters ---
enum class RpgEmoticon(val symbol: String, val label: String) {
    NONE("", ""),
    SEMANGAT("✨", "Semangat!"),
    SENANG("⭐", "Hebat!"),
    BERPIKIR("💡", "Berpikir..."),
    BERTANYA("❓", "Hmm?"),
    SEDIH_LEMBUT("💧", "Coba lagi ya")
}

// --- 5 Hijab Colors ---
data class HijabOption(
    val id: String,
    val name: String,
    val mainColor: Color,
    val shadeColor: Color,
    val trimColor: Color,
    val tunicColor: Color,
    val price: Int
)

// --- 6 Character Accessories ---
data class AccessoryOption(
    val id: String,
    val name: String,
    val price: Int,
    val description: String,
    val accentColor: Color
)

// --- 6 Pet Companions ---
enum class PetKind {
    KUCING_OREN,
    KELINCI_PUTIH,
    BURUNG_HANTU,
    UNICORN_MINI,
    PHOENIX_CILIK,
    NAGA_HIJAU
}

data class PetOption(
    val id: String,
    val kind: PetKind,
    val name: String,
    val category: String, // "Hewan Jinak" / "Hewan Fiktif"
    val abilityText: String,
    val bonusCoinsPerSession: Int = 0,
    val bonusExpPerSession: Int = 0,
    val bonusSctSeconds: Float = 0f,
    val cpaWrongThreshold: Int = 2,
    val freeCpaPeeksPerSession: Int = 0,
    val primaryColor: Color,
    val secondaryColor: Color
)

// --- 6 Nusantara Cultural Artifacts ---
data class ArtifactInfo(
    val id: String,
    val grade: Int,
    val name: String,
    val regionName: String,
    val mathFact: String,
    val culturalNote: String,
    val accentColor: Color
)

// --- 26 Kurikulum Merdeka Topics ---
data class TopicSpec(
    val id: String,
    val grade: Int,
    val title: String,
    val sctSecondsPerQuestion: Float,
    val isSakamotoBoss: Boolean = false
)

// --- World Map Entity & Obstacle Specs ---
enum class WorldEntityKind {
    NPC_QUEST,
    MONSTER_KABUT,
    BOSS_SAKAMOTO,
    PORTAL,
    PLAY_BREAK
}

data class WorldEntitySpec(
    val id: String,
    val name: String,
    val roleLabel: String,
    val kind: WorldEntityKind,
    val x: Float,
    val y: Float,
    val isHijabFacelessNpc: Boolean = false,
    val hijabTint: Color = Color(0xFF2E9985),
    val outfitTint: Color = Color(0xFF4F7A9C),
    val greeting: String,
    val assignedTopicIds: List<String>
)

data class WorldObstacle(
    val x: Float,
    val y: Float,
    val width: Float,
    val height: Float,
    val kind: ObstacleKind,
    val label: String = ""
)

enum class ObstacleKind {
    HOUSE,
    SHOP_STALL,
    TREE,
    WATER,
    TOWER_WALL
}

data class RegionSpec(
    val grade: Int,
    val name: String,
    val shortTitle: String,
    val biomeGroundA: Color,
    val biomeGroundB: Color,
    val biomePath: Color,
    val biomeRoof: Color,
    val biomeAccent: Color,
    val biomeWater: Color,
    val bossName: String,
    val spawnX: Float,
    val spawnY: Float,
    val artifact: ArtifactInfo,
    val entities: List<WorldEntitySpec>,
    val obstacles: List<WorldObstacle>
)

object NusaCatalog {
    const val WORLD_WIDTH = 1600f
    const val WORLD_HEIGHT = 1040f
    const val PET_ADOPT_COST = 30
    const val PET_DUPLICATE_EXP = 15
    const val NPC_COOLDOWN_SECONDS = 45
    const val MONSTER_COOLDOWN_SECONDS = 30

    val hijabs: List<HijabOption> = listOf(
        HijabOption("teal", "Teal (Standar)", Color(0xFF2E9985), Color(0xFF1F7464), Color(0xFFFFF3D6), Color(0xFF3E6E63), 0),
        HijabOption("peach", "Peach Hangat", Color(0xFFF09D7E), Color(0xFFC9785B), Color(0xFFFFF7E8), Color(0xFF56748C), 20),
        HijabOption("lavender", "Lavender Lembut", Color(0xFF9B84C7), Color(0xFF725C9E), Color(0xFFFFF3DC), Color(0xFF4F6485), 25),
        HijabOption("sky", "Sky Cerah", Color(0xFF5BA7D6), Color(0xFF3A7EA8), Color(0xFFFFF8E6), Color(0xFF47697D), 25),
        HijabOption("rose", "Rose Manis", Color(0xFFDE7A92), Color(0xFFB3546B), Color(0xFFFFF2E6), Color(0xFF5A5D7A), 30)
    )

    fun hijabById(id: String): HijabOption = hijabs.firstOrNull { it.id == id } ?: hijabs.first()

    val accessories: List<AccessoryOption> = listOf(
        AccessoryOption("polos", "Polos", 0, "Tampilan sederhana dan rapi.", Color(0xFFD8C09E)),
        AccessoryOption("jepit_melati", "Jepit Melati", 15, "Bunga melati putih mungil di sisi hijab.", Color(0xFFFFFBF0)),
        AccessoryOption("pita_bintang", "Pita Bintang", 25, "Pita emas berkilau pembawa semangat.", Color(0xFFFFD063)),
        AccessoryOption("tas_petualang", "Tas Petualang", 35, "Tas kulit Nusantara penyimpan buku hitung.", Color(0xFF9C6639)),
        AccessoryOption("lencana_pelaut", "Lencana Pelaut", 40, "Pin kompas biru berkilau di dada.", Color(0xFF4F98C7)),
        AccessoryOption("bros_zamrud", "Bros Zamrud", 50, "Bros permata zamrud kehormatan peneliti.", Color(0xFF2E9985))
    )

    fun accessoryById(id: String): AccessoryOption = accessories.firstOrNull { it.id == id } ?: accessories.first()

    val pets: List<PetOption> = listOf(
        PetOption(
            id = "kucing_oren",
            kind = PetKind.KUCING_OREN,
            name = "Kucing Oren",
            category = "Hewan Jinak",
            abilityText = "+2 Koin Ilmu tiap sesi selesai",
            bonusCoinsPerSession = 2,
            primaryColor = Color(0xFFEA933E),
            secondaryColor = Color(0xFFFFE5C2)
        ),
        PetOption(
            id = "kelinci_putih",
            kind = PetKind.KELINCI_PUTIH,
            name = "Kelinci Putih",
            category = "Hewan Jinak",
            abilityText = "+10 detik target waktu santai (SCT)",
            bonusSctSeconds = 10f,
            primaryColor = Color(0xFFFFFBF5),
            secondaryColor = Color(0xFFF3B5C4)
        ),
        PetOption(
            id = "burung_hantu",
            kind = PetKind.BURUNG_HANTU,
            name = "Burung Hantu Kecil",
            category = "Hewan Jinak",
            abilityText = "Bantuan gambar CPA muncul lebih cepat (1× salah)",
            cpaWrongThreshold = 1,
            primaryColor = Color(0xFF9B7454),
            secondaryColor = Color(0xFFF5DFC0)
        ),
        PetOption(
            id = "unicorn_mini",
            kind = PetKind.UNICORN_MINI,
            name = "Unicorn Mini",
            category = "Hewan Fiktif",
            abilityText = "+5 EXP tiap sesi & Intip CPA Gratis 1×/sesi",
            bonusExpPerSession = 5,
            freeCpaPeeksPerSession = 1,
            primaryColor = Color(0xFFFBF7FF),
            secondaryColor = Color(0xFFB394E3)
        ),
        PetOption(
            id = "phoenix_cilik",
            kind = PetKind.PHOENIX_CILIK,
            name = "Phoenix Cilik",
            category = "Hewan Fiktif",
            abilityText = "Api Semangat: +5 EXP & +3 Koin Ilmu tiap sesi",
            bonusExpPerSession = 5,
            bonusCoinsPerSession = 3,
            primaryColor = Color(0xFFE86A42),
            secondaryColor = Color(0xFFFFD063)
        ),
        PetOption(
            id = "naga_hijau",
            kind = PetKind.NAGA_HIJAU,
            name = "Naga Hijau Imut",
            category = "Hewan Fiktif",
            abilityText = "Penjaga Angka: +8 EXP & +4 Koin Ilmu tiap sesi",
            bonusExpPerSession = 8,
            bonusCoinsPerSession = 4,
            primaryColor = Color(0xFF53A867),
            secondaryColor = Color(0xFFFFD76B)
        )
    )

    fun petById(id: String): PetOption? = pets.firstOrNull { it.id == id }

    // All 26 exact Kurikulum Merdeka topics
    val topics: List<TopicSpec> = listOf(
        // Kelas 1 (5)
        TopicSpec("K1_ADD_1_10", 1, "Penjumlahan 1–10", 10f),
        TopicSpec("K1_ADD_TEN_FRAME", 1, "Penjumlahan Ten-Frame (s.d. 20)", 12f),
        TopicSpec("K1_SUB_1_10", 1, "Pengurangan 1–10", 11f),
        TopicSpec("K1_SUB_20", 1, "Pengurangan s.d. 20", 13f),
        TopicSpec("K1_SAKAMOTO_1", 1, "Boss Sakamoto: Bagian–Keseluruhan", 22f, isSakamotoBoss = true),
        // Kelas 2 (5)
        TopicSpec("K2_ADD_NO_CARRY", 2, "Tambah Bersusun Tanpa Simpan", 12f),
        TopicSpec("K2_ADD_CARRY", 2, "Tambah Bersusun Menyimpan", 14f),
        TopicSpec("K2_SUB_BORROW", 2, "Kurang Bersusun Meminjam", 15f),
        TopicSpec("K2_MUL_2_5_10", 2, "Perkalian Dasar 2, 5, 10", 11f),
        TopicSpec("K2_SAKAMOTO_2", 2, "Boss Sakamoto: Perbandingan Selisih", 24f, isSakamotoBoss = true),
        // Kelas 3 (4)
        TopicSpec("K3_MUL_6_9", 3, "Perkalian 6–9", 12f),
        TopicSpec("K3_DIV_BASIC", 3, "Pembagian Dasar", 12f),
        TopicSpec("K3_FRAC_INTRO", 3, "Pengenalan Pecahan", 14f),
        TopicSpec("K3_SAKAMOTO_3", 3, "Boss Sakamoto: Unit Bersegmen", 25f, isSakamotoBoss = true),
        // Kelas 4 (4)
        TopicSpec("K4_MUL_2X2", 4, "Perkalian 2 Digit × 1–2 Digit", 16f),
        TopicSpec("K4_MIXED_OPS", 4, "Operasi Hitung Campuran", 15f),
        TopicSpec("K4_FRAC_EQUIV", 4, "Pecahan Senilai", 15f),
        TopicSpec("K4_SAKAMOTO_4", 4, "Boss Sakamoto: Soal 2-Langkah", 26f, isSakamotoBoss = true),
        // Kelas 5 (4)
        TopicSpec("K5_FRAC_MIX", 5, "Operasi Pecahan & Campuran", 17f),
        TopicSpec("K5_PERCENT_BASIC", 5, "Persentase Dasar", 15f),
        TopicSpec("K5_RATIO_SCALE", 5, "Rasio & Skala", 17f),
        TopicSpec("K5_SAKAMOTO_5", 5, "Boss Sakamoto: Bar-of-Remainder", 28f, isSakamotoBoss = true),
        // Kelas 6 (4)
        TopicSpec("K6_INTEGER_OPS", 6, "Operasi Bilangan Bulat", 15f),
        TopicSpec("K6_MIXED_PERCENT", 6, "Persen & Diskon Campuran", 18f),
        TopicSpec("K6_PRE_ALGEBRA", 6, "Pra-Aljabar & Neraca", 18f),
        TopicSpec("K6_SAKAMOTO_6", 6, "Boss Sakamoto: Transfer Before–After", 30f, isSakamotoBoss = true)
    )

    fun topicById(id: String): TopicSpec = topics.firstOrNull { it.id == id } ?: topics.first()

    val artifacts: List<ArtifactInfo> = listOf(
        ArtifactInfo(
            id = "lumbung_padi",
            grade = 1,
            name = "Lumbung Padi Kebun",
            regionName = "Desa Kebun Satuan",
            mathFact = "Petani mengelompokkan ikatan padi per 10 ikat (sepuluhan) agar cepat dihitung tanpa keliru—sama seperti konsep Ten-Frame!",
            culturalNote = "Lumbung tradisional Nusantara menjaga ketahanan pangan desa dari musim ke musim.",
            accentColor = Color(0xFF6BA660)
        ),
        ArtifactInfo(
            id = "timbangan_dacin",
            grade = 2,
            name = "Timbangan Dacin Pasar",
            regionName = "Pasar Pagi Puluhan",
            mathFact = "Dacin menggunakan geseran anak timbangan puluhan dan satuan untuk menyeimbangkan berat beras atau gula secara teliti.",
            culturalNote = "Timbangan gantung tradisional yang akrab di pasar pagi seluruh Nusantara.",
            accentColor = Color(0xFFE09938)
        ),
        ArtifactInfo(
            id = "kompas_pelaut",
            grade = 3,
            name = "Kompas Pelaut Nusantara",
            regionName = "Pelabuhan Perkalian",
            mathFact = "Pelaut Nusantara menghitung jarak pelayaran dengan perkalian kecepatan angin × jam berlayar dan membagi 360° arah mata angin.",
            culturalNote = "Warisan kejayaan maritim kapal Pinisi yang berlayar melintasi samudra.",
            accentColor = Color(0xFF4F98C7)
        ),
        ArtifactInfo(
            id = "kincir_subak",
            grade = 4,
            name = "Kincir Air Subak",
            regionName = "Lembah Pecahan & Ukur",
            mathFact = "Sistem irigasi Subak membagi aliran air ke petak sawah memakai prinsip pecahan senilai agar tiap petani menerima bagian adil.",
            culturalNote = "Sistem pengairan gotong-royong warisan dunia dari Bali yang penuh harmoni.",
            accentColor = Color(0xFF2E9985)
        ),
        ArtifactInfo(
            id = "jam_matahari",
            grade = 5,
            name = "Jam Matahari Majapahit",
            regionName = "Menara Rasio & Desimal",
            mathFact = "Panjang bayangan tongkat dibanding tinggi tongkat membentuk rasio sudut matahari yang presisi untuk membaca waktu.",
            culturalNote = "Bukti kecerdasan astronomi dan geometri Nusantara di masa lampau.",
            accentColor = Color(0xFF8C74B8)
        ),
        ArtifactInfo(
            id = "batu_candi",
            grade = 6,
            name = "Batu Kunci Candi Logika",
            regionName = "Benteng Puncak Logika",
            mathFact = "Batu candi disusun saling mengunci dengan simetri, perbandingan proporsi, dan keseimbangan beban seperti persamaan neraca pra-aljabar.",
            culturalNote = "Teknik susun batu tanpa semen yang tahan gempa selama berabad-abad.",
            accentColor = Color(0xFF3A5A80)
        )
    )

    // 6 genuinely distinct geographic obstacle layouts per Nusantara region
    private fun grade1Obstacles(): List<WorldObstacle> = listOf(
        WorldObstacle(140f, 125f, 210f, 145f, ObstacleKind.HOUSE, "Joglo Desa"),
        WorldObstacle(1240f, 125f, 210f, 145f, ObstacleKind.SHOP_STALL, "Lumbung Padi"),
        WorldObstacle(140f, 745f, 240f, 145f, ObstacleKind.WATER, "Kolam Teratai"),
        WorldObstacle(445f, 140f, 86f, 86f, ObstacleKind.TREE, "Pohon Apel Barat"),
        WorldObstacle(1065f, 140f, 86f, 86f, ObstacleKind.TREE, "Pohon Apel Timur"),
        WorldObstacle(1345f, 765f, 92f, 92f, ObstacleKind.TREE, "Kebun Timur")
    )

    private fun grade2Obstacles(): List<WorldObstacle> = listOf(
        WorldObstacle(155f, 115f, 205f, 140f, ObstacleKind.HOUSE, "Gerbang Kios Barat"),
        WorldObstacle(665f, 115f, 220f, 140f, ObstacleKind.SHOP_STALL, "Kios Kue Tengah"),
        WorldObstacle(1160f, 115f, 215f, 140f, ObstacleKind.SHOP_STALL, "Kios Rempah Timur"),
        WorldObstacle(155f, 765f, 235f, 135f, ObstacleKind.WATER, "Kolam Pasar"),
        WorldObstacle(485f, 340f, 80f, 80f, ObstacleKind.TREE, "Lampion Pot Barat"),
        WorldObstacle(1015f, 340f, 80f, 80f, ObstacleKind.TREE, "Lampion Pot Timur"),
        WorldObstacle(660f, 780f, 215f, 130f, ObstacleKind.SHOP_STALL, "Lapak Buah Selatan")
    )

    private fun grade3Obstacles(): List<WorldObstacle> = listOf(
        WorldObstacle(105f, 80f, 215f, 150f, ObstacleKind.HOUSE, "Mercusuar"),
        WorldObstacle(1260f, 80f, 220f, 150f, ObstacleKind.SHOP_STALL, "Gudang Kargo"),
        WorldObstacle(420f, 88f, 82f, 82f, ObstacleKind.TREE, "Kelapa Barat"),
        WorldObstacle(1095f, 88f, 82f, 82f, ObstacleKind.TREE, "Kelapa Timur"),
        WorldObstacle(405f, 470f, 285f, 440f, ObstacleKind.WATER, "Dermaga Pinisi Barat"),
        WorldObstacle(910f, 470f, 280f, 440f, ObstacleKind.WATER, "Dermaga Pinisi Timur")
    )

    private fun grade4Obstacles(): List<WorldObstacle> = listOf(
        WorldObstacle(765f, 55f, 100f, 195f, ObstacleKind.WATER, "Sungai Subak Utara"),
        WorldObstacle(765f, 420f, 100f, 225f, ObstacleKind.WATER, "Sungai Subak Tengah"),
        WorldObstacle(765f, 815f, 100f, 165f, ObstacleKind.WATER, "Sungai Subak Selatan"),
        WorldObstacle(420f, 110f, 210f, 140f, ObstacleKind.HOUSE, "Rumah Panggung"),
        WorldObstacle(945f, 110f, 210f, 145f, ObstacleKind.SHOP_STALL, "Kincir Air Subak"),
        WorldObstacle(470f, 795f, 86f, 86f, ObstacleKind.TREE, "Cemara Barat"),
        WorldObstacle(1360f, 455f, 86f, 86f, ObstacleKind.TREE, "Cemara Timur")
    )

    private fun grade5Obstacles(): List<WorldObstacle> = listOf(
        WorldObstacle(130f, 110f, 215f, 145f, ObstacleKind.HOUSE, "Kubah Observatorium"),
        WorldObstacle(135f, 750f, 235f, 145f, ObstacleKind.WATER, "Kolam Cermin Bintang"),
        WorldObstacle(1240f, 750f, 220f, 145f, ObstacleKind.SHOP_STALL, "Paviliun Peta Langit"),
        WorldObstacle(685f, 80f, 230f, 95f, ObstacleKind.TOWER_WALL, "Pilar Marmer Utara"),
        WorldObstacle(530f, 290f, 76f, 76f, ObstacleKind.TREE, "Kristal Barat Laut"),
        WorldObstacle(995f, 290f, 76f, 76f, ObstacleKind.TREE, "Kristal Timur Laut"),
        WorldObstacle(530f, 670f, 76f, 76f, ObstacleKind.TREE, "Kristal Barat Daya"),
        WorldObstacle(995f, 670f, 76f, 76f, ObstacleKind.TREE, "Kristal Timur Daya")
    )

    private fun grade6Obstacles(): List<WorldObstacle> = listOf(
        WorldObstacle(130f, 105f, 200f, 130f, ObstacleKind.HOUSE, "Menara Benteng Barat"),
        WorldObstacle(1270f, 105f, 200f, 130f, ObstacleKind.SHOP_STALL, "Menara Panji Timur"),
        WorldObstacle(505f, 240f, 82f, 175f, ObstacleKind.TOWER_WALL, "Dinding Awan Kiri Atas"),
        WorldObstacle(505f, 625f, 82f, 185f, ObstacleKind.TOWER_WALL, "Dinding Awan Kiri Bawah"),
        WorldObstacle(1015f, 240f, 82f, 175f, ObstacleKind.TOWER_WALL, "Dinding Awan Kanan Atas"),
        WorldObstacle(1015f, 625f, 82f, 185f, ObstacleKind.TOWER_WALL, "Dinding Awan Kanan Bawah"),
        WorldObstacle(1240f, 775f, 225f, 130f, ObstacleKind.WATER, "Air Mancur Langit"),
        WorldObstacle(165f, 795f, 84f, 84f, ObstacleKind.TREE, "Pilar Emas Barat Daya")
    )

    val regions: List<RegionSpec> = listOf(
        // KELAS 1: Simpang Y Desa & Kebun Buah (Spawn Selatan -> Boss Utara, Portal Timur)
        RegionSpec(
            grade = 1,
            name = "Desa Kebun Satuan",
            shortTitle = "Kelas 1 • Desa Kebun",
            biomeGroundA = Color(0xFFA9D47E),
            biomeGroundB = Color(0xFF9BC971),
            biomePath = Color(0xFFEAD4A8),
            biomeRoof = Color(0xFFD66A4A),
            biomeAccent = Color(0xFF5FA366),
            biomeWater = Color(0xFF7BC4E2),
            bossName = "Roh Penjaga Kebun",
            spawnX = 800f,
            spawnY = 770f,
            artifact = artifacts[0],
            obstacles = grade1Obstacles(),
            entities = listOf(
                WorldEntitySpec("k1_npc1", "Pak Tani", "NPC Quest", WorldEntityKind.NPC_QUEST, 365f, 365f, false, Color(0xFF8C5B38), Color(0xFF6B8E4E), "Halo Syaafi! Yuk bantu Pak Tani menghitung panen apel dan jagung kebun!", listOf("K1_ADD_1_10", "K1_ADD_TEN_FRAME")),
                WorldEntitySpec("k1_npc2", "Bu Ani", "NPC Quest", WorldEntityKind.NPC_QUEST, 1225f, 365f, true, Color(0xFFF09D7E), Color(0xFF5E8A75), "Assalamualaikum Syaafi! Mari berlatih pengurangan seru di kebun bersama Bu Ani.", listOf("K1_SUB_1_10", "K1_SUB_20")),
                WorldEntitySpec("k1_m1", "Monster Kabut Biji", "Monster Kabut", WorldEntityKind.MONSTER_KABUT, 600f, 645f, false, Color(0xFF6BA660), Color(0xFF6BA660), "Brrr! Aku Kabut Biji! Selesaikan penjumlahan cepat untuk menjernihkanku!", listOf("K1_ADD_1_10")),
                WorldEntitySpec("k1_m2", "Monster Kabut Sepuluh", "Monster Kabut", WorldEntityKind.MONSTER_KABUT, 990f, 760f, false, Color(0xFF559B78), Color(0xFF559B78), "Hihi! Coba taklukkan teka-teki Ten-Frame milikku!", listOf("K1_ADD_TEN_FRAME")),
                WorldEntitySpec("k1_m3", "Monster Kabut Daun", "Monster Kabut", WorldEntityKind.MONSTER_KABUT, 1195f, 700f, false, Color(0xFF7BA64E), Color(0xFF7BA64E), "Wussh! Ayo hitung sisa daun dengan pengurangan teliti!", listOf("K1_SUB_1_10", "K1_SUB_20")),
                WorldEntitySpec("k1_boss", "Roh Penjaga Kebun", "Boss Wilayah", WorldEntityKind.BOSS_SAKAMOTO, 800f, 200f, false, Color(0xFF3E8C54), Color(0xFFFFD063), "Selamat datang, Syaafi! Tunjukkan nalar diagram Sakamoto-mu untuk meraih Lumbung Padi Kebun!", listOf("K1_SAKAMOTO_1")),
                WorldEntitySpec("k1_play", "Taman Bermain", "Jeda Bermain", WorldEntityKind.PLAY_BREAK, 335f, 555f, false, Color(0xFFE06D53), Color(0xFFFFD063), "Capek melawan Monster Kabut? Yuk istirahat sejenak bermain bersama Pet, menangkap kupu-kupu, atau menyiram bunga!", emptyList()),
                WorldEntitySpec("k1_portal", "Portal Kelas 2", "Portal Pindah Level", WorldEntityKind.PORTAL, 1370f, 545f, false, Color(0xFF5BA7D6), Color(0xFFFFD063), "Gerbang menuju Kelas 2! Kalahkan Boss Roh Penjaga Kebun (min. ★2) untuk menyalakan portal ini.", emptyList())
            )
        ),
        // KELAS 2: Bulevar Pasar Pagi Memanjang Barat -> Timur (Spawn Barat -> Boss Timur, Portal Tenggara)
        RegionSpec(
            grade = 2,
            name = "Pasar Pagi Puluhan",
            shortTitle = "Kelas 2 • Pasar Pagi",
            biomeGroundA = Color(0xFFD9D08C),
            biomeGroundB = Color(0xFFCCC27E),
            biomePath = Color(0xFFE7C89A),
            biomeRoof = Color(0xFFE08C3E),
            biomeAccent = Color(0xFFE09938),
            biomeWater = Color(0xFF7EC2D9),
            bossName = "Golem Tepung",
            spawnX = 205f,
            spawnY = 520f,
            artifact = artifacts[1],
            obstacles = grade2Obstacles(),
            entities = listOf(
                WorldEntitySpec("k2_npc1", "Bu Sari", "NPC Quest", WorldEntityKind.NPC_QUEST, 490f, 215f, true, Color(0xFF9B84C7), Color(0xFF786299), "Pagi Syaafi! Ayo bantu Bu Sari menghitung kue lapis puluhan dan satuan di kios!", listOf("K2_ADD_NO_CARRY", "K2_ADD_CARRY")),
                WorldEntitySpec("k2_npc2", "Pak Pedagang", "NPC Quest", WorldEntityKind.NPC_QUEST, 1035f, 815f, false, Color(0xFF9C6942), Color(0xFF4F7A9C), "Halo petualang! Latih kurang meminjam dan perkalian 2, 5, 10 di lapakku yuk!", listOf("K2_SUB_BORROW", "K2_MUL_2_5_10")),
                WorldEntitySpec("k2_m1", "Monster Kabut Koin", "Monster Kabut", WorldEntityKind.MONSTER_KABUT, 775f, 525f, false, Color(0xFFD9953B), Color(0xFFD9953B), "Kling! Penjumlahan bersusun menunggu untuk dipecahkan!", listOf("K2_ADD_NO_CARRY", "K2_ADD_CARRY")),
                WorldEntitySpec("k2_m2", "Monster Kabut Gula", "Monster Kabut", WorldEntityKind.MONSTER_KABUT, 1080f, 670f, false, Color(0xFFCC7847), Color(0xFFCC7847), "Ayo uji ketelitian pengurangan meminjam bersamaku!", listOf("K2_SUB_BORROW")),
                WorldEntitySpec("k2_m3", "Monster Kabut Keranjang", "Monster Kabut", WorldEntityKind.MONSTER_KABUT, 505f, 720f, false, Color(0xFFB58C3E), Color(0xFFB58C3E), "Perkalian 2, 5, dan 10 cepat! Siap melawanku?", listOf("K2_MUL_2_5_10")),
                WorldEntitySpec("k2_boss", "Golem Tepung", "Boss Wilayah", WorldEntityKind.BOSS_SAKAMOTO, 1365f, 520f, false, Color(0xFFD49A57), Color(0xFFFFF1CE), "Aku Golem Tepung! Gunakan diagram perbandingan Sakamoto untuk merebut Timbangan Dacin Pasar!", listOf("K2_SAKAMOTO_2")),
                WorldEntitySpec("k2_play", "Taman Bermain", "Jeda Bermain", WorldEntityKind.PLAY_BREAK, 275f, 675f, false, Color(0xFFE06D53), Color(0xFFFFD063), "Waktunya jeda santai di Pasar Pagi! Main bareng Pet, tangkap kupu-kupu, atau rawat taman bunga!", emptyList()),
                WorldEntitySpec("k2_portal", "Portal Kelas 3", "Portal Pindah Level", WorldEntityKind.PORTAL, 1360f, 835f, false, Color(0xFF5BA7D6), Color(0xFFFFD063), "Gerbang menuju Kelas 3! Kalahkan Boss Golem Tepung (min. ★2) untuk membuka wilayah berikutnya, atau kembali ke wilayah terbuka.", emptyList())
            )
        ),
        // KELAS 3: Tepi Pantai Utara & 3 Dermaga Kayu Menjorok ke Laut (Spawn Utara -> Boss Ujung Dermaga Tengah, Portal Dermaga Barat Daya)
        RegionSpec(
            grade = 3,
            name = "Pelabuhan Perkalian",
            shortTitle = "Kelas 3 • Pelabuhan",
            biomeGroundA = Color(0xFF9ACCB8),
            biomeGroundB = Color(0xFF8BBFA9),
            biomePath = Color(0xFFDDC79D),
            biomeRoof = Color(0xFF4F8BB8),
            biomeAccent = Color(0xFF4F98C7),
            biomeWater = Color(0xFF5CAAD4),
            bossName = "Gurita Angka",
            spawnX = 800f,
            spawnY = 260f,
            artifact = artifacts[2],
            obstacles = grade3Obstacles(),
            entities = listOf(
                WorldEntitySpec("k3_npc1", "Kapten Bagas", "NPC Quest", WorldEntityKind.NPC_QUEST, 1140f, 295f, false, Color(0xFF334B6E), Color(0xFF3E6C94), "Ahoy Syaafi! Susun muatan kapal dengan perkalian 6–9 dan pembagian dasar!", listOf("K3_MUL_6_9", "K3_DIV_BASIC")),
                WorldEntitySpec("k3_npc2", "Kelasi Laut", "NPC Quest", WorldEntityKind.NPC_QUEST, 460f, 295f, false, Color(0xFF4F98C7), Color(0xFF2E7896), "Angin laut sejuk! Yuk kenali pecahan sederhana dari layar kapal kita!", listOf("K3_FRAC_INTRO", "K3_DIV_BASIC")),
                WorldEntitySpec("k3_m1", "Monster Kabut Ombak", "Monster Kabut", WorldEntityKind.MONSTER_KABUT, 295f, 555f, false, Color(0xFF4A94BF), Color(0xFF4A94BF), "Byur! Tunjukkan kelancaran tabel perkalian 6–9 milikmu!", listOf("K3_MUL_6_9")),
                WorldEntitySpec("k3_m2", "Monster Kabut Karang", "Monster Kabut", WorldEntityKind.MONSTER_KABUT, 1305f, 815f, false, Color(0xFF3A8A8F), Color(0xFF3A8A8F), "Bagi rata peti harta dengan pembagian dasar!", listOf("K3_DIV_BASIC")),
                WorldEntitySpec("k3_m3", "Monster Kabut Buih", "Monster Kabut", WorldEntityKind.MONSTER_KABUT, 1305f, 555f, false, Color(0xFF5FA8A8), Color(0xFF5FA8A8), "Tebak nilai bagian pecahan untuk membubarkan kabutku!", listOf("K3_FRAC_INTRO")),
                WorldEntitySpec("k3_boss", "Gurita Angka", "Boss Wilayah", WorldEntityKind.BOSS_SAKAMOTO, 800f, 835f, false, Color(0xFF3C6E9C), Color(0xFFFFD063), "Aku Gurita Angka! Pecahkan diagram unit bersegmen Sakamoto demi Kompas Pelaut Nusantara!", listOf("K3_SAKAMOTO_3")),
                WorldEntitySpec("k3_play", "Taman Bermain", "Jeda Bermain", WorldEntityKind.PLAY_BREAK, 800f, 520f, false, Color(0xFFE06D53), Color(0xFFFFD063), "Angin pelabuhan sejuk sekali! Istirahat sejenak dari petualangan di Taman Bermain Santai!", emptyList()),
                WorldEntitySpec("k3_portal", "Portal Kelas 4", "Portal Pindah Level", WorldEntityKind.PORTAL, 295f, 835f, false, Color(0xFF5BA7D6), Color(0xFFFFD063), "Gerbang menuju Kelas 4! Kalahkan Boss Gurita Angka (min. ★2) untuk membuka wilayah berikutnya, atau jelajahi wilayah terbuka.", emptyList())
            )
        ),
        // KELAS 4: Sungai Subak Vertikal & 2 Jembatan Batu (Spawn Barat -> Boss Tebing Timur Laut, Portal Barat Daya)
        RegionSpec(
            grade = 4,
            name = "Lembah Pecahan & Ukur",
            shortTitle = "Kelas 4 • Lembah Ukur",
            biomeGroundA = Color(0xFF8BC799),
            biomeGroundB = Color(0xFF7CB88B),
            biomePath = Color(0xFFE0CCA2),
            biomeRoof = Color(0xFF2E9985),
            biomeAccent = Color(0xFF2E9985),
            biomeWater = Color(0xFF6BC7C2),
            bossName = "Golem Batu Ukur",
            spawnX = 225f,
            spawnY = 520f,
            artifact = artifacts[3],
            obstacles = grade4Obstacles(),
            entities = listOf(
                WorldEntitySpec("k4_npc1", "Kak Rani", "NPC Quest", WorldEntityKind.NPC_QUEST, 245f, 220f, true, Color(0xFF5BA7D6), Color(0xFF2E8575), "Halo Syaafi! Yuk kuasai perkalian 2 digit dan operasi hitung campuran bersama Kak Rani!", listOf("K4_MUL_2X2", "K4_MIXED_OPS")),
                WorldEntitySpec("k4_npc2", "Penjaga Kincir", "NPC Quest", WorldEntityKind.NPC_QUEST, 1070f, 830f, false, Color(0xFF7D5A44), Color(0xFF4D8066), "Air Subak mengalir tenang! Mari menyamakan pecahan senilai bersama!", listOf("K4_FRAC_EQUIV", "K4_MIXED_OPS")),
                WorldEntitySpec("k4_m1", "Monster Kabut Batu", "Monster Kabut", WorldEntityKind.MONSTER_KABUT, 575f, 340f, false, Color(0xFF3E8F7B), Color(0xFF3E8F7B), "Tantangan perkalian 2 digit siap menghadang di jembatan utara!", listOf("K4_MUL_2X2")),
                WorldEntitySpec("k4_m2", "Monster Kabut Lumut", "Monster Kabut", WorldEntityKind.MONSTER_KABUT, 1115f, 520f, false, Color(0xFF4A9C6B), Color(0xFF4A9C6B), "Ingat urutan kurung, kali/bagi, lalu tambah/kurang!", listOf("K4_MIXED_OPS")),
                WorldEntitySpec("k4_m3", "Monster Kabut Embun", "Monster Kabut", WorldEntityKind.MONSTER_KABUT, 1345f, 790f, false, Color(0xFF3B8FA3), Color(0xFF3B8FA3), "Temukan pecahan senilai yang tepat untuk mengalahkanku!", listOf("K4_FRAC_EQUIV")),
                WorldEntitySpec("k4_boss", "Golem Batu Ukur", "Boss Wilayah", WorldEntityKind.BOSS_SAKAMOTO, 1355f, 225f, false, Color(0xFF2C7A6B), Color(0xFFFFD063), "Aku Golem Batu Ukur! Selesaikan soal 2-langkah Sakamoto untuk membuka Kincir Air Subak!", listOf("K4_SAKAMOTO_4")),
                WorldEntitySpec("k4_play", "Taman Bermain", "Jeda Bermain", WorldEntityKind.PLAY_BREAK, 515f, 520f, false, Color(0xFFE06D53), Color(0xFFFFD063), "Yuk segarkan pikiran di Taman Bermain Lembah! Main bersama Pet atau siram bunga Nusantara!", emptyList()),
                WorldEntitySpec("k4_portal", "Portal Kelas 5", "Portal Pindah Level", WorldEntityKind.PORTAL, 245f, 835f, false, Color(0xFF5BA7D6), Color(0xFFFFD063), "Gerbang menuju Kelas 5! Kalahkan Boss Golem Batu Ukur (min. ★2) untuk membuka wilayah berikutnya, atau pilih wilayah terbuka.", emptyList())
            )
        ),
        // KELAS 5: Plaza Cincin Orbit Observatorium (Spawn Cincin Selatan -> Boss Altar Pusat, Portal Balkon Timur Laut)
        RegionSpec(
            grade = 5,
            name = "Menara Rasio & Desimal",
            shortTitle = "Kelas 5 • Menara Rasio",
            biomeGroundA = Color(0xFFA7A0C9),
            biomeGroundB = Color(0xFF9891BC),
            biomePath = Color(0xFFE6D9BE),
            biomeRoof = Color(0xFF7B63A8),
            biomeAccent = Color(0xFF8C74B8),
            biomeWater = Color(0xFF7A94C7),
            bossName = "Jam Raksasa",
            spawnX = 800f,
            spawnY = 855f,
            artifact = artifacts[4],
            obstacles = grade5Obstacles(),
            entities = listOf(
                WorldEntitySpec("k5_npc1", "Prof. Tara", "NPC Quest", WorldEntityKind.NPC_QUEST, 485f, 195f, true, Color(0xFFDE7A92), Color(0xFF5C4E85), "Selamat datang di observatorium, Syaafi! Ayo teliti pecahan campuran dan persentase dasar!", listOf("K5_FRAC_MIX", "K5_PERCENT_BASIC")),
                WorldEntitySpec("k5_npc2", "Asisten Bintang", "NPC Quest", WorldEntityKind.NPC_QUEST, 1115f, 840f, false, Color(0xFF5E6F9E), Color(0xFF475782), "Lihat peta langit! Mari memecahkan rasio dan skala bintang!", listOf("K5_RATIO_SCALE", "K5_PERCENT_BASIC")),
                WorldEntitySpec("k5_m1", "Monster Kabut Pecahan", "Monster Kabut", WorldEntityKind.MONSTER_KABUT, 315f, 520f, false, Color(0xFF7A65AD), Color(0xFF7A65AD), "Pecahan campuran menunggu analisis tajammu di cincin barat!", listOf("K5_FRAC_MIX")),
                WorldEntitySpec("k5_m2", "Monster Kabut Persen", "Monster Kabut", WorldEntityKind.MONSTER_KABUT, 800f, 255f, false, Color(0xFF8E68A6), Color(0xFF8E68A6), "Berapa persen dari seratus? Ayo hitung cepat!", listOf("K5_PERCENT_BASIC")),
                WorldEntitySpec("k5_m3", "Monster Kabut Skala", "Monster Kabut", WorldEntityKind.MONSTER_KABUT, 1285f, 520f, false, Color(0xFF5D76AD), Color(0xFF5D76AD), "Rasio dan skala menara siap diuji di sisi timur!", listOf("K5_RATIO_SCALE")),
                WorldEntitySpec("k5_boss", "Jam Raksasa", "Boss Wilayah", WorldEntityKind.BOSS_SAKAMOTO, 800f, 520f, false, Color(0xFF665196), Color(0xFFFFD063), "Tik-tok! Aku Jam Raksasa di pusat orbit! Pecahkan Bar-of-Remainder Sakamoto demi Jam Matahari Majapahit!", listOf("K5_SAKAMOTO_5")),
                WorldEntitySpec("k5_play", "Taman Bermain", "Jeda Bermain", WorldEntityKind.PLAY_BREAK, 495f, 845f, false, Color(0xFFE06D53), Color(0xFFFFD063), "Istirahat seru di Taman Bermain Menara! Ajak Pet bermain agar siap menantang Jam Raksasa!", emptyList()),
                WorldEntitySpec("k5_portal", "Portal Kelas 6", "Portal Pindah Level", WorldEntityKind.PORTAL, 1345f, 210f, false, Color(0xFF5BA7D6), Color(0xFFFFD063), "Gerbang menuju Kelas 6! Kalahkan Boss Jam Raksasa (min. ★2) untuk membuka puncak terakhir, atau pilih wilayah terbuka.", emptyList())
            )
        ),
        // KELAS 6: 3 Pelataran Langit Berundak Timur -> Barat (Spawn Gerbang Timur -> Boss Tahta Barat, Portal Mahkota Utara)
        RegionSpec(
            grade = 6,
            name = "Benteng Puncak Logika",
            shortTitle = "Kelas 6 • Puncak Logika",
            biomeGroundA = Color(0xFF8DA5C4),
            biomeGroundB = Color(0xFF7D96B8),
            biomePath = Color(0xFFE8D8B5),
            biomeRoof = Color(0xFF3B5A82),
            biomeAccent = Color(0xFF334B6E),
            biomeWater = Color(0xFF6488B8),
            bossName = "Naga Awan Logika",
            spawnX = 1375f,
            spawnY = 520f,
            artifact = artifacts[5],
            obstacles = grade6Obstacles(),
            entities = listOf(
                WorldEntitySpec("k6_npc1", "Ki Aksa", "NPC Quest", WorldEntityKind.NPC_QUEST, 1190f, 345f, false, Color(0xFF3B5A82), Color(0xFF4E627A), "Hebat sudah sampai puncak, Syaafi! Mari tempa nalar bilangan bulat dan diskon persen!", listOf("K6_INTEGER_OPS", "K6_MIXED_PERCENT")),
                WorldEntitySpec("k6_npc2", "Pustakawan Awan", "NPC Quest", WorldEntityKind.NPC_QUEST, 800f, 795f, false, Color(0xFF566E96), Color(0xFF3E4E6E), "Buku kuno pra-aljabar terbuka untukmu! Seimbangkan neraca logika!", listOf("K6_PRE_ALGEBRA", "K6_INTEGER_OPS")),
                WorldEntitySpec("k6_m1", "Monster Kabut Suhu", "Monster Kabut", WorldEntityKind.MONSTER_KABUT, 1195f, 685f, false, Color(0xFF476A96), Color(0xFF476A96), "Bilangan bulat positif dan negatif beradu! Fokus ya!", listOf("K6_INTEGER_OPS")),
                WorldEntitySpec("k6_m2", "Monster Kabut Diskon", "Monster Kabut", WorldEntityKind.MONSTER_KABUT, 800f, 520f, false, Color(0xFF586599), Color(0xFF586599), "Hitung harga setelah diskon dengan cermat di pelataran tengah!", listOf("K6_MIXED_PERCENT")),
                WorldEntitySpec("k6_m3", "Monster Kabut Neraca", "Monster Kabut", WorldEntityKind.MONSTER_KABUT, 365f, 320f, false, Color(0xFF3E728A), Color(0xFF3E728A), "Temukan nilai x pada neraca pra-aljabar sebelum menuju tahta!", listOf("K6_PRE_ALGEBRA")),
                WorldEntitySpec("k6_boss", "Naga Awan Logika", "Boss Wilayah", WorldEntityKind.BOSS_SAKAMOTO, 245f, 520f, false, Color(0xFF2D496E), Color(0xFFFFD063), "Aku Naga Awan Logika di Tahta Barat! Selesaikan Transfer Before–After Sakamoto untuk meraih Batu Kunci Candi Logika!", listOf("K6_SAKAMOTO_6")),
                WorldEntitySpec("k6_play", "Taman Bermain", "Jeda Bermain", WorldEntityKind.PLAY_BREAK, 365f, 765f, false, Color(0xFFE06D53), Color(0xFFFFD063), "Jeda sejenak di Taman Bermain Puncak Awan! Main santai bersama Pet dan bunga Nusantara!", emptyList()),
                WorldEntitySpec("k6_portal", "Portal Nusantara", "Portal Pindah Level", WorldEntityKind.PORTAL, 800f, 200f, false, Color(0xFF5BA7D6), Color(0xFFFFD063), "Gerbang Puncak Nusantara! Pilih wilayah kelas mana saja yang ingin kamu kunjungi kembali.", emptyList())
            )
        )
    )

    fun regionForGrade(grade: Int): RegionSpec =
        regions.firstOrNull { it.grade == grade } ?: regions.first()
}
