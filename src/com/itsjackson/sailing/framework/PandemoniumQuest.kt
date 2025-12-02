package com.itsjackson.sailing.framework

import com.itsjackson.script.sdk.util.Backpack
import com.itsjackson.script.sdk.util.Equipment
import com.itsjackson.script.sdk.util.Query.allInterfaces
import com.itsjackson.script.sdk.util.Query.firstNpc
import com.itsjackson.script.sdk.util.Query.firstObj
import org.rspeer.commons.logging.Log
import org.rspeer.game.Cutscene
import org.rspeer.game.adapter.scene.Npc
import org.rspeer.game.component.Dialog
import org.rspeer.game.component.tdi.Quest
import org.rspeer.game.coord.Coord

class PandemoniumQuest(
    localBoatController: LocalBoatController,
    waypointBoatController: WaypointBoatController,
    override val quest: Quest.Members = Quest.Members.PANDEMONIUM,
) : QuestDefinition {
    private val meetWillAndAnnePhase = QuestPhase(
        name = "Meet Will & Anne",
        steps = listOf(
            MoveToCoord(
                name = "Move To Will & Anne",
                distanceThreshold = 10,
                webWalk = true,
                coord = Coord.from(3025, 3208, 0)
            ),
            TalkToNpc(
                name = "Talk To Anne",
                dialogOptions = arrayOf("Yes", "I guess I'm ready...", "I guess so..."),
                npc = "Anne"
            ),
            AboardWillAndAnnesBoat(),
        )
    )

    private val sailToShipWreckPhase = QuestPhase(
        name = "Sail To Ship Wreck",
        steps = listOf(
            TalkToNpc(
                name = "Talk To Will",
                dialogOptions = arrayOf("Yes", "Okay, I'll get to it."),
                npcProvider = {
                    SailingBoatEntities.getNpcs().firstOrNull {
                        it.name.contains("Will")
                    }
                }
            ),
            NavigateHelm(localBoatController),
            SailToLocationDestination(
                name = "Sail To Wreck Waypoint",
                destination = Coord.from(3022, 3110),
                localBoatController = localBoatController
            ),
            SailToLocationDestination(
                name = "Sail To Wreck",
                destination = Coord.from(3020, 3044),
                localBoatController = localBoatController
            ),
            StopNavigatingHelm(localBoatController),
        )
    )

    private val swimToPandemoniumPhase = QuestPhase(
        name = "Swim To Pandemonium",
        steps = listOf(
            TalkToNpc(
                name = "Talk To Will",
                dialogOptions = arrayOf("Yes"),
                npcProvider = {
                    SailingBoatEntities.getNpcs().firstOrNull {
                        it.name.contains("Will")
                    }
                }
            ),
            DeploySalvagingHook(localBoatController),
            ContinueChatScreen {
                !Cutscene.isPresent()
            },
        )
    )

    private val meetSteveAndRibsPhase = QuestPhase(
        name = "Meet Steve & Ribs",
        steps = listOf(
            talkToSteveBeanie(),
            TalkToNpc(
                name = "Talk To Ribs",
                dialogOptions = arrayOf(
                    "Now's not really the time for tales."
                ),
                npcProvider = {
                    firstNpc {
                        names("Ribs")
                    }
                }
            ),
            talkToSteveBeanie(
                dialogOptions = arrayOf(
                    "About Will and Anne...",
                    "Do you have any idea where Will and Anne might have gone?"
                )
            )
        )
    )

    private val travelToShipYardsPhase = QuestPhase(
        name = "Travel To Ship Yards",
        steps = listOf(
            moveToJuniorJim(),
            talkToJuniorJim(),
        )
    )

    private val obtainSawAndHammerPhase = QuestPhase(
        name = "Obtain Saw & Hammer",
        listOf(
            TakeFromCrateOfSaws(),
            TakeFromCrateOfHammers()
        )
    )

    private val buildCargoHoldPhase = QuestPhase(
        name = "Build Cargo Hold",
        steps = listOf(
            BoardGangplank(localBoatController),
            BuildFacilityHotspot(localBoatController),
            DisembarkGangplank(localBoatController)
        )
    )

    private val obtainCaptainsLogPhase = QuestPhase(
        name = "Obtain Captain's Log",
        steps = listOf(
            talkToJuniorJim(),
            talkToJuniorJim { Backpack.contains("Captain's log") },
        )
    )

    private val sailToPortSarimPhase = QuestPhase(
        name = "Sail To Port Sarim",
        steps = listOf(
            BoardGangplank(localBoatController),
            SailToPortDestination(
                name = "Sail To Port Sarim",
                destination = PortLocation.PORT_SARIM.navigationLocation,
                pathToDestination = PortPaths.PORT_SARIM_PANDEMONIUM.fullPath.asReversed(),
                waypointBoatController = waypointBoatController
            ),
            DisembarkGangplank(localBoatController),
        )
    )

    private val takeCargoPhase = QuestPhase(
        name = "Take Cargo",
        steps = listOf(
            MoveToCoord(
                name = "Move To Ledger Table",
                distanceThreshold = 5,
                webWalk = false,
                coord = Coord.from(3029, 3194)
            ),
            TakeCargo(),
        )
    )

    private val sailToPandemoniumPhase = QuestPhase(
        name = "Sail To Pandemonium",
        listOf(
            MoveToCoord(
                name = "Move To Port Sarim Gangplank",
                distanceThreshold = 5,
                webWalk = false,
                coord = Coord.from(3049, 3193)
            ),
            BoardGangplank(localBoatController),
            DepositBasicCargoHold(),
            SailToPortDestination(
                name = "Sail To Pandemonium",
                destination = PortLocation.PANDEMONIUM.navigationLocation,
                pathToDestination = PortPaths.PORT_SARIM_PANDEMONIUM.fullPath,
                waypointBoatController = waypointBoatController
            ),
        )
    )

    private val withdrawCargoAndDisembarkPhase = QuestPhase(
        name = "Withdraw Cargo & Disembark",
        listOf(
            OpenBasicCargoHold(),
            WithdrawCrateOfShipParts(),
            CloseBasicCargoHold(),
            DisembarkGangplank(localBoatController),
        )
    )

    private val depositCargoPhase = QuestPhase(
        name = "Deposit Cargo",
        steps = listOf(
            MoveToCoord(
                name = "Move To Ledger Table",
                distanceThreshold = 5,
                webWalk = false,
                coord = Coord.from(3060, 2985)
            ),
            DepositCargo(),
            TalkToNpc(
                name = "Talk To Port Master",
                npc = "Port master"
            ),
        )
    )

    private val handInQuestPhase = QuestPhase(
        name = "Hand In Quest",
        steps = listOf(
            moveToJuniorJim(),
            talkToJuniorJim(),
            MoveToCoord(
                name = "Move To Steve Beanie",
                coord = Coord.from(3050, 2968),
                webWalk = false,
                distanceThreshold = 5
            ),
            talkToSteveBeanie {
                allInterfaces {
                    texts { it.contains("old grog departs.", ignoreCase = true) }
                    visible(true)
                }.any()
            },
            QuestCompletion("You successfully completed the quest: ${quest.name}")
        )
    )

    override val phases: List<QuestPhase> = listOf(
        meetWillAndAnnePhase,
        sailToShipWreckPhase,
        swimToPandemoniumPhase,

        meetSteveAndRibsPhase,
        travelToShipYardsPhase,
        obtainSawAndHammerPhase,
        buildCargoHoldPhase,
        obtainCaptainsLogPhase,

        sailToPortSarimPhase,
        takeCargoPhase,
        sailToPandemoniumPhase,
        withdrawCargoAndDisembarkPhase,
        depositCargoPhase,
        handInQuestPhase,
    )
}

