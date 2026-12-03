package com.example.domain

import kotlin.math.abs
import kotlin.random.Random

// --- CPA Visual Scaffold Types ---
enum class CpaVisualKind {
    TEN_FRAME,
    BASE_TEN_BLOCKS,
    DOT_GROUPS,
    FRACTION_STRIP,
    GRID_10X10,
    NUMBER_LINE,
    BALANCE_SCALE
}

data class CpaVisualSpec(
    val kind: CpaVisualKind,
    val title: String,
    val caption: String,
    val valueA: Int,
    val valueB: Int,
    val highlightCount: Int = 0,
    val totalSlots: Int = 10
)

// --- Sakamoto Bar Model Types (for Boss Battles) ---
enum class SakamotoModelKind {
    PART_WHOLE,            // Kelas 1
    COMPARISON_DIFF,       // Kelas 2
    SEGMENTED_UNITS,       // Kelas 3
    TWO_STEP,              // Kelas 4
    BAR_OF_REMAINDER,      // Kelas 5
    TRANSFER_BEFORE_AFTER  // Kelas 6
}

data class SakamotoBarChoice(
    val label: String,
    val topBarText: String,
    val topBarUnits: Int,
    val bottomBarText: String,
    val bottomBarUnits: Int
)

data class SakamotoModelSpec(
    val kind: SakamotoModelKind,
    val diagramPrompt: String,
    val choices: List<SakamotoBarChoice>,
    val correctChoiceIndex: Int
)

// --- Unified Procedural Math Question ---
data class MathQuestion(
    val topicId: String,
    val grade: Int,
    val promptText: String,
    val equationHint: String,
    val choices: List<String>,
    val correctChoice: String,
    val explanation: String,
    val cpaVisual: CpaVisualSpec,
    val sakamotoModel: SakamotoModelSpec? = null,
    val challengeTag: String = "📖 Cerita Misi"
)

// --- Mastery Evaluator (Kumon SCT + Phase A/B-C Thresholds) ---
data class SessionEvaluation(
    val topicId: String,
    val grade: Int,
    val correctCount: Int,
    val totalCount: Int,
    val accuracyPct: Int,
    val avgSecondsPerQuestion: Float,
    val effectiveSctSeconds: Float,
    val stars: Int,
    val mastered: Boolean,
    val expEarned: Int,
    val coinsEarned: Int,
    val encouragementMessage: String
)

object MasteryEvaluator {
    fun evaluate(
        topicSpec: TopicSpec,
        correctCount: Int,
        totalCount: Int,
        totalElapsedSeconds: Float,
        activePet: PetOption?,
        isBoss: Boolean
    ): SessionEvaluation {
        val safeTotal = totalCount.coerceAtLeast(1)
        val accuracy = (correctCount * 100) / safeTotal
        val avgSec = (totalElapsedSeconds.coerceAtLeast(1f)) / safeTotal
        val effectiveSct = topicSpec.sctSecondsPerQuestion + (activePet?.bonusSctSeconds ?: 0f)

        // Fase A (Kelas 1–2): >= 90%, Fase B–C (Kelas 3–6): >= 85%
        val masteryThreshold = if (topicSpec.grade <= 2) 90 else 85
        val withinSct = avgSec <= effectiveSct

        val stars = when {
            accuracy >= masteryThreshold && withinSct -> 3
            accuracy >= (masteryThreshold - 10) -> 2
            correctCount > 0 -> 1
            else -> 1
        }
        val mastered = accuracy >= masteryThreshold && (withinSct || stars >= 2 && accuracy == 100)

        val baseExp = (if (isBoss) 35 else 18) + (stars * 8)
        val baseCoins = (if (isBoss) 25 else 10) + (stars * 4)
        val petExp = activePet?.bonusExpPerSession ?: 0
        val petCoins = activePet?.bonusCoinsPerSession ?: 0

        val message = when (stars) {
            3 -> "Luar biasa! Cepat, teliti, dan melampaui target santai!"
            2 -> "Bagus sekali! Sedikit latihan lagi agar makin kilat dan mantap!"
            else -> "Semangat terus! Setiap percobaan membuat otakmu makin kuat!"
        }

        return SessionEvaluation(
            topicId = topicSpec.id,
            grade = topicSpec.grade,
            correctCount = correctCount,
            totalCount = safeTotal,
            accuracyPct = accuracy,
            avgSecondsPerQuestion = avgSec,
            effectiveSctSeconds = effectiveSct,
            stars = stars,
            mastered = mastered,
            expEarned = baseExp + petExp,
            coinsEarned = baseCoins + petCoins,
            encouragementMessage = message
        )
    }
}

