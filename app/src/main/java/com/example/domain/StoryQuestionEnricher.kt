package com.example.domain

import kotlin.random.Random

/**
 * Rich, Entity-Themed, Multi-Format Question Generator for Nusantara NPC Quests & Fog Monsters!
 *
 * Rotates 5 engaging challenge formats within every 5-question session so children
 * experience story problems, mystery missing-number puzzles, pattern detective chains,
 * comparison/strategy duels, and tactical Nusantara mini-missions rather than bare equations.
 */
object StoryQuestionEnricher {

    private data class EntityTheme(
        val speaker: String,
        val isMonster: Boolean,
        val itemPlural: String,
        val containerWord: String,
        val placeLabel: String,
        val actionVerb: String
    )

    private fun themeFor(entity: WorldEntitySpec?, grade: Int): EntityTheme {
        val isMon = entity?.kind == WorldEntityKind.MONSTER_KABUT
        val name = entity?.name ?: when (grade) {
            1 -> "Pak Tani"
            2 -> "Bu Sari"
            3 -> "Kapten Bagas"
            4 -> "Kak Rani"
            5 -> "Prof. Tara"
            else -> "Ki Aksa"
        }
        return when (entity?.id) {
            // Kelas 1
            "k1_npc1" -> EntityTheme(name, false, "apel kebun", "keranjang", "Desa Kebun", "memanen")
            "k1_npc2" -> EntityTheme(name, false, "bunga melati", "pot", "Taman Desa", "merangkai")
            "k1_m1" -> EntityTheme(name, true, "biji ajaib", "kantung kabut", "Ladang Padi", "menyembunyikan")
            "k1_m2" -> EntityTheme(name, true, "kristal sepuluh", "perisai", "Kebun Satuan", "mengumpulkan")
            "k1_m3" -> EntityTheme(name, true, "helai daun kabut", "ranting", "Batas Hutan", "menerbangkan")
            // Kelas 2
            "k2_npc1" -> EntityTheme(name, false, "kue lapis", "nampan", "Kios Pasar Pagi", "menyiapkan")
            "k2_npc2" -> EntityTheme(name, false, "jeruk manis", "keranjang pasar", "Lapak Puluhan", "menata")
            "k2_m1" -> EntityTheme(name, true, "koin kabut", "peti pasar", "Lorong Pasar", "menumpuk")
            "k2_m2" -> EntityTheme(name, true, "bungkus gula aren", "rak kayu", "Sudut Pasar", "mengambil")
            "k2_m3" -> EntityTheme(name, true, "roti kukus", "keranjang anyaman", "Halaman Pasar", "membawa")
            // Kelas 3
            "k3_npc1" -> EntityTheme(name, false, "ikan segar", "peti kapal", "Dermaga Pelabuhan", "memuat")
            "k3_npc2" -> EntityTheme(name, false, "kain layar", "gulungan", "Kapal Pinisi", "membentangkan")
            "k3_m1" -> EntityTheme(name, true, "mutiara ombak", "kerang raksasa", "Teluk Karang", "menjaga")
            "k3_m2" -> EntityTheme(name, true, "batu karang emas", "peti harta", "Terumbu Laut", "membagi")
            "k3_m3" -> EntityTheme(name, true, "potongan kue laut", "piring buih", "Pantai Buih", "memotong")
            // Kelas 4
            "k4_npc1" -> EntityTheme(name, false, "karung gabah", "lumbung Subak", "Lembah Subak", "menimbang")
            "k4_npc2" -> EntityTheme(name, false, "saluran irigasi", "petak sawah", "Kincir Air", "mengalirkan")
            "k4_m1" -> EntityTheme(name, true, "batu energi", "pilar lembah", "Tebing Batu", "menyusun")
            "k4_m2" -> EntityTheme(name, true, "benih lumut bercahaya", "cawan batu", "Jembatan Lumut", "meracik")
            "k4_m3" -> EntityTheme(name, true, "tetes embun murni", "botol kaca", "Kolam Embun", "menakar")
            // Kelas 5
            "k5_npc1" -> EntityTheme(name, false, "lensa bintang", "kotak observatorium", "Menara Bintang", "meneliti")
            "k5_npc2" -> EntityTheme(name, false, "peta rasi bintang", "lemari langit", "Kubah Observatorium", "mencatat")
            "k5_m1" -> EntityTheme(name, true, "serpih komet", "tabung cahaya", "Tangga Menara", "menggabungkan")
            "k5_m2" -> EntityTheme(name, true, "energi bintang", "lentera langit", "Balkon Menara", "menyerap")
            "k5_m3" -> EntityTheme(name, true, "bintang biru", "bingkai peta", "Ruang Skala", "menyejajarkan")
            // Kelas 6
            "k6_npc1" -> EntityTheme(name, false, "gulungan logika", "lemari candi", "Benteng Puncak", "memeriksa")
            "k6_npc2" -> EntityTheme(name, false, "buku kuno awan", "rak awan", "Perpustakaan Langit", "menyelaraskan")
            "k6_m1" -> EntityTheme(name, true, "derajat suhu awan", "termometer puncak", "Gerbang Angin", "mengubah")
            "k6_m2" -> EntityTheme(name, true, "jubah pusaka", "kios awan", "Pelataran Candi", "memberi diskon")
            "k6_m3" -> EntityTheme(name, true, "batu penyeimbang", "neraca kuno", "Altar Neraca", "menaruh")
            else -> when (grade) {
                1 -> EntityTheme(name, isMon, "buah mangga", "keranjang", "Desa Kebun", "mengumpulkan")
                2 -> EntityTheme(name, isMon, "kue tradisional", "kotak", "Pasar Pagi", "menyiapkan")
                3 -> EntityTheme(name, isMon, "mutiara laut", "peti", "Pelabuhan", "menyusun")
                4 -> EntityTheme(name, isMon, "ikat padi", "lumbung", "Lembah Subak", "mengukur")
                5 -> EntityTheme(name, isMon, "kristal bintang", "tabung", "Menara Bintang", "mengamati")
                else -> EntityTheme(name, isMon, "gulungan kuno", "ruang candi", "Benteng Puncak", "menganalisis")
            }
        }
    }

    /**
     * Generates an engaging, entity-personalized, style-rotated question for non-Boss topics.
     * Returns null for Boss Sakamoto topics so PedagogyEngine's 2-stage Sakamoto models stay primary.
     */
    fun generateThemedQuestion(
        topicId: String,
        entity: WorldEntitySpec?,
        styleSlot: Int,
        rng: Random
    ): MathQuestion? {
        if (topicId.contains("SAKAMOTO")) return null
        val grade = NusaCatalog.topicById(topicId).grade
        val t = themeFor(entity, grade)
        val slot = ((styleSlot % 5) + 5) % 5

        return when (topicId) {
            "K1_ADD_1_10" -> buildK1Add10(topicId, t, slot, rng)
            "K1_ADD_TEN_FRAME" -> buildK1AddTenFrame(topicId, t, slot, rng)
            "K1_SUB_1_10" -> buildK1Sub10(topicId, t, slot, rng)
            "K1_SUB_20" -> buildK1Sub20(topicId, t, slot, rng)
            "K2_ADD_NO_CARRY" -> buildK2Add(topicId, t, slot, rng, withCarry = false)
            "K2_ADD_CARRY" -> buildK2Add(topicId, t, slot, rng, withCarry = true)
            "K2_SUB_BORROW" -> buildK2SubBorrow(topicId, t, slot, rng)
            "K2_MUL_2_5_10" -> buildK2Mul2510(topicId, t, slot, rng)
            "K3_MUL_6_9" -> buildK3Mul69(topicId, t, slot, rng)
            "K3_DIV_BASIC" -> buildK3DivBasic(topicId, t, slot, rng)
            "K3_FRAC_INTRO" -> buildK3FracIntro(topicId, t, slot, rng)
            "K4_MUL_2X2" -> buildK4Mul2x2(topicId, t, slot, rng)
            "K4_MIXED_OPS" -> buildK4MixedOps(topicId, t, slot, rng)
            "K4_FRAC_EQUIV" -> buildK4FracEquiv(topicId, t, slot, rng)
            "K5_FRAC_MIX" -> buildK5FracMix(topicId, t, slot, rng)
            "K5_PERCENT_BASIC" -> buildK5PercentBasic(topicId, t, slot, rng)
            "K5_RATIO_SCALE" -> buildK5RatioScale(topicId, t, slot, rng)
            "K6_INTEGER_OPS" -> buildK6IntegerOps(topicId, t, slot, rng)
            "K6_MIXED_PERCENT" -> buildK6MixedPercent(topicId, t, slot, rng)
            "K6_PRE_ALGEBRA" -> buildK6PreAlgebra(topicId, t, slot, rng)
            else -> null
        }
    }

    // ==================== KELAS 1 ====================

    private fun buildK1Add10(topicId: String, t: EntityTheme, slot: Int, rng: Random): MathQuestion {
        val a = rng.nextInt(2, 7)
        val b = rng.nextInt(1, 10 - a + 1).coerceAtLeast(1)
        val sum = a + b
        return when (slot) {
            0 -> MathQuestion(
                topicId, 1,
                if (t.isMonster) "${t.speaker} melemparkan $a ${t.itemPlural}, lalu muncul $b ${t.itemPlural} lagi! Berapa semua ${t.itemPlural} untuk menangkisnya?"
                else "Di ${t.placeLabel}, ${t.speaker} sudah punya $a ${t.itemPlural}. Syaafi membantu menambahkan $b ${t.itemPlural} lagi. Berapa jumlah seluruhnya?",
                "💡 Gabungkan $a dan $b menjadi satu jumlah",
                intChoices(sum, rng, 2), sum.toString(),
                "$a ditambah $b sama dengan $sum ${t.itemPlural}.",
                CpaVisualSpec(CpaVisualKind.TEN_FRAME, "Bingkai Sepuluh (${t.speaker})", "Hitung $a bulatan hijau lalu tambah $b bulatan emas!", a, b, sum, 10),
                challengeTag = "📖 Cerita ${t.speaker}"
            )
            1 -> MathQuestion(
                topicId, 1,
                "🧩 ${t.speaker} menyembunyikan angka di balik kotak! Jika $a + □ = $sum, angka rahasia di kotak □ adalah...",
                "💡 Dari $a, butuh berapa lagi agar sampai ke $sum?",
                intChoices(b, rng, 1), b.toString(),
                "Karena $a + $b = $sum, maka angka di balik kotak □ adalah $b.",
                CpaVisualSpec(CpaVisualKind.TEN_FRAME, "Kotak Misteri Ten-Frame", "Sudah ada $a, lengkapi sampai $sum untuk menemukan $b!", a, b, sum, 10),
                challengeTag = "🧩 Angka Misteri"
            )
            2 -> {
                val step = rng.nextInt(1, 3)
                val start = rng.nextInt(1, 4)
                val n2 = start + step
                val n3 = n2 + step
                val ans = n3 + step
                MathQuestion(
                    topicId, 1,
                    "🔎 Jejak ${t.itemPlural} milik ${t.speaker} membentuk pola lompat: $start, $n2, $n3, □. Berapa angka berikutnya?",
                    "💡 Setiap langkah bertambah $step",
                    intChoices(ans, rng, 2), ans.toString(),
                    "Polanya selalu bertambah $step, jadi $n3 + $step = $ans.",
                    CpaVisualSpec(CpaVisualKind.TEN_FRAME, "Pola Lompat +$step", "Tambahkan $step pada $n3 menjadi $ans!", n3, step, ans, 10),
                    challengeTag = "🔎 Detektif Pola"
                )
            }
            3 -> {
                val extra = rng.nextInt(1, 3)
                val c1 = rng.nextInt(2, 5)
                val c2 = rng.nextInt(2, 5)
                val total = c1 + c2 + extra
                MathQuestion(
                    topicId, 1,
                    "⚖️ Syaafi menemukan $c1 ${t.itemPlural} di kiri, $c2 di tengah, dan $extra di dekat ${t.speaker}. Berapa jumlah ketiganya?",
                    "💡 Jumlahkan berurutan: $c1 + $c2 dulu, lalu + $extra",
                    intChoices(total, rng, 3), total.toString(),
                    "$c1 + $c2 = ${c1 + c2}, lalu ditambah $extra menjadi $total.",
                    CpaVisualSpec(CpaVisualKind.TEN_FRAME, "Gabung 3 Kelompok", "Gabungkan ${c1 + c2} dengan $extra menjadi $total!", c1 + c2, extra, total, 10),
                    challengeTag = "⚖️ Tantangan 3 Benda"
                )
            }
            else -> MathQuestion(
                topicId, 1,
                "⚡ Misi penutup ${t.speaker}! Syaafi punya $a ${t.itemPlural} di ${t.containerWord} merah dan $b di ${t.containerWord} hijau. Berapa totalnya agar misi tuntas?",
                "💡 Hitung gabungan isi kedua ${t.containerWord}",
                intChoices(sum, rng, 2), sum.toString(),
                "$a + $b = $sum ${t.itemPlural}!",
                CpaVisualSpec(CpaVisualKind.TEN_FRAME, "Misi Penutup Ten-Frame", "$a + $b = $sum.", a, b, sum, 10),
                challengeTag = "⚡ Misi Penutup"
            )
        }
    }

