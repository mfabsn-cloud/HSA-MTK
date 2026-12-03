package com.example.domain

/**
 * Pure-domain summary of Boss Unlock Gate & exploration completion for one Nusantara region.
 * Rule: To challenge the Region Boss, player must complete ALL NPC quests (2/2)
 * and defeat ALL Monsters (3/3) in that region with at least 2 stars each.
 */
data class RegionBossGateStatus(
    val grade: Int,
    val regionName: String,
    val bossName: String,
    val npcEntities: List<WorldEntitySpec>,
    val monsterEntities: List<WorldEntitySpec>,
    val bossEntity: WorldEntitySpec?,
    val completedNpcIds: Set<String>,
    val completedMonsterIds: Set<String>,
    val isBossDefeated: Boolean
) {
    val completedNpcCount: Int get() = completedNpcIds.size
    val totalNpcCount: Int get() = npcEntities.size
    val completedMonsterCount: Int get() = completedMonsterIds.size
    val totalMonsterCount: Int get() = monsterEntities.size

    val isBossUnlocked: Boolean
        get() = (completedNpcCount >= totalNpcCount && completedMonsterCount >= totalMonsterCount) || isBossDefeated

    val remainingNpcNames: List<String>
        get() = npcEntities.filter { it.id !in completedNpcIds }.map { it.name }

    val remainingMonsterNames: List<String>
        get() = monsterEntities.filter { it.id !in completedMonsterIds }.map { it.name }

    val remainingAllNames: List<String>
        get() = remainingNpcNames + remainingMonsterNames
}

object RegionProgressEngine {
    const val MIN_STARS_FOR_COMPLETION = 2

    fun parseCompletedIds(csv: String): Set<String> =
        csv.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()

    fun evaluateRegionStatus(
        region: RegionSpec,
        completedEntityIdsCsv: String,
        unlockedArtifactIdsCsv: String = ""
    ): RegionBossGateStatus {
        val completed = parseCompletedIds(completedEntityIdsCsv)
        val unlockedArtifacts = parseCompletedIds(unlockedArtifactIdsCsv)
        val npcs = region.entities.filter { it.kind == WorldEntityKind.NPC_QUEST }
        val monsters = region.entities.filter { it.kind == WorldEntityKind.MONSTER_KABUT }
        val boss = region.entities.firstOrNull { it.kind == WorldEntityKind.BOSS_SAKAMOTO }

        val doneNpcs = npcs.map { it.id }.filter { it in completed }.toSet()
        val doneMonsters = monsters.map { it.id }.filter { it in completed }.toSet()
        val bossDone = (boss != null && boss.id in completed) || (region.artifact.id in unlockedArtifacts)

        return RegionBossGateStatus(
            grade = region.grade,
            regionName = region.name,
            bossName = region.bossName,
            npcEntities = npcs,
            monsterEntities = monsters,
            bossEntity = boss,
            completedNpcIds = doneNpcs,
            completedMonsterIds = doneMonsters,
            isBossDefeated = bossDone
        )
    }

    /**
     * Computes a child-friendly 8-way compass indicator in Indonesian from the player's
     * current coordinates toward a target landmark (Boss, Portal, or unfinished entity).
     */
    fun compassDirectionFrom(fromX: Float, fromY: Float, toX: Float, toY: Float): String {
        val dx = toX - fromX
        val dy = toY - fromY
        if (dx * dx + dy * dy < 95f * 95f) return "📍 Di Dekatmu"
        val deg = Math.toDegrees(kotlin.math.atan2(dy.toDouble(), dx.toDouble()))
        return when {
            deg >= -22.5 && deg < 22.5 -> "→ Timur"
            deg >= 22.5 && deg < 67.5 -> "↘ Tenggara"
            deg >= 67.5 && deg < 112.5 -> "↓ Selatan"
            deg >= 112.5 && deg < 157.5 -> "↙ Barat Daya"
            deg >= 157.5 || deg < -157.5 -> "← Barat"
            deg >= -157.5 && deg < -112.5 -> "↖ Barat Laut"
            deg >= -112.5 && deg < -67.5 -> "↑ Utara"
            else -> "↗ Timur Laut"
        }
    }
}