internal fun PandemoniumQuest.moveToJuniorJim() = MoveToCoord(
    name = "Move To Junior Jim",
    distanceThreshold = 5,
    webWalk = false,
    coord = Coord.from(3058, 2979)
)

internal fun PandemoniumQuest.talkToJuniorJim(
    npcProvider: (() -> Npc?)? = { null },
    satisfiedFunc: () -> Boolean = { true }
) = TalkToNpc(
    name = "Talk To Junior Jim",
    npcProvider = {
        firstNpc {
            names("Junior Jim")
        }
    },
    satisfiedFunc = satisfiedFunc
)

internal fun PandemoniumQuest.talkToSteveBeanie(
    dialogOptions: Array<String> = arrayOf("Yes"),
    satisfiedFunc: () -> Boolean = { true }
) = TalkToNpc(
    name = "Talk To Steve Beanie",
    dialogOptions = dialogOptions,
    npcProvider = {
        firstNpc {
            nameContains("Steve Beanie")
        }
    },
    satisfiedFunc = satisfiedFunc
)

internal class AboardWillAndAnnesBoat : QuestStep {
    override val name: String = "Aboard Will & Anne's Boat"

    override fun isComplete() = SailingOptions.isSailingTabOpen()

    override fun perform(): Boolean {
        if (!SailingOptions.isSailingTabActive()) {
            return SailingOptions.clickViewSailingOptions()
        }
        return SailingOptions.openSailingTab()
    }
}