    private fun buildK1AddTenFrame(topicId: String, t: EntityTheme, slot: Int, rng: Random): MathQuestion {
        val a = rng.nextInt(6, 10)
        val b = rng.nextInt(11 - a, 10)
        val sum = a + b
        return when (slot) {
            0 -> MathQuestion(
                topicId, 1,
                "Di ${t.placeLabel}, ${t.speaker} mengumpulkan $a ${t.itemPlural}. Lalu datang lagi $b ${t.itemPlural}. Lengkapi ke 10 dulu! Berapa jumlah semuanya?",
                "💡 Penuhkan 10 dulu ($a + ${10 - a} = 10), lalu tambah sisanya!",
                intChoices(sum, rng, 10), sum.toString(),
                "$a + ${10 - a} = 10, ditambah sisa ${b - (10 - a)} menjadi $sum.",
                CpaVisualSpec(CpaVisualKind.TEN_FRAME, "Dua Bingkai Sepuluh", "Isi penuh 10 kotak pertama, lalu hitung sisa di bingkai kedua!", a, b, sum, 20),
                challengeTag = "📖 Cerita ${t.speaker}"
            )
            1 -> MathQuestion(
                topicId, 1,
                "🧩 Perisai ${t.speaker} menyala pada angka $sum! Jika kotak pertama sudah berisi $a, berapa angka misteri □ agar $a + □ = $sum?",
                "💡 Dari $a ke 10 butuh ${10 - a}, lalu dari 10 ke $sum butuh ${sum - 10}",
                intChoices(b, rng, 2), b.toString(),
                "Dari $a ke 10 butuh ${10 - a}, tambah ${sum - 10} lagi = $b.",
                CpaVisualSpec(CpaVisualKind.TEN_FRAME, "Teka-Teki Lengkapi 10", "Sudah ada $a, perlu $b lagi agar tepat $sum!", a, b, sum, 20),
                challengeTag = "🧩 Angka Misteri"
            )
            2 -> {
                val base = rng.nextInt(7, 10)
                val step = 2
                val ans = base + step * 3
                MathQuestion(
                    topicId, 1,
                    "🔎 Pola sinar ${t.speaker} naik loncat 2: $base, ${base + 2}, ${base + 4}, □. Berapakah angka di kotak □?",
                    "💡 Tambahkan 2 dari bilangan terakhir (${base + 4})",
                    intChoices(ans, rng, 10), ans.toString(),
                    "Setiap lompatan +2, jadi ${base + 4} + 2 = $ans.",
                    CpaVisualSpec(CpaVisualKind.TEN_FRAME, "Loncatan Bingkai 20", "Dari ${base + 4} melompat +2 menjadi $ans!", base + 4, 2, ans, 20),
                    challengeTag = "🔎 Detektif Pola"
                )
            }
            3 -> MathQuestion(
                topicId, 1,
                "⚖️ Keranjang Kiri berisi 10 ${t.itemPlural}, sedangkan Keranjang Kanan berisi ${sum - 10} ${t.itemPlural}. Sama banyakkah dengan $a + $b? Berapa jumlah totalnya?",
                "💡 10 ditambah ${sum - 10} mudah sekali dihitung!",
                intChoices(sum, rng, 10), sum.toString(),
                "10 + ${sum - 10} = $sum (sama dengan $a + $b).",
                CpaVisualSpec(CpaVisualKind.TEN_FRAME, "Strategi 10 + Sisa", "1 bingkai penuh (10) + ${sum - 10} = $sum!", 10, sum - 10, sum, 20),
                challengeTag = "⚖️ Adu Strategi"
            )
            else -> MathQuestion(
                topicId, 1,
                "⚡ Serangan terakhir ${t.speaker}! Syaafi memadukan $a sinar hijau dan $b sinar emas untuk menembus kabut. Berapa total sinar Syaafi?",
                "💡 Gabungkan ke 10 dulu agar makin cepat!",
                intChoices(sum, rng, 10), sum.toString(),
                "$a + $b = 10 + ${sum - 10} = $sum.",
                CpaVisualSpec(CpaVisualKind.TEN_FRAME, "Kombo Sinar 20", "$a + $b = $sum.", a, b, sum, 20),
                challengeTag = "⚡ Misi Penutup"
            )
        }
    }

    private fun buildK1Sub10(topicId: String, t: EntityTheme, slot: Int, rng: Random): MathQuestion {
        val a = rng.nextInt(5, 11)
        val b = rng.nextInt(1, a - 1).coerceAtLeast(1)
        val diff = a - b
        return when (slot) {
            0 -> MathQuestion(
                topicId, 1,
                if (t.isMonster) "${t.speaker} membawa $a ${t.itemPlural}. Syaafi berhasil mematahkan $b di antaranya! Berapa ${t.itemPlural} yang tersisa?"
                else "${t.speaker} menyiapkan $a ${t.itemPlural} di ${t.placeLabel}. Sebanyak $b diberikan kepada tetangga. Berapa sisanya sekarang?",
                "💡 Mulai dari $a lalu hitung mundur $b langkah",
                intChoices(diff, rng, 0), diff.toString(),
                "Dari $a dikurangi $b menyisakan $diff.",
                CpaVisualSpec(CpaVisualKind.TEN_FRAME, "Bingkai Pengurangan", "Ada $a keping, coret $b keping, sisanya $diff!", diff, b, a, 10),
                challengeTag = "📖 Cerita ${t.speaker}"
            )
            1 -> MathQuestion(
                topicId, 1,
                "🧩 Angka rahasia hilang! ${t.speaker} punya $a ${t.itemPlural}, setelah diambil □ buah, sisanya tepat $diff. Berapa nilai kotak □?",
                "💡 $a dikurangi berapa agar tersisa $diff?",
                intChoices(b, rng, 1), b.toString(),
                "Karena $a − $b = $diff, maka yang diambil adalah $b.",
                CpaVisualSpec(CpaVisualKind.TEN_FRAME, "Cari yang Diambil", "Selisih antara $a dan $diff adalah $b!", diff, b, a, 10),
                challengeTag = "🧩 Angka Misteri"
            )
            2 -> {
                val start = rng.nextInt(8, 11)
                val step = 2
                val ans = start - step * 3
                MathQuestion(
                    topicId, 1,
                    "🔎 Daun ${t.speaker} berguguran mundur 2 demi 2: $start, ${start - 2}, ${start - 4}, □. Angka berikutnya adalah...",
                    "💡 Kurangi 2 dari bilangan terakhir (${start - 4})",
                    intChoices(ans, rng, 0), ans.toString(),
                    "Pola mundur −2: ${start - 4} − 2 = $ans.",
                    CpaVisualSpec(CpaVisualKind.TEN_FRAME, "Pola Mundur −2", "${start - 4} dikurangi 2 menjadi $ans!", ans, 2, start - 4, 10),
                    challengeTag = "🔎 Detektif Pola"
                )
            }
            3 -> MathQuestion(
                topicId, 1,
                "⚖️ Syaafi punya $a ${t.itemPlural}, sedangkan ${t.speaker} hanya punya $b ${t.itemPlural}. Berapa lebih banyak milik Syaafi dibanding ${t.speaker}?",
                "💡 Cari selisihnya: milik Syaafi dikurangi milik ${t.speaker}",
                intChoices(diff, rng, 1), diff.toString(),
                "Selisihnya adalah $a − $b = $diff buah lebih banyak.",
                CpaVisualSpec(CpaVisualKind.TEN_FRAME, "Bandingkan Selisih", "$a lebih banyak $diff daripada $b!", diff, b, a, 10),
                challengeTag = "⚖️ Adu Selisih"
            )
            else -> MathQuestion(
                topicId, 1,
                "⚡ Gerbang ${t.placeLabel} butuh tepat $diff keping! Jika di tangan Syaafi ada $a keping, berapa keping yang harus dilepas dulu?",
                "💡 $a dikurangi berapa agar pas $diff?",
                intChoices(b, rng, 1), b.toString(),
                "$a − $b = $diff, jadi lepas $b keping.",
                CpaVisualSpec(CpaVisualKind.TEN_FRAME, "Misi Tepat Sasaran", "Dari $a kurangi $b agar tersisa $diff!", diff, b, a, 10),
                challengeTag = "⚡ Misi Penutup"
            )
        }
    }

