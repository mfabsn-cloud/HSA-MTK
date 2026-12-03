package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SfxManager
import com.example.data.local.BossUnlockSummary
import com.example.data.local.NusaDatabase
import com.example.data.local.NusaRepository
import com.example.data.local.PetAdoptionResult
import com.example.data.local.SaveProfileEntity
import com.example.data.local.SessionLogEntity
import com.example.data.local.TopicMasteryEntity
import com.example.domain.NusaCatalog
import com.example.domain.PetCareAction
import com.example.domain.SessionEvaluation
import com.example.domain.WorldEntityKind
import com.example.domain.WorldEntitySpec
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface AppFlowScreen {
    data object Splash : AppFlowScreen
    data object MainMenu : AppFlowScreen
    data object WorldPlay : AppFlowScreen
    data class Battle(
        val entity: WorldEntitySpec,
        val topicId: String
    ) : AppFlowScreen
    data class ParentDashboard(val returnToWorld: Boolean) : AppFlowScreen
}

@OptIn(ExperimentalCoroutinesApi::class)
class NusaViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = NusaRepository(NusaDatabase.getInstance(application).nusaDao())

    val allProfiles: StateFlow<List<SaveProfileEntity>> = repository.allProfiles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _activeProfileId = MutableStateFlow<Long?>(null)

    val activeProfile: StateFlow<SaveProfileEntity?> = _activeProfileId
        .flatMapLatest { id -> if (id == null) flowOf(null) else repository.observeProfile(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val topicMasteries: StateFlow<List<TopicMasteryEntity>> = _activeProfileId
        .flatMapLatest { id -> if (id == null) flowOf(emptyList()) else repository.observeTopicMastery(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val sessionLogs: StateFlow<List<SessionLogEntity>> = _activeProfileId
        .flatMapLatest { id -> if (id == null) flowOf(emptyList()) else repository.observeSessionLogs(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _screen = MutableStateFlow<AppFlowScreen>(AppFlowScreen.Splash)
    val screen: StateFlow<AppFlowScreen> = _screen.asStateFlow()

    private val _isMuted = MutableStateFlow(false)
    val isMuted: StateFlow<Boolean> = _isMuted.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    // Cooldown map: entityId -> epochMillis when entity is ready again (45s NPC, 30s Monster)
    private val _entityCooldowns = MutableStateFlow<Map<String, Long>>(emptyMap())
    val entityCooldowns: StateFlow<Map<String, Long>> = _entityCooldowns.asStateFlow()

    // Live world position cache for instant auto-save
    var livePosX: Float = 800f
    var livePosY: Float = 540f

    fun finishSplash() {
        if (_screen.value is AppFlowScreen.Splash) {
            _screen.value = AppFlowScreen.MainMenu
        }
    }

    fun toggleMute() {
        val next = !_isMuted.value
        _isMuted.value = next
        SfxManager.isMuted = next
        if (!next) SfxManager.playTap()
    }

    fun showToast(message: String) {
        _toastMessage.value = message
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun continueMostRecentAdventure() {
        SfxManager.playTap()
        viewModelScope.launch {
            val latest = repository.getMostRecentProfile()
            if (latest != null) {
                loadProfileIntoWorld(latest)
            } else {
                showToast("Belum ada profil tersimpan. Buat profil baru dulu ya!")
            }
        }
    }

    fun loadProfileIntoWorld(profile: SaveProfileEntity) {
        SfxManager.playTap()
        _activeProfileId.value = profile.profileId
        livePosX = profile.posX
        livePosY = profile.posY
        _screen.value = AppFlowScreen.WorldPlay
    }

    fun createAndEnterProfile(name: String, startingGrade: Int) {
        SfxManager.playTap()
        viewModelScope.launch {
            val created = repository.createProfile(name, startingGrade)
            _activeProfileId.value = created.profileId
            livePosX = created.posX
            livePosY = created.posY
            _screen.value = AppFlowScreen.WorldPlay
            showToast("Selamat datang, ${created.playerName}! Kumpulkan Koin Ilmu dari Quest & Monster!")
        }
    }

    fun deleteProfile(profileId: Long) {
        SfxManager.playTap()
        viewModelScope.launch {
            repository.deleteProfile(profileId)
            if (_activeProfileId.value == profileId) {
                _activeProfileId.value = null
            }
            showToast("Profil berhasil dihapus.")
        }
    }

    fun openParentDashboard(fromWorld: Boolean) {
        SfxManager.playTap()
        viewModelScope.launch {
            if (_activeProfileId.value == null) {
                val latest = repository.getMostRecentProfile()
                if (latest != null) _activeProfileId.value = latest.profileId
            }
            _screen.value = AppFlowScreen.ParentDashboard(returnToWorld = fromWorld)
        }
    }

    fun closeParentDashboard(returnToWorld: Boolean) {
        SfxManager.playTap()
        _screen.value = if (returnToWorld && _activeProfileId.value != null) {
            AppFlowScreen.WorldPlay
        } else {
            AppFlowScreen.MainMenu
        }
    }

    fun saveProgressManual() {
        SfxManager.playTap()
        val profile = activeProfile.value ?: return
        viewModelScope.launch {
            repository.saveWorldState(profile.profileId, profile.currentRegionGrade, livePosX, livePosY)
            showToast("Progres berhasil disimpan!")
        }
    }

    fun autoSaveAndReturnToMainMenu() {
        SfxManager.playTap()
        val profile = activeProfile.value
        viewModelScope.launch {
            if (profile != null) {
                repository.saveWorldState(profile.profileId, profile.currentRegionGrade, livePosX, livePosY)
            }
            _screen.value = AppFlowScreen.MainMenu
            showToast("Progres berhasil disimpan!")
        }
    }

    fun autoSaveBeforeExit(onSaved: () -> Unit) {
        val profile = activeProfile.value
        viewModelScope.launch {
            if (profile != null) {
                repository.saveWorldState(profile.profileId, profile.currentRegionGrade, livePosX, livePosY)
            }
            onSaved()
        }
    }

    fun switchRegion(targetGrade: Int) {
        SfxManager.playTap()
        val profile = activeProfile.value ?: return
        if (targetGrade > profile.unlockedMaxGrade) {
            showToast("Kalahkan Boss Wilayah Kelas ${profile.unlockedMaxGrade} (min. ★2) dulu ya!")
            return
        }
        viewModelScope.launch {
            val region = NusaCatalog.regionForGrade(targetGrade)
            livePosX = region.spawnX
            livePosY = region.spawnY
            repository.saveWorldState(profile.profileId, targetGrade, livePosX, livePosY)
            showToast("Berpindah ke ${region.name}!")
        }
    }

    fun startEncounter(entity: WorldEntitySpec) {
        val profile = activeProfile.value
        if (entity.kind == WorldEntityKind.BOSS_SAKAMOTO && profile != null) {
            val region = NusaCatalog.regionForGrade(profile.currentRegionGrade)
            val gate = com.example.domain.RegionProgressEngine.evaluateRegionStatus(
                region = region,
                completedEntityIdsCsv = profile.completedEntityIds,
                unlockedArtifactIdsCsv = profile.unlockedArtifactIds
            )
            if (!gate.isBossUnlocked) {
                SfxManager.playWrongSoft()
                showToast("Kalahkan semua Monster (${gate.completedMonsterCount}/${gate.totalMonsterCount}) & Quest NPC (${gate.completedNpcCount}/${gate.totalNpcCount}) dulu ya!")
                return
            }
        }
        SfxManager.playDialog()
        val topicId = entity.assignedTopicIds.randomOrNull() ?: "K1_ADD_1_10"
        _screen.value = AppFlowScreen.Battle(entity = entity, topicId = topicId)
    }

    fun exitBattleToWorld() {
        SfxManager.playTap()
        _screen.value = AppFlowScreen.WorldPlay
    }

    fun completeBattle(
        entity: WorldEntitySpec,
        evaluation: SessionEvaluation,
        onFinished: (BossUnlockSummary) -> Unit
    ) {
        val profile = activeProfile.value ?: return
        val encounterType = when (entity.kind) {
            WorldEntityKind.NPC_QUEST -> "NPC"
            WorldEntityKind.MONSTER_KABUT -> "MONSTER"
            WorldEntityKind.BOSS_SAKAMOTO -> "BOSS"
            WorldEntityKind.PORTAL, WorldEntityKind.PLAY_BREAK -> "NPC"
        }
        // Set cooldown timer (45s NPC, 30s Monster) — remains repeatable after cooldown!
        val cooldownSec = when (entity.kind) {
            WorldEntityKind.NPC_QUEST -> NusaCatalog.NPC_COOLDOWN_SECONDS
            WorldEntityKind.MONSTER_KABUT -> NusaCatalog.MONSTER_COOLDOWN_SECONDS
            else -> 0
        }
        if (cooldownSec > 0) {
            val readyAt = System.currentTimeMillis() + cooldownSec * 1000L
            _entityCooldowns.value = _entityCooldowns.value + (entity.id to readyAt)
        }

        viewModelScope.launch {
            val unlock = repository.recordSessionResult(
                profileId = profile.profileId,
                evaluation = evaluation,
                encounterType = encounterType,
                posX = livePosX,
                posY = livePosY,
                entityId = entity.id
            )
            if (unlock.bossGateJustUnlocked && unlock.bossGateRegionBossName != null) {
                showToast("🔓 Segel Boss ${unlock.bossGateRegionBossName} TERBUKA! Ayo tantang sekarang!")
            }
            onFinished(unlock)
        }
    }

    fun selectOrBuyHijab(hijabId: String) {
        val profile = activeProfile.value ?: return
        viewModelScope.launch {
            val (ok, msg) = repository.selectOrBuyHijab(profile.profileId, hijabId)
            if (ok) SfxManager.playCorrect() else SfxManager.playWrongSoft()
            showToast(msg)
        }
    }

    fun selectOrBuyAccessory(accessoryId: String) {
        val profile = activeProfile.value ?: return
        viewModelScope.launch {
            val (ok, msg) = repository.selectOrBuyAccessory(profile.profileId, accessoryId)
            if (ok) SfxManager.playCorrect() else SfxManager.playWrongSoft()
            showToast(msg)
        }
    }

    fun adoptRandomPet(onResult: (PetAdoptionResult) -> Unit) {
        val profile = activeProfile.value ?: return
        viewModelScope.launch {
            val result = repository.adoptRandomPet(profile.profileId)
            if (result.success) SfxManager.playVictory() else SfxManager.playWrongSoft()
            showToast(result.message)
            onResult(result)
        }
    }

    fun equipPet(petId: String) {
        val profile = activeProfile.value ?: return
        viewModelScope.launch {
            val (ok, msg) = repository.equipPet(profile.profileId, petId)
            if (ok) SfxManager.playTap()
            showToast(msg)
        }
    }

    fun claimPlayBreakReward(activityName: String) {
        val profile = activeProfile.value ?: return
        viewModelScope.launch {
            repository.rewardPlayBreak(profile.profileId, livePosX, livePosY)
            showToast("Jeda santai ($activityName)! +6 EXP semangat ✨")
        }
    }

    fun careForPet(action: PetCareAction, onResult: (String) -> Unit = {}) {
        val profile = activeProfile.value ?: return
        viewModelScope.launch {
            val outcome = repository.careForPet(profile.profileId, action)
            when {
                !outcome.success -> SfxManager.playWrongSoft()
                outcome.evolvedToStage != null -> SfxManager.playVictory()
                else -> SfxManager.playCorrect()
            }
            showToast(outcome.message)
            onResult(outcome.message)
        }
    }

    fun interactGardenPlot(plotIndex: Int, selectedCropId: String, onMessage: (String) -> Unit = {}) {
        val profile = activeProfile.value ?: return
        viewModelScope.launch {
            val (harvested, msg) = repository.interactGardenPlot(profile.profileId, plotIndex, selectedCropId)
            if (harvested) SfxManager.playVictory() else SfxManager.playCorrect()
            if (harvested) showToast(msg)
            onMessage(msg)
        }
    }

    fun exchangeHarvestForCoins(sellAll: Boolean, onMessage: (String) -> Unit = {}) {
        val profile = activeProfile.value ?: return
        viewModelScope.launch {
            val (ok, msg) = repository.exchangeHarvestForCoins(profile.profileId, sellAll)
            if (ok) SfxManager.playVictory() else SfxManager.playWrongSoft()
            showToast(msg)
            onMessage(msg)
        }
    }

    fun exportParentReport(asJson: Boolean, onReady: (String) -> Unit) {
        val profileId = activeProfile.value?.profileId ?: allProfiles.value.firstOrNull()?.profileId ?: return
        viewModelScope.launch {
            val payload = if (asJson) {
                repository.buildParentExportJson(profileId)
            } else {
                repository.buildParentExportText(profileId)
            }
            onReady(payload)
        }
    }
}
