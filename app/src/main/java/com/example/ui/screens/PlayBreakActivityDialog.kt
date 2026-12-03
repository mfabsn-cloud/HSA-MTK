package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.audio.SfxManager
import com.example.data.local.PetAdoptionResult
import com.example.data.local.SaveProfileEntity
import com.example.domain.NusaCatalog
import com.example.domain.PetAndGardenEngine
import com.example.domain.PetCareAction
import com.example.domain.RpgEmoticon
import com.example.ui.components.KairoButton
import com.example.ui.components.KairoCard
import com.example.ui.components.NaraPortraitSprite
import com.example.ui.components.PetPortraitSprite
import com.example.ui.theme.CreamCanvas
import com.example.ui.theme.CreamCard
import com.example.ui.theme.CreamWarm
import com.example.ui.theme.KairoCoral
import com.example.ui.theme.KairoGold
import com.example.ui.theme.KairoGoldBright
import com.example.ui.theme.KairoGoldSoft
import com.example.ui.theme.KairoLavender
import com.example.ui.theme.KairoSky
import com.example.ui.theme.KairoTeal
import com.example.ui.theme.KairoTealSoft
import com.example.ui.theme.SepiaInk
import com.example.ui.theme.SepiaMuted
import com.example.ui.theme.SepiaOutline
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

private data class ButterflyTarget(
    val id: Int,
    var xFrac: Float,
    var yFrac: Float,
    var vx: Float,
    var vy: Float,
    val color: Color
)

/**
 * Unified Pet Companion Hub, Persistent Player Garden & Play-Break Modal!
 * - Tab 0 (🐾 Pet Companion): In-menu Pet Adoption (30 Koin), owned Pet switcher, 4-stage lifecycle,
 *   real-time emotions, and 5 persistent care actions (including feeding fresh garden harvest!).
 * - Tab 1 (🌻 Kebun Milikku): 6 persistent plots with 6 Nusantara crops, harvest basket,
 *   and Kios Tukar Hasil Kebun (+4 Koin Ilmu per harvest!).
 * - Tab 2 (🦋 Tangkap Kupu-Kupu): Relaxing butterfly-catching mini-game (+6 EXP spirit boost).
 */