    private fun buildK1Sub20(topicId: String, t: EntityTheme, slot: Int, rng: Random): MathQuestion {
        val a = rng.nextInt(12, 20)
        val b = rng.nextInt(3, 10)
        val ans = a - b
        return when (slot) {
            0 -> MathQuestion(
                topicId, 1,
                "${t.speaker} menyimpan $a ${t.itemPlural} di ${t.containerWord}. Angin kencang membawa pergi $b buah! Berapa ${t.itemPlural} yang masih selamat?",
                "💡 Turun ke 10 dulu lalu lanjutkan mundur sisanya",
                intChoices(ans, rng, 1), ans.toString(),
                "$a − $b = $ans ${t.itemPlural}.",
                CpaVisualSpec(CpaVisualKind.NUMBER_LINE, "Garis Bilangan Mundur", "Mulai dari $a, lompat mundur $b langkah ke $ans!", a, b, ans, 20),
                challengeTag = "📖 Cerita ${t.speaker}"
            )
            1 -> MathQuestion(
                topicId, 1,
                "🧩 Tebak bilangan rahasia ${t.speaker}! Aku sebuah bilangan. Jika aku dikurangi $b, hasilnya jadi $ans. Bilangan berapakah aku?",
                "💡 Balikkan pengurangan dengan penjumlahan: $ans + $b",
                intChoices(a, rng, 10), a.toString(),
                "Karena $a − $b = $ans, maka bilangan rahasia itu adalah $a.",
                CpaVisualSpec(CpaVisualKind.NUMBER_LINE, "Tebak Bilangan Awal", "Dari $ans maju $b langkah kembali ke $a!", a, b, ans, 20),
                challengeTag = "🧩 Bilangan Rahasia"
            )
            2 -> {
                val start = rng.nextInt(16, 20)
                val step = 3
                val next = start - step * 3
                MathQuestion(
                    topicId, 1,
                    "🔎 Langkah mundur ${t.speaker}: $start, ${start - 3}, ${start - 6}, □. Angka selanjutnya pada batu pijakan adalah...",
                    "💡 Setiap lompatan berkurang 3",
                    intChoices(next, rng, 1), next.toString(),
                    "${start - 6} − 3 = $next.",
                    CpaVisualSpec(CpaVisualKind.NUMBER_LINE, "Pola Lompat Mundur −3", "Dari ${start - 6} mundur 3 ke $next!", start - 6, 3, next, 20),
                    challengeTag = "🔎 Detektif Pola"
                )
            }
            3 -> MathQuestion(
                topicId, 1,
                "⚖️ Menara ${t.speaker} tingginya $a balok, sedangkan menara Syaafi tingginya $b balok. Berapa balok lagi agar menara Syaafi sama tinggi?",
                "💡 Cari kekurangan tingginya: $a − $b",
                intChoices(ans, rng, 1), ans.toString(),
                "Kekurangannya adalah $a − $b = $ans balok.",
                CpaVisualSpec(CpaVisualKind.NUMBER_LINE, "Selisih Tinggi Menara", "Jarak dari $b ke $a adalah $ans!", a, b, ans, 20),
                challengeTag = "⚖️ Adu Tinggi"
            )
            else -> MathQuestion(
                topicId, 1,
                "⚡ Tantangan pamungkas ${t.speaker}! Syaafi punya $a bintang energi. Setelah memakai $b bintang untuk perisai, berapa sisa energi Syaafi?",
                "💡 Hitung mundur dari $a sebanyak $b",
                intChoices(ans, rng, 1), ans.toString(),
                "$a − $b = $ans bintang energi tersisa!",
                CpaVisualSpec(CpaVisualKind.NUMBER_LINE, "Sisa Energi Peta", "Dari $a mundur $b langkah ke $ans!", a, b, ans, 20),
                challengeTag = "⚡ Misi Penutup"
            )
        }
    }

    // ==================== KELAS 2 ====================

    private fun buildK2Add(topicId: String, t: EntityTheme, slot: Int, rng: Random, withCarry: Boolean): MathQuestion {
        val a: Int
        val b: Int
        if (withCarry) {
            val t1 = rng.nextInt(1, 5); val o1 = rng.nextInt(5, 10)
            val t2 = rng.nextInt(1, 4); val o2 = rng.nextInt(11 - o1, 10)
            a = t1 * 10 + o1; b = t2 * 10 + o2
        } else {
            val t1 = rng.nextInt(1, 6); val o1 = rng.nextInt(1, 5)
            val t2 = rng.nextInt(1, 9 - t1); val o2 = rng.nextInt(1, 9 - o1)
            a = t1 * 10 + o1; b = t2 * 10 + o2
        }
        val ans = a + b
        return when (slot) {
            0 -> MathQuestion(
                topicId, 2,
                "Di ${t.placeLabel}, ${t.speaker} mencatat $a ${t.itemPlural} pagi ini dan $b ${t.itemPlural} lagi siang ini. Berapa seluruh ${t.itemPlural} yang terkumpul?",
                "💡 Jumlahkan satuan dulu, lalu gabungkan puluhannya!",
                intChoices(ans, rng, 20), ans.toString(),
                "$a + $b = $ans ${t.itemPlural}.",
                CpaVisualSpec(CpaVisualKind.BASE_TEN_BLOCKS, "Balok Puluhan & Satuan", "Total ${ans / 10} batang puluhan dan ${ans % 10} kubus satuan = $ans.", ans / 10, ans % 10, ans, 100),
                challengeTag = "📖 Cerita ${t.speaker}"
            )
            1 -> MathQuestion(
                topicId, 2,
                "🧩 Buku catatan ${t.speaker} terkena kabut! $a + □ = $ans. Berapa angka puluhan yang tertutup kotak □?",
                "💡 Cari bilangan yang jika ditambah $a menghasilkan $ans",
                intChoices(b, rng, 10), b.toString(),
                "Karena $a + $b = $ans, maka angka di balik kotak □ adalah $b.",
                CpaVisualSpec(CpaVisualKind.BASE_TEN_BLOCKS, "Kotak Rahasia Nilai Tempat", "Tambahan yang dibutuhkan adalah ${b / 10} puluhan dan ${b % 10} satuan = $b.", b / 10, b % 10, b, 100),
                challengeTag = "🧩 Angka Misteri"
            )
            2 -> {
                val step = if (withCarry) 15 else 11
                val start = rng.nextInt(12, 30)
                val n4 = start + step * 3
                MathQuestion(
                    topicId, 2,
                    "🔎 Kios ${t.speaker} menata nomor berpola: $start, ${start + step}, ${start + step * 2}, □. Nomor berikutnya adalah...",
                    "💡 Amati selisih antar nomor (+$step setiap lompatan)",
                    intChoices(n4, rng, 20), n4.toString(),
                    "Setiap suku naik +$step, maka ${start + step * 2} + $step = $n4.",
                    CpaVisualSpec(CpaVisualKind.BASE_TEN_BLOCKS, "Pola Naik +$step", "Hasil akhir: ${n4 / 10} puluhan dan ${n4 % 10} satuan = $n4.", n4 / 10, n4 % 10, n4, 100),
                    challengeTag = "🔎 Detektif Pola"
                )
            }
            3 -> MathQuestion(
                topicId, 2,
                "⚖️ Syaafi belanja dua paket di ${t.placeLabel}: Paket A seharga $a koin dan Paket B seharga $b koin. Berapa total koin yang harus dibayar?",
                "💡 Gabungkan harga Paket A ($a) dan Paket B ($b)",
                intChoices(ans, rng, 20), ans.toString(),
                "Total belanja = $a + $b = $ans koin.",
                CpaVisualSpec(CpaVisualKind.BASE_TEN_BLOCKS, "Kasir Pasar Pagi", "$a + $b = $ans koin.", ans / 10, ans % 10, ans, 100),
                challengeTag = "⚖️ Kasir Pasar"
            )
            else -> MathQuestion(
                topicId, 2,
                "⚡ Misi penutup ${t.speaker}! Dua gerobak masing-masing mengangkut $a dan $b ${t.itemPlural}. Berapa total muatan keduanya?",
                "💡 Hitung cermat satuan lalu puluhan!",
                intChoices(ans, rng, 20), ans.toString(),
                "$a + $b = $ans ${t.itemPlural}.",
                CpaVisualSpec(CpaVisualKind.BASE_TEN_BLOCKS, "Muatan Dua Gerobak", "Total ${ans / 10} puluhan & ${ans % 10} satuan = $ans.", ans / 10, ans % 10, ans, 100),
                challengeTag = "⚡ Misi Penutup"
            )
        }
    }

    private fun buildK2SubBorrow(topicId: String, t: EntityTheme, slot: Int, rng: Random): MathQuestion {
        val t1 = rng.nextInt(4, 9); val o1 = rng.nextInt(1, 5)
        val t2 = rng.nextInt(1, t1 - 1); val o2 = rng.nextInt(o1 + 1, 10)
        val a = t1 * 10 + o1; val b = t2 * 10 + o2; val ans = a - b
        return when (slot) {
            0 -> MathQuestion(
                topicId, 2,
                "${t.speaker} membawa $a ${t.itemPlural} ke ${t.placeLabel}. Sebanyak $b buah sudah terjual habis! Berapa ${t.itemPlural} yang tersisa?",
                "💡 Tukar 1 puluhan menjadi 10 satuan saat satuan kurang!",
                intChoices(ans, rng, 5), ans.toString(),
                "Pinjam 1 puluhan: satuan ${10 + o1} − $o2 = ${10 + o1 - o2}, hasil = $ans.",
                CpaVisualSpec(CpaVisualKind.BASE_TEN_BLOCKS, "Tukar 1 Puluhan ke 10 Satuan", "Hasil: ${ans / 10} puluhan dan ${ans % 10} satuan = $ans.", ans / 10, ans % 10, ans, 100),
                challengeTag = "📖 Cerita ${t.speaker}"
            )
            1 -> MathQuestion(
                topicId, 2,
                "🧩 Tebak angka hilang ${t.speaker}! Syaafi punya $a koin, membeli barang seharga □ koin, dan menerima kembalian $ans koin. Berapa harga barang □?",
                "💡 Cari selisih antara $a dan $ans!",
                intChoices(b, rng, 10), b.toString(),
                "Harga barang = $a − $ans = $b koin.",
                CpaVisualSpec(CpaVisualKind.BASE_TEN_BLOCKS, "Teka-Teki Kembalian", "Selisih $a dan $ans adalah $b!", b / 10, b % 10, b, 100),
                challengeTag = "🧩 Angka Misteri"
            )
            2 -> {
                val start = rng.nextInt(62, 85)
                val step = 9
                val next = start - step * 3
                MathQuestion(
                    topicId, 2,
                    "🔎 Timbangan ${t.speaker} turun teratur: $start, ${start - 9}, ${start - 18}, □. Angka selanjutnya adalah...",
                    "💡 Setiap langkah berkurang 9 (kurangi 10 lalu tambah 1!)",
                    intChoices(next, rng, 10), next.toString(),
                    "${start - 18} − 9 = $next.",
                    CpaVisualSpec(CpaVisualKind.BASE_TEN_BLOCKS, "Pola Turun −9", "Hasil: ${next / 10} puluhan dan ${next % 10} satuan = $next.", next / 10, next % 10, next, 100),
                    challengeTag = "🔎 Detektif Pola"
                )
            }
            3 -> MathQuestion(
                topicId, 2,
                "⚖️ Lapak Kiri punya $a ${t.itemPlural}, sedangkan Lapak Kanan milik ${t.speaker} punya $b ${t.itemPlural}. Berapa selisih keduanya?",
                "💡 Bandingkan dengan pengurangan meminjam: $a − $b",
                intChoices(ans, rng, 5), ans.toString(),
                "Selisih kedua lapak adalah $a − $b = $ans.",
                CpaVisualSpec(CpaVisualKind.BASE_TEN_BLOCKS, "Selisih Dua Lapak", "$a − $b = $ans.", ans / 10, ans % 10, ans, 100),
                challengeTag = "⚖️ Adu Selisih"
            )
            else -> MathQuestion(
                topicId, 2,
                "⚡ Misi penutup ${t.speaker}! Syaafi membawa $a koin dan membayar pesanan sebesar $b koin. Berapa uang kembalian Syaafi?",
                "💡 Hitung kembalian dengan meminjam 1 puluhan",
                intChoices(ans, rng, 5), ans.toString(),
                "Kembalian Syaafi = $a − $b = $ans koin.",
                CpaVisualSpec(CpaVisualKind.BASE_TEN_BLOCKS, "Kembalian Tepat", "Sisa ${ans / 10} puluhan dan ${ans % 10} satuan = $ans.", ans / 10, ans % 10, ans, 100),
                challengeTag = "⚡ Misi Penutup"
            )
        }
    }

