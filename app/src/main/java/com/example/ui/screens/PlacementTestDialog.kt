package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.audio.SfxManager
import com.example.domain.NusaCatalog
import com.example.domain.PedagogyEngine
import com.example.domain.RpgEmoticon
import com.example.ui.components.KairoButton
import com.example.ui.components.KairoCard
import com.example.ui.components.NaraPortraitSprite
import com.example.ui.theme.CreamCanvas
import com.example.ui.theme.CreamCard
import com.example.ui.theme.CreamWarm
import com.example.ui.theme.KairoCoral
import com.example.ui.theme.KairoCoralSoft
import com.example.ui.theme.KairoGold
import com.example.ui.theme.KairoGoldSoft
import com.example.ui.theme.KairoLavender
import com.example.ui.theme.KairoSky
import com.example.ui.theme.KairoTeal
import com.example.ui.theme.KairoTealSoft
import com.example.ui.theme.SepiaInk
import com.example.ui.theme.SepiaMuted
import com.example.ui.theme.SepiaOutline

/**
 * Placement Test dialog triggered when creating a new profile at Kelas 2..6.
 * Tests 4 procedural questions strictly from 1 grade below (targetGrade - 1).
 * Passing threshold: >= 3 / 4 correct answers.
 */
@Composable
fun PlacementTestDialog(
    playerName: String,
    initialTargetGrade: Int,
    onDismiss: () -> Unit,
    onApprovedStartGrade: (approvedGrade: Int) -> Unit
) {
    var targetGrade by remember(initialTargetGrade) { mutableIntStateOf(initialTargetGrade.coerceIn(2, 6)) }
    val prereqGrade = (targetGrade - 1).coerceIn(1, 5)
    val totalQuestions = 4
    val passThreshold = 3

    var attemptSeed by remember(targetGrade) { mutableIntStateOf(System.currentTimeMillis().toInt()) }
    val questions = remember(targetGrade, attemptSeed) {
        PedagogyEngine.generatePlacementTestQuestions(targetGrade = targetGrade, count = totalQuestions, seed = attemptSeed)
    }

    var currentIndex by remember(targetGrade, attemptSeed) { mutableIntStateOf(0) }
    val results = remember(targetGrade, attemptSeed) { mutableStateListOf<Boolean>() }
    var answeredCurrent by remember(targetGrade, attemptSeed) { mutableStateOf(false) }
    var lastCorrect by remember(targetGrade, attemptSeed) { mutableStateOf(true) }
    var feedbackBanner by remember(targetGrade, attemptSeed) { mutableStateOf<String?>(null) }
    var finished by remember(targetGrade, attemptSeed) { mutableStateOf(false) }

    val currentQuestion = questions.getOrNull(currentIndex)
    val correctCount = results.count { it }
    val passed = correctCount >= passThreshold

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        KairoCard(
            containerColor = CreamCanvas,
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .fillMaxHeight(0.90f)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "📝 UJI KEMAMPUAN MASUK KELAS $targetGrade SD",
                        style = MaterialTheme.typography.headlineSmall,
                        color = KairoTeal
                    )
                    Text(
                        text = "Halo $playerName! Jawab $totalQuestions soal materi Kelas $prereqGrade SD (minimal $passThreshold benar) untuk membuka Kelas $targetGrade.",
                        style = MaterialTheme.typography.bodySmall,
                        color = SepiaMuted
                    )
                }
                KairoButton(
                    text = "Batal",
                    onClick = {
                        SfxManager.playTap()
                        onDismiss()
                    },
                    containerColor = CreamWarm,
                    contentColor = SepiaInk,
                    testTag = "placement_cancel_btn"
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (!finished && currentQuestion != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left side: Nara + Progress Dots
                    Column(
                        modifier = Modifier
                            .weight(0.36f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(14.dp))
                            .background(CreamCard)
                            .border(2.dp, SepiaOutline, RoundedCornerShape(14.dp))
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = KairoGoldSoft,
                            border = BorderStroke(1.5.dp, SepiaOutline)
                        ) {
                            Text(
                                text = "MATERI KELAS $prereqGrade SD",
                                style = MaterialTheme.typography.labelSmall,
                                color = SepiaInk,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }

                        NaraPortraitSprite(
                            hijab = NusaCatalog.hijabs.first(),
                            accessoryId = "polos",
                            emoticon = when {
                                !answeredCurrent -> RpgEmoticon.SEMANGAT
                                lastCorrect -> RpgEmoticon.SENANG
                                else -> RpgEmoticon.SEDIH_LEMBUT
                            },
                            size = 110.dp
                        )

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "Soal ${currentIndex + 1} dari $totalQuestions",
                                style = MaterialTheme.typography.labelMedium,
                                color = SepiaInk
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                for (i in 0 until totalQuestions) {
                                    val dotBg = when {
                                        i < results.size -> if (results[i]) KairoTeal else KairoCoral
                                        i == currentIndex -> KairoGold
                                        else -> CreamWarm
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(26.dp)
                                            .clip(CircleShape)
                                            .background(dotBg)
                                            .border(1.5.dp, SepiaOutline, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "${i + 1}",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (i < results.size) Color.White else SepiaInk
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Right side: Question + 2x2 Big Choices
                    Column(
                        modifier = Modifier
                            .weight(0.64f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = CreamCard,
                            border = BorderStroke(2.5.dp, SepiaOutline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = currentQuestion.promptText,
                                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 21.sp, lineHeight = 28.sp),
                                    color = SepiaInk
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = KairoGoldSoft,
                                    border = BorderStroke(1.5.dp, SepiaOutline),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = currentQuestion.equationHint,
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = SepiaInk,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(vertical = 6.dp, horizontal = 8.dp)
                                    )
                                }
                            }
                        }

                        if (feedbackBanner != null) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (lastCorrect) KairoTealSoft else KairoCoralSoft,
                                border = BorderStroke(2.dp, if (lastCorrect) KairoTeal else KairoCoral),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = feedbackBanner.orEmpty(),
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                        color = SepiaInk,
                                        modifier = Modifier.weight(1f)
                                    )
                                    KairoButton(
                                        text = if (currentIndex + 1 >= totalQuestions) "Lihat Hasil →" else "Lanjut →",
                                        onClick = {
                                            SfxManager.playTap()
                                            if (currentIndex + 1 >= totalQuestions) {
                                                if (results.count { it } >= passThreshold) {
                                                    SfxManager.playVictory()
                                                }
                                                finished = true
                                            } else {
                                                currentIndex++
                                                answeredCurrent = false
                                                feedbackBanner = null
                                            }
                                        },
                                        containerColor = KairoTeal,
                                        testTag = "placement_next_btn"
                                    )
                                }
                            }
                        }

                        val pairs = currentQuestion.choices.chunked(2)
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            pairs.forEachIndexed { rIdx, rowList ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    rowList.forEachIndexed { cIdx, choice ->
                                        val gIdx = rIdx * 2 + cIdx
                                        val isCorrectChoice = choice == currentQuestion.correctChoice
                                        val cardBg = when {
                                            !answeredCurrent -> CreamCard
                                            isCorrectChoice -> KairoTealSoft
                                            else -> CreamWarm.copy(alpha = 0.7f)
                                        }
                                        Surface(
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxHeight()
                                                .testTag("placement_choice_$gIdx")
                                                .clip(RoundedCornerShape(14.dp))
                                                .clickable(enabled = !answeredCurrent) {
                                                    answeredCurrent = true
                                                    val ok = choice == currentQuestion.correctChoice
                                                    lastCorrect = ok
                                                    results.add(ok)
                                                    if (ok) {
                                                        SfxManager.playCorrect()
                                                        feedbackBanner = "Tepat sekali! ${currentQuestion.explanation}"
                                                    } else {
                                                        SfxManager.playWrongSoft()
                                                        feedbackBanner = "Jawaban tepat: ${currentQuestion.correctChoice}. ${currentQuestion.explanation}"
                                                    }
                                                },
                                            shape = RoundedCornerShape(14.dp),
                                            color = cardBg,
                                            border = BorderStroke(
                                                width = if (answeredCurrent && isCorrectChoice) 3.dp else 2.5.dp,
                                                color = if (answeredCurrent && isCorrectChoice) KairoTeal else SepiaOutline
                                            ),
                                            shadowElevation = 3.dp
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = choice,
                                                    style = MaterialTheme.typography.headlineMedium,
                                                    color = SepiaInk
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // Result Screen
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(CreamCard)
                        .border(2.5.dp, SepiaOutline, RoundedCornerShape(14.dp))
                        .padding(18.dp),
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        NaraPortraitSprite(
                            hijab = NusaCatalog.hijabs.first(),
                            accessoryId = "polos",
                            emoticon = if (passed) RpgEmoticon.SENANG else RpgEmoticon.SEMANGAT,
                            size = 122.dp
                        )
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (passed) KairoTealSoft else KairoGoldSoft,
                            border = BorderStroke(2.dp, SepiaOutline)
                        ) {
                            Text(
                                text = "Skor: $correctCount / $totalQuestions",
                                style = MaterialTheme.typography.titleMedium,
                                color = SepiaInk,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = if (passed) {
                                "🎉 LULUS UJI PENEMPATAN!"
                            } else {
                                "💛 SEMANGAT! YUK KUATKAN DASARNYA DULU!"
                            },
                            style = MaterialTheme.typography.headlineSmall,
                            color = if (passed) KairoTeal else KairoCoral
                        )
                        Text(
                            text = if (passed) {
                                "Hebat, $playerName! Kamu sudah menguasai materi Kelas $prereqGrade SD. Gerbang Wilayah Kelas $targetGrade SD kini terbuka untukmu (dimulai dengan 0 Koin Ilmu — kumpulkan koin dari Quest & Monster!)."
                            } else {
                                "Skormu $correctCount dari $totalQuestions (butuh minimal $passThreshold benar pada materi Kelas $prereqGrade SD). Kamu bisa mencoba tes lagi atau mulai dari kelas lebih rendah agar belajarmu makin mantap!"
                            },
                            style = MaterialTheme.typography.bodyLarge,
                            color = SepiaInk
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        if (passed) {
                            KairoButton(
                                text = "🚀 Mulai Petualangan di Kelas $targetGrade SD!",
                                onClick = { onApprovedStartGrade(targetGrade) },
                                containerColor = KairoTeal,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "placement_enter_approved_btn"
                            )
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                KairoButton(
                                    text = "🔄 Ulangi Tes",
                                    onClick = {
                                        SfxManager.playTap()
                                        attemptSeed++
                                    },
                                    containerColor = KairoGold,
                                    contentColor = SepiaInk,
                                    modifier = Modifier.weight(1f),
                                    testTag = "placement_retry_btn"
                                )
                                if (targetGrade > 2) {
                                    KairoButton(
                                        text = "📝 Tes Kelas ${targetGrade - 1}",
                                        onClick = {
                                            SfxManager.playTap()
                                            targetGrade -= 1
                                        },
                                        containerColor = KairoSky,
                                        modifier = Modifier.weight(1f),
                                        testTag = "placement_lower_test_btn"
                                    )
                                }
                            }
                            KairoButton(
                                text = "🌱 Mulai Nyaman dari Kelas 1 SD (Tanpa Tes)",
                                onClick = { onApprovedStartGrade(1) },
                                containerColor = KairoLavender,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "placement_start_grade1_btn"
                            )
                        }
                    }
                }
            }
        }
    }
}
