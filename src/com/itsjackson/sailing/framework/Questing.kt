package com.itsjackson.sailing.framework

import com.google.inject.Singleton
import com.itsjackson.script.sdk.util.GameTick
import com.itsjackson.script.sdk.util.Query.allNpcs
import org.rspeer.commons.logging.Log
import org.rspeer.game.adapter.scene.Npc
import org.rspeer.game.component.Dialog
import org.rspeer.game.component.tdi.Quest
import org.rspeer.game.component.tdi.Quests
import org.rspeer.game.coord.Coord
import org.rspeer.game.coord.collision.LocalCollision
import org.rspeer.game.movement.Movement
import kotlin.math.round

interface QuestStep {
    val name: String

    fun isComplete(): Boolean
    fun perform(): Boolean
}

interface QuestDefinition {
    val quest: Quest
    val phases: List<QuestPhase>
}

class QuestPhase(
    val name: String,
    val steps: List<QuestStep>
) {
    var currentStepIndex = 0
        private set

    val complete: Boolean get() = currentStepIndex >= steps.size

    fun getCurrentStep(): QuestStep? = if (!complete) {
        steps[currentStepIndex]
    } else {
        null
    }

    fun advanceStep() {
        if (!complete) {
            currentStepIndex++
        }
    }
}

class MoveToCoord(
    override val name: String = "Move To Coord",
    val distanceThreshold: Int = 10,
    val webWalk: Boolean = true,
    val coord: Coord,
) : QuestStep {
    override fun isComplete() = coord.distance() < distanceThreshold && LocalCollision.isWalkable(coord)

    override fun perform() = if (webWalk) {
        Movement.walkTo(coord)
    } else {
        Movement.walkTowards(coord)
        true
    }
}

class ContinueChatScreen(
    override val name: String = "Continue Chat Screen",
    private val stableGoneTicks: Int = 5,
    private val isCompleteFunc: () -> Boolean = { true }
) : QuestStep {
    private var appearedTick = -1
    private var goneCounter = 0

    override fun isComplete(): Boolean {
        if (appearedTick == -1) {
            return false
        }

        val canContinue = Dialog.canContinue()
        if (!canContinue) {
            goneCounter++
        } else {
            goneCounter = 0
        }

        return goneCounter >= stableGoneTicks && isCompleteFunc.invoke()
    }

    override fun perform(): Boolean {
        val canContinue = Dialog.canContinue()
        if (canContinue && appearedTick == -1) {
            appearedTick = GameTick.now()
        }
        if (!canContinue) {
            return false
        }

        goneCounter = 0
        return Dialog.processContinue()
    }
}

class TalkToNpc(
    override val name: String = "Talk To Npc",
    val dialogOptions: Array<String> = arrayOf("Yes"),
    val npc: String = "",
    val npcProvider: (() -> Npc?)? = null,
    val satisfiedFunc: () -> Boolean = { true }
) : QuestStep {
    private val talk = "Talk-to"
    private var clickedNpcTick = -1
    private var chatStartedTick = -1

    override fun isComplete(): Boolean {
        return chatStartedTick != -1
                && !Dialog.isProcessing()
                && !Dialog.isViewingChatOptions()
                && !Dialog.canContinue()
                && satisfiedFunc.invoke()
    }

    override fun perform(): Boolean {
        if (clickedNpcTick != -1 && (Dialog.isViewingChatOptions() || Dialog.canContinue())) {
            if (chatStartedTick == -1) {
                chatStartedTick = GameTick.now()
            }
            return Dialog.process(*dialogOptions)
        }

        if (clickedNpcTick != -1 && GameTick.now() - clickedNpcTick < 8) {
            return false
        }

        val npc = if (npcProvider != null) {
            npcProvider.invoke()
        } else {
            allNpcs {
                names(npc)
                actions(talk)
            }.firstOrNull()
        } ?: return false

        if (!npc.interact(talk)) {
            return false
        }

        clickedNpcTick = GameTick.now()

        return true
    }
}

@Singleton
class QuestDefinitionManager(
    var definition: QuestDefinition? = null
) {
    private var currentPhaseIndex = 0
    private var stepTracker = 0

    private val currentPhase: QuestPhase? get() = definition?.phases?.getOrNull(currentPhaseIndex)

    private val totalPhases: Int get() = definition?.phases?.size ?: 0

    val totalSteps: Int get() = definition?.phases?.sumOf {
        it.steps.size
    } ?: 0

    val percentComplete: Double get() {
        val n = totalSteps
        if (n == 0) return 0.0
        val raw = (stepTracker.toDouble() / n.toDouble()) * 100.0
        return round(raw * 100) / 100
    }

    fun allPhasesCompleted() = definition != null && currentPhaseIndex >= totalPhases

    fun questCompleted() = definition != null && Quests.isComplete(definition!!.quest)

    fun resetState() {
        currentPhaseIndex = 0
        stepTracker = 0
        definition = null
    }

    fun process(): Boolean {
        if (allPhasesCompleted()) {
            return true
        }

        val phase = currentPhase ?: return false
        val step = phase.getCurrentStep() ?: return false
        if (step.isComplete()) {
            phase.advanceStep()
            ++stepTracker
            Log.info("Completed step($stepTracker / $totalSteps) -> name=${step.name} -> percentComplete=$percentComplete")
            if (phase.complete) {
                ++currentPhaseIndex
                Log.info("Phase completed($currentPhaseIndex / $totalPhases) -> ${phase.name}")
            }
            return false
        }

        step.perform()
        return false
    }
}