    private fun buildK2Mul2510(topicId: String, t: EntityTheme, slot: Int, rng: Random): MathQuestion {
        val factor = listOf(2, 5, 10)[rng.nextInt(3)]
        val groups = rng.nextInt(3, 9)
        val ans = groups * factor
        return when (slot) {
            0 -> MathQuestion(
                topicId, 2,
                "${t.speaker} menata $groups ${t.containerWord} di ${t.placeLabel}. Setiap ${t.containerWord} berisi tepat $factor ${t.itemPlural}. Berapa jumlah seluruhnya?",
                "💡 $groups kelompok masing-masing berisi $factor",
                intChoices(ans, rng, 4), ans.toString(),
                "$groups × $factor = $ans ${t.itemPlural}.",
                CpaVisualSpec(CpaVisualKind.DOT_GROUPS, "Kelompok Sama Besar", "$groups kelompok × $factor = $ans!", groups, factor, ans, ans),
                challengeTag = "📖 Cerita ${t.speaker}"
            )
            1 -> MathQuestion(
                topicId, 2,
                "🧩 Kode peti ${t.speaker} terkunci! □ × $factor = $ans. Berapa banyak ${t.containerWord} di balik kotak □?",
                "💡 Berapa kali lompatan $factor agar tepat mencapai $ans?",
                intChoices(groups, rng, 2), groups.toString(),
                "Karena $groups × $factor = $ans, maka □ = $groups.",
                CpaVisualSpec(CpaVisualKind.DOT_GROUPS, "Cari Banyak Kelompok", "Ada $groups kelompok berisi $factor agar total $ans!", groups, factor, ans, ans),
                challengeTag = "🧩 Angka Misteri"
            )
            2 -> {
                val startMult = rng.nextInt(2, 5)
                val v1 = startMult * factor
                val v2 = (startMult + 1) * factor
                val v3 = (startMult + 2) * factor
                val target = (startMult + 3) * factor
                MathQuestion(
                    topicId, 2,
                    "🔎 Langkah kelipatan ${t.speaker}: $v1, $v2, $v3, □, ${(startMult + 4) * factor}. Angka yang tepat mengisi □ adalah...",
                    "💡 Pola kelipatan $factor — tambah $factor dari $v3",
                    intChoices(target, rng, 4), target.toString(),
                    "Kelipatan $factor berikutnya setelah $v3 adalah $target.",
                    CpaVisualSpec(CpaVisualKind.DOT_GROUPS, "Kelipatan $factor", "${startMult + 3} × $factor = $target!", startMult + 3, factor, target, target),
                    challengeTag = "🔎 Detektif Pola"
                )
            }
            3 -> {
                val bonus = factor
                val totalWithBonus = ans + bonus
                MathQuestion(
                    topicId, 2,
                    "⚖️ Syaafi punya $groups paket berisi $factor ${t.itemPlural}, lalu ${t.speaker} memberi bonus 1 paket ($factor buah) lagi! Berapa total sekarang?",
                    "💡 Hitung $groups × $factor lalu tambah 1 kelompok ($factor) lagi",
                    intChoices(totalWithBonus, rng, 6), totalWithBonus.toString(),
                    "($groups + 1) × $factor = ${groups + 1} × $factor = $totalWithBonus.",
                    CpaVisualSpec(CpaVisualKind.DOT_GROUPS, "Bonus 1 Kelompok", "${groups + 1} kelompok berisi $factor = $totalWithBonus!", groups + 1, factor, totalWithBonus, totalWithBonus),
                    challengeTag = "⚖️ Bonus Paket"
                )
            }
            else -> MathQuestion(
                topicId, 2,
                "⚡ Misi penutup ${t.speaker}! Harga 1 ${t.itemPlural} adalah $factor koin. Jika Syaafi memborong $groups buah, berapa koin yang diperlukan?",
                "💡 Kalikan jumlah barang ($groups) dengan harga satuan ($factor)",
                intChoices(ans, rng, 4), ans.toString(),
                "$groups × $factor = $ans koin.",
                CpaVisualSpec(CpaVisualKind.DOT_GROUPS, "Belanja Cepat", "$groups × $factor = $ans koin!", groups, factor, ans, ans),
                challengeTag = "⚡ Misi Penutup"
            )
        }
    }

    // ==================== KELAS 3 ====================

    private fun buildK3Mul69(topicId: String, t: EntityTheme, slot: Int, rng: Random): MathQuestion {
        val a = rng.nextInt(6, 10)
        val b = rng.nextInt(3, 10)
        val ans = a * b
        return when (slot) {
            0 -> MathQuestion(
                topicId, 3,
                "Di ${t.placeLabel}, ${t.speaker} menata $a baris ${t.itemPlural}. Setiap baris berisi tepat $b buah. Berapa total ${t.itemPlural} semuanya?",
                "💡 Susunan $a baris × $b buah per baris",
                intChoices(ans, rng, 12), ans.toString(),
                "$a × $b = $ans ${t.itemPlural}.",
                CpaVisualSpec(CpaVisualKind.DOT_GROUPS, "Susunan Array $a × $b", "$a baris, tiap baris $b titik = $ans!", a, b, ans, ans),
                challengeTag = "📖 Cerita ${t.speaker}"
            )
            1 -> MathQuestion(
                topicId, 3,
                "🧩 Mantra ${t.speaker} mengunci peti angka! $a × □ = $ans. Angka berapa yang membuka kunci □?",
                "💡 $a dikali berapa menghasilkan $ans?",
                intChoices(b, rng, 2), b.toString(),
                "Karena $a × $b = $ans, maka kunci □ = $b.",
                CpaVisualSpec(CpaVisualKind.DOT_GROUPS, "Buka Kunci Array", "$a baris butuh $b kolom agar total $ans!", a, b, ans, ans),
                challengeTag = "🧩 Angka Misteri"
            )
            2 -> {
                val startK = rng.nextInt(2, 6)
                val v1 = a * startK; val v2 = a * (startK + 1); val v3 = a * (startK + 2)
                val target = a * (startK + 3)
                MathQuestion(
                    topicId, 3,
                    "🔎 Riak gelombang ${t.speaker} membentuk kelipatan $a: $v1, $v2, $v3, □, ${a * (startK + 4)}. Angka di kotak □ adalah...",
                    "💡 Pola loncat +$a dari $v3",
                    intChoices(target, rng, 12), target.toString(),
                    "$v3 + $a = $target (yaitu $a × ${startK + 3}).",
                    CpaVisualSpec(CpaVisualKind.DOT_GROUPS, "Kelipatan $a", "$a × ${startK + 3} = $target!", a, startK + 3, target, target),
                    challengeTag = "🔎 Detektif Pola"
                )
            }
            3 -> {
                val other = a * (b - 1).coerceAtLeast(2)
                val diff = ans - other
                MathQuestion(
                    topicId, 3,
                    "⚖️ Kapal Syaafi memuat $a peti berisi $b ${t.itemPlural}, sedangkan ${t.speaker} memuat $other buah. Berapa selisih muatan keduanya?",
                    "💡 Cari total kapal Syaafi ($a × $b) lalu kurangi $other",
                    intChoices(diff, rng, 2), diff.toString(),
                    "$a × $b = $ans, lalu $ans − $other = $diff.",
                    CpaVisualSpec(CpaVisualKind.DOT_GROUPS, "Adu Muatan Kapal", "$a × $b = $ans, selisih dengan $other adalah $diff!", a, b, ans, ans),
                    challengeTag = "⚖️ Adu Muatan"
                )
            }
            else -> MathQuestion(
                topicId, 3,
                "⚡ Serangan akhir ${t.speaker}! Untuk menyalakan mercusuar ${t.placeLabel}, Syaafi harus memasang $a lentera yang masing-masing bertenaga $b sinar. Berapa total sinar?",
                "💡 Kalikan jumlah lentera ($a) dengan tenaga tiap lentera ($b)",
                intChoices(ans, rng, 12), ans.toString(),
                "$a × $b = $ans sinar mercusuar!",
                CpaVisualSpec(CpaVisualKind.DOT_GROUPS, "Tenaga Mercusuar", "$a × $b = $ans.", a, b, ans, ans),
                challengeTag = "⚡ Misi Penutup"
            )
        }
    }

    private fun buildK3DivBasic(topicId: String, t: EntityTheme, slot: Int, rng: Random): MathQuestion {
        val divisor = rng.nextInt(3, 10)
        val quotient = rng.nextInt(3, 10)
        val dividend = divisor * quotient
        return when (slot) {
            0 -> MathQuestion(
                topicId, 3,
                "${t.speaker} memiliki $dividend ${t.itemPlural} untuk dibagikan sama rata ke $divisor ${t.containerWord}. Berapa isi setiap ${t.containerWord}?",
                "💡 Bagi rata $dividend ke $divisor kelompok",
                intChoices(quotient, rng, 2), quotient.toString(),
                "Karena $divisor × $quotient = $dividend, maka tiap ${t.containerWord} berisi $quotient.",
                CpaVisualSpec(CpaVisualKind.DOT_GROUPS, "Bagi Rata ke $divisor Kelompok", "$dividend ÷ $divisor = $quotient per kelompok.", divisor, quotient, dividend, dividend),
                challengeTag = "📖 Cerita ${t.speaker}"
            )
            1 -> MathQuestion(
                topicId, 3,
                "🧩 Tebak bilangan rahasia ${t.speaker}! Jika bilangan rahasia □ dibagi $divisor, hasilnya tepat $quotient. Berapa bilangan □?",
                "💡 Kebalikan pembagian adalah perkalian: $divisor × $quotient!",
                intChoices(dividend, rng, 9), dividend.toString(),
                "Karena $dividend ÷ $divisor = $quotient, maka □ = $dividend.",
                CpaVisualSpec(CpaVisualKind.DOT_GROUPS, "Gabung Kembali", "$divisor kelompok berisi $quotient = $dividend!", divisor, quotient, dividend, dividend),
                challengeTag = "🧩 Bilangan Rahasia"
            )
            2 -> MathQuestion(
                topicId, 3,
                "🔎 Peta harta ${t.speaker} mencatat $dividend ${t.itemPlural}. Setiap ${t.containerWord} muat tepat $quotient buah. Berapa banyak ${t.containerWord} yang dibutuhkan?",
                "💡 Berapa kelompok isi $quotient yang termuat dalam $dividend?",
                intChoices(divisor, rng, 2), divisor.toString(),
                "$dividend ÷ $quotient = $divisor ${t.containerWord}.",
                CpaVisualSpec(CpaVisualKind.DOT_GROUPS, "Hitung Jumlah Wadah", "$dividend dibagi per $quotient butuh $divisor wadah!", divisor, quotient, dividend, dividend),
                challengeTag = "🔎 Detektif Muatan"
            )
            3 -> {
                val perGroupPlus2 = quotient + 2
                MathQuestion(
                    topicId, 3,
                    "⚖️ $dividend ${t.itemPlural} dibagi rata ke $divisor tim. Lalu tiap tim mendapat bonus 2 buah lagi dari ${t.speaker}. Berapa yang diterima tiap tim?",
                    "💡 Bagi dulu ($dividend ÷ $divisor), lalu tambah 2!",
                    intChoices(perGroupPlus2, rng, 4), perGroupPlus2.toString(),
                    "$dividend ÷ $divisor = $quotient, lalu $quotient + 2 = $perGroupPlus2.",
                    CpaVisualSpec(CpaVisualKind.DOT_GROUPS, "Bagi Lalu Tambah Bonus", "Tiap tim dapat $quotient + 2 = $perGroupPlus2!", divisor, quotient, dividend, dividend),
                    challengeTag = "⚖️ Misi 2 Langkah"
                )
            }
            else -> MathQuestion(
                topicId, 3,
                "⚡ Misi penutup ${t.placeLabel}! ${t.speaker} menantang Syaafi memecah $dividend energi kabut menjadi $divisor bagian sama besar. Berapa besar 1 bagiannya?",
                "💡 Cari hasil $dividend ÷ $divisor",
                intChoices(quotient, rng, 2), quotient.toString(),
                "$dividend ÷ $divisor = $quotient.",
                CpaVisualSpec(CpaVisualKind.DOT_GROUPS, "Pecah Energi Kabut", "$dividend ÷ $divisor = $quotient.", divisor, quotient, dividend, dividend),
                challengeTag = "⚡ Misi Penutup"
            )
        }
    }

