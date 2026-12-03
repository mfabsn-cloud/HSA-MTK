package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Backpack
import androidx.compose.material.icons.filled.LocalFlorist
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.audio.SfxManager
import com.example.data.local.SaveProfileEntity
import com.example.domain.NusaCatalog
import com.example.domain.PedagogyEngine
import com.example.domain.PetAndGardenEngine
import com.example.domain.RegionProgressEngine
import com.example.domain.RegionSpec
import com.example.domain.WorldEntityKind
import com.example.domain.WorldEntitySpec
import com.example.ui.components.DynamicWorldActionButton
import com.example.ui.components.KairoButton
import com.example.ui.components.KairoCard
import com.example.ui.components.drawDistinctBiomeWorld
import com.example.ui.components.drawNaraPixelSprite
import com.example.ui.components.drawPetPixelSprite
import com.example.ui.components.drawWorldEntitySprite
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
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

// Logical 16:9 widescreen viewport units — scaled proportionally to fill 100% fullscreen!
private const val VIRTUAL_VIEWPORT_W = 960f
private const val VIRTUAL_VIEWPORT_H = 540f

@Composable
fun WorldGameplayScreen(
    profile: SaveProfileEntity,
    entityCooldowns: Map<String, Long>,
    isMuted: Boolean,
    initialPosX: Float,
    initialPosY: Float,
    onPositionChanged: (Float, Float) -> Unit,
    onStartEncounter: (WorldEntitySpec) -> Unit,
    onSwitchRegion: (Int) -> Unit,
    onOpenPetHub: () -> Unit,
    onOpenGardenHub: () -> Unit,
    onOpenPlayBreak: () -> Unit,
    onOpenCollection: () -> Unit,
    onOpenEncyclopedia: () -> Unit,
    onToggleMute: () -> Unit,
    onSaveManual: () -> Unit,
    onReturnMainMenu: () -> Unit,
    onRequestExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val region = remember(profile.currentRegionGrade) {
        NusaCatalog.regionForGrade(profile.currentRegionGrade)
    }
    val hijab = remember(profile.selectedHijabId) { NusaCatalog.hijabById(profile.selectedHijabId) }
    val activePet = remember(profile.activePetId) { NusaCatalog.petById(profile.activePetId) }

    val regionGate = remember(region.grade, profile.completedEntityIds, profile.unlockedArtifactIds) {
        RegionProgressEngine.evaluateRegionStatus(
            region = region,
            completedEntityIdsCsv = profile.completedEntityIds,
            unlockedArtifactIdsCsv = profile.unlockedArtifactIds
        )
    }
    val completedIds = remember(profile.completedEntityIds) {
        RegionProgressEngine.parseCompletedIds(profile.completedEntityIds)
    }

    // Safe Spawn Snap: if an older saved coordinate overlaps a new region's obstacle, snap safely to (spawnX, spawnY)
    val safeStart = remember(profile.profileId, profile.currentRegionGrade, initialPosX, initialPosY) {
        if (PedagogyEngine.collidesWithAnyObstacle(initialPosX, initialPosY, 26f, region.obstacles)) {
            Offset(region.spawnX, region.spawnY)
        } else {
            Offset(initialPosX, initialPosY)
        }
    }

    // World physics & camera state
    var playerX by remember(profile.profileId, profile.currentRegionGrade) { mutableFloatStateOf(safeStart.x) }
    var playerY by remember(profile.profileId, profile.currentRegionGrade) { mutableFloatStateOf(safeStart.y) }
    var facingRight by remember { mutableStateOf(true) }
    var petX by remember(profile.profileId, profile.currentRegionGrade) { mutableFloatStateOf(safeStart.x - 64f) }
    var petY by remember(profile.profileId, profile.currentRegionGrade) { mutableFloatStateOf(safeStart.y + 18f) }
    var camX by remember(profile.profileId, profile.currentRegionGrade) { mutableFloatStateOf(safeStart.x) }
    var camY by remember(profile.profileId, profile.currentRegionGrade) { mutableFloatStateOf(safeStart.y) }
    var walkPhase by remember { mutableFloatStateOf(0f) }
    var animTime by remember { mutableFloatStateOf(0f) }
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(profile.profileId, profile.currentRegionGrade, safeStart) {
        if (safeStart.x != initialPosX || safeStart.y != initialPosY) {
            playerX = safeStart.x
            playerY = safeStart.y
            petX = safeStart.x - 64f
            petY = safeStart.y + 18f
            camX = safeStart.x
            camY = safeStart.y
            onPositionChanged(safeStart.x, safeStart.y)
        }
    }

    val petCondition = remember(
        profile.petHunger,
        profile.petHappiness,
        profile.petEnergy,
        profile.petCarePoints,
        profile.petLastCareMillis,
        nowMillis / 60_000L
    ) {
        PetAndGardenEngine.computeLiveCondition(
            storedHunger = profile.petHunger,
            storedHappiness = profile.petHappiness,
            storedEnergy = profile.petEnergy,
            carePoints = profile.petCarePoints,
            lastCareMillis = if (profile.petLastCareMillis == 0L) nowMillis else profile.petLastCareMillis,
            nowMillis = nowMillis
        )
    }

    // Virtual Joypad vector (-1f..1f)
    var joyX by remember { mutableFloatStateOf(0f) }
    var joyY by remember { mutableFloatStateOf(0f) }
    var joyActive by remember { mutableStateOf(false) }

    // Actual screen viewport dimensions + 16:9 proportional fullscreen scale
    var viewportSize by remember { mutableStateOf(IntSize(1920, 1080)) }
    val cameraScale = remember(viewportSize) {
        val sx = viewportSize.width.coerceAtLeast(1) / VIRTUAL_VIEWPORT_W
        val sy = viewportSize.height.coerceAtLeast(1) / VIRTUAL_VIEWPORT_H
        maxOf(sx, sy).coerceAtLeast(0.5f)
    }

    // Overlays
    var activeDialogEntity by remember { mutableStateOf<WorldEntitySpec?>(null) }
    var showPauseOverlay by remember { mutableStateOf(false) }
    var showRegionSwitcher by remember { mutableStateOf(false) }
    var showRegionStatusAtlas by remember { mutableStateOf(false) }

    BackHandler {
        when {
            activeDialogEntity != null -> activeDialogEntity = null
            showRegionStatusAtlas -> showRegionStatusAtlas = false
            showRegionSwitcher -> showRegionSwitcher = false
            else -> showPauseOverlay = !showPauseOverlay
        }
    }

    // 60 FPS Game Loop
    LaunchedEffect(region.grade, showPauseOverlay, showRegionStatusAtlas, activeDialogEntity != null, cameraScale) {
        var lastFrameNanos = withFrameNanos { it }
        while (true) {
            val frameNanos = withFrameNanos { it }
            val dt = ((frameNanos - lastFrameNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
            lastFrameNanos = frameNanos
            animTime += dt
            nowMillis = System.currentTimeMillis()

            if (!showPauseOverlay && !showRegionStatusAtlas && activeDialogEntity == null) {
                val speed = 265f
                val mag = sqrt(joyX * joyX + joyY * joyY)
                if (mag > 0.08f) {
                    if (joyX > 0.12f) facingRight = true else if (joyX < -0.12f) facingRight = false
                    val nx = playerX + joyX * speed * dt
                    val ny = playerY + joyY * speed * dt
                    if (!PedagogyEngine.collidesWithAnyObstacle(nx, playerY, 26f, region.obstacles)) {
                        playerX = nx
                    }
                    if (!PedagogyEngine.collidesWithAnyObstacle(playerX, ny, 26f, region.obstacles)) {
                        playerY = ny
                    }
                    walkPhase += dt * 11f
                    onPositionChanged(playerX, playerY)
                } else {
                    walkPhase += dt * 2.4f
                }

                // Pet Companion trails smoothly behind Syaafi
                val trailSide = if (facingRight) -66f else 66f
                val targetPetX = playerX + trailSide
                val targetPetY = playerY + 18f
                petX += (targetPetX - petX) * (dt * 4.5f).coerceAtMost(1f)
                petY += (targetPetY - petY) * (dt * 4.5f).coerceAtMost(1f)

                // Smooth 16:9 Camera Follow clamped to world boundaries
                val halfVisibleW = (viewportSize.width / cameraScale) * 0.5f
                val halfVisibleH = (viewportSize.height / cameraScale) * 0.5f
                val targetCamX = if (NusaCatalog.WORLD_WIDTH > halfVisibleW * 2f) {
                    playerX.coerceIn(halfVisibleW, NusaCatalog.WORLD_WIDTH - halfVisibleW)
                } else {
                    NusaCatalog.WORLD_WIDTH * 0.5f
                }
                val targetCamY = if (NusaCatalog.WORLD_HEIGHT > halfVisibleH * 2f) {
                    playerY.coerceIn(halfVisibleH, NusaCatalog.WORLD_HEIGHT - halfVisibleH)
                } else {
                    NusaCatalog.WORLD_HEIGHT * 0.5f
                }
                camX += (targetCamX - camX) * (dt * 7.0f).coerceAtMost(1f)
                camY += (targetCamY - camY) * (dt * 7.0f).coerceAtMost(1f)
            }
        }
    }

    val nearestEntity = remember(playerX, playerY, region.grade) {
        region.entities
            .filter { PedagogyEngine.isNearEnough(playerX, playerY, it.x, it.y, radius = 140f) }
            .minByOrNull {
                val dx = playerX - it.x
                val dy = playerY - it.y
                dx * dx + dy * dy
            }
    }
    val nearestCooldownSec = nearestEntity?.let { ent ->
        val readyAt = entityCooldowns[ent.id] ?: 0L
        ((readyAt - nowMillis) / 1000L).toInt().coerceAtLeast(0)
    } ?: 0

    val isNextPortalUnlocked = region.grade == 6 || profile.unlockedMaxGrade > region.grade

    Box(
        modifier = modifier
            .fillMaxSize()
            .onSizeChanged { viewportSize = it }
    ) {
        // ============================================================
        // 1. 16:9 FULLSCREEN SCALED PIXEL RPG CANVAS (6 DISTINCT WORLDS!)
        // ============================================================
        Canvas(modifier = Modifier.fillMaxSize()) {
            val viewCenterX = size.width * 0.5f
            val viewCenterY = size.height * 0.5f

            withTransform({
                translate(left = viewCenterX, top = viewCenterY)
                scale(scaleX = cameraScale, scaleY = cameraScale, pivot = Offset.Zero)
                translate(left = -camX, top = -camY)
            }) {
                // Structurally distinct biome ground, roads, buildings & animated landmarks!
                drawDistinctBiomeWorld(region = region, animTime = animTime)

                // World Entities (24x24 NPCs, 18 Unique Monsters, 6 Unique Bosses with Lock Seal, Portal)
                region.entities.forEach { entity ->
                    val pos = Offset(entity.x, entity.y)
                    val readyAt = entityCooldowns[entity.id] ?: 0L
                    val onCooldown = readyAt > nowMillis
                    drawWorldEntitySprite(
                        entity = entity,
                        screenCenter = pos,
                        baseSize = 96f,
                        animPhase = animTime * 3.2f,
                        isOnCooldown = onCooldown,
                        isPortalUnlocked = isNextPortalUnlocked,
                        isBossUnlocked = regionGate.isBossUnlocked
                    )
                    if (nearestEntity?.id == entity.id) {
                        drawCircle(
                            color = KairoGoldBright,
                            radius = 62f + 5f * sin(animTime * 5f),
                            center = Offset(pos.x, pos.y + 14f),
                            style = Stroke(4.5f)
                        )
                    }
                }

                // Active Pet Companion walking behind Syaafi (scaled & crowned by Lifecycle Stage!)
                if (activePet != null) {
                    drawPetPixelSprite(
                        center = Offset(petX, petY),
                        spriteSize = 62f,
                        pet = activePet,
                        animPhase = walkPhase,
                        growthStage = petCondition.stage
                    )
                }

                // Syaafi (High-Detail 24x24 Strictly Faceless Chibi Hijabi Adventurer!)
                drawNaraPixelSprite(
                    center = Offset(playerX, playerY),
                    spriteSize = 98f,
                    hijab = hijab,
                    accessoryId = profile.selectedAccessoryId,
                    walkPhase = walkPhase,
                    isMoving = sqrt(joyX * joyX + joyY * joyY) > 0.08f,
                    facingRight = facingRight
                )

                // Living Biome Ornaments
                drawLivingBiomeOrnamentsWorld(region, animTime)
            }
        }

        // Enlarged crisp entity nameplates projected with exact 16:9 cameraScale
        val viewCenterX = viewportSize.width * 0.5f
        val viewCenterY = viewportSize.height * 0.5f
        region.entities.forEach { entity ->
            val sx = ((entity.x - camX) * cameraScale + viewCenterX).roundToInt()
            val yLift = if (entity.kind == WorldEntityKind.PORTAL || entity.kind == WorldEntityKind.BOSS_SAKAMOTO) 90f else 76f
            val sy = ((entity.y - yLift - camY) * cameraScale + viewCenterY).roundToInt()
            if (sx in -80..(viewportSize.width + 80) && sy in 24..(viewportSize.height - 24)) {
                val readyAt = entityCooldowns[entity.id] ?: 0L
                val remain = ((readyAt - nowMillis) / 1000L).toInt().coerceAtLeast(0)
                val isPortalEntity = entity.kind == WorldEntityKind.PORTAL
                val isBossEntity = entity.kind == WorldEntityKind.BOSS_SAKAMOTO
                val isCleared = entity.id in completedIds

                val badgeBg = when (entity.kind) {
                    WorldEntityKind.BOSS_SAKAMOTO -> if (regionGate.isBossUnlocked) KairoGold else Color(0xFF6B7C8C)
                    WorldEntityKind.MONSTER_KABUT -> if (isCleared) Color(0xFF3E9C6F) else KairoCoral
                    WorldEntityKind.PORTAL -> if (isNextPortalUnlocked) KairoSky else Color(0xFF6B7C8C)
                    WorldEntityKind.PLAY_BREAK -> KairoLavender
                    WorldEntityKind.NPC_QUEST -> if (isCleared) Color(0xFF2B8A68) else KairoTeal
                }
                val displayLabel = when {
                    remain > 0 -> "${if (isCleared) "✓ " else ""}${entity.name} (${remain}d)"
                    isBossEntity && !regionGate.isBossUnlocked -> "🔒 ${entity.name}"
                    isBossEntity && regionGate.isBossDefeated -> "👑✓ ${entity.name}"
                    isBossEntity -> "👑 ${entity.name}"
                    isPortalEntity && !isNextPortalUnlocked -> "🔒 ${entity.name}"
                    isPortalEntity && isNextPortalUnlocked -> "✨ ${entity.name}"
                    isCleared && (entity.kind == WorldEntityKind.NPC_QUEST || entity.kind == WorldEntityKind.MONSTER_KABUT) -> "✓ ${entity.name}"
                    else -> entity.name
                }
                val isNearby = nearestEntity?.id == entity.id
                Box(
                    modifier = Modifier
                        .offset { IntOffset(sx - 80, sy) }
                        .clip(RoundedCornerShape(10.dp))
                        .background(badgeBg.copy(alpha = if (remain > 0) 0.74f else 0.96f))
                        .border(if (isNearby) 2.5.dp else 2.dp, if (isNearby) KairoGoldBright else SepiaOutline, RoundedCornerShape(10.dp))
                        .clickable {
                            SfxManager.playDialog()
                            activeDialogEntity = entity
                        }
                        .padding(horizontal = 9.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = displayLabel,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.ExtraBold, fontSize = 13.sp),
                        color = if (isBossEntity && regionGate.isBossUnlocked) SepiaInk else Color.White
                    )
                }
            }
        }

        // Live Pet Companion Emotion & Stage Bubble floating above active Pet on World Map!
        if (activePet != null) {
            val psx = ((petX - camX) * cameraScale + viewCenterX).roundToInt()
            val psy = ((petY - 58f - camY) * cameraScale + viewCenterY).roundToInt()
            if (psx in 20..(viewportSize.width - 20) && psy in 20..(viewportSize.height - 20)) {
                Surface(
                    modifier = Modifier
                        .offset { IntOffset(psx - 30, psy) }
                        .clip(RoundedCornerShape(10.dp))
                        .clickable {
                            SfxManager.playTap()
                            onOpenPetHub()
                        },
                    shape = RoundedCornerShape(10.dp),
                    color = CreamCard.copy(alpha = 0.94f),
                    border = BorderStroke(1.8.dp, petCondition.mood.tint),
                    shadowElevation = 3.dp
                ) {
                    Text(
                        text = "${petCondition.mood.emoji}${petCondition.stage.badgeEmoji}",
                        fontSize = 14.sp,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }

        // ============================================================
        // 2. ADAPTIVE NON-CLIPPING TOP HUD (LEFT PROFILE/CHECKLIST + SEPARATE QUICK BUTTONS)
        // ============================================================
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            // Top-Left (weight 1f so it NEVER pushes right-side buttons off-screen!)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = CreamCard.copy(alpha = 0.93f),
                    border = BorderStroke(2.dp, SepiaOutline),
                    shadowElevation = 4.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(
                                    text = profile.playerName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = SepiaInk,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = KairoTealSoft,
                                    border = BorderStroke(1.dp, SepiaOutline)
                                ) {
                                    Text(
                                        text = "LVL ${profile.level}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = KairoTeal,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = region.shortTitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = SepiaMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val expFrac = ((profile.exp % 100) / 100f).coerceIn(0f, 1f)
                            Box(
                                modifier = Modifier
                                    .width(126.dp)
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(CreamWarm)
                                    .border(1.dp, SepiaOutline, RoundedCornerShape(4.dp))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(expFrac)
                                        .height(7.dp)
                                        .background(KairoTeal)
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = KairoGoldSoft,
                            border = BorderStroke(1.5.dp, SepiaOutline)
                        ) {
                            Text(
                                text = "🪙 ${profile.koinIlmu}",
                                style = MaterialTheme.typography.labelLarge,
                                color = SepiaInk,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                // Compact Live Boss Gate Checklist + Dynamic 8-Way Compass Ribbon (clickable to open Read-Only Atlas!)
                val bossEntity = remember(region.grade) {
                    region.entities.firstOrNull { it.kind == WorldEntityKind.BOSS_SAKAMOTO }
                }
                val portalEntity = remember(region.grade) {
                    region.entities.firstOrNull { it.kind == WorldEntityKind.PORTAL }
                }
                val nearestRemainingTarget = remember(region.grade, completedIds, playerX.toInt() / 24, playerY.toInt() / 24) {
                    region.entities
                        .filter {
                            (it.kind == WorldEntityKind.NPC_QUEST || it.kind == WorldEntityKind.MONSTER_KABUT) &&
                                it.id !in completedIds
                        }
                        .minByOrNull {
                            val dx = it.x - playerX
                            val dy = it.y - playerY
                            dx * dx + dy * dy
                        }
                }
                val compassToTarget = nearestRemainingTarget?.let {
                    RegionProgressEngine.compassDirectionFrom(playerX, playerY, it.x, it.y)
                }
                val compassToBoss = bossEntity?.let {
                    RegionProgressEngine.compassDirectionFrom(playerX, playerY, it.x, it.y)
                } ?: "↑ Utara"
                val compassToPortal = portalEntity?.let {
                    RegionProgressEngine.compassDirectionFrom(playerX, playerY, it.x, it.y)
                } ?: "→ Timur"

                val ribbonBg = when {
                    !regionGate.isBossUnlocked -> CreamCard.copy(alpha = 0.93f)
                    isNextPortalUnlocked && region.grade < 6 -> KairoSky.copy(alpha = 0.95f)
                    else -> KairoGoldSoft.copy(alpha = 0.96f)
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = ribbonBg,
                    border = BorderStroke(1.8.dp, SepiaOutline),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .testTag("hud_boss_gate_checklist")
                        .clip(RoundedCornerShape(10.dp))
                        .clickable {
                            SfxManager.playTap()
                            showRegionStatusAtlas = true
                        }
                ) {
                    Text(
                        text = when {
                            !regionGate.isBossUnlocked -> {
                                val hint = compassToTarget?.let { " • Misi ($it)" } ?: ""
                                "📋 NPC ${regionGate.completedNpcCount}/${regionGate.totalNpcCount} • Monster ${regionGate.completedMonsterCount}/${regionGate.totalMonsterCount} (★2)$hint"
                            }
                            region.grade == 6 && regionGate.isBossDefeated ->
                                "👑 Puncak Nusantara Tuntas! Portal ($compassToPortal)"
                            region.grade == 6 ->
                                "🔓 Boss Terbuka! ${region.bossName} ($compassToBoss)"
                            isNextPortalUnlocked ->
                                "✨ Portal Kelas ${region.grade + 1} Terbuka! ($compassToPortal)"
                            else ->
                                "🔓 Boss Terbuka! ${region.bossName} ($compassToBoss)"
                        },
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.ExtraBold, fontSize = 11.sp),
                        color = if (isNextPortalUnlocked && regionGate.isBossUnlocked && region.grade < 6) Color.White else SepiaInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            }

            // Top-Right: Separate Labeled Quick Buttons (Atlas Wilayah, Pet, Kebun, Tas, Buku, Menu)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                HudLabeledButton(
                    icon = Icons.Filled.Map,
                    label = "Wilayah",
                    cd = "Kondisi Seluruh Wilayah (Lihat Saja)",
                    tag = "hud_region_atlas_btn",
                    bg = Color(0xFFDDF0FA),
                    onClick = {
                        SfxManager.playTap()
                        showRegionStatusAtlas = true
                    }
                )
                HudLabeledButton(
                    icon = Icons.Filled.Pets,
                    label = "Pet",
                    cd = "Menu Pet Companion",
                    tag = "hud_pet_btn",
                    bg = Color(0xFFECE5F9),
                    onClick = {
                        SfxManager.playTap()
                        onOpenPetHub()
                    }
                )
                HudLabeledButton(
                    icon = Icons.Filled.LocalFlorist,
                    label = "Kebun",
                    cd = "Menu Kebun Milikku",
                    tag = "hud_garden_btn",
                    bg = Color(0xFFE1F4E2),
                    onClick = {
                        SfxManager.playTap()
                        onOpenGardenHub()
                    }
                )
                HudLabeledButton(
                    icon = Icons.Filled.Backpack,
                    label = "Tas",
                    cd = "Tas dan Koleksi",
                    tag = "hud_collection_btn",
                    bg = KairoGoldSoft,
                    onClick = {
                        SfxManager.playTap()
                        onOpenCollection()
                    }
                )
                HudLabeledButton(
                    icon = Icons.AutoMirrored.Filled.MenuBook,
                    label = "Buku",
                    cd = "Ensiklopedia Artefak",
                    tag = "hud_encyclopedia_btn",
                    bg = KairoTealSoft,
                    onClick = {
                        SfxManager.playTap()
                        onOpenEncyclopedia()
                    }
                )
                HudLabeledButton(
                    icon = Icons.Filled.Menu,
                    label = "Menu",
                    cd = "Menu Jeda",
                    tag = "hud_pause_btn",
                    bg = CreamWarm,
                    onClick = {
                        SfxManager.playTap()
                        showPauseOverlay = true
                    }
                )
            }
        }

        // ============================================================
        // 3. FLOATING TRANSPARENT BOTTOM CONTROLS (JOYPAD + DYNAMIC ACTION MEDALLION!)
        // ============================================================
        if (activeDialogEntity == null && !showPauseOverlay && !showRegionStatusAtlas) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 24.dp, bottom = 20.dp)
                    .size(138.dp)
                    .alpha(if (joyActive) 0.84f else 0.42f)
                    .testTag("world_virtual_joypad")
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragStart = { joyActive = true },
                            onDragEnd = {
                                joyActive = false
                                joyX = 0f
                                joyY = 0f
                            },
                            onDragCancel = {
                                joyActive = false
                                joyX = 0f
                                joyY = 0f
                            }
                        ) { change, _ ->
                            change.consume()
                            val center = Offset(size.width / 2f, size.height / 2f)
                            val maxR = size.width * 0.38f
                            val dx = change.position.x - center.x
                            val dy = change.position.y - center.y
                            val dist = sqrt(dx * dx + dy * dy).coerceAtLeast(1f)
                            val clamped = dist.coerceAtMost(maxR)
                            joyX = (dx / dist) * (clamped / maxR)
                            joyY = (dy / dist) * (clamped / maxR)
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val outerR = size.minDimension * 0.46f
                    val knobR = size.minDimension * 0.21f
                    drawCircle(CreamCard.copy(alpha = 0.72f), outerR, center)
                    drawCircle(SepiaOutline, outerR, center, style = Stroke(4f))
                    drawLine(SepiaOutline.copy(alpha = 0.3f), Offset(center.x - outerR * 0.5f, center.y), Offset(center.x + outerR * 0.5f, center.y), 2.5f)
                    drawLine(SepiaOutline.copy(alpha = 0.3f), Offset(center.x, center.y - outerR * 0.5f), Offset(center.x, center.y + outerR * 0.5f), 2.5f)
                    val knobCenter = Offset(center.x + joyX * outerR * 0.55f, center.y + joyY * outerR * 0.55f)
                    drawCircle(KairoTeal, knobR, knobCenter)
                    drawCircle(SepiaOutline, knobR, knobCenter, style = Stroke(3.5f))
                }
            }

            // Dynamic Animated RPG Action Medallion with Glowing Halo Ring!
            DynamicWorldActionButton(
                nearestEntity = nearestEntity,
                cooldownSec = nearestCooldownSec,
                isNextPortalUnlocked = isNextPortalUnlocked,
                isBossUnlocked = regionGate.isBossUnlocked,
                animTime = animTime,
                onClick = {
                    nearestEntity?.let { ent ->
                        SfxManager.playDialog()
                        activeDialogEntity = ent
                    }
                },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 18.dp, bottom = 14.dp)
            )
        }

        // ============================================================
        // 4. UPGRADED PRE-BATTLE MONSTER / BOSS / NPC DIALOG BOX (BOTTOM)
        // ============================================================
        activeDialogEntity?.let { ent ->
            val isLockedBoss = ent.kind == WorldEntityKind.BOSS_SAKAMOTO && !regionGate.isBossUnlocked
            val entReadyAt = entityCooldowns[ent.id] ?: 0L
            val entCooldownSec = ((entReadyAt - nowMillis) / 1000L).toInt().coerceAtLeast(0)
            val isClearedEntity = ent.id in completedIds
            val previewTopic = ent.assignedTopicIds.firstOrNull()?.let { NusaCatalog.topicById(it) }
            val isCombatOrQuest = ent.kind == WorldEntityKind.MONSTER_KABUT ||
                ent.kind == WorldEntityKind.NPC_QUEST ||
                ent.kind == WorldEntityKind.BOSS_SAKAMOTO

            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal))
                    .fillMaxWidth(0.94f)
                    .padding(bottom = 12.dp)
            ) {
                KairoCard(
                    containerColor = CreamCard,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("world_entity_dialog_box")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Left: Live Animated Monster / Boss / NPC Sprite Preview Frame
                        Box(
                            modifier = Modifier
                                .size(78.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    when (ent.kind) {
                                        WorldEntityKind.BOSS_SAKAMOTO -> if (isLockedBoss) Color(0xFFDDE3EA) else KairoGoldSoft
                                        WorldEntityKind.MONSTER_KABUT -> Color(0xFFFFEFE9)
                                        WorldEntityKind.NPC_QUEST -> KairoTealSoft
                                        WorldEntityKind.PLAY_BREAK -> Color(0xFFECE5F9)
                                        WorldEntityKind.PORTAL -> Color(0xFFE0F1FA)
                                    }
                                )
                                .border(2.dp, SepiaOutline, RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                drawWorldEntitySprite(
                                    entity = ent,
                                    screenCenter = Offset(size.width * 0.5f, size.height * 0.56f),
                                    baseSize = size.minDimension * 0.80f,
                                    animPhase = animTime * 3.5f,
                                    isOnCooldown = entCooldownSec > 0,
                                    isPortalUnlocked = isNextPortalUnlocked,
                                    isBossUnlocked = regionGate.isBossUnlocked
                                )
                            }
                        }

                        // Center: Name, Badges, Math Topic & Min-2-Star Requirement, Greeting
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = if (isLockedBoss) "🔒 ${ent.name}" else ent.name,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = SepiaInk,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Surface(
                                    shape = RoundedCornerShape(7.dp),
                                    color = when (ent.kind) {
                                        WorldEntityKind.BOSS_SAKAMOTO -> if (isLockedBoss) Color(0xFFDDE3EA) else KairoGoldSoft
                                        WorldEntityKind.MONSTER_KABUT -> KairoCoral.copy(alpha = 0.22f)
                                        WorldEntityKind.PORTAL -> KairoSky.copy(alpha = 0.22f)
                                        WorldEntityKind.PLAY_BREAK -> Color(0xFFECE5F9)
                                        WorldEntityKind.NPC_QUEST -> KairoTealSoft
                                    },
                                    border = BorderStroke(1.2.dp, SepiaOutline)
                                ) {
                                    Text(
                                        text = if (isLockedBoss) "Boss Bersegel" else ent.roleLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SepiaInk,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                                if (isCombatOrQuest) {
                                    Surface(
                                        shape = RoundedCornerShape(7.dp),
                                        color = when {
                                            entCooldownSec > 0 -> CreamWarm
                                            isClearedEntity -> Color(0xFFD7F2E3)
                                            else -> KairoGoldSoft
                                        },
                                        border = BorderStroke(1.2.dp, SepiaOutline)
                                    ) {
                                        Text(
                                            text = when {
                                                entCooldownSec > 0 -> "⏱ Respawn ${entCooldownSec}d"
                                                isClearedEntity -> "✓ Tuntas"
                                                else -> "⭐ Syarat Min. ★2"
                                            },
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = SepiaInk,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }

                            if (previewTopic != null && isCombatOrQuest) {
                                Text(
                                    text = "📚 Topik: ${previewTopic.title} (Kelas ${previewTopic.grade}) • 5 Soal Cerita & Teka-Teki",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = KairoTeal,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Text(
                                text = when {
                                    isLockedBoss ->
                                        "Segel ${ent.name} masih terkunci! Selesaikan Quest NPC (${regionGate.completedNpcCount}/${regionGate.totalNpcCount}) & Monster (${regionGate.completedMonsterCount}/${regionGate.totalMonsterCount}) min. ★2 dulu ya. Tersisa: ${regionGate.remainingAllNames.joinToString(", ")}."
                                    entCooldownSec > 0 ->
                                        "${ent.name} sedang memulihkan tenaga setelah pertarungan! Kamu bisa menantangnya lagi dalam ${entCooldownSec} detik untuk latihan & koin tambahan."
                                    ent.kind == WorldEntityKind.PORTAL && isNextPortalUnlocked && region.grade < 6 ->
                                        "✨ Portal Kelas ${region.grade + 1} sudah terbuka! Ayo melangkah menuju petualangan baru atau kunjungi wilayah lain."
                                    ent.kind == WorldEntityKind.PORTAL && region.grade == 6 ->
                                        "✨ Portal Nusantara menyala terang! Kamu bisa berpindah bebas ke seluruh 6 Wilayah Kelas 1–6."
                                    else -> ent.greeting
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = SepiaInk,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // Right: Dedicated Action Buttons Column (fixed width, zero overlap!)
                        Column(
                            modifier = Modifier.width(188.dp),
                            verticalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            when (ent.kind) {
                                WorldEntityKind.PORTAL -> {
                                    KairoButton(
                                        text = if (isNextPortalUnlocked || profile.unlockedMaxGrade > 1) {
                                            "🗺️ Pilih Wilayah"
                                        } else {
                                            "🔒 Cek Portal"
                                        },
                                        onClick = {
                                            activeDialogEntity = null
                                            showRegionSwitcher = true
                                        },
                                        containerColor = KairoSky,
                                        modifier = Modifier.fillMaxWidth(),
                                        testTag = "dialog_open_portal_btn"
                                    )
                                }
                                WorldEntityKind.PLAY_BREAK -> {
                                    KairoButton(
                                        text = "🐾 Pet & 🌻 Kebun",
                                        onClick = {
                                            activeDialogEntity = null
                                            onOpenPetHub()
                                        },
                                        containerColor = KairoLavender,
                                        modifier = Modifier.fillMaxWidth(),
                                        testTag = "dialog_open_playbreak_btn"
                                    )
                                    KairoButton(
                                        text = "🦋 Tangkap Kupu-Kupu",
                                        onClick = {
                                            activeDialogEntity = null
                                            onOpenPlayBreak()
                                        },
                                        containerColor = KairoTeal,
                                        modifier = Modifier.fillMaxWidth(),
                                        testTag = "dialog_open_butterfly_btn"
                                    )
                                }
                                else -> {
                                    val canFightNow = !isLockedBoss && entCooldownSec == 0
                                    KairoButton(
                                        text = when {
                                            isLockedBoss -> "🔒 Selesaikan Area"
                                            entCooldownSec > 0 -> "⏱ Tunggu ${entCooldownSec}d"
                                            ent.kind == WorldEntityKind.BOSS_SAKAMOTO -> "👑 Tantang Boss!"
                                            ent.kind == WorldEntityKind.MONSTER_KABUT -> "⚔️ Lawan Sekarang!"
                                            else -> "✨ Mulai Quest!"
                                        },
                                        enabled = canFightNow,
                                        onClick = {
                                            activeDialogEntity = null
                                            onStartEncounter(ent)
                                        },
                                        containerColor = when (ent.kind) {
                                            WorldEntityKind.BOSS_SAKAMOTO -> KairoGold
                                            WorldEntityKind.MONSTER_KABUT -> KairoCoral
                                            else -> KairoTeal
                                        },
                                        contentColor = if (ent.kind == WorldEntityKind.BOSS_SAKAMOTO) SepiaInk else Color.White,
                                        modifier = Modifier.fillMaxWidth(),
                                        testTag = "dialog_start_encounter_btn"
                                    )
                                }
                            }
                            KairoButton(
                                text = "Tutup",
                                onClick = {
                                    SfxManager.playTap()
                                    activeDialogEntity = null
                                },
                                containerColor = CreamWarm,
                                contentColor = SepiaInk,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "dialog_close_btn"
                            )
                        }
                    }
                }
            }
        }

        // ============================================================
        // 5. PAUSE OVERLAY MENU (WITH ATLAS KONDISI WILAYAH & TAMAN/KEBUN)
        // ============================================================
        if (showPauseOverlay) {
            Dialog(
                onDismissRequest = { showPauseOverlay = false },
                properties = DialogProperties(usePlatformDefaultWidth = false)
            ) {
                KairoCard(
                    containerColor = CreamCanvas,
                    modifier = Modifier.fillMaxWidth(0.66f)
                ) {
                    Text(
                        text = "⏸ MENU JEDA",
                        style = MaterialTheme.typography.headlineMedium,
                        color = SepiaInk
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        KairoButton(
                            text = "▶ Lanjutkan Bermain",
                            onClick = {
                                SfxManager.playTap()
                                showPauseOverlay = false
                            },
                            containerColor = KairoTeal,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "pause_resume_btn"
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            KairoButton(
                                text = "🗺️ Wilayah",
                                onClick = {
                                    SfxManager.playTap()
                                    showPauseOverlay = false
                                    showRegionStatusAtlas = true
                                },
                                containerColor = KairoSky,
                                modifier = Modifier.weight(1f),
                                testTag = "pause_atlas_btn"
                            )
                            KairoButton(
                                text = "🐾 Rawat Pet",
                                onClick = {
                                    SfxManager.playTap()
                                    showPauseOverlay = false
                                    onOpenPetHub()
                                },
                                containerColor = KairoLavender,
                                modifier = Modifier.weight(1f),
                                testTag = "pause_pet_btn"
                            )
                            KairoButton(
                                text = "🌻 Kebun",
                                onClick = {
                                    SfxManager.playTap()
                                    showPauseOverlay = false
                                    onOpenGardenHub()
                                },
                                containerColor = Color(0xFF4CA86B),
                                modifier = Modifier.weight(1f),
                                testTag = "pause_garden_btn"
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            KairoButton(
                                text = "💾 Simpan Progres",
                                onClick = { onSaveManual() },
                                containerColor = KairoGold,
                                contentColor = SepiaInk,
                                modifier = Modifier.weight(1f),
                                testTag = "pause_save_btn"
                            )
                            KairoButton(
                                text = "🌀 Portal Wilayah",
                                onClick = {
                                    showPauseOverlay = false
                                    showRegionSwitcher = true
                                },
                                containerColor = Color(0xFF4F98C7),
                                modifier = Modifier.weight(1f),
                                testTag = "pause_regions_btn"
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            KairoButton(
                                text = if (isMuted) "🔇 Suara: Mati" else "🔊 Suara: Aktif",
                                onClick = onToggleMute,
                                containerColor = CreamWarm,
                                contentColor = SepiaInk,
                                modifier = Modifier.weight(1f),
                                testTag = "pause_sound_btn"
                            )
                            KairoButton(
                                text = "🏠 Menu Utama",
                                onClick = {
                                    showPauseOverlay = false
                                    onReturnMainMenu()
                                },
                                containerColor = CreamWarm,
                                contentColor = SepiaInk,
                                modifier = Modifier.weight(1f),
                                testTag = "pause_main_menu_btn"
                            )
                            KairoButton(
                                text = "🚪 Keluar",
                                onClick = {
                                    showPauseOverlay = false
                                    onRequestExit()
                                },
                                containerColor = KairoCoral,
                                modifier = Modifier.weight(0.9f),
                                testTag = "pause_exit_btn"
                            )
                        }
                    }
                }
            }
        }

        // ============================================================
        // 6. READ-ONLY ALL-REGIONS STATUS ATLAS DIALOG
        // ============================================================
        if (showRegionStatusAtlas) {
            RegionStatusAtlasDialog(
                profile = profile,
                onDismiss = { showRegionStatusAtlas = false }
            )
        }

        // ============================================================
        // 7. REGION SWITCHER / PORTAL DIALOG
        // ============================================================
        if (showRegionSwitcher) {
            Dialog(
                onDismissRequest = { showRegionSwitcher = false },
                properties = DialogProperties(usePlatformDefaultWidth = false)
            ) {
                KairoCard(
                    containerColor = CreamCanvas,
                    modifier = Modifier.fillMaxWidth(0.84f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "🌀 PORTAL 6 WILAYAH NUSANTARA",
                                style = MaterialTheme.typography.headlineSmall,
                                color = SepiaInk
                            )
                            Text(
                                text = "Terbuka hingga Kelas ${profile.unlockedMaxGrade}. Kalahkan Boss Wilayah (min. ★2) untuk membuka berikutnya!",
                                style = MaterialTheme.typography.bodySmall,
                                color = SepiaMuted
                            )
                        }
                        KairoButton(
                            text = "Tutup",
                            onClick = { showRegionSwitcher = false },
                            containerColor = CreamWarm,
                            contentColor = SepiaInk
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))

                    val chunked = NusaCatalog.regions.chunked(3)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        chunked.forEach { rowRegions ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowRegions.forEach { r ->
                                    val unlocked = r.grade <= profile.unlockedMaxGrade
                                    val current = r.grade == profile.currentRegionGrade
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable {
                                                if (unlocked) {
                                                    showRegionSwitcher = false
                                                    onSwitchRegion(r.grade)
                                                } else {
                                                    SfxManager.playWrongSoft()
                                                    onSwitchRegion(r.grade)
                                                }
                                            },
                                        shape = RoundedCornerShape(12.dp),
                                        color = when {
                                            current -> KairoTealSoft
                                            unlocked -> CreamCard
                                            else -> CreamWarm.copy(alpha = 0.7f)
                                        },
                                        border = BorderStroke(if (current) 3.dp else 2.dp, if (current) KairoTeal else SepiaOutline)
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Text(
                                                text = if (unlocked) "KELAS ${r.grade}" else "🔒 KELAS ${r.grade}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (unlocked) r.biomeAccent else SepiaMuted
                                            )
                                            Text(
                                                text = r.name,
                                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.ExtraBold),
                                                color = if (unlocked) SepiaInk else SepiaMuted
                                            )
                                            Text(
                                                text = "Boss: ${r.bossName}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = SepiaMuted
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
    }
}

@Composable
private fun HudLabeledButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    cd: String,
    tag: String,
    bg: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .size(width = 50.dp, height = 50.dp)
            .testTag(tag)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = bg.copy(alpha = 0.94f),
        border = BorderStroke(2.dp, SepiaOutline),
        shadowElevation = 3.dp
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(vertical = 3.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = cd,
                tint = SepiaInk,
                modifier = Modifier.size(21.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.ExtraBold),
                color = SepiaInk,
                maxLines = 1
            )
        }
    }
}

private fun DrawScope.drawLivingBiomeOrnamentsWorld(
    region: RegionSpec,
    t: Float
) {
    when (region.grade) {
        1 -> {
            // Butterflies fluttering over the 2 northern orchard crop beds & village sparrows
            listOf(Offset(555f, 355f), Offset(1025f, 355f), Offset(430f, 620f), Offset(1130f, 600f)).forEachIndexed { i, base ->
                val bx = base.x + sin(t * 1.9f + i) * 48f
                val by = base.y + cos(t * 2.4f + i * 1.7f) * 28f
                val wing = 6.5f + sin(t * 16f + i) * 3.5f
                drawOval(KairoGoldBright, Offset(bx - wing, by - 5f), Size(wing, 10f))
                drawOval(KairoGoldBright, Offset(bx + 1f, by - 5f), Size(wing, 10f))
            }
            val birdX = ((t * 90f) % (NusaCatalog.WORLD_WIDTH + 120f)) - 60f
            val birdY = 105f + sin(t * 4f) * 14f
            drawRect(SepiaOutline, Offset(birdX, birdY), Size(16f, 9f))
            drawRect(CreamCard, Offset(birdX + 2f, birdY - 4f), Size(9f, 5f))
        }
        2 -> {
            // Warm kue steam rising from the 3 Pasar Pagi market stalls along the boulevard
            listOf(255f, 775f, 1265f).forEachIndexed { sIdx, sx ->
                for (i in 0..2) {
                    val phase = (t * 0.72f + i * 0.33f + sIdx * 0.2f) % 1f
                    drawCircle(
                        Color.White.copy(alpha = (1f - phase) * 0.62f),
                        6.5f + phase * 8.5f,
                        Offset(sx + sin(phase * 6f + sIdx) * 8f, 235f - phase * 62f)
                    )
                }
            }
        }
        3 -> {
            // Seagulls gliding across the 3 wooden piers & sea breeze foam
            for (i in 0..3) {
                val gx = ((t * 78f + i * 390f) % (NusaCatalog.WORLD_WIDTH + 100f)) - 50f
                val gy = 480f + (i % 3) * 135f + sin(t * 3.2f + i) * 14f
                drawLine(Color.White, Offset(gx - 12f, gy), Offset(gx, gy - 7f), 4.5f)
                drawLine(Color.White, Offset(gx, gy - 7f), Offset(gx + 12f, gy), 4.5f)
            }
        }
        4 -> {
            // Golden valley fireflies shimmering along the vertical Subak river & twin stone bridges
            for (i in 0..7) {
                val fx = 760f + sin(t * 1.4f + i * 1.8f) * 145f
                val fy = 160f + i * 105f + cos(t * 1.9f + i) * 26f
                val glow = 0.4f + 0.45f * sin(t * 4f + i)
                drawCircle(KairoGoldBright.copy(alpha = glow), 12f, Offset(fx, fy))
                drawCircle(Color.White.copy(alpha = glow), 5f, Offset(fx, fy))
            }
        }
        5 -> {
            // Twinkling astronomical stars orbiting around the circular Observatory ring road
            for (i in 0..9) {
                val ang = i * 0.6283f + t * 0.28f
                val radius = if (i % 2 == 0) 355f else 250f
                val sx = 800f + cos(ang) * radius
                val sy = 520f + sin(ang) * radius
                val pulse = 0.35f + 0.65f * ((sin(t * 3.8f + i * 1.3f) + 1f) * 0.5f)
                drawRect(KairoGoldBright.copy(alpha = pulse), Offset(sx - 5f, sy - 5f), Size(10f, 10f))
            }
        }
        else -> {
            // Drifting sky-citadel clouds across the chasms + crown sparkles over the 3 floating terraces
            for (i in 0..4) {
                val cx = ((t * 42f + i * 340f) % (NusaCatalog.WORLD_WIDTH + 220f)) - 110f
                val cy = 95f + (i % 3) * 390f
                drawOval(Color.White.copy(alpha = 0.42f), Offset(cx, cy), Size(140f, 40f))
            }
            listOf(Offset(245f, 455f), Offset(800f, 145f), Offset(800f, 455f), Offset(1375f, 455f)).forEachIndexed { i, p ->
                val pulse = 0.4f + 0.6f * ((sin(t * 4.2f + i) + 1f) * 0.5f)
                drawCircle(KairoGoldBright.copy(alpha = pulse), 6.5f, Offset(p.x + sin(t * 2f + i) * 24f, p.y))
            }
        }
    }
}