@Composable
fun PlayBreakActivityDialog(
    profile: SaveProfileEntity,
    initialTab: Int = 0,
    onDismiss: () -> Unit,
    onAdoptRandomPet: ((PetAdoptionResult) -> Unit) -> Unit,
    onEquipPet: (String) -> Unit,
    onCareForPet: (PetCareAction, (String) -> Unit) -> Unit,
    onInteractGardenPlot: (Int, String, (String) -> Unit) -> Unit,
    onExchangeHarvest: (Boolean, (String) -> Unit) -> Unit,
    onClaimPlayBreakReward: (String) -> Unit
) {
    var activeTab by remember { mutableIntStateOf(initialTab.coerceIn(0, 2)) }
    var spiritRewardClaimed by remember { mutableStateOf(false) }

    LaunchedEffect(initialTab) {
        activeTab = initialTab.coerceIn(0, 2)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        KairoCard(
            containerColor = CreamCanvas,
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .fillMaxHeight(0.92f)
                .testTag("play_break_dialog")
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = when (activeTab) {
                            0 -> "🐾 PET COMPANION ${profile.playerName.uppercase()}"
                            1 -> "🌻 KEBUN MILIK ${profile.playerName.uppercase()}"
                            else -> "🦋 TAMAN KUPU-KUPU ${profile.playerName.uppercase()}"
                        },
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = SepiaInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = when (activeTab) {
                            0 -> "Adopsi, rawat emosi & tumbuhkan Pet Companion dari Bayi hingga Dewasa Hebat!"
                            1 -> "Tanam bibit Nusantara, siram sampai mekar, panen & tukar jadi Koin Ilmu!"
                            else -> "Tangkap 5 kupu-kupu cantik untuk bonus semangat +6 EXP!"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = SepiaMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = KairoGoldSoft,
                    border = BorderStroke(1.5.dp, SepiaOutline)
                ) {
                    Text(
                        text = "🪙 ${profile.koinIlmu} • 🧺 ${profile.harvestBasketCount}",
                        style = MaterialTheme.typography.labelLarge,
                        color = SepiaInk,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
                KairoButton(
                    text = "Tutup",
                    onClick = {
                        SfxManager.playTap()
                        onDismiss()
                    },
                    containerColor = CreamWarm,
                    contentColor = SepiaInk,
                    testTag = "play_break_close_btn"
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 3 Clear Activity Tabs
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PlayTabPill(
                    label = "🐾 Rawat Pet",
                    active = activeTab == 0,
                    onClick = { SfxManager.playTap(); activeTab = 0 },
                    modifier = Modifier.weight(1f).testTag("hub_tab_pet")
                )
                PlayTabPill(
                    label = "🌻 Kebun Milikku (${profile.harvestBasketCount})",
                    active = activeTab == 1,
                    onClick = { SfxManager.playTap(); activeTab = 1 },
                    modifier = Modifier.weight(1.1f).testTag("hub_tab_garden")
                )
                PlayTabPill(
                    label = "🦋 Kupu-Kupu",
                    active = activeTab == 2,
                    onClick = { SfxManager.playTap(); activeTab = 2 },
                    modifier = Modifier.weight(0.95f).testTag("hub_tab_butterfly")
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when (activeTab) {
                    0 -> PetLifecycleCarePanel(
                        profile = profile,
                        onAdoptRandomPet = onAdoptRandomPet,
                        onEquipPet = onEquipPet,
                        onCareForPet = onCareForPet,
                        onJumpToGarden = { activeTab = 1 }
                    )
                    1 -> PersistentPlayerGardenPanel(
                        profile = profile,
                        onInteractGardenPlot = onInteractGardenPlot,
                        onExchangeHarvest = onExchangeHarvest
                    )
                    else -> ButterflyCatchMiniGame(
                        rewardClaimed = spiritRewardClaimed,
                        onRewardEarned = {
                            if (!spiritRewardClaimed) {
                                spiritRewardClaimed = true
                                onClaimPlayBreakReward("Tangkap Kupu-Kupu")
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun PlayTabPill(
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .heightIn(min = 42.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = if (active) KairoLavender else CreamWarm,
        border = BorderStroke(2.dp, SepiaOutline)
    ) {
        Box(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (active) Color.White else SepiaInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// =========================================================================
// TAB 1: PET COMPANION LIFE CYCLE, IN-MENU ADOPTION & EMOTIONS CARE HUB
// =========================================================================
@Composable
private fun PetLifecycleCarePanel(
    profile: SaveProfileEntity,
    onAdoptRandomPet: ((PetAdoptionResult) -> Unit) -> Unit,
    onEquipPet: (String) -> Unit,
    onCareForPet: (PetCareAction, (String) -> Unit) -> Unit,
    onJumpToGarden: () -> Unit
) {
    val ownedPetIds = remember(profile.ownedPetIds) {
        profile.ownedPetIds.split(",").map { it.trim() }.filter { it.isNotEmpty() }
    }
    val activePet = remember(profile.activePetId, ownedPetIds) {
        NusaCatalog.petById(profile.activePetId)
            ?: ownedPetIds.firstOrNull()?.let { NusaCatalog.petById(it) }
    }
    val hasOwnedPet = ownedPetIds.isNotEmpty() && activePet != null
    val previewPet = activePet ?: NusaCatalog.pets.first()
    val hijab = remember(profile.selectedHijabId) { NusaCatalog.hijabById(profile.selectedHijabId) }
    val petCondition = remember(
        profile.petHunger,
        profile.petHappiness,
        profile.petEnergy,
        profile.petCarePoints,
        profile.petLastCareMillis
    ) {
        PetAndGardenEngine.computeLiveCondition(
            storedHunger = profile.petHunger,
            storedHappiness = profile.petHappiness,
            storedEnergy = profile.petEnergy,
            carePoints = profile.petCarePoints,
            lastCareMillis = if (profile.petLastCareMillis == 0L) System.currentTimeMillis() else profile.petLastCareMillis
        )
    }

    var feedbackBanner by remember(activePet?.id, hasOwnedPet) {
        mutableStateOf(
            if (hasOwnedPet && activePet != null) {
                "${petCondition.mood.emoji} ${activePet.name}: ${petCondition.mood.tipText}"
            } else {
                val needCoins = (NusaCatalog.PET_ADOPT_COST - profile.koinIlmu).coerceAtLeast(0)
                if (needCoins == 0) {
                    "🎉 Koin Ilmu sudah cukup! Ketuk tombol Adopsi Pet di bawah untuk mendapatkan sahabat pertamamu!"
                } else {
                    "Butuh $needCoins Koin Ilmu lagi untuk adopsi Pet (${profile.koinIlmu}/${NusaCatalog.PET_ADOPT_COST}). Panen Kebun atau selesaikan Quest ya!"
                }
            }
        )
    }
    var emoticon by remember { mutableStateOf(RpgEmoticon.SEMANGAT) }

    Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Left Stage: Syaafi + Stage-Scaled Pet + Mood Bubble + Lifecycle Bar
        Column(
            modifier = Modifier
                .weight(0.98f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFFE7F5E9))
                .border(2.5.dp, SepiaOutline, RoundedCornerShape(14.dp))
                .verticalScroll(rememberScrollState())
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Stage & Mood Badges Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(9.dp),
                    color = KairoGoldSoft,
                    border = BorderStroke(1.5.dp, SepiaOutline)
                ) {
                    Text(
                        text = "${petCondition.stage.badgeEmoji} ${petCondition.stage.title}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = SepiaInk,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(9.dp),
                    color = petCondition.mood.tint.copy(alpha = 0.22f),
                    border = BorderStroke(1.5.dp, petCondition.mood.tint)
                ) {
                    Text(
                        text = "${petCondition.mood.emoji} ${petCondition.mood.label}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = SepiaInk,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            // Live Sprites
            Row(
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                NaraPortraitSprite(
                    hijab = hijab,
                    accessoryId = profile.selectedAccessoryId,
                    emoticon = emoticon,
                    size = 86.dp
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    PetPortraitSprite(
                        pet = previewPet,
                        size = 80.dp,
                        growthStage = petCondition.stage
                    )
                    Text(
                        text = if (hasOwnedPet && activePet != null) activePet.name else "${previewPet.name} (Belum Diadopsi)",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = SepiaInk
                    )
                }
            }

            // Lifecycle Growth Progress Bar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(CreamCard)
                    .border(1.5.dp, SepiaOutline, RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Siklus Hidup Pet",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = SepiaInk
                    )
                    Text(
                        text = if (petCondition.stage.nextStagePoints != null) {
                            "${petCondition.carePoints} / ${petCondition.stage.nextStagePoints} Poin"
                        } else {
                            "👑 MAKS (${petCondition.carePoints})"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = KairoTeal
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(CreamWarm)
                        .border(1.dp, SepiaOutline, RoundedCornerShape(5.dp))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(petCondition.stageProgressFraction)
                            .height(10.dp)
                            .background(KairoGold)
                    )
                }
                Text(
                    text = petCondition.stage.bonusHint,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = SepiaMuted
                )
            }

            // Owned Pet Switcher Strip (if player already adopted 1+ Pets)
            if (ownedPetIds.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ownedPetIds.forEach { pid ->
                        val p = NusaCatalog.petById(pid) ?: return@forEach
                        val isActive = pid == profile.activePetId
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(9.dp))
                                .clickable {
                                    SfxManager.playTap()
                                    onEquipPet(pid)
                                    feedbackBanner = "🐾 ${p.name} sekarang aktif menemani ${profile.playerName}!"
                                },
                            shape = RoundedCornerShape(9.dp),
                            color = if (isActive) KairoTealSoft else CreamCard,
                            border = BorderStroke(if (isActive) 2.dp else 1.5.dp, if (isActive) KairoTeal else SepiaOutline)
                        ) {
                            Text(
                                text = if (isActive) "✓ ${p.name}" else p.name,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = SepiaInk,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }
        }

        // Right Column: Scrollable Need Meters + Live Feedback + Adoption OR 5 Care Actions
        Column(
            modifier = Modifier
                .weight(1.12f)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // 3 Live Need Bars
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(CreamCard)
                    .border(2.dp, SepiaOutline, RoundedCornerShape(12.dp))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                PetNeedMeterRow("🍽️ Kenyang", petCondition.hunger, Color(0xFFE08C3E))
                PetNeedMeterRow("💖 Bahagia", petCondition.happiness, Color(0xFFDE7A92))
                PetNeedMeterRow("⚡ Energi", petCondition.energy, KairoSky)
            }

            // Live Speech Feedback Box
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = KairoGoldSoft,
                border = BorderStroke(1.8.dp, SepiaOutline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = feedbackBanner,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, fontSize = 13.sp),
                    color = SepiaInk,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                )
            }

            if (!hasOwnedPet) {
                // IN-MENU ADOPTION CARD when player has not adopted a Pet yet!
                val canAfford = profile.koinIlmu >= NusaCatalog.PET_ADOPT_COST
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(CreamCard)
                        .border(2.dp, SepiaOutline, RoundedCornerShape(12.dp))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "🎁 Adopsi Pet Companion Pertama",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = SepiaInk
                    )
                    Text(
                        text = "Adopsi Pet acak (Kucing, Kelinci, Burung Hantu, Rubah, atau Unicorn) dengan ${NusaCatalog.PET_ADOPT_COST} Koin Ilmu! Kamu bisa mengumpulkan Koin dari Quest, Monster, atau menukar hasil panen Kebun.",
                        style = MaterialTheme.typography.bodySmall,
                        color = SepiaMuted
                    )
                    KairoButton(
                        text = if (canAfford) {
                            "🎁 Adopsi Pet Acak Sekarang (${NusaCatalog.PET_ADOPT_COST} 🪙)"
                        } else {
                            "🎁 Adopsi Pet (${profile.koinIlmu}/${NusaCatalog.PET_ADOPT_COST} 🪙)"
                        },
                        onClick = {
                            onAdoptRandomPet { res ->
                                emoticon = if (res.success) RpgEmoticon.SENANG else RpgEmoticon.SEMANGAT
                                feedbackBanner = res.message
                            }
                        },
                        containerColor = if (canAfford) KairoGold else Color(0xFFD8B872),
                        contentColor = SepiaInk,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "pet_menu_adopt_btn"
                    )
                    KairoButton(
                        text = "🌻 Buka Kebun Milikku (Panen & Tukar Koin!)",
                        onClick = {
                            SfxManager.playTap()
                            onJumpToGarden()
                        },
                        containerColor = KairoTeal,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "pet_menu_goto_garden_btn"
                    )
                }
            } else {
                // 5 Interactive Persistent Pet Care Buttons + Adopt Another Pet
                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        KairoButton(
                            text = "🤚 Elus Lembut",
                            onClick = {
                                emoticon = RpgEmoticon.SENANG
                                onCareForPet(PetCareAction.STROKE) { feedbackBanner = it }
                            },
                            containerColor = KairoTeal,
                            modifier = Modifier.weight(1f),
                            testTag = "pet_care_stroke_btn"
                        )
                        KairoButton(
                            text = "⚽ Lempar Bola",
                            onClick = {
                                emoticon = RpgEmoticon.SEMANGAT
                                onCareForPet(PetCareAction.PLAY_BALL) { feedbackBanner = it }
                            },
                            containerColor = KairoSky,
                            modifier = Modifier.weight(1f),
                            testTag = "pet_care_ball_btn"
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        KairoButton(
                            text = "🍪 Camilan",
                            onClick = {
                                emoticon = RpgEmoticon.SENANG
                                onCareForPet(PetCareAction.FEED_SNACK) { feedbackBanner = it }
                            },
                            containerColor = KairoGold,
                            contentColor = SepiaInk,
                            modifier = Modifier.weight(1f),
                            testTag = "pet_care_snack_btn"
                        )
                        KairoButton(
                            text = "😴 Istirahat",
                            onClick = {
                                emoticon = RpgEmoticon.BERPIKIR
                                onCareForPet(PetCareAction.REST) { feedbackBanner = it }
                            },
                            containerColor = KairoLavender,
                            modifier = Modifier.weight(1f),
                            testTag = "pet_care_rest_btn"
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        KairoButton(
                            text = "🥗 Beri Panen (${profile.harvestBasketCount}) • +14 Tumbuh",
                            onClick = {
                                emoticon = RpgEmoticon.SENANG
                                onCareForPet(PetCareAction.FEED_GARDEN_HARVEST) { feedbackBanner = it }
                            },
                            containerColor = Color(0xFF4CA86B),
                            modifier = Modifier.weight(1.35f),
                            testTag = "pet_care_harvest_btn"
                        )
                        KairoButton(
                            text = "🎁 +Pet (${NusaCatalog.PET_ADOPT_COST}🪙)",
                            onClick = {
                                onAdoptRandomPet { res ->
                                    emoticon = if (res.success) RpgEmoticon.SENANG else RpgEmoticon.SEMANGAT
                                    feedbackBanner = res.message
                                }
                            },
                            containerColor = KairoGoldSoft,
                            contentColor = SepiaInk,
                            modifier = Modifier.weight(0.75f),
                            testTag = "pet_menu_adopt_more_btn"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PetNeedMeterRow(label: String, value: Int, barColor: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = SepiaInk,
            modifier = Modifier.width(92.dp)
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(11.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(CreamWarm)
                .border(1.2.dp, SepiaOutline, RoundedCornerShape(6.dp))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth((value / 100f).coerceIn(0f, 1f))
                    .height(11.dp)
                    .background(barColor)
            )
        }
        Text(
            text = "$value%",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
            color = SepiaInk,
            modifier = Modifier.width(36.dp)
        )
    }
}

// =========================================================================
// TAB 2: PERSISTENT PLAYER GARDEN (KEBUN MILIK SYAAFI) & COIN EXCHANGE STALL
// =========================================================================
@Composable
private fun PersistentPlayerGardenPanel(
    profile: SaveProfileEntity,
    onInteractGardenPlot: (Int, String, (String) -> Unit) -> Unit,
    onExchangeHarvest: (Boolean, (String) -> Unit) -> Unit
) {
    val plots = remember(profile.gardenPlotsCsv) {
        PetAndGardenEngine.parseGardenPlots(profile.gardenPlotsCsv)
    }
    var selectedCropId by remember { mutableStateOf(PetAndGardenEngine.crops.first().id) }
    var gardenMsg by remember {
        mutableStateOf("Ketuk petak tanah untuk menanam bibit pilihanmu, siram 2× sampai mekar, lalu panen & tukar jadi Koin Ilmu!")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Seed Picker Strip (6 Nusantara Crops, horizontal scroll safe!)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Bibit:",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = SepiaInk
            )
            PetAndGardenEngine.crops.forEach { crop ->
                val chosen = crop.id == selectedCropId
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(9.dp))
                        .clickable {
                            SfxManager.playTap()
                            selectedCropId = crop.id
                        },
                    shape = RoundedCornerShape(9.dp),
                    color = if (chosen) crop.accentColor.copy(alpha = 0.28f) else CreamCard,
                    border = BorderStroke(if (chosen) 2.5.dp else 1.5.dp, if (chosen) crop.accentColor else SepiaOutline)
                ) {
                    Box(
                        modifier = Modifier.padding(vertical = 6.dp, horizontal = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${crop.bloomEmoji} ${crop.name}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 11.sp),
                            color = SepiaInk
                        )
                    }
                }
            }
        }

        // 2x3 Persistent Garden Plots Grid with safe minimum height for all landscape screens
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            for (row in 0..1) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    for (col in 0..2) {
                        val idx = row * 3 + col
                        val plot = plots[idx]
                        val crop = PetAndGardenEngine.cropById(plot.cropId)
                        val icon = when (plot.stage) {
                            0 -> "🟫"
                            1 -> "🌱"
                            2 -> "🌿"
                            else -> crop.bloomEmoji
                        }
                        val actionHint = when (plot.stage) {
                            0 -> "Tanam ${PetAndGardenEngine.cropById(selectedCropId).bloomEmoji}"
                            1 -> "Siram 💧 (1/3)"
                            2 -> "Siram 💧 (2/3)"
                            else -> "✨ PANEN!"
                        }
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 74.dp)
                                .testTag("garden_plot_$idx")
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    onInteractGardenPlot(idx, selectedCropId) { msg ->
                                        gardenMsg = msg
                                    }
                                },
                            shape = RoundedCornerShape(14.dp),
                            color = when (plot.stage) {
                                3 -> Color(0xFFFFF6D6)
                                2 -> Color(0xFFE2F5E5)
                                1 -> Color(0xFFF0F4E1)
                                else -> Color(0xFFF2E3CE)
                            },
                            border = BorderStroke(if (plot.stage == 3) 3.dp else 2.dp, if (plot.stage == 3) KairoGold else SepiaOutline)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(text = icon, fontSize = 30.sp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (plot.stage == 0) "Petak ${idx + 1}" else crop.name,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                        color = SepiaInk,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = actionHint,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (plot.stage == 3) KairoTeal else SepiaMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Bottom Bar: Harvest Basket + Kios Tukar Hasil Kebun (+4 Koin Ilmu/panen!)
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = CreamCard,
            border = BorderStroke(2.dp, SepiaOutline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "🧺 Keranjang Panen: ${profile.harvestBasketCount} (Total: ${profile.totalHarvested})",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = SepiaInk
                    )
                    Text(
                        text = gardenMsg,
                        style = MaterialTheme.typography.bodySmall,
                        color = SepiaMuted,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                KairoButton(
                    text = "🪙 Tukar 1 (+${PetAndGardenEngine.DEFAULT_HARVEST_COIN_VALUE})",
                    onClick = { onExchangeHarvest(false) { gardenMsg = it } },
                    enabled = profile.harvestBasketCount > 0,
                    containerColor = KairoGold,
                    contentColor = SepiaInk,
                    testTag = "garden_exchange_one_btn"
                )
                KairoButton(
                    text = "🪙 Tukar Semua (+${profile.harvestBasketCount * PetAndGardenEngine.DEFAULT_HARVEST_COIN_VALUE})",
                    onClick = { onExchangeHarvest(true) { gardenMsg = it } },
                    enabled = profile.harvestBasketCount > 0,
                    containerColor = KairoTeal,
                    testTag = "garden_exchange_all_btn"
                )
            }
        }
    }
}

// =========================================================================
// TAB 3: RELAXING BUTTERFLY CATCHING MINI-GAME
// =========================================================================
@Composable
private fun ButterflyCatchMiniGame(
    rewardClaimed: Boolean,
    onRewardEarned: () -> Unit
) {
    var caught by remember { mutableIntStateOf(0) }
    var animClock by remember { mutableFloatStateOf(0f) }
    var canvasSize by remember { mutableStateOf(IntSize(800, 320)) }
    val palette = listOf(KairoGoldBright, Color(0xFFF29CB0), KairoSky, KairoTeal, KairoLavender)
    val butterflies = remember {
        mutableStateListOf<ButterflyTarget>().apply {
            repeat(5) { idx ->
                add(
                    ButterflyTarget(
                        id = idx,
                        xFrac = 0.15f + idx * 0.17f,
                        yFrac = 0.25f + (idx % 3) * 0.22f,
                        vx = if (idx % 2 == 0) 0.14f else -0.13f,
                        vy = if (idx % 3 == 0) 0.11f else -0.10f,
                        color = palette[idx % palette.size]
                    )
                )
            }
        }
    }

    LaunchedEffect(Unit) {
        var lastNanos = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
            lastNanos = now
            animClock += dt
            for (i in butterflies.indices) {
                val b = butterflies[i]
                var nx = b.xFrac + b.vx * dt
                var ny = b.yFrac + b.vy * dt
                var nvx = b.vx
                var nvy = b.vy
                if (nx < 0.08f || nx > 0.92f) {
                    nvx = -nvx
                    nx = nx.coerceIn(0.08f, 0.92f)
                }
                if (ny < 0.14f || ny > 0.86f) {
                    nvy = -nvy
                    ny = ny.coerceIn(0.14f, 0.86f)
                }
                butterflies[i] = b.copy(xFrac = nx, yFrac = ny, vx = nvx, vy = nvy)
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Ketuk kupu-kupu cantik yang terbang di padang bunga! (Target 5 kupu-kupu)",
                style = MaterialTheme.typography.bodyMedium,
                color = SepiaInk
            )
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (caught >= 5) KairoTealSoft else KairoGoldSoft,
                border = BorderStroke(1.5.dp, SepiaOutline)
            ) {
                Text(
                    text = if (rewardClaimed) "✨ +6 EXP Diraih! ($caught)" else "🦋 Tertangkap: $caught / 5",
                    style = MaterialTheme.typography.labelLarge,
                    color = SepiaInk,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFFDFF3E4))
                .border(2.5.dp, SepiaOutline, RoundedCornerShape(14.dp))
                .onSizeChanged { canvasSize = it }
                .pointerInput(Unit) {
                    detectTapGestures { tap ->
                        val w = canvasSize.width.coerceAtLeast(1).toFloat()
                        val h = canvasSize.height.coerceAtLeast(1).toFloat()
                        val hitIndex = butterflies.indexOfFirst { b ->
                            val bx = b.xFrac * w
                            val by = b.yFrac * h
                            hypot(tap.x - bx, tap.y - by) <= 58f
                        }
                        if (hitIndex >= 0) {
                            SfxManager.playCorrect()
                            caught++
                            butterflies[hitIndex] = butterflies[hitIndex].copy(
                                xFrac = Random.nextFloat().coerceIn(0.12f, 0.88f),
                                yFrac = Random.nextFloat().coerceIn(0.18f, 0.82f),
                                vx = if (Random.nextBoolean()) 0.15f else -0.15f,
                                vy = if (Random.nextBoolean()) 0.12f else -0.12f
                            )
                            if (caught >= 5 && !rewardClaimed) {
                                SfxManager.playVictory()
                                onRewardEarned()
                            }
                        } else {
                            SfxManager.playTap()
                        }
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                for (i in 0..8) {
                    val fx = size.width * (0.08f + i * 0.11f)
                    val fy = size.height * (0.78f + (i % 2) * 0.10f)
                    drawCircle(KairoTeal.copy(alpha = 0.25f), 16f, Offset(fx, fy))
                    drawCircle(Color(0xFFF6A8C4), 6f, Offset(fx, fy - 4f))
                }
                butterflies.forEachIndexed { i, b ->
                    val cx = b.xFrac * size.width
                    val cy = b.yFrac * size.height + sin(animClock * 5f + i) * 6f
                    val flap = (12f + sin(animClock * 18f + i * 1.5f) * 6f).coerceAtLeast(5f)
                    drawOval(b.color, Offset(cx - flap - 4f, cy - 12f), Size(flap, 14f))
                    drawOval(b.color, Offset(cx + 4f, cy - 12f), Size(flap, 14f))
                    drawOval(b.color.copy(alpha = 0.8f), Offset(cx - flap * 0.8f - 2f, cy + 1f), Size(flap * 0.8f, 10f))
                    drawOval(b.color.copy(alpha = 0.8f), Offset(cx + 2f, cy + 1f), Size(flap * 0.8f, 10f))
                    drawRect(SepiaOutline, Offset(cx - 2.5f, cy - 11f), Size(5f, 22f))
                }
            }
        }
    }
}