    private fun buildK3FracIntro(topicId: String, t: EntityTheme, slot: Int, rng: Random): MathQuestion {
        val den = listOf(3, 4, 5, 6, 8)[rng.nextInt(5)]
        val num = rng.nextInt(1, den)
        val rem = den - num
        val ansStr = if (slot == 1 || slot == 3) "$rem/$den" else "$num/$den"
        val choices = buildSet {
            add(ansStr)
            add("$num/$den")
            add("$rem/$den")
            add("${((num % den) + 1)}/$den")
            add("$num/${den + 1}")
            add("$rem/${den + 2}")
        }.toList().take(4).shuffled(rng)
        return when (slot) {
            0 -> MathQuestion(
                topicId, 3,
                "Di ${t.placeLabel}, ${t.speaker} membagi sebuah layar menjadi $den bagian sama besar dan mewarnai $num bagian. Pecahan bagian yang diwarnai adalah...",
                "💡 Pembilang = bagian diwarnai, Penyebut = semua bagian",
                choices, "$num/$den",
                "$num dari $den bagian sama besar ditulis $num/$den.",
                CpaVisualSpec(CpaVisualKind.FRACTION_STRIP, "Pita Pecahan ($num/$den)", "$num petak terwarnai dari total $den petak!", num, den, num, den),
                challengeTag = "📖 Cerita ${t.speaker}"
            )
            1 -> MathQuestion(
                topicId, 3,
                "🧩 Sebatang cokelat laut milik ${t.speaker} dipotong menjadi $den bagian. Syaafi mengambil $num bagian. Berapa pecahan yang TERSISA?",
                "💡 Sisa potongan = $den − $num dari total $den potongan!",
                choices, "$rem/$den",
                "Sisa potongan = $den − $num = $rem, jadi pecahannya $rem/$den.",
                CpaVisualSpec(CpaVisualKind.FRACTION_STRIP, "Sisa Pita Pecahan", "$rem petak masih utuh dari $den petak → $rem/$den!", rem, den, rem, den),
                challengeTag = "🧩 Sisa Pecahan"
            )
            2 -> MathQuestion(
                topicId, 3,
                "🔎 Pita sinyal ${t.speaker} terbagi $den petak sama lebar. Jika $num petak menyala terang, pecahan sinyal aktifnya adalah...",
                "💡 Tulis: petak menyala / seluruh petak",
                choices, "$num/$den",
                "$num petak menyala dari $den petak = $num/$den.",
                CpaVisualSpec(CpaVisualKind.FRACTION_STRIP, "Sinyal Pecahan", "$num dari $den = $num/$den!", num, den, num, den),
                challengeTag = "🔎 Detektif Pecahan"
            )
            3 -> MathQuestion(
                topicId, 3,
                "⚖️ Perisai ${t.speaker} punya $den ruas. Syaafi sudah menembus $num ruas! Berapa pecahan perisai yang BELUM ditembus?",
                "💡 Hitung ruas tersisa ($den − $num) per seluruh ruas ($den)",
                choices, "$rem/$den",
                "Ruas tersisa = $den − $num = $rem dari $den → $rem/$den.",
                CpaVisualSpec(CpaVisualKind.FRACTION_STRIP, "Ruas Perisai Tersisa", "$rem dari $den ruas belum ditembus → $rem/$den!", rem, den, rem, den),
                challengeTag = "⚖️ Adu Pecahan"
            )
            else -> MathQuestion(
                topicId, 3,
                "⚡ Misi penutup ${t.speaker}! Dari $den potongan kue kapal, $num potong diberikan untuk kru. Berapa pecahan kue untuk kru?",
                "💡 Bandingkan bagian kru ($num) dengan total potongan ($den)",
                choices, "$num/$den",
                "$num potong dari total $den potong = $num/$den.",
                CpaVisualSpec(CpaVisualKind.FRACTION_STRIP, "Pita Pecahan Kru", "$num/$den bagian untuk kru!", num, den, num, den),
                challengeTag = "⚡ Misi Penutup"
            )
        }
    }

    // ==================== KELAS 4 ====================

    private fun buildK4Mul2x2(topicId: String, t: EntityTheme, slot: Int, rng: Random): MathQuestion {
        val a = rng.nextInt(12, 26)
        val b = rng.nextInt(4, 12)
        val ans = a * b
        return when (slot) {
            0 -> MathQuestion(
                topicId, 4,
                "Di ${t.placeLabel}, ${t.speaker} menyiapkan $b gerobak yang masing-masing membawa $a ${t.itemPlural}. Berapa seluruh ${t.itemPlural} yang diangkut?",
                "💡 Pecah $a menjadi ${(a / 10) * 10} + ${a % 10}, lalu kalikan dengan $b!",
                intChoices(ans, rng, 30), ans.toString(),
                "(${(a / 10) * 10} × $b) + (${a % 10} × $b) = $ans.",
                CpaVisualSpec(CpaVisualKind.BASE_TEN_BLOCKS, "Dekomposisi $a × $b", "Pecah puluhan & satuan lalu jumlahkan → $ans.", (a / 10).coerceAtMost(8), a % 10, ans, 100),
                challengeTag = "📖 Cerita ${t.speaker}"
            )
            1 -> MathQuestion(
                topicId, 4,
                "🧩 Prasasti ${t.speaker} hilang satu angka! Jika $a × □ = $ans, berapa angka misteri □?",
                "💡 Bagi $ans dengan $a (coba cek perkalian ujung satuannya!)",
                intChoices(b, rng, 2), b.toString(),
                "Karena $a × $b = $ans, maka □ = $b.",
                CpaVisualSpec(CpaVisualKind.BASE_TEN_BLOCKS, "Kunci Prasasti", "$a × $b = $ans!", (a / 10).coerceAtMost(8), b % 10, ans, 100),
                challengeTag = "🧩 Angka Misteri"
            )
            2 -> {
                val base = rng.nextInt(12, 18)
                val v1 = base * 2; val v2 = base * 4; val v3 = base * 6
                val target = base * 8
                MathQuestion(
                    topicId, 4,
                    "🔎 Putaran kincir ${t.speaker} berpola ganda: $v1, $v2, $v3, □. Berapakah angka putaran berikutnya?",
                    "💡 Setiap langkah bertambah ${base * 2} (sama dengan $base × 8)",
                    intChoices(target, rng, 40), target.toString(),
                    "Pola naik +${base * 2}, jadi $v3 + ${base * 2} = $target.",
                    CpaVisualSpec(CpaVisualKind.BASE_TEN_BLOCKS, "Pola Putaran Kincir", "$base × 8 = $target!", 8, base % 10, target, 100),
                    challengeTag = "🔎 Detektif Pola"
                )
            }
            3 -> {
                val totalPlus = ans + 15
                MathQuestion(
                    topicId, 4,
                    "⚖️ ${t.speaker} punya $b peti berisi $a ${t.itemPlural}, ditambah 15 buah cadangan di luar peti. Berapa seluruh ${t.itemPlural} yang dimiliki?",
                    "💡 Hitung isi peti ($a × $b) dulu, lalu tambah 15!",
                    intChoices(totalPlus, rng, 40), totalPlus.toString(),
                    "$a × $b = $ans, lalu $ans + 15 = $totalPlus.",
                    CpaVisualSpec(CpaVisualKind.BASE_TEN_BLOCKS, "Peti + Cadangan", "$ans + 15 = $totalPlus.", (a / 10).coerceAtMost(8), a % 10, totalPlus, 100),
                    challengeTag = "⚖️ Strategi 2 Langkah"
                )
            }
            else -> MathQuestion(
                topicId, 4,
                "⚡ Misi penutup ${t.placeLabel}! Tiap petak sawah menghasilkan $a kg gabah. Jika ada $b petak milik ${t.speaker}, berapa kg seluruh panennya?",
                "💡 Kalikan hasil per petak ($a) dengan jumlah petak ($b)",
                intChoices(ans, rng, 30), ans.toString(),
                "$a × $b = $ans kg gabah.",
                CpaVisualSpec(CpaVisualKind.BASE_TEN_BLOCKS, "Panen Lembah Subak", "$a × $b = $ans kg.", (a / 10).coerceAtMost(8), a % 10, ans, 100),
                challengeTag = "⚡ Misi Penutup"
            )
        }
    }

