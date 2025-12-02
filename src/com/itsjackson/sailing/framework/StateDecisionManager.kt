package com.itsjackson.sailing.framework

import com.google.inject.Inject
import com.google.inject.Singleton
import org.rspeer.game.component.tdi.Quest
import org.rspeer.game.component.tdi.Quests

sealed class Goal(val priority: Int) {
    init {
        require(priority in 1..100)
    }

    data class TrainSailing(val p: Int = 50) : Goal(p)

    data class CompleteQuest(
        val definition: QuestDefinition,
        var stepIndex: Int = 0,
        val p: Int = 80,
    ) : Goal(priority = p)
}

@Singleton
class StateDecisionManager @Inject constructor(
    private val localBoatController: LocalBoatController,
    private val waypointBoatController: WaypointBoatController
) {
    val goals = mutableListOf<Goal>()

    fun isFirstPandemoniumQuest() = goals.firstOrNull()?.let {
        it is Goal.CompleteQuest && it.definition.quest == Quest.Members.PANDEMONIUM
    } == true

    fun shouldGenerateGoals() = goals.isEmpty()

    fun updateGoals() = generateGoals().also {
        goals.clear()
        goals.addAll(it)
    }

    fun generateGoals(): List<Goal> {
        val goals = mutableListOf<Goal>()

        goals += Goal.TrainSailing()

        if (!Quests.isComplete(Quest.Members.PANDEMONIUM)) {
            goals += Goal.CompleteQuest(
                PandemoniumQuest(localBoatController, waypointBoatController),
                p = 100
            )
        }

        return goals.sortedByDescending { it.priority }
    }
}