internal class NavigateHelm(
    private val boatController: LocalBoatController
) : QuestStep {
    override val name: String = "Navigate Helm"

    override fun isComplete() = boatController.boat.isNavigatingHelm()
    override fun perform() = boatController.boat.navigateHelm()
}

internal class StopNavigatingHelm(
    private val boatController: LocalBoatController
) : QuestStep {
    override val name: String = "Stop Navigating Helm"

    override fun isComplete() = !boatController.boat.isNavigatingHelm()
    override fun perform() = boatController.boat.stopNavigatingHelm()
}

internal class DeploySalvagingHook(
    private val boatController: LocalBoatController
) : QuestStep {
    override val name: String = "Deploy Salvaging Hook"

    override fun isComplete() = Cutscene.isPresent() && Dialog.canContinue()
    override fun perform() = boatController.boat.deploySalvagingHook()
}

internal class TakeFromCrateOfSaws : QuestStep {
    override val name: String = "Take From Crate Of Saws"

    override fun isComplete() = Backpack.contains("Saw")

    override fun perform(): Boolean {
        val crateOfSaws = firstObj {
            names("Crate of saws")
            actions("Take-from")
        } ?: return false

        return crateOfSaws.interact("Take-from")
    }
}

internal class TakeFromCrateOfHammers : QuestStep {
    override val name: String = "Take From Crate Of Hammers"

    override fun isComplete() = Backpack.contains("Hammer")

    override fun perform(): Boolean {
        val crateOfHammers = firstObj {
            names("Crate of hammers")
            actions("Take-from")
        } ?: return false

        return crateOfHammers.interact("Take-from")
    }
}

internal class BoardGangplank(
    private val boatController: LocalBoatController
) : QuestStep {
    override val name: String = "Board Gangplank"

    override fun isComplete() = boatController.boat.isOnBoat()

    override fun perform(): Boolean {
        val gangplank = firstObj {
            names("Gangplank")
            actions("Board")
        } ?: return false

        return gangplank.interact("Board")
    }
}

internal class DisembarkGangplank(
    private val boatController: LocalBoatController
) : QuestStep {
    override val name: String = "Disembark Gangplank"

    override fun isComplete() = !boatController.boat.isOnBoat()

    override fun perform(): Boolean {
        val gangplank = firstObj {
            names("Gangplank")
            actions("Disembark")
        } ?: return false

        return gangplank.interact("Disembark")
    }
}

internal class BuildFacilityHotspot(
    private val boatController: LocalBoatController
) : QuestStep {
    override val name: String = "BuildFacilityHotspot"
    private var clicked = false

    override fun isComplete() = clicked && !SailingBoatCustomization.isOpenAndVisible()

    override fun perform() = when {
        !SailingBoatCustomization.isOpenAndVisible() -> {
            boatController.boat.buildFacilityHotspot()
        }

        !SailingBoatCustomization.isViewingAllOptions() -> {
            SailingBoatCustomization.clickViewAllOptions()
        }

        else -> {
            clicked = SailingBoatCustomization.clickBuildCargoHold()
            clicked
        }
    }
}