/**
 * Procedural 26-Topic Math Generator covering Kurikulum Merdeka SD Grades 1–6
 * with CPA visual scaffolds & Sakamoto Bar Models.
 */
object PedagogyEngine {

    fun generateSessionQuestions(
        topicId: String,
        count: Int = 5,
        seed: Int = Random.nextInt(),
        entity: WorldEntitySpec? = null
    ): List<MathQuestion> {
        val rng = Random(seed)
        return (0 until count).map { idx ->
            generateQuestion(
                topicId = topicId,
                seed = rng.nextInt() + idx * 97,
                entity = entity,
                styleSlot = idx
            )
        }
    }

    fun generateQuestion(
        topicId: String,
        seed: Int = Random.nextInt(),
        entity: WorldEntitySpec? = null,
        styleSlot: Int = (seed and 0x7FFFFFFF) % 5
    ): MathQuestion {
        val rng = Random(seed)
        StoryQuestionEnricher.generateThemedQuestion(
            topicId = topicId,
            entity = entity,
            styleSlot = styleSlot,
            rng = rng
        )?.let { return it }
        return when (topicId) {
            // ================= KELAS 1 =================
            "K1_ADD_1_10" -> {
                val a = rng.nextInt(1, 7)
                val b = rng.nextInt(1, 10 - a + 1).coerceAtLeast(1)
                val ans = a + b
                MathQuestion(
                    topicId, 1,
                    "Berapa hasil dari $a + $b?",
                    "$a + $b = ?",
                    intChoices(ans, rng, minVal = 1),
                    ans.toString(),
                    "$a ditambah $b sama dengan $ans.",
                    CpaVisualSpec(CpaVisualKind.TEN_FRAME, "Bingkai Sepuluh (Ten-Frame)", "Hitung $a bulatan hijau lalu tambah $b bulatan emas!", a, b, ans, 10)
                )
            }
            "K1_ADD_TEN_FRAME" -> {
                val a = rng.nextInt(6, 10)
                val b = rng.nextInt(11 - a, 10)
                val ans = a + b
                MathQuestion(
                    topicId, 1,
                    "Lengkapi ke 10 dulu! Berapa $a + $b?",
                    "$a + $b = ?",
                    intChoices(ans, rng, minVal = 10),
                    ans.toString(),
                    "Isi 10 dulu: $a + ${10 - a} = 10, lalu tambah sisa ${b - (10 - a)} jadi $ans.",
                    CpaVisualSpec(CpaVisualKind.TEN_FRAME, "Dua Bingkai Sepuluh", "Penuhkan 10 kotak pertama, lalu hitung sisanya di bingkai kedua!", a, b, ans, 20)
                )
            }
            "K1_SUB_1_10" -> {
                val a = rng.nextInt(4, 11)
                val b = rng.nextInt(1, a)
                val ans = a - b
                MathQuestion(
                    topicId, 1,
                    "Berapa hasil dari $a − $b?",
                    "$a − $b = ?",
                    intChoices(ans, rng, minVal = 0),
                    ans.toString(),
                    "Dari $a diambil $b, tersisa $ans.",
                    CpaVisualSpec(CpaVisualKind.TEN_FRAME, "Bingkai Pengurangan", "Ada $a keping, coret $b keping, hitung yang tersisa!", ans, b, a, 10)
                )
            }
            "K1_SUB_20" -> {
                val a = rng.nextInt(12, 20)
                val b = rng.nextInt(3, 10)
                val ans = a - b
                MathQuestion(
                    topicId, 1,
                    "Hitung dengan cermat: $a − $b = ?",
                    "$a − $b = ?",
                    intChoices(ans, rng, minVal = 1),
                    ans.toString(),
                    "Kurangi ke 10 dulu, lalu kurangi sisanya: $a − $b = $ans.",
                    CpaVisualSpec(CpaVisualKind.NUMBER_LINE, "Garis Bilangan Mundur", "Mulai dari $a, melompat mundur $b langkah ke $ans!", a, b, ans, 20)
                )
            }
            "K1_SAKAMOTO_1" -> {
                val a = rng.nextInt(5, 10)
                val b = rng.nextInt(3, 9)
                val ans = a + b
                val model = SakamotoModelSpec(
                    kind = SakamotoModelKind.PART_WHOLE,
                    diagramPrompt = "Pilih Diagram Garis Sakamoto (Bagian–Keseluruhan) yang tepat:",
                    choices = listOf(
                        SakamotoBarChoice("Gabungkan 2 bagian ($a + $b)", "Pohon 1 ($a) + Pohon 2 ($b)", a + b, "Total Semua (?)", a + b),
                        SakamotoBarChoice("Kurangkan ($a − $b)", "Pohon 1 ($a)", a, "Dikurangi ($b)", b),
                        SakamotoBarChoice("Hanya ambil bagian ($a)", "Pohon 1 ($a)", a, "Kosong (0)", 1)
                    ),
                    correctChoiceIndex = 0
                )
                MathQuestion(
                    topicId, 1,
                    "Syaafi memetik $a jeruk di kebun timur dan $b jeruk di kebun barat. Berapa jumlah semua jeruk Syaafi?",
                    "$a + $b = ?",
                    intChoices(ans, rng, minVal = 5),
                    ans.toString(),
                    "Bagian 1 ($a) digabung Bagian 2 ($b) menjadi keseluruhan $ans jeruk.",
                    CpaVisualSpec(CpaVisualKind.TEN_FRAME, "Model Bagian–Keseluruhan", "$a jeruk + $b jeruk = $ans jeruk.", a, b, ans, 20),
                    sakamotoModel = model
                )
            }

            // ================= KELAS 2 =================
            "K2_ADD_NO_CARRY" -> {
                val t1 = rng.nextInt(1, 6); val o1 = rng.nextInt(1, 5)
                val t2 = rng.nextInt(1, 9 - t1); val o2 = rng.nextInt(1, 9 - o1)
                val a = t1 * 10 + o1; val b = t2 * 10 + o2; val ans = a + b
                MathQuestion(
                    topicId, 2,
                    "Hitung penjumlahan bersusun: $a + $b = ?",
                    "$a + $b = ?",
                    intChoices(ans, rng, minVal = 20),
                    ans.toString(),
                    "Puluhan: ${(t1 + t2) * 10}, Satuan: ${o1 + o2} → $ans.",
                    CpaVisualSpec(CpaVisualKind.BASE_TEN_BLOCKS, "Balok Puluhan & Satuan", "Gabungkan ${t1 + t2} batang puluhan dan ${o1 + o2} kubus satuan!", t1 + t2, o1 + o2, ans, 100)
                )
            }
            "K2_ADD_CARRY" -> {
                val t1 = rng.nextInt(1, 5); val o1 = rng.nextInt(5, 10)
                val t2 = rng.nextInt(1, 4); val o2 = rng.nextInt(11 - o1, 10)
                val a = t1 * 10 + o1; val b = t2 * 10 + o2; val ans = a + b
                MathQuestion(
                    topicId, 2,
                    "Hitung dengan menyimpan: $a + $b = ?",
                    "$a + $b = ?",
                    intChoices(ans, rng, minVal = 20),
                    ans.toString(),
                    "Satuan $o1 + $o2 = ${o1 + o2} (simpan 1 puluhan), total = $ans.",
                    CpaVisualSpec(CpaVisualKind.BASE_TEN_BLOCKS, "Balok Nilai Tempat", "10 kubus satuan digabung menjadi 1 batang puluhan baru → $ans!", ans / 10, ans % 10, ans, 100)
                )
            }
            "K2_SUB_BORROW" -> {
                val t1 = rng.nextInt(4, 9); val o1 = rng.nextInt(1, 5)
                val t2 = rng.nextInt(1, t1 - 1); val o2 = rng.nextInt(o1 + 1, 10)
                val a = t1 * 10 + o1; val b = t2 * 10 + o2; val ans = a - b
                MathQuestion(
                    topicId, 2,
                    "Hitung pengurangan meminjam: $a − $b = ?",
                    "$a − $b = ?",
                    intChoices(ans, rng, minVal = 5),
                    ans.toString(),
                    "Pinjam 1 puluhan agar satuan menjadi ${10 + o1} − $o2 = ${10 + o1 - o2}, hasil = $ans.",
                    CpaVisualSpec(CpaVisualKind.BASE_TEN_BLOCKS, "Tukar 1 Puluhan ke 10 Satuan", "Hasil akhir: ${ans / 10} batang puluhan dan ${ans % 10} kubus satuan.", ans / 10, ans % 10, ans, 100)
                )
            }
            "K2_MUL_2_5_10" -> {
                val factor = listOf(2, 5, 10)[rng.nextInt(3)]
                val groups = rng.nextInt(2, 9)
                val ans = groups * factor
                MathQuestion(
                    topicId, 2,
                    "Berapa hasil perkalian $groups × $factor?",
                    "$groups × $factor = ?",
                    intChoices(ans, rng, minVal = 2),
                    ans.toString(),
                    "$groups kelompok berisi masing-masing $factor menghasilkan $ans.",
                    CpaVisualSpec(CpaVisualKind.DOT_GROUPS, "Kelompok Titik Sama Besar", "Ada $groups kelompok, tiap kelompok berisi $factor titik!", groups, factor, ans, groups * factor)
                )
            }
            "K2_SAKAMOTO_2" -> {
                val base = rng.nextInt(18, 42)
                val diff = rng.nextInt(6, 17)
                val ans = base + diff
                val model = SakamotoModelSpec(
                    kind = SakamotoModelKind.COMPARISON_DIFF,
                    diagramPrompt = "Pilih Diagram Garis Perbandingan Sakamoto yang benar:",
                    choices = listOf(
                        SakamotoBarChoice("Kue Pandan lebih pendek ($base − $diff)", "Kue Pisang ($base)", 8, "Pandan ($base − $diff)", 5),
                        SakamotoBarChoice("Kue Pandan lebih panjang ($base + $diff)", "Kue Pisang ($base)", 5, "Pandan ($base + selisih $diff)", 8),
                        SakamotoBarChoice("Sama banyak ($base = $diff)", "Kue Pisang ($base)", 6, "Pandan ($base)", 6)
                    ),
                    correctChoiceIndex = 1
                )
                MathQuestion(
                    topicId, 2,
                    "Bu Sari membuat $base kue pisang. Banyak kue pandan adalah $diff buah lebih banyak daripada kue pisang. Berapa banyak kue pandan?",
                    "$base + $diff = ?",
                    intChoices(ans, rng, minVal = 20),
                    ans.toString(),
                    "Karena lebih banyak $diff buah, maka kue pandan = $base + $diff = $ans kue.",
                    CpaVisualSpec(CpaVisualKind.BASE_TEN_BLOCKS, "Model Perbandingan", "Tambahkan selisih $diff pada $base menjadi $ans.", ans / 10, ans % 10, ans, 100),
                    sakamotoModel = model
                )
            }

            // ================= KELAS 3 =================
            "K3_MUL_6_9" -> {
                val a = rng.nextInt(6, 10)
                val b = rng.nextInt(3, 10)
                val ans = a * b
                MathQuestion(
                    topicId, 3,
                    "Hitung perkalian: $a × $b = ?",
                    "$a × $b = ?",
                    intChoices(ans, rng, minVal = 12),
                    ans.toString(),
                    "$a dikali $b sama dengan $ans.",
                    CpaVisualSpec(CpaVisualKind.DOT_GROUPS, "Susunan Array $a × $b", "Bayangkan $a baris, tiap baris memuat $b titik!", a, b, ans, ans)
                )
            }
            "K3_DIV_BASIC" -> {
                val divisor = rng.nextInt(3, 10)
                val quotient = rng.nextInt(3, 10)
                val dividend = divisor * quotient
                MathQuestion(
                    topicId, 3,
                    "Berapa hasil pembagian $dividend ÷ $divisor?",
                    "$dividend ÷ $divisor = ?",
                    intChoices(quotient, rng, minVal = 2),
                    quotient.toString(),
                    "Karena $divisor × $quotient = $dividend, maka $dividend ÷ $divisor = $quotient.",
                    CpaVisualSpec(CpaVisualKind.DOT_GROUPS, "Membagi Rata ke $divisor Kelompok", "$dividend dibagi rata ke $divisor kelompok → tiap kelompok berisi $quotient.", divisor, quotient, dividend, dividend)
                )
            }
            "K3_FRAC_INTRO" -> {
                val den = listOf(2, 3, 4, 5, 6, 8)[rng.nextInt(6)]
                val num = rng.nextInt(1, den)
                val ansStr = "$num/$den"
                val choices = buildSet {
                    add(ansStr)
                    add("${(num % den) + 1}/$den")
                    add("$num/${den + 1}")
                    add("${(den - num).coerceAtLeast(1)}/${den + 2}")
                }.toList().take(4).shuffled(rng)
                MathQuestion(
                    topicId, 3,
                    "Sebuah kue dipotong menjadi $den bagian sama besar. Syaafi memakan $num bagian. Pecahan yang dimakan adalah...",
                    "$num dari $den bagian = ?",
                    choices,
                    ansStr,
                    "Pembilang (bagian diambil) = $num, Penyebut (seluruh potongan) = $den → $ansStr.",
                    CpaVisualSpec(CpaVisualKind.FRACTION_STRIP, "Pita Pecahan ($ansStr)", "$num petak diwarnai dari total $den petak sama besar!", num, den, num, den)
                )
            }
            "K3_SAKAMOTO_3" -> {
                val crates = rng.nextInt(4, 8)
                val perCrate = rng.nextInt(6, 10)
                val ans = crates * perCrate
                val model = SakamotoModelSpec(
                    kind = SakamotoModelKind.SEGMENTED_UNITS,
                    diagramPrompt = "Pilih Diagram Unit Bersegmen Sakamoto yang sesuai:",
                    choices = listOf(
                        SakamotoBarChoice("$crates unit sama besar (masing-masing $perCrate)", "1 Peti = $perCrate ikan", 2, "$crates Peti sama besar (?)", crates * 2),
                        SakamotoBarChoice("Tambahkan sekali ($crates + $perCrate)", "$crates", 3, "$perCrate", 5),
                        SakamotoBarChoice("Selisih ($perCrate − $crates)", "$perCrate", 6, "$crates", 3)
                    ),
                    correctChoiceIndex = 0
                )
                MathQuestion(
                    topicId, 3,
                    "Kapten Bagas memuat $crates peti ikan ke kapal. Setiap peti berisi tepat $perCrate ekor ikan. Berapa seluruh ikan di kapal?",
                    "$crates × $perCrate = ?",
                    intChoices(ans, rng, minVal = 15),
                    ans.toString(),
                    "$crates unit sama besar masing-masing $perCrate → $crates × $perCrate = $ans ekor.",
                    CpaVisualSpec(CpaVisualKind.DOT_GROUPS, "Diagram Unit Bersegmen", "$crates baris × $perCrate = $ans.", crates, perCrate, ans, ans),
                    sakamotoModel = model
                )
            }

            // ================= KELAS 4 =================
            "K4_MUL_2X2" -> {
                val a = rng.nextInt(12, 28)
                val b = rng.nextInt(3, 12)
                val ans = a * b
                MathQuestion(
                    topicId, 4,
                    "Hitung hasil perkalian: $a × $b = ?",
                    "$a × $b = ?",
                    intChoices(ans, rng, minVal = 30),
                    ans.toString(),
                    "Pecah $a = ${(a / 10) * 10} + ${a % 10}, lalu kalikan masing-masing dengan $b → $ans.",
                    CpaVisualSpec(CpaVisualKind.BASE_TEN_BLOCKS, "Dekomposisi Nilai Tempat", "(${(a / 10) * 10} × $b) + (${a % 10} × $b) = $ans.", (a / 10).coerceAtMost(8), a % 10, ans, 100)
                )
            }
            "K4_MIXED_OPS" -> {
                val a = rng.nextInt(4, 10)
                val b = rng.nextInt(3, 9)
                val c = rng.nextInt(6, 22)
                val ans = a * b + c
                MathQuestion(
                    topicId, 4,
                    "Ingat urutan operasi! Berapa hasil dari $c + $a × $b?",
                    "$c + ($a × $b) = ?",
                    intChoices(ans, rng, minVal = 15),
                    ans.toString(),
                    "Kerjakan perkalian lebih dulu: $a × $b = ${a * b}, lalu $c + ${a * b} = $ans.",
                    CpaVisualSpec(CpaVisualKind.DOT_GROUPS, "Prioritas Perkalian Dulu", "Hitung kelompok $a × $b (${a * b}) dulu, baru tambah $c!", a, b, a * b, a * b)
                )
            }
            "K4_FRAC_EQUIV" -> {
                val baseNum = rng.nextInt(1, 4)
                val baseDen = rng.nextInt(baseNum + 1, 6)
                val mult = rng.nextInt(2, 5)
                val ans = baseNum * mult
                val targetDen = baseDen * mult
                MathQuestion(
                    topicId, 4,
                    "Lengkapi pecahan senilai: $baseNum/$baseDen = ?/$targetDen. Berapa nilai ?",
                    "($baseNum × $mult) / ($baseDen × $mult)",
                    intChoices(ans, rng, minVal = 1),
                    ans.toString(),
                    "Penyebut dikali $mult ($baseDen × $mult = $targetDen), jadi pembilang juga dikali $mult: $baseNum × $mult = $ans.",
                    CpaVisualSpec(CpaVisualKind.FRACTION_STRIP, "Pita Pecahan Senilai", "$baseNum/$baseDen sama panjang dengan $ans/$targetDen!", baseNum, baseDen, ans, targetDen)
                )
            }
            "K4_SAKAMOTO_4" -> {
                val boxes = rng.nextInt(3, 7)
                val perBox = rng.nextInt(6, 11)
                val used = rng.nextInt(5, 16)
                val totalInit = boxes * perBox
                val ans = totalInit - used
                val model = SakamotoModelSpec(
                    kind = SakamotoModelKind.TWO_STEP,
                    diagramPrompt = "Pilih Diagram 2-Langkah Sakamoto yang tepat:",
                    choices = listOf(
                        SakamotoBarChoice("Tambah lalu bagi ($boxes + $perBox)", "$boxes + $perBox", 5, "Sisa", 3),
                        SakamotoBarChoice("Cari total ($boxes × $perBox = $totalInit), lalu potong $used", "Total Awal ($boxes × $perBox)", 9, "Dipakai ($used) | Sisa (?)", 6),
                        SakamotoBarChoice("Kurangi dulu ($perBox − $used)", "$perBox", 4, "$used", 4)
                    ),
                    correctChoiceIndex = 1
                )
                MathQuestion(
                    topicId, 4,
                    "Kak Rani menyiapkan $boxes karung gabah, tiap karung beratnya $perBox kg. Sebanyak $used kg dibagikan ke warga. Berapa kg sisa gabah?",
                    "($boxes × $perBox) − $used = ?",
                    intChoices(ans, rng, minVal = 5),
                    ans.toString(),
                    "Langkah 1: $boxes × $perBox = $totalInit kg. Langkah 2: $totalInit − $used = $ans kg.",
                    CpaVisualSpec(CpaVisualKind.FRACTION_STRIP, "Potongan Bar 2-Langkah", "Total $totalInit kg dikurangi $used kg menyisakan $ans kg.", 6, 10, 6, 10),
                    sakamotoModel = model
                )
            }

            // ================= KELAS 5 =================
            "K5_FRAC_MIX" -> {
                val den = listOf(2, 4, 5)[rng.nextInt(3)]
                val wholeA = rng.nextInt(1, 4)
                val wholeB = rng.nextInt(1, 3)
                val base = den * rng.nextInt(2, 6)
                val ans = (wholeA + wholeB) * base / den
                MathQuestion(
                    topicId, 5,
                    "Hitung nilai dari ($wholeA/$den + $wholeB/$den) × $base = ?",
                    "${wholeA + wholeB}/$den × $base = ?",
                    intChoices(ans, rng, minVal = 2),
                    ans.toString(),
                    "Jumlahkan pembilang: ${wholeA + wholeB}/$den × $base = ${wholeA + wholeB} × ${base / den} = $ans.",
                    CpaVisualSpec(CpaVisualKind.FRACTION_STRIP, "Gabungan Pita Pecahan", "$wholeA/$den + $wholeB/$den = ${wholeA + wholeB}/$den dari $base.", (wholeA + wholeB).coerceAtMost(den), den, wholeA, den)
                )
            }
            "K5_PERCENT_BASIC" -> {
                val pct = listOf(10, 20, 25, 30, 40, 50, 60, 75, 80)[rng.nextInt(9)]
                val base = if (pct % 25 == 0) rng.nextInt(2, 6) * 40 else rng.nextInt(2, 9) * 20
                val ans = (pct * base) / 100
                MathQuestion(
                    topicId, 5,
                    "Berapa nilai dari $pct% dari $base?",
                    "($pct / 100) × $base = ?",
                    intChoices(ans, rng, minVal = 2),
                    ans.toString(),
                    "$pct% dari $base adalah ($pct × $base) ÷ 100 = $ans.",
                    CpaVisualSpec(CpaVisualKind.GRID_10X10, "Kisi Persentase 10×10 ($pct%)", "$pct petak dari 100 petak penuh terwarnai!", pct, 100, pct, 100)
                )
            }
            "K5_RATIO_SCALE" -> {
                val r1 = rng.nextInt(2, 5)
                val r2 = rng.nextInt(3, 7)
                val mult = rng.nextInt(3, 9)
                val knownA = r1 * mult
                val ans = r2 * mult
                MathQuestion(
                    topicId, 5,
                    "Rasio bintang biru dan kuning adalah $r1 : $r2. Jika ada $knownA bintang biru, berapa banyak bintang kuning?",
                    "$r1 : $r2 = $knownA : ?",
                    intChoices(ans, rng, minVal = 6),
                    ans.toString(),
                    "1 bagian = $knownA ÷ $r1 = $mult. Maka $r2 bagian = $r2 × $mult = $ans.",
                    CpaVisualSpec(CpaVisualKind.FRACTION_STRIP, "Skala Rasio $r1 : $r2", "Setiap 1 unit bernilai $mult → $r2 unit = $ans.", r1, r1 + r2, r1, r1 + r2)
                )
            }
            "K5_SAKAMOTO_5" -> {
                val total = listOf(60, 80, 100, 120)[rng.nextInt(4)]
                val usedPct = listOf(20, 30, 40)[rng.nextInt(3)]
                val remainPct = 100 - usedPct
                val ans = (total * remainPct) / 100
                val model = SakamotoModelSpec(
                    kind = SakamotoModelKind.BAR_OF_REMAINDER,
                    diagramPrompt = "Pilih Diagram Bar-of-Remainder Sakamoto:",
                    choices = listOf(
                        SakamotoBarChoice("Sisa = (100% − $usedPct%) = $remainPct% dari $total", "Total 100% ($total)", 10, "Terpakai $usedPct% | Sisa $remainPct% (?)", remainPct / 10),
                        SakamotoBarChoice("Langsung kurangi angka ($total − $usedPct)", "$total", 10, "$usedPct", 3),
                        SakamotoBarChoice("Kalikan dengan $usedPct% saja", "100%", 10, "$usedPct%", usedPct / 10)
                    ),
                    correctChoiceIndex = 0
                )
                MathQuestion(
                    topicId, 5,
                    "Menara observatorium menyimpan $total liter minyak lampu. Sebanyak $usedPct% telah dipakai malam ini. Berapa liter sisa minyak lampu?",
                    "$remainPct% × $total = ?",
                    intChoices(ans, rng, minVal = 10),
                    ans.toString(),
                    "Sisa persentase = 100% − $usedPct% = $remainPct%. Sisa minyak = $remainPct% × $total = $ans liter.",
                    CpaVisualSpec(CpaVisualKind.GRID_10X10, "Kisi Sisa Persentase ($remainPct%)", "Bagian tersisa adalah $remainPct petak dari 100!", remainPct, 100, remainPct, 100),
                    sakamotoModel = model
                )
            }

            // ================= KELAS 6 =================
            "K6_INTEGER_OPS" -> {
                val neg = rng.nextInt(4, 16)
                val pos = rng.nextInt(neg + 2, 28)
                val ans = -neg + pos
                MathQuestion(
                    topicId, 6,
                    "Hitung operasi bilangan bulat: (−$neg) + $pos = ?",
                    "−$neg + $pos = ?",
                    intChoices(ans, rng, minVal = -10),
                    ans.toString(),
                    "Mulai dari −$neg di garis bilangan, maju ke kanan $pos langkah sampai di $ans.",
                    CpaVisualSpec(CpaVisualKind.NUMBER_LINE, "Garis Bilangan Bulat", "Dari −$neg bergerak ke kanan +$pos langkah menuju $ans!", -neg, pos, ans, 30)
                )
            }
            "K6_MIXED_PERCENT" -> {
                val price = listOf(40, 60, 80, 100, 120)[rng.nextInt(5)]
                val discPct = listOf(10, 20, 25, 50)[rng.nextInt(4)]
                val disc = (price * discPct) / 100
                val ans = price - disc
                MathQuestion(
                    topicId, 6,
                    "Sebuah buku seharga $price koin mendapat diskon $discPct%. Berapa harga yang harus dibayar?",
                    "$price − ($discPct% × $price) = ?",
                    intChoices(ans, rng, minVal = 10),
                    ans.toString(),
                    "Diskon = $discPct% × $price = $disc koin. Harga akhir = $price − $disc = $ans koin.",
                    CpaVisualSpec(CpaVisualKind.GRID_10X10, "Kisi Diskon (${100 - discPct}% dibayar)", "Diskon $discPct% → kamu membayar ${100 - discPct}% dari $price!", 100 - discPct, 100, 100 - discPct, 100)
                )
            }
            "K6_PRE_ALGEBRA" -> {
                val coef = rng.nextInt(2, 6)
                val x = rng.nextInt(3, 12)
                val add = rng.nextInt(4, 15)
                val rhs = coef * x + add
                MathQuestion(
                    topicId, 6,
                    "Seimbangkan neraca! Jika ${coef}x + $add = $rhs, berapakah nilai x?",
                    "${coef}x = $rhs − $add",
                    intChoices(x, rng, minVal = 1),
                    x.toString(),
                    "Kurangi kedua sisi dengan $add: ${coef}x = ${rhs - add}. Bagi $coef → x = $x.",
                    CpaVisualSpec(CpaVisualKind.BALANCE_SCALE, "Neraca Pra-Aljabar", "Kiri: ${coef}x + $add  ⚖️  Kanan: $rhs", coef, add, rhs, x)
                )
            }
            else -> { // K6_SAKAMOTO_6 (Transfer Before-After)
                val finalEach = rng.nextInt(20, 45)
                val transfer = rng.nextInt(5, 14)
                val startA = finalEach + transfer
                val startB = finalEach - transfer
                val ans = startA - startB // Always 2 * transfer!
                val model = SakamotoModelSpec(
                    kind = SakamotoModelKind.TRANSFER_BEFORE_AFTER,
                    diagramPrompt = "Pilih Diagram Transfer Before–After Sakamoto:",
                    choices = listOf(
                        SakamotoBarChoice("Selisih awal = $transfer (1 kali transfer)", "A awal", 6, "B awal", 5),
                        SakamotoBarChoice("Selisih awal = 2 × $transfer (A turun $transfer, B naik $transfer)", "A awal ($startA → turun $transfer jadi $finalEach)", 9, "B awal ($startB → naik $transfer jadi $finalEach)", 5),
                        SakamotoBarChoice("Jumlah total berubah saat transfer", "A + B sebelum", 8, "A + B sesudah", 5)
                    ),
                    correctChoiceIndex = 1
                )
                MathQuestion(
                    topicId, 6,
                    "A memiliki beberapa kelereng lebih banyak dari B. Setelah A memberikan $transfer kelereng kepada B, keduanya sama-sama memiliki $finalEach kelereng. Berapa selisih kelereng A dan B mula-mula?",
                    "2 × $transfer = ?",
                    intChoices(ans, rng, minVal = 4),
                    ans.toString(),
                    "Pada transfer Before–After, A berkurang $transfer dan B bertambah $transfer agar sama → selisih mula-mula = 2 × $transfer = $ans.",
                    CpaVisualSpec(CpaVisualKind.BALANCE_SCALE, "Keseimbangan Before–After", "Sebelum transfer: A = $startA, B = $startB (Selisih = $ans).", startA, startB, ans, transfer),
                    sakamotoModel = model
                )
            }
        }
    }