    private fun buildK4MixedOps(topicId: String, t: EntityTheme, slot: Int, rng: Random): MathQuestion {
        val a = rng.nextInt(4, 10)
        val b = rng.nextInt(3, 9)
        val c = rng.nextInt(6, 22)
        val prod = a * b
        val ans = c + prod
        return when (slot) {
            0 -> MathQuestion(
                topicId, 4,
                "${t.speaker} sudah punya $c ${t.itemPlural}, lalu menerima $a paket berisi masing-masing $b buah. Berapa total ${t.itemPlural} sekarang?",
                "💡 Ingat urutan operasi: kerjakan perkalian ($a × $b) dulu!",
                intChoices(ans, rng, 15), ans.toString(),
                "$a × $b = $prod, lalu $c + $prod = $ans.",
                CpaVisualSpec(CpaVisualKind.DOT_GROUPS, "Prioritas Perkalian", "Hitung $a × $b = $prod dulu, baru tambah $c!", a, b, prod, prod),
                challengeTag = "📖 Cerita ${t.speaker}"
            )
            1 -> {
                val big = prod + rng.nextInt(8, 20)
                val rem = big - prod
                MathQuestion(
                    topicId, 4,
                    "🧩 Energi ${t.speaker} bernilai $big. Syaafi meluncurkan $a serangan berkekuatan $b poin tiap serangan! Berapa sisa energi ${t.speaker}?",
                    "💡 Hitung total serangan ($a × $b), lalu kurangi dari $big!",
                    intChoices(rem, rng, 2), rem.toString(),
                    "$a × $b = $prod, lalu $big − $prod = $rem.",
                    CpaVisualSpec(CpaVisualKind.DOT_GROUPS, "Kurangi Hasil Kali", "$big − ($a × $b) = $big − $prod = $rem!", a, b, prod, prod),
                    challengeTag = "🧩 Strategi Serangan"
                )
            }
            2 -> {
                val p1 = rng.nextInt(3, 8)
                val p2 = rng.nextInt(2, 6)
                val mul = rng.nextInt(3, 7)
                val groupedAns = (p1 + p2) * mul
                MathQuestion(
                    topicId, 4,
                    "🔎 Kurung selalu diutamakan! Di ${t.placeLabel}, tiap tim berisi ($p1 + $p2) orang. Jika ada $mul tim, berapa seluruh pesertanya?",
                    "💡 Kerjakan dalam kurung ($p1 + $p2) dulu, baru dikali $mul!",
                    intChoices(groupedAns, rng, 12), groupedAns.toString(),
                    "$p1 + $p2 = ${p1 + p2}, lalu ${p1 + p2} × $mul = $groupedAns.",
                    CpaVisualSpec(CpaVisualKind.DOT_GROUPS, "Prioritas Tanda Kurung", "($p1 + $p2) × $mul = ${p1 + p2} × $mul = $groupedAns!", mul, p1 + p2, groupedAns, groupedAns),
                    challengeTag = "🔎 Detektif Kurung"
                )
            }
            3 -> MathQuestion(
                topicId, 4,
                "⚖️ Kartu Kiri: $c + $a × $b. Jangan terkecoh! Kerjakan kali lebih dulu daripada tambah. Berapa nilai tepat Kartu Kiri?",
                "💡 Tulis ulang sebagai $c + ($a × $b)",
                intChoices(ans, rng, 15), ans.toString(),
                "Kali dulu: $a × $b = $prod, lalu $c + $prod = $ans.",
                CpaVisualSpec(CpaVisualKind.DOT_GROUPS, "Aturan Kali Dulu", "$c + ($a × $b) = $ans.", a, b, prod, prod),
                challengeTag = "⚖️ Jebakan Operasi"
            )
            else -> MathQuestion(
                topicId, 4,
                "⚡ Misi penutup ${t.speaker}! Syaafi mendapat $c poin dasar plus $a ronde bonus bernilai $b poin per ronde. Berapa skor akhir Syaafi?",
                "💡 Gabungkan poin dasar dengan total poin bonus ($a × $b)",
                intChoices(ans, rng, 15), ans.toString(),
                "$c + ($a × $b) = $c + $prod = $ans poin!",
                CpaVisualSpec(CpaVisualKind.DOT_GROUPS, "Skor Akhir Misi", "$c + $prod = $ans.", a, b, prod, prod),
                challengeTag = "⚡ Misi Penutup"
            )
        }
    }

    private fun buildK4FracEquiv(topicId: String, t: EntityTheme, slot: Int, rng: Random): MathQuestion {
        val baseNum = rng.nextInt(1, 4)
        val baseDen = rng.nextInt(baseNum + 1, 6)
        val mult = rng.nextInt(2, 5)
        val targetNum = baseNum * mult
        val targetDen = baseDen * mult
        return when (slot) {
            0 -> MathQuestion(
                topicId, 4,
                "Saluran air ${t.speaker} terisi $baseNum/$baseDen bagian. Jika pipa dibagi ulang menjadi $targetDen ruas, berapa ruas (□) agar tetap senilai ($baseNum/$baseDen = □/$targetDen)?",
                "💡 Penyebut dikali $mult, maka pembilang juga dikali $mult!",
                intChoices(targetNum, rng, 1), targetNum.toString(),
                "$baseDen × $mult = $targetDen, jadi $baseNum × $mult = $targetNum.",
                CpaVisualSpec(CpaVisualKind.FRACTION_STRIP, "Pita Pecahan Senilai", "$baseNum/$baseDen sama panjang dengan $targetNum/$targetDen!", baseNum, baseDen, targetNum, targetDen),
                challengeTag = "📖 Cerita ${t.speaker}"
            )
            1 -> MathQuestion(
                topicId, 4,
                "🧩 Gerbang ${t.speaker} butuh penyebut rahasia! Jika $baseNum/$baseDen = $targetNum/□, berapakah nilai penyebut □?",
                "💡 Pembilang $baseNum menjadi $targetNum (×$mult), lakukan hal sama pada $baseDen!",
                intChoices(targetDen, rng, 2), targetDen.toString(),
                "Karena $baseNum × $mult = $targetNum, maka □ = $baseDen × $mult = $targetDen.",
                CpaVisualSpec(CpaVisualKind.FRACTION_STRIP, "Cari Penyebut Senilai", "$baseNum/$baseDen = $targetNum/$targetDen!", baseNum, baseDen, targetNum, targetDen),
                challengeTag = "🧩 Angka Misteri"
            )
            2 -> MathQuestion(
                topicId, 4,
                "🔎 Sederhanakan takaran ${t.speaker}! Pecahan $targetNum/$targetDen jika disederhanakan menjadi □/$baseDen, maka angka □ adalah...",
                "💡 Bagi pembilang dan penyebut dengan $mult!",
                intChoices(baseNum, rng, 1), baseNum.toString(),
                "$targetDen ÷ $mult = $baseDen, jadi $targetNum ÷ $mult = $baseNum.",
                CpaVisualSpec(CpaVisualKind.FRACTION_STRIP, "Sederhanakan Pecahan", "$targetNum/$targetDen disederhanakan menjadi $baseNum/$baseDen!", baseNum, baseDen, targetNum, targetDen),
                challengeTag = "🔎 Detektif Pecahan"
            )
            3 -> MathQuestion(
                topicId, 4,
                "⚖️ Syaafi menuang $baseNum/$baseDen botol embun, sedangkan ${t.speaker} memakai gelas berskala $targetDen. Berapa bagian gelas agar volumenya persis sama?",
                "💡 Samakan skala penyebut dari $baseDen menjadi $targetDen",
                intChoices(targetNum, rng, 1), targetNum.toString(),
                "$baseNum/$baseDen = $targetNum/$targetDen → butuh $targetNum bagian.",
                CpaVisualSpec(CpaVisualKind.FRACTION_STRIP, "Takaran Senilai", "$baseNum/$baseDen = $targetNum/$targetDen.", baseNum, baseDen, targetNum, targetDen),
                challengeTag = "⚖️ Takaran Sama"
            )
            else -> MathQuestion(
                topicId, 4,
                "⚡ Misi penutup ${t.placeLabel}! Lengkapi kode kincir ${t.speaker}: $baseNum/$baseDen = □/$targetDen. Berapa angka □?",
                "💡 Kalikan atas dan bawah dengan pengali yang sama ($mult)",
                intChoices(targetNum, rng, 1), targetNum.toString(),
                "$baseNum × $mult = $targetNum.",
                CpaVisualSpec(CpaVisualKind.FRACTION_STRIP, "Kode Kincir Senilai", "$baseNum/$baseDen = $targetNum/$targetDen.", baseNum, baseDen, targetNum, targetDen),
                challengeTag = "⚡ Misi Penutup"
            )
        }
    }

    // ==================== KELAS 5 ====================

    private fun buildK5FracMix(topicId: String, t: EntityTheme, slot: Int, rng: Random): MathQuestion {
        val den = listOf(2, 4, 5)[rng.nextInt(3)]
        val numA = rng.nextInt(1, den)
        val numB = rng.nextInt(1, 3)
        val unitVal = rng.nextInt(3, 7)
        val base = den * unitVal
        val ans = (numA + numB) * unitVal
        return when (slot) {
            0 -> MathQuestion(
                topicId, 5,
                "Di ${t.placeLabel}, ${t.speaker} mencampur $numA/$den dan $numB/$den dari $base ${t.itemPlural}. Berapa total ${t.itemPlural} yang dipakai?",
                "💡 Gabungkan pecahannya dulu (${numA + numB}/$den), lalu kalikan $base!",
                intChoices(ans, rng, 2), ans.toString(),
                "(${numA + numB}/$den) × $base = ${numA + numB} × $unitVal = $ans.",
                CpaVisualSpec(CpaVisualKind.FRACTION_STRIP, "Gabungan Pecahan", "$numA/$den + $numB/$den = ${numA + numB}/$den dari $base.", (numA + numB).coerceAtMost(den), den, numA, den),
                challengeTag = "📖 Cerita ${t.speaker}"
            )
            1 -> {
                val singleAns = numA * unitVal
                MathQuestion(
                    topicId, 5,
                    "🧩 Tabung energi ${t.speaker} terisi $numA/$den dari kapasitas penuh. Jika isi saat ini adalah $singleAns liter, berapa liter kapasitas 1/$den bagiannya?",
                    "💡 Bagi $singleAns dengan pembilang $numA!",
                    intChoices(unitVal, rng, 2), unitVal.toString(),
                    "$singleAns ÷ $numA = $unitVal liter untuk 1/$den bagian.",
                    CpaVisualSpec(CpaVisualKind.FRACTION_STRIP, "Nilai 1 Unit Pecahan", "$numA bagian = $singleAns, jadi 1 bagian = $unitVal!", numA, den, numA, den),
                    challengeTag = "🧩 Angka Misteri"
                )
            }
            2 -> MathQuestion(
                topicId, 5,
                "🔎 Peta langit ${t.speaker} berjarak $base satuan. Syaafi menempuh $numA/$den lalu ditambah $numB/$den bagian lagi. Total jarak yang ditempuh adalah...",
                "💡 Cari 1/$den dari $base dulu ($unitVal), lalu kali (${numA + numB})",
                intChoices(ans, rng, 2), ans.toString(),
                "1/$den × $base = $unitVal → ${numA + numB} × $unitVal = $ans.",
                CpaVisualSpec(CpaVisualKind.FRACTION_STRIP, "Jarak Pecahan", "${numA + numB}/$den × $base = $ans.", (numA + numB).coerceAtMost(den), den, numA, den),
                challengeTag = "🔎 Detektif Pecahan"
            )
            3 -> {
                val remPart = (den - numA).coerceAtLeast(1)
                val remAns = remPart * unitVal
                MathQuestion(
                    topicId, 5,
                    "⚖️ Dari $base ${t.itemPlural} milik ${t.speaker}, sebanyak $numA/$den sudah digunakan. Berapa banyak ${t.itemPlural} yang TERSISA?",
                    "💡 Sisa bagian = $remPart/$den dari $base",
                    intChoices(remAns, rng, 2), remAns.toString(),
                    "Sisa = $remPart/$den × $base = $remPart × $unitVal = $remAns.",
                    CpaVisualSpec(CpaVisualKind.FRACTION_STRIP, "Sisa Bagian Pecahan", "$remPart/$den dari $base = $remAns!", remPart, den, remPart, den),
                    challengeTag = "⚖️ Hitung Sisa"
                )
            }
            else -> MathQuestion(
                topicId, 5,
                "⚡ Misi penutup ${t.speaker}! Padukan ($numA/$den + $numB/$den) dari $base tenaga bintang untuk menyalakan teleskop!",
                "💡 Jumlahkan pembilang lalu kalikan $base ÷ $den",
                intChoices(ans, rng, 2), ans.toString(),
                "(${numA + numB}/$den) × $base = $ans.",
                CpaVisualSpec(CpaVisualKind.FRACTION_STRIP, "Daya Teleskop", "${numA + numB}/$den × $base = $ans.", (numA + numB).coerceAtMost(den), den, numA, den),
                challengeTag = "⚡ Misi Penutup"
            )
        }
    }