internal class TakeCargo : QuestStep {
    override val name: String = "Take Cargo"

    override fun isComplete() = Equipment.contains("Crate of ship parts")

    override fun perform(): Boolean {
        val table = firstObj {
            names("Ledger table")
            actions("Take-cargo")
        } ?: return false

        return table.interact("Take-cargo")
    }
}

internal class DepositCargo : QuestStep {
    override val name: String = "Deposit Cargo"

    override fun isComplete() = !Equipment.contains("Crate of ship parts")

    override fun perform(): Boolean {
        val table = firstObj {
            names("Ledger table")
            actions("Deposit-cargo")
        } ?: return false

        return table.interact("Deposit-cargo")
    }
}

internal class DepositBasicCargoHold : QuestStep {
    override val name: String = "Deposit Basic Cargo Hold"

    override fun isComplete() = !Equipment.contains("Crate of ship parts")

    override fun perform(): Boolean {
        val cargoHold = SailingBoatEntities.getSceneObjects().firstOrNull {
            it.name == "Basic cargo hold" && it.actions.contains("Quick-deposit")
        } ?: return false

        return cargoHold.interact("Quick-deposit")
    }
}

internal class WithdrawCrateOfShipParts : QuestStep {
    override val name: String = "Withdraw Crate Of Ship Parts"

    override fun isComplete() = Equipment.contains("Crate of ship parts")

    override fun perform() = allInterfaces {
        groups(943)
        actions("Withdraw")
        visible(true)
    }.all {
        it.interact("Withdraw")
    }
}

internal class OpenBasicCargoHold : QuestStep {
    override val name: String = "Open Basic Cargo Hold"

    override fun isComplete() = allInterfaces {
        groups(943)
        visible(true)
    }.any()

    override fun perform() = SailingBoatEntities.getSceneObjects().firstOrNull {
        it.name.contains("basic cargo hold", ignoreCase = true)
                && it.actions.contains("Open")
    }?.interact("Open") ?: false
}

internal class CloseBasicCargoHold : QuestStep {
    override val name: String = "Close Basic Cargo Hold"

    override fun isComplete() = allInterfaces {
        groups(943)
        visible(true)
    }.none()

    override fun perform() = allInterfaces {
        actions("Close")
        visible(true)
    }.all {
        it.interact("Close")
    }
}

internal class QuestCompletion(
    private val message: String
) : QuestStep {
    private var completed = false

    override val name: String = "Quest Completion"

    override fun isComplete(): Boolean = completed

    override fun perform(): Boolean {
        if (!completed) {
            val completeInterface = allInterfaces {
                texts { it.contains("you have completed", ignoreCase = true) }
                visible(true)
            }.any()
            if (completeInterface) {
                completed = true
                Log.info(message)
                return true
            }
            if (Dialog.canContinue()) {
                Dialog.canContinue()
            }
        }
        return false
    }
}

internal class SailToPortDestination(
    override val name: String,
    private val destination: Coord,
    private val pathToDestination: List<Coord>,
    private val waypointBoatController: WaypointBoatController
) : QuestStep {
    private var initialized = false

    override fun isComplete() = initialized && waypointBoatController.isTravelComplete()

    override fun perform(): Boolean {
        if (!initialized) {
            waypointBoatController.assignDestination(destination, pathToDestination)
            initialized = true
        }
        waypointBoatController.tick()
        return true
    }
}

internal class SailToLocationDestination(
    override val name: String,
    private val destination: Coord,
    private val localBoatController: LocalBoatController
) : QuestStep {
    private var status: FStatus = FStatus.RUNNING
    private var initialized = false

    override fun isComplete() = initialized && status == FStatus.SUCCESS

    override fun perform(): Boolean {
        if (!initialized) {
            localBoatController.assignDestination(destination)
            initialized = true
        }
        status = localBoatController.tick()
        return status == FStatus.SUCCESS
    }
}