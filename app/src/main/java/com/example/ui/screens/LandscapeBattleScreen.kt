package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.SfxManager
import com.example.data.local.BossUnlockSummary
import com.example.data.local.SaveProfileEntity
import com.example.domain.MasteryEvaluator
import com.example.domain.NusaCatalog
import com.example.domain.PedagogyEngine
import com.example.domain.RpgEmoticon
import com.example.domain.SessionEvaluation
import com.example.domain.WorldEntityKind
import com.example.domain.WorldEntitySpec
import com.example.ui.components.CpaVisualScaffoldCard
import com.example.ui.components.KairoButton
import com.example.ui.components.KairoCard
import com.example.ui.components.NaraPortraitSprite
import com.example.ui.components.PetPortraitSprite
import com.example.ui.components.SakamotoBarChoiceCard
import com.example.ui.components.drawNaraPixelSprite
import com.example.ui.components.drawPetPixelSprite
import com.example.ui.components.drawWorldEntitySprite
import com.example.ui.theme.CreamCanvas
import com.example.ui.theme.CreamCard
import com.example.ui.theme.CreamWarm
import com.example.ui.theme.KairoCoral
import com.example.ui.theme.KairoCoralSoft
import com.example.ui.theme.KairoGold
import com.example.ui.theme.KairoGoldBright
import com.example.ui.theme.KairoGoldSoft
import com.example.ui.theme.KairoLavender
import com.example.ui.theme.KairoLavenderSoft
import com.example.ui.theme.KairoSky
import com.example.ui.theme.KairoTeal
import com.example.ui.theme.KairoTealSoft
import com.example.ui.theme.SepiaInk
import com.example.ui.theme.SepiaMuted
import com.example.ui.theme.SepiaOutline
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Spacious Landscape Fullscreen Battle & Quest Panel with large child-friendly fonts.
 * Integrates:
 * - Kumon Adaptive SCT timer & 1–3 Star mastery evaluation
 * - CPA interactive visual scaffold (auto-triggers after 2x wrong, or 1x with Burung Hantu Kecil, or 1x free peek with Unicorn Mini)
 * - Sakamoto Bar Model 2-stage Boss Battle (choose Bar Model BEFORE calculating!)
 */