    private fun buildK5PercentBasic(topicId: String, t: EntityTheme, slot: Int, rng: Random): MathQuestion {
        val pct = listOf(10, 20, 25, 30, 40, 50, 60, 75, 80)[rng.nextInt(9)]
        val base = if (pct % 25 == 0) rng.nextInt(2, 6) * 40 else rng.nextInt(2, 9) * 20
        val ans = (pct * base) / 100
        return when (slot) {
            0 -> MathQuestion(
                topicId, 5,
                "Lentera ${t.speaker} menampung $base daya bintang. Malam ini terisi $pct%. Berapa daya bintang di dalam lentera?",
                "💡 Ubah $pct% menjadi $pct/100 lalu kalikan $base",
                intChoices(ans, rng, 2), ans.toString(),
                "$pct% × $base = ($pct × $base) ÷ 100 = $ans.",
                CpaVisualSpec(CpaVisualKind.GRID_10X10, "Kisi Persen ($pct%)", "$pct petak dari 100 terwarnai → $ans dari $base!", pct, 100, pct, 100),
                challengeTag = "📖 Cerita ${t.speaker}"
            )
            1 -> MathQuestion(
                topicId, 5,
                "🧩 Layar radar ${t.speaker} menunjukkan $ans dari $base bintang sudah terpetakan. Berapa PERSEN (%) bintang yang sudah terpetakan?",
                "💡 ($ans ÷ $base) × 100%",
                intChoices(pct, rng, 5), pct.toString(),
                "$ans/$base × 100% = $pct% (jawab angkanya: $pct).",
                CpaVisualSpec(CpaVisualKind.GRID_10X10, "Cari Persentase", "$ans dari $base sama dengan $pct dari 100 ($pct%)!", pct, 100, pct, 100),
                challengeTag = "🧩 Detektif Persen"
            )
            2 -> {
                val remPct = 100 - pct
                val remAns = base - ans
                MathQuestion(
                    topicId, 5,
                    "🔎 Dari $base ${t.itemPlural} di ${t.placeLabel}, sebanyak $pct% sudah diperiksa ${t.speaker}. Berapa buah yang BELUM diperiksa?",
                    "💡 Yang belum diperiksa adalah $remPct% dari $base!",
                    intChoices(remAns, rng, 2), remAns.toString(),
                    "Sisa = $remPct% × $base = $remAns (atau $base − $ans = $remAns).",
                    CpaVisualSpec(CpaVisualKind.GRID_10X10, "Sisa Persentase ($remPct%)", "$remPct% dari $base = $remAns!", remPct, 100, remPct, 100),
                    challengeTag = "🔎 Sisa Persen"
                )
            }
            3 -> {
                val halfBase = base / 2
                val ansHalf = (pct * halfBase) / 100
                val diff = ans - ansHalf
                MathQuestion(
                    topicId, 5,
                    "⚖️ Menara Utara menyalakan $pct% dari $base lampu, sedangkan Menara Selatan menyalakan $pct% dari $halfBase lampu. Berapa selisih lampu menyala?",
                    "💡 Hitung $pct% dari selisih lampu ($base − $halfBase = $halfBase)!",
                    intChoices(diff, rng, 2), diff.toString(),
                    "Utara = $ans, Selatan = $ansHalf → selisih = $diff lampu.",
                    CpaVisualSpec(CpaVisualKind.GRID_10X10, "Banding Persen", "$pct% dari $halfBase = $diff!", pct, 100, pct, 100),
                    challengeTag = "⚖️ Adu Persentase"
                )
            }
            else -> MathQuestion(
                topicId, 5,
                "⚡ Misi penutup ${t.speaker}! Perisai bintang butuh $pct% dari $base kristal untuk aktif penuh. Berapa kristal yang harus disiapkan Syaafi?",
                "💡 Hitung $pct% × $base",
                intChoices(ans, rng, 2), ans.toString(),
                "$pct% dari $base adalah $ans kristal.",
                CpaVisualSpec(CpaVisualKind.GRID_10X10, "Aktivasi Perisai ($pct%)", "$pct% × $base = $ans!", pct, 100, pct, 100),
                challengeTag = "⚡ Misi Penutup"
            )
        }
    }

    private fun buildK5RatioScale(topicId: String, t: EntityTheme, slot: Int, rng: Random): MathQuestion {
        val r1 = rng.nextInt(2, 5)
        val r2 = rng.nextInt(3, 7)
        val mult = rng.nextInt(3, 9)
        val knownA = r1 * mult
        val ansB = r2 * mult
        return when (slot) {
            0 -> MathQuestion(
                topicId, 5,
                "Di ${t.placeLabel}, rasio bintang biru dan emas milik ${t.speaker} adalah $r1 : $r2. Jika ada $knownA bintang biru, berapa bintang emasnya?",
                "💡 Cari nilai 1 bagian dulu: $knownA ÷ $r1 = $mult!",
                intChoices(ansB, rng, 6), ansB.toString(),
                "1 bagian = $knownA ÷ $r1 = $mult → $r2 bagian = $r2 × $mult = $ansB.",
                CpaVisualSpec(CpaVisualKind.FRACTION_STRIP, "Rasio $r1 : $r2", "Setiap 1 unit = $mult → $r2 unit = $ansB!", r1, r1 + r2, r1, r1 + r2),
                challengeTag = "📖 Cerita ${t.speaker}"
            )
            1 -> MathQuestion(
                topicId, 5,
                "🧩 Skala peta ${t.speaker}: $r1 cm di peta mewakili $knownA km jarak asli. Maka $r2 cm di peta mewakili berapa km jarak asli?",
                "💡 1 cm di peta mewakili $knownA ÷ $r1 = $mult km!",
                intChoices(ansB, rng, 6), ansB.toString(),
                "1 cm = $mult km, jadi $r2 cm = $r2 × $mult = $ansB km.",
                CpaVisualSpec(CpaVisualKind.FRACTION_STRIP, "Skala Peta Nusantara", "1 cm = $mult km → $r2 cm = $ansB km!", r1, r1 + r2, r1, r1 + r2),
                challengeTag = "🧩 Skala Peta"
            )
            2 -> {
                val totalAll = (r1 + r2) * mult
                MathQuestion(
                    topicId, 5,
                    "🔎 Resep cahaya ${t.speaker} memakai rasio $r1 : $r2 (biru : kuning). Jika tersedia $knownA biru, berapa TOTAL keduanya (biru + kuning)?",
                    "💡 Total bagian = $r1 + $r2 = ${r1 + r2} bagian!",
                    intChoices(totalAll, rng, 10), totalAll.toString(),
                    "1 bagian = $mult → total (${r1 + r2}) × $mult = $totalAll.",
                    CpaVisualSpec(CpaVisualKind.FRACTION_STRIP, "Total Rasio ($r1 + $r2)", "Total ${r1 + r2} unit × $mult = $totalAll!", r1, r1 + r2, r1, r1 + r2),
                    challengeTag = "🔎 Total Rasio"
                )
            }
            3 -> MathQuestion(
                topicId, 5,
                "⚖️ Perbandingan ${t.itemPlural} Syaafi dan ${t.speaker} adalah $r1 : $r2. Jika ${t.speaker} punya $ansB buah, berapa banyak milik Syaafi?",
                "💡 1 bagian = $ansB ÷ $r2, lalu kalikan $r1!",
                intChoices(knownA, rng, 4), knownA.toString(),
                "1 bagian = $ansB ÷ $r2 = $mult → milik Syaafi = $r1 × $mult = $knownA.",
                CpaVisualSpec(CpaVisualKind.FRACTION_STRIP, "Balik Rasio $r1 : $r2", "1 unit = $mult → $r1 unit = $knownA!", r1, r1 + r2, r1, r1 + r2),
                challengeTag = "⚖️ Adu Rasio"
            )
            else -> MathQuestion(
                topicId, 5,
                "⚡ Misi penutup ${t.speaker}! Kunci menara memakai rasio $r1 : $r2 = $knownA : □. Angka berapakah yang mengisi kotak □?",
                "💡 Kalikan $r2 dengan pengali yang sama ($knownA ÷ $r1)",
                intChoices(ansB, rng, 6), ansB.toString(),
                "$r2 × $mult = $ansB.",
                CpaVisualSpec(CpaVisualKind.FRACTION_STRIP, "Kunci Rasio", "$r1 : $r2 = $knownA : $ansB.", r1, r1 + r2, r1, r1 + r2),
                challengeTag = "⚡ Misi Penutup"
            )
        }
    }

    // ==================== KELAS 6 ====================

