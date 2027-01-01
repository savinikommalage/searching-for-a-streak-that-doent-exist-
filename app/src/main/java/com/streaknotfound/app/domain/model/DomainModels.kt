package com.streaknotfound.app.domain.model

import java.time.LocalDate

enum class GoalType {
    DAILY,
    WEEKLY;

    companion object {
        fun fromString(raw: String): GoalType =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: DAILY
    }
}

enum class ItemType {
    STREAK,
    COURSE,
    DOCUMENT,
    KPI;

    companion object {
        fun fromString(raw: String): ItemType =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: STREAK
    }
}

enum class MascotId {
    MAIN,
    MACE,
    PY_GLACE,
    WEMBU
}

enum class MascotPose {
    IDLE,
    CELEBRATING,
    SLUMPED,
    HEAD,
    POINTING
}

enum class DialogueState {
    CHECK_IN,
    IDLE,
    EVENING_RISK,
    BROKEN,
    KPI_DONE,
    DOC_100,
    COURSE_FINISHED,
    WELCOME,
    EMPTY,
    WIDGET_SHORT
}

enum class IconId(val key: String, val label: String) {
    MACE("mace", "mace"),
    SPYGLASS("spyglass", "spyglass"),
    TOTEM("totem", "totem"),
    BOOK("book", "book"),
    DIAMOND("diamond", "diamond"),
    REDSTONE("redstone", "redstone"),
    PICKAXE("pickaxe", "pickaxe"),
    COMPASS("compass", "compass"),
    POTION("potion", "potion"),
    SWORD("sword", "sword");

    companion object {
        fun fromKey(key: String): IconId =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: PICKAXE
    }
}

enum class AchievementId(
    val title: String,
    val description: String,
    val xpReward: Int,
    val icon: IconId
) {
    TAKING_INVENTORY(
        title = "Taking Inventory",
        description = "logged your first check-in. inventory open.",
        xpReward = 50,
        icon = IconId.BOOK
    ),
    GETTING_WOOD(
        title = "Getting Wood",
        description = "kept a 3-day streak alive.",
        xpReward = 50,
        icon = IconId.PICKAXE
    ),
    STONE_AGE(
        title = "Stone Age",
        description = "reached a 7-day streak. upgrades unlocked.",
        xpReward = 50,
        icon = IconId.MACE
    ),
    ACQUIRE_HARDWARE(
        title = "Acquire Hardware",
        description = "reached a 14-day streak without breaking.",
        xpReward = 50,
        icon = IconId.SWORD
    ),
    DIAMONDS(
        title = "Diamonds!",
        description = "reached a 30-day streak. shiny.",
        xpReward = 50,
        icon = IconId.DIAMOND
    ),
    UNSTABLE(
        title = "Unstable",
        description = "reached a 100-day streak. genuinely unhinged.",
        xpReward = 50,
        icon = IconId.TOTEM
    ),
    FULL_HOTBAR(
        title = "Full Hotbar",
        description = "checked in all 9 hotbar slots in a single day.",
        xpReward = 50,
        icon = IconId.REDSTONE
    );

    companion object {
        fun fromName(name: String): AchievementId? =
            entries.firstOrNull { it.name == name }
    }
}

enum class WidgetVisualState {
    NOT_DONE,
    EVENING_AT_RISK,
    DONE,
    ALL_DONE
}

data class ProgressEntry(
    val date: LocalDate,
    val itemType: ItemType,
    val itemId: Long,
    val delta: Int,
    val xpDelta: Int = 0
)

data class StreakStats(
    val current: Int,
    val best: Int,
    val totalActiveDays: Int,
    val checkedInToday: Boolean,
    val lastActiveDate: LocalDate?
)

enum class HeatmapDayStatus {
    DONE,
    SAVED,
    MISSED,
    TODAY_PENDING,
    TODAY_DONE
}

data class HeatmapDay(
    val date: LocalDate,
    val status: HeatmapDayStatus
)

data class RespawnCheckResult(
    val shouldShowRespawn: Boolean,
    val previousStreakLength: Int,
    val lastActiveDate: LocalDate?
)

data class KpiItemInput(
    val points: Int,
    val weightPercent: Int,
    val isDone: Boolean
)

data class KpiSummary(
    val earnedPoints: Int,
    val totalPoints: Int,
    val doneWeight: Int,
    val totalWeight: Int,
    val weightedPercent: Int,
    val hasWeightWarning: Boolean
)

data class XpProgress(
    val level: Int,
    val xpInLevel: Int,
    val xpForNextLevel: Int,
    val filledSegments: Int,
    val totalXp: Int
)