@Composable
fun LandscapeBattleScreen(
    profile: SaveProfileEntity,
    entity: WorldEntitySpec,
    topicId: String,
    onExitToWorld: () -> Unit,
    onCompleteBattle: (SessionEvaluation, onFinished: (BossUnlockSummary) -> Unit) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onExitToWorld)

    val topicSpec = remember(topicId) { NusaCatalog.topicById(topicId) }
    val hijab = remember(profile.selectedHijabId) { NusaCatalog.hijabById(profile.selectedHijabId) }
    val activePet = remember(profile.activePetId) { NusaCatalog.petById(profile.activePetId) }
    val isBoss = entity.kind == WorldEntityKind.BOSS_SAKAMOTO
    val isQuestNpc = entity.kind == WorldEntityKind.NPC_QUEST
    val questionCount = if (isBoss) 3 else 5

    var sessionSeed by remember(topicId) { mutableIntStateOf(System.currentTimeMillis().toInt()) }
    val questions = remember(topicId, entity.id, sessionSeed) {
        PedagogyEngine.generateSessionQuestions(
            topicId = topicId,
            count = questionCount,
            seed = sessionSeed,
            entity = entity
        )
    }

    var currentIndex by remember(sessionSeed) { mutableIntStateOf(0) }
    var sakamotoDiagramSolved by remember(sessionSeed) { mutableStateOf(false) }
    var consecutiveWrong by remember(sessionSeed) { mutableIntStateOf(0) }
    var showCpaScaffold by remember(sessionSeed) { mutableStateOf(false) }
    var freePeeksLeft by remember(sessionSeed) { mutableIntStateOf(activePet?.freeCpaPeeksPerSession ?: 0) }
    var questionHadMistake by remember(sessionSeed) { mutableStateOf(false) }

    var feedbackText by remember(sessionSeed) { mutableStateOf<String?>(null) }
    var feedbackIsPositive by remember(sessionSeed) { mutableStateOf(true) }
    var emoticon by remember(sessionSeed) { mutableStateOf(RpgEmoticon.SEMANGAT) }

    val startMillis = remember(sessionSeed) { mutableLongStateOf(System.currentTimeMillis()) }
    var elapsedSeconds by remember(sessionSeed) { mutableIntStateOf(0) }
    var evaluation by remember(sessionSeed) { mutableStateOf<SessionEvaluation?>(null) }
    var bossUnlock by remember(sessionSeed) { mutableStateOf<BossUnlockSummary?>(null) }
    val firstTryResults = remember(sessionSeed) { mutableStateListOf<Boolean>() }

    // Dynamic RPG Battle VFX states
    var vfxClock by remember(sessionSeed) { mutableFloatStateOf(0f) }
    var attackVfxTimer by remember(sessionSeed) { mutableFloatStateOf(0f) } // 1f down to 0f on correct answer
    var shieldVfxTimer by remember(sessionSeed) { mutableFloatStateOf(0f) } // 1f down to 0f on gentle wrong answer
    var comboStreak by remember(sessionSeed) { mutableIntStateOf(0) }

    val cpaWrongThreshold = activePet?.cpaWrongThreshold ?: 2
    val effectiveSct = topicSpec.sctSecondsPerQuestion + (activePet?.bonusSctSeconds ?: 0f)
    val currentQuestion = questions.getOrNull(currentIndex)
    val region = remember(topicSpec.grade) { NusaCatalog.regionForGrade(topicSpec.grade) }

    LaunchedEffect(sessionSeed, evaluation == null) {
        while (evaluation == null) {
            delay(500)
            elapsedSeconds = ((System.currentTimeMillis() - startMillis.longValue) / 1000L).toInt()
        }
    }

    // 60 FPS VFX loop for duel arena attack bolts, hit sparks, shield pulse & victory confetti
    LaunchedEffect(sessionSeed) {
        var lastNanos = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
            lastNanos = now
            vfxClock += dt
            if (attackVfxTimer > 0f) attackVfxTimer = (attackVfxTimer - dt * 1.65f).coerceAtLeast(0f)
            if (shieldVfxTimer > 0f) shieldVfxTimer = (shieldVfxTimer - dt * 1.8f).coerceAtLeast(0f)
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        // Warm Kairosoft battle backdrop
        Image(
            painter = painterResource(id = R.drawable.img_battle_scene),
            contentDescription = "Latar pertarungan NusaHitung",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(CreamCanvas.copy(alpha = 0.72f))
        )

        if (evaluation == null && currentQuestion != null) {
            val needSakamotoStep = currentQuestion.sakamotoModel != null && !sakamotoDiagramSolved

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // ======================================================
                // LEFT PANE: NARA + PET + SCT PROGRESS + CPA VISUALIZER
                // ======================================================
                Column(
                    modifier = Modifier
                        .weight(0.42f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Header strip
                    KairoCard(containerColor = CreamCard) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = when {
                                        isBoss -> "👑 BOSS SAKAMOTO"
                                        isQuestNpc -> "🤝 BANTU ${entity.name.uppercase()}"
                                        else -> "⚔️ LAWAN ${entity.name.uppercase()}"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = when {
                                        isBoss -> KairoGold
                                        isQuestNpc -> KairoTeal
                                        else -> KairoCoral
                                    }
                                )
                                Text(
                                    text = topicSpec.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = SepiaInk
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = KairoGoldSoft,
                                border = BorderStroke(1.5.dp, SepiaOutline)
                            ) {
                                Text(
                                    text = "⏱ ${elapsedSeconds}d",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = SepiaInk,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // LIVE STAGE: Quest Helping Stage (NPC) vs Combat Duel Stage (Monster / Boss)!
                        val stageBarFrac = if (isQuestNpc) {
                            (firstTryResults.size.toFloat() / questionCount.toFloat()).coerceIn(0f, 1f)
                        } else {
                            ((questionCount - firstTryResults.size).toFloat() / questionCount.toFloat()).coerceIn(0f, 1f)
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(132.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .border(2.dp, SepiaOutline, RoundedCornerShape(12.dp))
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                // Layered atmospheric biome sky + ground (warmer sunlit sky for NPC Quest!)
                                drawRect(
                                    brush = Brush.verticalGradient(
                                        if (isQuestNpc) {
                                            listOf(KairoGoldSoft.copy(alpha = 0.72f), CreamCanvas, region.biomeGroundA)
                                        } else {
                                            listOf(region.biomeWater.copy(alpha = 0.55f), CreamCanvas, region.biomeGroundA)
                                        }
                                    )
                                )
                                drawRect(
                                    color = region.biomeGroundB,
                                    topLeft = Offset(0f, size.height * 0.68f),
                                    size = Size(size.width, size.height * 0.32f)
                                )
                                drawLine(
                                    color = SepiaOutline.copy(alpha = 0.3f),
                                    start = Offset(0f, size.height * 0.68f),
                                    end = Offset(size.width, size.height * 0.68f),
                                    strokeWidth = 2.5f
                                )

                                val progress = if (attackVfxTimer > 0f) (1f - attackVfxTimer).coerceIn(0f, 1f) else 0f

                                // Syaafi steps forward warmly when delivering quest item; stays poised in combat
                                val syaafiStepX = if (isQuestNpc && attackVfxTimer > 0f) {
                                    sin(progress * 3.14159f) * 26f
                                } else 0f
                                val petHopY = if (isQuestNpc && attackVfxTimer > 0f && progress >= 0.45f) {
                                    -abs(sin((progress - 0.45f) * 14f)) * 12f
                                } else 0f

                                val naraPos = Offset(size.width * 0.24f + syaafiStepX, size.height * 0.62f)
                                val petPos = Offset(size.width * 0.11f, size.height * 0.70f + petHopY)

                                // NPC jumps happily upward on Quest completion; Monster/Boss recoils backward in Battle!
                                val npcJoyJumpY = if (isQuestNpc && attackVfxTimer > 0f && progress >= 0.46f) {
                                    val arriveT = ((progress - 0.46f) / 0.54f).coerceIn(0f, 1f)
                                    -abs(sin(arriveT * 3.14159f * 2f)) * 18f
                                } else 0f
                                val enemyRecoilX = if (!isQuestNpc && attackVfxTimer in 0.01f..0.55f) {
                                    sin(attackVfxTimer * 48f) * 9f
                                } else 0f
                                val targetPos = Offset(size.width * 0.77f + enemyRecoilX, size.height * 0.58f + npcJoyJumpY)

                                if (activePet != null) {
                                    drawPetPixelSprite(
                                        center = petPos,
                                        spriteSize = 44f,
                                        pet = activePet,
                                        animPhase = vfxClock * 4f
                                    )
                                }
                                drawNaraPixelSprite(
                                    center = naraPos,
                                    spriteSize = 68f,
                                    hijab = hijab,
                                    accessoryId = profile.selectedAccessoryId,
                                    walkPhase = vfxClock * 3.5f,
                                    isMoving = attackVfxTimer > 0.42f
                                )

                                // Wrong-answer feedback VFX: Warm thinking halo (Quest) vs Pastel defense shield (Battle)
                                if (shieldVfxTimer > 0f) {
                                    val p = 1f - shieldVfxTimer
                                    if (isQuestNpc) {
                                        val haloCenter = Offset(naraPos.x, naraPos.y - 42f - p * 8f)
                                        drawCircle(
                                            color = KairoGoldBright.copy(alpha = shieldVfxTimer * 0.65f),
                                            radius = 12f + p * 8f,
                                            center = haloCenter
                                        )
                                        drawCircle(
                                            color = KairoLavender.copy(alpha = shieldVfxTimer * 0.7f),
                                            radius = 16f + p * 12f,
                                            center = haloCenter,
                                            style = Stroke(3f)
                                        )
                                    } else {
                                        drawCircle(
                                            color = KairoGoldBright.copy(alpha = shieldVfxTimer * 0.55f),
                                            radius = 30f + p * 26f,
                                            center = naraPos,
                                            style = Stroke(4.5f)
                                        )
                                    }
                                }

                                // Target sprite (Friendly Quest NPC or Monster Kabut / Boss Sakamoto)
                                drawWorldEntitySprite(
                                    entity = entity,
                                    screenCenter = targetPos,
                                    baseSize = if (isBoss) 62f else 66f,
                                    animPhase = vfxClock * 3.5f,
                                    isOnCooldown = false
                                )

                                // Distinct Correct-Answer VFX: Quest Helping Delivery vs Combat Energy Attack!
                                if (attackVfxTimer > 0f) {
                                    if (isQuestNpc) {
                                        drawQuestHelpStageVfx(
                                            fromPos = naraPos,
                                            npcPos = targetPos,
                                            progress = progress,
                                            grade = region.grade
                                        )
                                    } else {
                                        drawCombatStageVfx(
                                            fromPos = naraPos,
                                            enemyPos = targetPos,
                                            progress = progress
                                        )
                                    }
                                }
                            }

                            // Emoticon bubble top-left + Combo badge top-center + Progress/HP bar top-right
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(6.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(CreamCard.copy(alpha = 0.92f))
                                    .border(1.5.dp, SepiaOutline, RoundedCornerShape(8.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(text = "${emoticon.symbol} ${emoticon.label}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SepiaInk)
                            }

                            if (comboStreak >= 2) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (isQuestNpc) KairoTealSoft else KairoGoldBright,
                                    border = BorderStroke(1.5.dp, SepiaOutline),
                                    modifier = Modifier
                                        .align(Alignment.TopCenter)
                                        .padding(top = 6.dp)
                                ) {
                                    Text(
                                        text = if (isQuestNpc) "💖 BANTU ×$comboStreak!" else "🔥 COMBO ×$comboStreak!",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SepiaInk,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(6.dp),
                                horizontalAlignment = Alignment.End,
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = CreamCard.copy(alpha = 0.90f),
                                    border = BorderStroke(1.dp, SepiaOutline)
                                ) {
                                    Text(
                                        text = if (isQuestNpc) "💖 Bantu ${firstTryResults.size}/$questionCount" else "HP",
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (isQuestNpc) KairoTeal else SepiaInk,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .width(82.dp)
                                        .height(10.dp)
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(CreamWarm)
                                        .border(1.5.dp, SepiaOutline, RoundedCornerShape(5.dp))
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(stageBarFrac)
                                            .height(10.dp)
                                            .background(
                                                when {
                                                    isQuestNpc -> KairoTeal
                                                    isBoss -> KairoGold
                                                    else -> KairoCoral
                                                }
                                            )
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // SCT target + question step dots
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "SCT ≤ ${effectiveSct.toInt()}d/soal",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = KairoTeal
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                for (i in 0 until questionCount) {
                                    val dotColor = when {
                                        i < firstTryResults.size -> if (firstTryResults[i]) KairoTeal else KairoGold
                                        i == currentIndex -> KairoLavender
                                        else -> CreamWarm
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .background(dotColor)
                                            .border(1.5.dp, SepiaOutline, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "${i + 1}",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (i <= currentIndex) Color.White else SepiaInk
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // CPA Scaffold Card (Auto-opens on wrong threshold or Unicorn free peek / manual help!)
                    if (showCpaScaffold) {
                        CpaVisualScaffoldCard(spec = currentQuestion.cpaVisual)
                    } else {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = CreamCard,
                            border = BorderStroke(2.dp, SepiaOutline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "💡 BANTUAN GAMBAR CPA",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = KairoTeal
                                )
                                Text(
                                    text = "Otomatis muncul setelah ${cpaWrongThreshold}× keliru, atau ketuk tombol di bawah untuk melihat bantuan visual.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SepiaMuted
                                )
                                KairoButton(
                                    text = if (freePeeksLeft > 0) {
                                        "🦄 Intip CPA Gratis ($freePeeksLeft×)"
                                    } else {
                                        "👁️ Lihat Bantuan CPA"
                                    },
                                    onClick = {
                                        SfxManager.playTap()
                                        if (freePeeksLeft > 0) freePeeksLeft--
                                        showCpaScaffold = true
                                        emoticon = RpgEmoticon.BERPIKIR
                                    },
                                    containerColor = KairoGold,
                                    contentColor = SepiaInk,
                                    modifier = Modifier.fillMaxWidth(),
                                    testTag = "battle_cpa_help_btn"
                                )
                            }
                        }
                    }

                    KairoButton(
                        text = "← Kembali ke Peta",
                        onClick = onExitToWorld,
                        containerColor = CreamWarm,
                        contentColor = SepiaInk,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "battle_exit_btn"
                    )
                }

                // ======================================================
                // RIGHT PANE: BIG READABLE QUESTION + SAKAMOTO / CHOICES
                // ======================================================
                Column(
                    modifier = Modifier
                        .weight(0.58f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Enlarged Question Card
                    KairoCard(
                        containerColor = CreamCard,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "SOAL ${currentIndex + 1} DARI $questionCount",
                                style = MaterialTheme.typography.labelMedium,
                                color = KairoLavender
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = when {
                                    currentQuestion.sakamotoModel != null && needSakamotoStep -> KairoLavenderSoft
                                    currentQuestion.sakamotoModel != null -> KairoTealSoft
                                    else -> KairoGoldSoft
                                },
                                border = BorderStroke(1.5.dp, SepiaOutline)
                            ) {
                                Text(
                                    text = when {
                                        currentQuestion.sakamotoModel != null && needSakamotoStep -> "TAHAP 1: DIAGRAM SAKAMOTO"
                                        currentQuestion.sakamotoModel != null -> "TAHAP 2: HITUNG AKHIR"
                                        else -> currentQuestion.challengeTag
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SepiaInk,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = currentQuestion.promptText,
                            style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp, lineHeight = 27.sp),
                            color = SepiaInk
                        )
                        if (!needSakamotoStep) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = KairoGoldSoft,
                                border = BorderStroke(1.5.dp, SepiaOutline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = currentQuestion.equationHint,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = SepiaInk,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 7.dp, horizontal = 10.dp)
                                )
                            }
                        }
                    }

                    // Gentle encouraging feedback banner
                    if (feedbackText != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (feedbackIsPositive) KairoTealSoft else KairoCoralSoft,
                            border = BorderStroke(2.dp, if (feedbackIsPositive) KairoTeal else KairoCoral),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = feedbackText.orEmpty(),
                                style = MaterialTheme.typography.bodyLarge,
                                color = SepiaInk,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }

                    if (needSakamotoStep && currentQuestion.sakamotoModel != null) {
                        // STAGE 1 BOSS: SAKAMOTO BAR MODEL SELECTION BEFORE COMPUTING
                        val model = currentQuestion.sakamotoModel
                        Text(
                            text = model.diagramPrompt,
                            style = MaterialTheme.typography.titleMedium,
                            color = SepiaInk
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            model.choices.forEachIndexed { idx, barChoice ->
                                SakamotoBarChoiceCard(
                                    choice = barChoice,
                                    indexLetter = listOf("A", "B", "C")[idx],
                                    testTag = "sakamoto_bar_$idx",
                                    onClick = {
                                        if (idx == model.correctChoiceIndex) {
                                            SfxManager.playCorrect()
                                            attackVfxTimer = 1f
                                            sakamotoDiagramSolved = true
                                            feedbackIsPositive = true
                                            emoticon = RpgEmoticon.SENANG
                                            feedbackText = "Diagram Sakamoto tepat! Sekarang pilih hasil perhitungannya!"
                                        } else {
                                            SfxManager.playWrongSoft()
                                            shieldVfxTimer = 1f
                                            comboStreak = 0
                                            questionHadMistake = true
                                            consecutiveWrong++
                                            feedbackIsPositive = false
                                            emoticon = RpgEmoticon.BERTANYA
                                            feedbackText = "Amati lagi hubungan panjang batangnya ya, kamu pasti bisa!"
                                            if (consecutiveWrong >= cpaWrongThreshold) {
                                                showCpaScaffold = true
                                            }
                                        }
                                    }
                                )
                            }
                        }
                    } else {
                        // LARGE 2x2 ANSWER BUTTON GRID
                        val choicePairs = currentQuestion.choices.chunked(2)
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            choicePairs.forEachIndexed { rowIdx, rowList ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    rowList.forEachIndexed { colIdx, choice ->
                                        val globalIdx = rowIdx * 2 + colIdx
                                        Surface(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(74.dp)
                                                .testTag("battle_choice_$globalIdx")
                                                .clip(RoundedCornerShape(14.dp))
                                                .clickable {
                                                    if (choice == currentQuestion.correctChoice) {
                                                        SfxManager.playCorrect()
                                                        attackVfxTimer = 1f
                                                        comboStreak = if (!questionHadMistake) comboStreak + 1 else 1
                                                        firstTryResults.add(!questionHadMistake)
                                                        feedbackIsPositive = true
                                                        emoticon = RpgEmoticon.SENANG
                                                        feedbackText = when {
                                                            isQuestNpc -> "💖 Hebat! ${entity.name} terbantu! ${currentQuestion.explanation}"
                                                            isBoss -> "⚡ Serangan Logika Sakamoto tepat! ${currentQuestion.explanation}"
                                                            else -> "⚔️ Serangan tepat! ${currentQuestion.explanation}"
                                                        }
                                                        // Move to next question or finish session
                                                        if (currentIndex + 1 >= questions.size) {
                                                            val totalSec = ((System.currentTimeMillis() - startMillis.longValue) / 1000f).coerceAtLeast(1f)
                                                            val correctClean = firstTryResults.count { it }
                                                            val eval = MasteryEvaluator.evaluate(
                                                                topicSpec = topicSpec,
                                                                correctCount = correctClean,
                                                                totalCount = questions.size,
                                                                totalElapsedSeconds = totalSec,
                                                                activePet = activePet,
                                                                isBoss = isBoss
                                                            )
                                                            SfxManager.playVictory()
                                                            evaluation = eval
                                                            onCompleteBattle(eval) { unlock ->
                                                                bossUnlock = unlock
                                                            }
                                                        } else {
                                                            currentIndex++
                                                            sakamotoDiagramSolved = false
                                                            consecutiveWrong = 0
                                                            questionHadMistake = false
                                                            showCpaScaffold = false
                                                        }
                                                    } else {
                                                        SfxManager.playWrongSoft()
                                                        shieldVfxTimer = 1f
                                                        comboStreak = 0
                                                        questionHadMistake = true
                                                        consecutiveWrong++
                                                        feedbackIsPositive = false
                                                        emoticon = if (isQuestNpc) RpgEmoticon.BERPIKIR else RpgEmoticon.SEDIH_LEMBUT
                                                        if (consecutiveWrong >= cpaWrongThreshold) {
                                                            showCpaScaffold = true
                                                            feedbackText = "Tidak apa-apa! Lihat gambar bantuan CPA di sebelah kiri untuk menemukan jawabannya ya!"
                                                        } else {
                                                            feedbackText = if (isQuestNpc) {
                                                                "💡 Hampir tepat! ${entity.name} menyemangatimu—coba hitung perlahan sekali lagi ya!"
                                                            } else {
                                                                "Hampir tepat! Coba hitung perlahan sekali lagi ya."
                                                            }
                                                        }
                                                    }
                                                },
                                            shape = RoundedCornerShape(14.dp),
                                            color = CreamCard,
                                            border = BorderStroke(3.dp, SepiaOutline),
                                            shadowElevation = 3.dp
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = choice,
                                                    style = MaterialTheme.typography.displaySmall.copy(fontSize = 26.sp),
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
            }
        } else if (evaluation != null) {
            // ======================================================
            // VICTORY / MASTERY REPORT OVERLAY + PIXEL CONFETTI VFX
            // ======================================================
            val eval = evaluation!!
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                // Celebratory pixel confetti & golden star shower canvas
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val confettiPalette = listOf(KairoGoldBright, KairoTeal, KairoCoral, KairoSky, KairoLavender)
                    for (i in 0 until 28) {
                        val speed = 65f + (i % 5) * 24f
                        val cx = ((i * 89f + sin(vfxClock * 2.2f + i) * 32f) % size.width).let { if (it < 0f) it + size.width else it }
                        val cy = ((vfxClock * speed + i * 53f) % (size.height + 40f)) - 20f
                        val c = confettiPalette[i % confettiPalette.size]
                        drawRect(c.copy(alpha = 0.85f), Offset(cx, cy), Size(10f, 10f))
                    }
                }

                KairoCard(
                    containerColor = CreamCard,
                    modifier = Modifier
                        .fillMaxWidth(0.78f)
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            NaraPortraitSprite(
                                hijab = hijab,
                                accessoryId = profile.selectedAccessoryId,
                                emoticon = RpgEmoticon.SENANG,
                                size = 104.dp
                            )
                            Text(
                                text = "★".repeat(eval.stars) + "☆".repeat(3 - eval.stars),
                                fontSize = 30.sp,
                                color = KairoGold
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = when {
                                    isQuestNpc && eval.mastered -> "🎉 MISI BANTUAN TUNTAS!"
                                    isBoss && eval.mastered -> "👑 BOSS TAKLUK & HEBAT!"
                                    eval.mastered -> "🎉 PERTARUNGAN TUNTAS!"
                                    else -> "✨ SESI SELESAI!"
                                },
                                style = MaterialTheme.typography.headlineMedium,
                                color = KairoTeal
                            )
                            Text(
                                text = eval.encouragementMessage,
                                style = MaterialTheme.typography.bodyLarge,
                                color = SepiaInk
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                ResultPill("Akurasi", "${eval.accuracyPct}%")
                                ResultPill("Waktu", "${String.format(Locale.US, "%.1f", eval.avgSecondsPerQuestion)}d (SCT ${eval.effectiveSctSeconds.toInt()}d)")
                                ResultPill("Hadiah", "+${eval.expEarned} EXP • +${eval.coinsEarned} 🪙")
                            }

                            bossUnlock?.let { unlock ->
                                if (unlock.unlockedArtifactName != null || unlock.unlockedNextGrade != null || unlock.bossGateJustUnlocked) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = KairoGoldSoft,
                                        border = BorderStroke(2.dp, KairoGold),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = buildString {
                                                if (unlock.bossGateJustUnlocked) {
                                                    append("🔓 Semua NPC & Monster area tuntas! Segel Boss ${unlock.bossGateRegionBossName.orEmpty()} kini TERBUKA! ")
                                                }
                                                unlock.unlockedArtifactName?.let { append("🏺 Artefak Terbuka: $it! ") }
                                                unlock.unlockedNextGrade?.let { append("🌀 Portal Kelas $it kini menyala & terbuka! Ikuti penunjuk arah di HUD peta!") }
                                            },
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.ExtraBold),
                                            color = SepiaInk,
                                            modifier = Modifier.padding(8.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                KairoButton(
                                    text = "🔄 Latihan Lagi",
                                    onClick = {
                                        SfxManager.playTap()
                                        sessionSeed++
                                    },
                                    containerColor = KairoGold,
                                    contentColor = SepiaInk,
                                    modifier = Modifier.weight(1f),
                                    testTag = "battle_retry_btn"
                                )
                                KairoButton(
                                    text = "🗺️ Kembali ke Dunia",
                                    onClick = onExitToWorld,
                                    containerColor = KairoTeal,
                                    modifier = Modifier.weight(1.2f),
                                    testTag = "battle_finish_return_btn"
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ResultPill(label: String, value: String) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = CreamWarm,
        border = BorderStroke(1.5.dp, SepiaOutline)
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = SepiaMuted)
            Text(text = value, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.ExtraBold), color = SepiaInk)
        }
    }
}

/**
 * Combat VFX for Monster Kabut & Boss Sakamoto:
 * Teal-gold energy orb launches from Syaafi and bursts into star sparks on impact.
 */
private fun DrawScope.drawCombatStageVfx(
    fromPos: Offset,
    enemyPos: Offset,
    progress: Float
) {
    if (progress < 0.48f) {
        val t = (progress / 0.48f).coerceIn(0f, 1f)
        val bx = fromPos.x + (enemyPos.x - fromPos.x) * t
        val by = fromPos.y - 12f - sin(t * 3.14159f) * 28f
        drawCircle(KairoGoldBright.copy(alpha = 0.5f), 19f, Offset(bx, by))
        drawCircle(KairoTeal, 12f, Offset(bx, by))
        drawCircle(Color.White, 6f, Offset(bx, by))
    } else {
        val hitT = ((progress - 0.48f) / 0.52f).coerceIn(0f, 1f)
        val alpha = (1f - hitT).coerceIn(0f, 1f)
        drawCircle(
            color = KairoGoldBright.copy(alpha = alpha * 0.65f),
            radius = 18f + hitT * 36f,
            center = enemyPos
        )
        for (sp in 0 until 8) {
            val ang = sp * 0.7854f + hitT * 1.2f
            val dist = 12f + hitT * 42f
            val sx = enemyPos.x + cos(ang) * dist
            val sy = enemyPos.y + sin(ang) * dist
            drawCircle(
                color = if (sp % 2 == 0) KairoGoldBright.copy(alpha = alpha) else KairoSky.copy(alpha = alpha),
                radius = 5.5f * alpha + 1.5f,
                center = Offset(sx, sy)
            )
        }
    }
}

/**
 * Friendly Helping VFX for NPC Quests:
 * Phase 1 (0..0.48): Syaafi delivers a region-themed pixel quest item along a sparkling arc.
 * Phase 2 (0.48..1.0): Pastel hearts (💖) & golden sparkles rise above the happily jumping NPC!
 */
private fun DrawScope.drawQuestHelpStageVfx(
    fromPos: Offset,
    npcPos: Offset,
    progress: Float,
    grade: Int
) {
    if (progress < 0.50f) {
        val t = (progress / 0.50f).coerceIn(0f, 1f)
        val ix = fromPos.x + 14f + (npcPos.x - fromPos.x - 24f) * t
        val iy = fromPos.y - 10f - sin(t * 3.14159f) * 34f

        // Trailing golden sparkle dust behind delivered quest item
        for (trail in 1..3) {
            val tt = (t - trail * 0.08f).coerceAtLeast(0f)
            val tx = fromPos.x + 14f + (npcPos.x - fromPos.x - 24f) * tt
            val ty = fromPos.y - 10f - sin(tt * 3.14159f) * 34f
            drawCircle(
                color = KairoGoldBright.copy(alpha = (0.7f - trail * 0.18f).coerceAtLeast(0.15f)),
                radius = (6f - trail * 1.2f).coerceAtLeast(2f),
                center = Offset(tx, ty)
            )
        }
        // Soft aura + region-themed pixel quest item!
        drawCircle(KairoGoldSoft.copy(alpha = 0.72f), 19f, Offset(ix, iy))
        drawRegionQuestItemPixel(center = Offset(ix, iy), grade = grade)
    } else {
        val joyT = ((progress - 0.50f) / 0.50f).coerceIn(0f, 1f)
        val alpha = (1f - joyT * 0.85f).coerceIn(0f, 1f)

        // Warm joyful glow around NPC
        drawCircle(
            color = KairoGoldBright.copy(alpha = alpha * 0.42f),
            radius = 22f + joyT * 26f,
            center = Offset(npcPos.x, npcPos.y - 6f)
        )

        // 5 Rising pastel hearts & golden sparkles above the happily jumping NPC!
        val heartColors = listOf(
            Color(0xFFFF6B8B),
            Color(0xFFFF8FAB),
            Color(0xFFDE7A92),
            Color(0xFFFF6B8B),
            Color(0xFFFFA5B8)
        )
        for (h in 0 until 5) {
            val spreadX = (h - 2) * 16f + sin(joyT * 5f + h) * 5f
            val liftY = 26f + joyT * (38f + (h % 2) * 14f)
            val hc = Offset(npcPos.x + spreadX, npcPos.y - liftY)
            drawPixelHeart(center = hc, size = 12f - (h % 2) * 2f, color = heartColors[h].copy(alpha = alpha))
        }
        for (sp in 0 until 6) {
            val ang = sp * 1.0472f + joyT * 0.9f
            val dist = 16f + joyT * 34f
            val sx = npcPos.x + cos(ang) * dist
            val sy = npcPos.y - 12f + sin(ang) * dist * 0.7f
            drawCircle(
                color = if (sp % 2 == 0) KairoGoldBright.copy(alpha = alpha) else KairoTeal.copy(alpha = alpha),
                radius = 4.2f * alpha + 1.2f,
                center = Offset(sx, sy)
            )
        }
    }
}

private fun DrawScope.drawPixelHeart(center: Offset, size: Float, color: Color) {
    val half = size * 0.5f
    val path = Path().apply {
        moveTo(center.x, center.y + half * 0.85f)
        cubicTo(
            center.x - size * 0.9f, center.y + half * 0.1f,
            center.x - size * 0.7f, center.y - half * 0.85f,
            center.x, center.y - half * 0.25f
        )
        cubicTo(
            center.x + size * 0.7f, center.y - half * 0.85f,
            center.x + size * 0.9f, center.y + half * 0.1f,
            center.x, center.y + half * 0.85f
        )
        close()
    }
    drawPath(path, color)
    drawPath(path, SepiaOutline.copy(alpha = color.alpha * 0.7f), style = Stroke(1.4f))
}

private fun DrawScope.drawRegionQuestItemPixel(center: Offset, grade: Int) {
    when (grade) {
        1 -> {
            // Kelas 1: Keranjang Buah Apel Kebun
            drawRoundRect(Color(0xFFC48A4E), Offset(center.x - 12f, center.y - 2f), Size(24f, 14f), CornerRadius(4f, 4f))
            drawRoundRect(SepiaOutline, Offset(center.x - 12f, center.y - 2f), Size(24f, 14f), CornerRadius(4f, 4f), style = Stroke(2f))
            drawCircle(KairoCoral, 5f, Offset(center.x - 5f, center.y - 4f))
            drawCircle(KairoCoral, 5f, Offset(center.x + 5f, center.y - 4f))
            drawCircle(Color(0xFF5FA366), 3.5f, Offset(center.x, center.y - 8f))
        }
        2 -> {
            // Kelas 2: Nampan Kue Lapis Pasar Pagi
            drawRoundRect(Color(0xFF9C6639), Offset(center.x - 13f, center.y + 4f), Size(26f, 6f), CornerRadius(3f, 3f))
            drawRect(KairoTeal, Offset(center.x - 9f, center.y - 8f), Size(18f, 4f))
            drawRect(Color(0xFFFFF8E8), Offset(center.x - 9f, center.y - 4f), Size(18f, 4f))
            drawRect(Color(0xFFDE7A92), Offset(center.x - 9f, center.y), Size(18f, 4f))
            drawRect(SepiaOutline, Offset(center.x - 9f, center.y - 8f), Size(18f, 12f), style = Stroke(2f))
        }
        3 -> {
            // Kelas 3: Peti Ikan & Muatan Pelabuhan
            drawRect(Color(0xFFD9A66A), Offset(center.x - 11f, center.y - 10f), Size(22f, 20f))
            drawRect(SepiaOutline, Offset(center.x - 11f, center.y - 10f), Size(22f, 20f), style = Stroke(2.2f))
            drawOval(KairoSky, Offset(center.x - 7f, center.y - 4f), Size(14f, 8f))
            drawCircle(Color.White, 2f, Offset(center.x + 3f, center.y - 1f))
        }
        4 -> {
            // Kelas 4: Karung Gabah Irigasi Subak
            drawOval(Color(0xFFE6C88C), Offset(center.x - 10f, center.y - 9f), Size(20f, 22f))
            drawOval(SepiaOutline, Offset(center.x - 10f, center.y - 9f), Size(20f, 22f), style = Stroke(2.2f))
            drawLine(KairoTeal, Offset(center.x - 6f, center.y - 4f), Offset(center.x + 6f, center.y - 4f), 3f)
            drawCircle(KairoGoldBright, 3.5f, Offset(center.x, center.y + 3f))
        }
        5 -> {
            // Kelas 5: Lentera Bintang Observatorium
            drawRoundRect(KairoGold, Offset(center.x - 8f, center.y - 10f), Size(16f, 20f), CornerRadius(5f, 5f))
            drawRoundRect(Color(0xFFA8E6FF), Offset(center.x - 5f, center.y - 6f), Size(10f, 12f), CornerRadius(3f, 3f))
            drawRoundRect(SepiaOutline, Offset(center.x - 8f, center.y - 10f), Size(16f, 20f), CornerRadius(5f, 5f), style = Stroke(2f))
            drawCircle(Color.White, 3f, center)
        }
        else -> {
            // Kelas 6: Gulungan Logika Emas Benteng Langit
            drawRoundRect(Color(0xFFFFF5DC), Offset(center.x - 12f, center.y - 7f), Size(24f, 14f), CornerRadius(4f, 4f))
            drawRoundRect(SepiaOutline, Offset(center.x - 12f, center.y - 7f), Size(24f, 14f), CornerRadius(4f, 4f), style = Stroke(2f))
            drawRect(KairoGoldBright, Offset(center.x - 3f, center.y - 7f), Size(6f, 14f))
            drawCircle(KairoCoral, 3.5f, center)
        }
    }
}
