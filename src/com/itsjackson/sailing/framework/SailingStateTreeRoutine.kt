package com.itsjackson.sailing.framework

import com.google.inject.Inject
import com.google.inject.Singleton
import com.itsjackson.script.sdk.framework.LogicalOperation
import com.itsjackson.script.sdk.framework.StateBuilder
import com.itsjackson.script.sdk.framework.StateTree
import com.itsjackson.script.sdk.framework.StateTreeRoutineTask
import com.itsjackson.script.sdk.framework.getIntNotNull
import com.itsjackson.script.sdk.framework.stateTree
import com.itsjackson.script.sdk.util.LocalPlayer
import org.rspeer.game.script.TaskDescriptor

private const val LAST_GOAL_SIZE = "lastGoalSize"

@Singleton
@TaskDescriptor(name = "SailingStateTreeRoutine")
class SailingStateTreeRoutine @Inject constructor(
    contextProvider: SailingContextProvider,
    serviceProvider: SailingServiceProvider,
    configProvider: SailingConfigurationProvider
) : StateTreeRoutineTask<SailingContextProvider, SailingServiceProvider, SailingConfigurationProvider>(
    contextProvider,
    serviceProvider,
    configProvider
) {
    val questManager get() = serviceProvider.questDefinitionManager
    val stateDecisionManager get() = serviceProvider.stateDecisionManager
    val boatController get() = serviceProvider.localBoatController
    val goals get() = stateDecisionManager.goals

    override fun initialize() {
        running = true
    }

    override fun buildTree(): StateTree<SailingContextProvider, SailingServiceProvider, SailingConfigurationProvider> =
        stateTree {
            context(contextProvider, serviceProvider, configProvider)

            parameters {
                put(LAST_GOAL_SIZE, 0)
            }

            root {
                // TODO: If no goals then end routine? (TaskDescriptor)
                //testHarnessState()
                generateGoalsState()
                pandemoniumQuestState()
            }
        }

    fun StateBuilder<SailingContextProvider, SailingServiceProvider, SailingConfigurationProvider>.testHarnessState() =
        state("TestHarness") {
            enter {
                true
            }

            transition {
                false
            }

            onEnter {

            }

            task {
                name("")

                action {
                    null
                }
            }
        }

    fun StateBuilder<SailingContextProvider, SailingServiceProvider, SailingConfigurationProvider>.generateGoalsState() =
        state("GenerateGoals") {
            enter {
                stateDecisionManager.shouldGenerateGoals()
            }

            transition {
                !stateDecisionManager.shouldGenerateGoals()
            }

            task {
                name("Updating Goals")

                action {
                    if (!LocalPlayer.loggedIn) {
                        return@action false
                    }
                    stateDecisionManager.updateGoals()
                    true
                }
            }
        }

    fun StateBuilder<SailingContextProvider, SailingServiceProvider, SailingConfigurationProvider>.pandemoniumQuestState() =
        state("PandemoniumQuest") {
            enter {
                stateDecisionManager.isFirstPandemoniumQuest()
            }

            onEnter {
                it.parameters[LAST_GOAL_SIZE] = goals.size
                questManager.resetState()
                questManager.definition = goals.firstOrNull()?.let { g ->
                    (g as Goal.CompleteQuest).definition
                }
            }

            transitionWhen {
                op(LogicalOperation.AND)

                condition {
                    questManager.allPhasesCompleted()
                }
                condition {
                    questManager.questCompleted()
                }
                condition {
                    goals.size < it.parameters.getIntNotNull(LAST_GOAL_SIZE)
                }
            }

            task {
                name("Processing Quest")

                satisfied {
                    questManager.allPhasesCompleted()
                }

                action {
                    if (questManager.process()) {
                        goals.removeFirst()
                        return@action true
                    }
                    null
                }
            }
        }
}