    private fun buildK6IntegerOps(topicId: String, t: EntityTheme, slot: Int, rng: Random): MathQuestion {
        val neg = rng.nextInt(4, 15)
        val pos = rng.nextInt(neg + 2, 26)
        val ans = -neg + pos
        return when (slot) {
            0 -> MathQuestion(
                topicId, 6,
                "Suhu di ${t.placeLabel} pagi hari adalah −$neg°C. Saat matahari terbit, suhu naik $pos°C menurut catatan ${t.speaker}. Berapa suhu sekarang (°C)?",
                "💡 Dari −$neg bergerak ke kanan (naik) sejauh $pos!",
                intChoices(ans, rng, -10), ans.toString(),
                "−$neg + $pos = $ans°C.",
                CpaVisualSpec(CpaVisualKind.NUMBER_LINE, "Termometer Puncak Awan", "Dari −$neg naik +$pos langkah menuju $ans!", -neg, pos, ans, 30),
                challengeTag = "📖 Cerita ${t.speaker}"
            )
            1 -> MathQuestion(
                topicId, 6,
                "🧩 Kode suhu ${t.speaker} hilang! Jika (−$neg) + □ = $ans, berapakah kenaikan suhu □?",
                "💡 Jarak dari −$neg ke 0 adalah $neg, lalu tambah $ans!",
                intChoices(pos, rng, 2), pos.toString(),
                "Dari −$neg ke 0 naik $neg, ke $ans naik lagi $ans → total $pos.",
                CpaVisualSpec(CpaVisualKind.NUMBER_LINE, "Jarak Bilangan Bulat", "Jarak −$neg ke $ans adalah $pos!", -neg, pos, ans, 30),
                challengeTag = "🧩 Angka Misteri"
            )
            2 -> {
                val start = -rng.nextInt(9, 15)
                val step = 4
                val target = start + step * 3
                MathQuestion(
                    topicId, 6,
                    "🔎 Sensor ketinggian ${t.speaker} mencatat pola: $start, ${start + 4}, ${start + 8}, □. Angka berikutnya pada garis bilangan adalah...",
                    "💡 Setiap langkah naik +4 ke arah positif",
                    intChoices(target, rng, -10), target.toString(),
                    "${start + 8} + 4 = $target.",
                    CpaVisualSpec(CpaVisualKind.NUMBER_LINE, "Pola Bilangan Bulat +4", "Dari ${start + 8} maju 4 langkah ke $target!", start + 8, 4, target, 30),
                    challengeTag = "🔎 Detektif Pola"
                )
            }
            3 -> {
                val depth = rng.nextInt(5, 14)
                val peak = rng.nextInt(8, 18)
                val gap = peak + depth
                MathQuestion(
                    topicId, 6,
                    "⚖️ Goa Es berada di −$depth meter di bawah permukaan, sedangkan menara ${t.speaker} di +$peak meter di atas permukaan. Berapa meter jarak ketinggian keduanya?",
                    "💡 Jarak dari −$depth ke +$peak = $peak − (−$depth) = $peak + $depth!",
                    intChoices(gap, rng, 5), gap.toString(),
                    "Selisih ketinggian = $peak − (−$depth) = $peak + $depth = $gap meter.",
                    CpaVisualSpec(CpaVisualKind.NUMBER_LINE, "Jarak Atas & Bawah Nol", "Dari −$depth ke 0 ($depth) + dari 0 ke $peak ($peak) = $gap!", -depth, gap, peak, 30),
                    challengeTag = "⚖️ Selisih Ketinggian"
                )
            }
            else -> MathQuestion(
                topicId, 6,
                "⚡ Misi penutup ${t.speaker}! Lift awan berada di lantai −$neg lalu naik $pos lantai menuju pelataran candi. Di lantai berapakah Syaafi berhenti?",
                "💡 Hitung posisi akhir (−$neg) + $pos",
                intChoices(ans, rng, -5), ans.toString(),
                "−$neg + $pos = lantai $ans.",
                CpaVisualSpec(CpaVisualKind.NUMBER_LINE, "Lift Puncak Candi", "−$neg + $pos = $ans.", -neg, pos, ans, 30),
                challengeTag = "⚡ Misi Penutup"
            )
        }
    }

    private fun buildK6MixedPercent(topicId: String, t: EntityTheme, slot: Int, rng: Random): MathQuestion {
        val price = listOf(40, 60, 80, 100, 120)[rng.nextInt(5)]
        val discPct = listOf(10, 20, 25, 50)[rng.nextInt(4)]
        val disc = (price * discPct) / 100
        val finalPrice = price - disc
        return when (slot) {
            0 -> MathQuestion(
                topicId, 6,
                "Di ${t.placeLabel}, ${t.speaker} menawarkan jubah pusaka seharga $price koin dengan diskon $discPct%. Berapa koin yang harus dibayar Syaafi?",
                "💡 Potongan = $discPct% × $price, atau bayar ${100 - discPct}% × $price!",
                intChoices(finalPrice, rng, 10), finalPrice.toString(),
                "Diskon = $disc koin → harga bayar = $price − $disc = $finalPrice koin.",
                CpaVisualSpec(CpaVisualKind.GRID_10X10, "Kisi Diskon (${100 - discPct}%)", "Kamu membayar ${100 - discPct}% dari $price = $finalPrice!", 100 - discPct, 100, 100 - discPct, 100),
                challengeTag = "📖 Cerita ${t.speaker}"
            )
            1 -> MathQuestion(
                topicId, 6,
                "🧩 Kupon ${t.speaker} memotong harga $price koin menjadi $finalPrice koin. Berapa KOIN besar potongan diskonnya?",
                "💡 Potongan koin = Harga awal − Harga akhir",
                intChoices(disc, rng, 2), disc.toString(),
                "Besar potongan = $price − $finalPrice = $disc koin ($discPct%).",
                CpaVisualSpec(CpaVisualKind.GRID_10X10, "Besar Potongan ($discPct%)", "$discPct% dari $price = $disc koin!", discPct, 100, discPct, 100),
                challengeTag = "🧩 Hitung Potongan"
            )
            2 -> {
                val taxPrice = price + disc
                MathQuestion(
                    topicId, 6,
                    "🔎 Koleksi langka ${t.speaker} bernilai $price koin dan nilainya NAIK $discPct% saat bulan purnama. Berapa nilainya sekarang?",
                    "💡 Harga baru = $price + ($discPct% × $price)",
                    intChoices(taxPrice, rng, 40), taxPrice.toString(),
                    "Kenaikan = $disc koin → nilai baru = $price + $disc = $taxPrice koin.",
                    CpaVisualSpec(CpaVisualKind.GRID_10X10, "Kenaikan +$discPct%", "$price + $disc = $taxPrice koin!", discPct, 100, discPct, 100),
                    challengeTag = "🔎 Kenaikan Nilai"
                )
            }
            3 -> {
                val paid = finalPrice + 20
                val change = paid - finalPrice
                MathQuestion(
                    topicId, 6,
                    "⚖️ Harga item $price koin didiskon $discPct%. Jika Syaafi membayar dengan $paid koin kepada ${t.speaker}, berapa koin kembaliannya?",
                    "💡 Cari harga setelah diskon dulu ($finalPrice), lalu hitung $paid − harga diskon!",
                    intChoices(change, rng, 5), change.toString(),
                    "Harga diskon = $finalPrice koin → kembalian = $paid − $finalPrice = $change koin.",
                    CpaVisualSpec(CpaVisualKind.GRID_10X10, "Diskon + Kembalian", "Bayar $finalPrice dari $paid → kembalian $change!", 100 - discPct, 100, 100 - discPct, 100),
                    challengeTag = "⚖️ Transaksi 2 Langkah"
                )
            }
            else -> MathQuestion(
                topicId, 6,
                "⚡ Misi penutup ${t.speaker}! Tiket gerbang awan $price koin mendapat potongan spesial $discPct% untuk juara. Berapa biaya tiketnya?",
                "💡 Bayar ${100 - discPct}% dari $price",
                intChoices(finalPrice, rng, 10), finalPrice.toString(),
                "$price − $disc = $finalPrice koin.",
                CpaVisualSpec(CpaVisualKind.GRID_10X10, "Tiket Spesial", "${100 - discPct}% × $price = $finalPrice koin!", 100 - discPct, 100, 100 - discPct, 100),
                challengeTag = "⚡ Misi Penutup"
            )
        }
    }

    private fun buildK6PreAlgebra(topicId: String, t: EntityTheme, slot: Int, rng: Random): MathQuestion {
        val coef = rng.nextInt(2, 6)
        val x = rng.nextInt(3, 12)
        val add = rng.nextInt(4, 15)
        val rhs = coef * x + add
        return when (slot) {
            0 -> MathQuestion(
                topicId, 6,
                "Di altar ${t.speaker}, $coef kantung emas identik (masing-masing x koin) ditambah $add koin lepas sama berat dengan $rhs koin. Berapa isi 1 kantung (x)?",
                "💡 Singkirkan $add dari kedua sisi neraca, lalu bagi $coef!",
                intChoices(x, rng, 1), x.toString(),
                "${coef}x = $rhs − $add = ${rhs - add} → x = ${rhs - add} ÷ $coef = $x.",
                CpaVisualSpec(CpaVisualKind.BALANCE_SCALE, "Neraca ${t.speaker}", "Kiri: ${coef}x + $add  ⚖️  Kanan: $rhs", coef, add, rhs, x),
                challengeTag = "📖 Cerita ${t.speaker}"
            )
            1 -> {
                val sub = rng.nextInt(3, 10)
                val rhsSub = coef * x - sub
                MathQuestion(
                    topicId, 6,
                    "🧩 Teka-teki bilangan ${t.speaker}: Jika suatu bilangan x dikali $coef lalu dikurangi $sub, hasilnya adalah $rhsSub. Berapakah x?",
                    "💡 Tambahkan $sub kembali ke $rhsSub, lalu bagi $coef!",
                    intChoices(x, rng, 1), x.toString(),
                    "${coef}x = $rhsSub + $sub = ${coef * x} → x = $x.",
                    CpaVisualSpec(CpaVisualKind.BALANCE_SCALE, "Balikkan Operasi", "${coef}x − $sub = $rhsSub → x = $x!", coef, sub, rhsSub, x),
                    challengeTag = "🧩 Bilangan Rahasia"
                )
            }
            2 -> MathQuestion(
                topicId, 6,
                "🔎 Rumus menara ${t.speaker} adalah ${coef}n + $add. Jika hasil rumusnya tepat $rhs, berapakah nilai n?",
                "💡 Kurangi $rhs dengan $add dulu, baru dibagi $coef",
                intChoices(x, rng, 1), x.toString(),
                "${coef}n = ${rhs - add} → n = $x.",
                CpaVisualSpec(CpaVisualKind.BALANCE_SCALE, "Detektif Rumus", "${coef}n + $add = $rhs → n = $x!", coef, add, rhs, x),
                challengeTag = "🔎 Detektif Rumus"
            )
            3 -> {
                val twoX = 2 * x
                MathQuestion(
                    topicId, 6,
                    "⚖️ Neraca ${t.speaker} seimbang saat ${coef}x + $add = $rhs. Berapakah nilai dari 2x?",
                    "💡 Cari x dulu, lalu jangan lupa kalikan 2!",
                    intChoices(twoX, rng, 4), twoX.toString(),
                    "x = (${rhs - add}) ÷ $coef = $x, maka 2x = $twoX.",
                    CpaVisualSpec(CpaVisualKind.BALANCE_SCALE, "Tantangan 2x", "Temukan x = $x, lalu 2x = $twoX!", coef, add, rhs, x),
                    challengeTag = "⚖️ Adu Aljabar"
                )
            }
            else -> MathQuestion(
                topicId, 6,
                "⚡ Misi penutup ${t.placeLabel}! Seimbangkan gerbang terakhir ${t.speaker}: ${coef}x + $add = $rhs. Berapakah kunci x?",
                "💡 (${rhs} − $add) ÷ $coef = x",
                intChoices(x, rng, 1), x.toString(),
                "${coef}x = ${rhs - add} → x = $x!",
                CpaVisualSpec(CpaVisualKind.BALANCE_SCALE, "Gerbang Neraca Akhir", "Kiri: ${coef}x + $add  ⚖️  Kanan: $rhs", coef, add, rhs, x),
                challengeTag = "⚡ Misi Penutup"
            )
        }
    }

    private fun intChoices(correct: Int, rng: Random, minVal: Int = 0): List<String> {
        val set = linkedSetOf(correct)
        val deltas = listOf(-4, -3, -2, -1, 1, 2, 3, 4, 5, 10, -5, -10)
        var tries = 0
        while (set.size < 4 && tries < 40) {
            tries++
            val cand = correct + deltas[rng.nextInt(deltas.size)]
            if (cand >= minVal && cand != correct) set.add(cand)
        }
        var extra = 1
        while (set.size < 4) {
            val cand = correct + extra++
            if (cand != correct) set.add(cand)
        }
        return set.map { it.toString() }.shuffled(rng)
    }
}