    private fun intChoices(correct: Int, rng: Random, minVal: Int = 0): List<String> {
        val set = linkedSetOf(correct)
        val deltas = listOf(-4, -3, -2, -1, 1, 2, 3, 4, 5, 10, -5, -10)
        var tries = 0
        while (set.size < 4 && tries < 40) {
            tries++
            val cand = correct + deltas[rng.nextInt(deltas.size)]
            if (cand >= minVal && cand != correct) {
                set.add(cand)
            }
        }
        var extra = 1
        while (set.size < 4) {
            val cand = correct + extra++
            if (cand != correct) set.add(cand)
        }
        return set.map { it.toString() }.shuffled(rng)
    }

    /**
     * Generates placement test questions strictly from 1 grade below [targetGrade]
     * so players who want to start at Kelas 2..6 prove readiness on prerequisite material.
     */
    fun generatePlacementTestQuestions(
        targetGrade: Int,
        count: Int = 4,
        seed: Int = System.currentTimeMillis().toInt()
    ): List<MathQuestion> {
        val prereqGrade = (targetGrade - 1).coerceIn(1, 5)
        val prereqTopics = NusaCatalog.topics.filter { it.grade == prereqGrade && !it.isSakamotoBoss }
        if (prereqTopics.isEmpty()) {
            return generateSessionQuestions("K1_ADD_1_10", count = count, seed = seed)
        }
        val rng = Random(seed)
        return List(count) { idx ->
            val topic = prereqTopics[idx % prereqTopics.size]
            generateQuestion(topic.id, rng.nextInt() + idx * 97)
        }
    }

    fun isNearEnough(x1: Float, y1: Float, x2: Float, y2: Float, radius: Float = 108f): Boolean {
        val dx = x1 - x2
        val dy = y1 - y2
        return (dx * dx + dy * dy) <= (radius * radius)
    }

    fun collidesWithAnyObstacle(
        nextX: Float,
        nextY: Float,
        playerRadius: Float,
        obstacles: List<WorldObstacle>
    ): Boolean {
        if (nextX < playerRadius + 30f || nextX > NusaCatalog.WORLD_WIDTH - playerRadius - 30f) return true
        if (nextY < playerRadius + 30f || nextY > NusaCatalog.WORLD_HEIGHT - playerRadius - 30f) return true
        for (obs in obstacles) {
            val closestX = nextX.coerceIn(obs.x, obs.x + obs.width)
            val closestY = nextY.coerceIn(obs.y, obs.y + obs.height)
            val dx = nextX - closestX
            val dy = nextY - closestY
            if (dx * dx + dy * dy < playerRadius * playerRadius) {
                return true
            }
        }
        return false
    }

    fun clampDistance(dx: Float, dy: Float): Float = kotlin.math.sqrt(dx * dx + dy * dy)
}
