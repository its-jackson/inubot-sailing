package com.itsjackson.sailing.framework

import com.google.inject.Inject
import com.google.inject.Singleton
import org.rspeer.game.coord.Coord

internal const val IDLE = "Idle"
internal const val NAVIGATE_HELM = "NavigateHelm"
internal const val ALIGN_DIRECTION = "AlignDirection"
internal const val SET_SAILS = "SetSails"
internal const val SAILING = "Sailing"
internal const val NEAR_DESTINATION = "NearDestination"
internal const val AVOID_COLLISION = "AvoidCollision"
internal const val UNSTUCK = "Unstuck"
internal const val DOCKING = "Docking"
internal const val REVERSING = "Reversing"

internal data class BoatContext(
    var destination: Coord? = null,
    var lastStuck: Coord? = null,
    var lastCoord: Coord? = null,
    var tries: Int = 0,
    var lastKnownHeading: Int = 0,
    var ticksWithoutMovement: Int = 0,
    var isWaypoint: Boolean = false,
    var reachedEdge: Boolean = false
)

internal class IdleState(
    private val boat: SailingBoat
) : FState<BoatContext> {
    override val name = IDLE

    override fun tick(context: BoatContext): FResult {
        if (boat.isReversing()) {
            boat.stop()
            return FResult(FStatus.FAILURE, FTransition.Stay)
        }
        if (context.destination == null) {
            return FResult(FStatus.FAILURE, FTransition.Stay)
        }
        return FResult(FStatus.RUNNING, FTransition.To(NAVIGATE_HELM))
    }
}

internal class NavigateHelmState(
    private val boat: SailingBoat
) : FState<BoatContext> {
    override val name: String = NAVIGATE_HELM

    override fun tick(context: BoatContext): FResult {
        if (!boat.isNavigatingHelm()) {
            boat.navigateHelm()
            return FResult(FStatus.RUNNING, FTransition.Stay)
        }
        return FResult(FStatus.RUNNING, FTransition.To(ALIGN_DIRECTION))
    }
}

internal class AlignDirectionState(
    private val boat: SailingBoat,
    private val pathFinder: SailingCollision
) : FState<BoatContext> {
    override val name: String = ALIGN_DIRECTION

    override fun tick(context: BoatContext): FResult {
        val dest = context.destination ?: return FResult(FStatus.FAILURE, FTransition.Stay)
        val desired = pathFinder.awareDirectionToward(boat, dest)

        return if (boat.heading == desired) {
            context.tries = 0
            context.lastStuck = null
            FResult(FStatus.RUNNING, FTransition.To(SET_SAILS))
        } else {
            if (context.tries >= 10) {
                context.tries = 0
                context.lastStuck = boat.coord
                return FResult(FStatus.FAILURE, FTransition.To(REVERSING))
            }
            context.tries++
            boat.turn(desired)
            FResult(FStatus.RUNNING, FTransition.Stay)
        }
    }
}

internal class SetSailsState(
    private val boat: SailingBoat,
) : FState<BoatContext> {
    override val name: String = SET_SAILS

    override fun tick(context: BoatContext): FResult {
        if (!boat.isSailing()) {
            boat.setSails()
            return FResult(FStatus.RUNNING, FTransition.Stay)
        }
        return FResult(FStatus.RUNNING, FTransition.To(SAILING))
    }
}

internal class SailingState(
    private val boat: SailingBoat,
    private val pathFinder: SailingCollision
) : FState<BoatContext> {
    override val name: String = SAILING

    override fun tick(context: BoatContext): FResult {
        val dest = context.destination
            ?: return FResult(FStatus.FAILURE, FTransition.Stay)

        when {
            boat.isNear(dest) -> {
                return FResult(FStatus.RUNNING, FTransition.To(NEAR_DESTINATION))
            }
            pathFinder.willCollideAhead(boat, boat.headingDirection16) -> {
                return FResult(FStatus.RUNNING, FTransition.To(AVOID_COLLISION))
            }
            else -> {
                val current = boat.coord
                val lastCoord = context.lastCoord

                if (lastCoord == null || current != lastCoord) {
                    context.ticksWithoutMovement = 0
                    context.lastCoord = current
                } else {
                    context.ticksWithoutMovement++
                }

                if (context.ticksWithoutMovement >= 5) {
                    return FResult(FStatus.RUNNING, FTransition.To(UNSTUCK))
                }

                val desired = pathFinder.awareDirectionToward(boat, dest)
                when {
                    desired != boat.heading -> {
                        boat.turn(desired)
                    }
                    boat.canTrimSails() -> {
                        boat.trimSails()
                    }
                    boat.canRaiseSpeed() -> {
                        boat.raiseSpeed()
                    }
                }
            }
        }
        return FResult(FStatus.RUNNING, FTransition.Stay)
    }
}

internal class NearDestinationState(
    private val boat: SailingBoat,
) : FState<BoatContext> {
    override val name: String = NEAR_DESTINATION

    override fun tick(context: BoatContext) = if (context.isWaypoint) {
        context.destination = null
        context.isWaypoint = false
        FResult(FStatus.RUNNING, FTransition.To(IDLE))
    } else {
        boat.stopNavigatingHelm()
        context.destination = null
        FResult(FStatus.SUCCESS, FTransition.To(IDLE))
    }
}

internal class AvoidCollisionState(
    private val boat: SailingBoat,
    private val pathFinder: SailingCollision
) : FState<BoatContext> {
    override val name: String = AVOID_COLLISION

    override fun tick(context: BoatContext): FResult {
        val safe = pathFinder.fullAngleSweepDirection(boat, boat.headingDirection16)
        if (safe == null) {
            context.lastStuck = boat.coord
            return FResult(FStatus.RUNNING, FTransition.To(REVERSING))
        }
        if (safe != boat.heading) {
            boat.turn(safe)
            return FResult(FStatus.RUNNING, FTransition.Stay)
        }
        return FResult(FStatus.RUNNING, FTransition.To(SET_SAILS))
    }
}

//internal class DockingState(
//    private val boat: SailingBoat
//) : FState<BoatContext> {
//    override val name: String = DOCKING
//
//    override fun tick(context: BoatContext): FResult {
//        val dest = context.destination ?: return FResult(FStatus.FAILURE, FTransition.Stay)
//
//        if (!boat.isNear(dest, 1)) {
//            return FResult(FStatus.RUNNING, FTransition.Stay)
//        }
//
//        boat.stopNavigatingHelm()
//        context.destination = null
//        return FResult(FStatus.SUCCESS, FTransition.To(IDLE))
//    }
//}

internal class ReversingState(
    private val boat: SailingBoat
) : FState<BoatContext> {
    override val name: String = REVERSING

    override fun tick(context: BoatContext): FResult {
        val lastStuck = context.lastStuck ?: return FResult(
            FStatus.FAILURE, FTransition.To(ALIGN_DIRECTION)
        )

        if (context.tries >= 10) {
            context.tries = 0
            return FResult(FStatus.FAILURE, FTransition.To(ALIGN_DIRECTION))
        }
        if (!boat.moving) { // TODO: Check ray traced tail coords while reversing
            context.tries++
        }

        if (boat.isSailing()) {
            boat.unSetSails()
        } else if (!boat.isReversing()) {
            boat.reverse()
        } else if (boat.distanceTo(lastStuck) >= 5) {
            context.lastStuck = null
            boat.stop()
            return FResult(FStatus.RUNNING, FTransition.To(ALIGN_DIRECTION))
        }
        return FResult(FStatus.RUNNING, FTransition.Stay)
    }
}

internal class UnstuckState(
    private val boat: SailingBoat,
    private val pathFinder: SailingCollision
) : FState<BoatContext> {
    override val name: String = UNSTUCK

    override fun tick(context: BoatContext): FResult {
        if (boat.moving) {
            context.ticksWithoutMovement = 0
            context.tries = 0
            context.lastCoord = null
            context.lastStuck = null
            return FResult(FStatus.RUNNING, FTransition.To(ALIGN_DIRECTION))
        }

        val safeDir = pathFinder.fullAngleSweepDirection(boat, boat.headingDirection16, true)
            ?: return FResult(FStatus.FAILURE, FTransition.To(REVERSING))

        if (boat.heading != safeDir) {
            boat.turn(safeDir)
            return FResult(FStatus.RUNNING, FTransition.Stay)
        }
        if (!boat.isSailing()) {
            boat.setSails()
            return FResult(FStatus.RUNNING, FTransition.Stay)
        }
        return FResult(FStatus.RUNNING, FTransition.Stay)
    }
}

@Singleton
class LocalBoatController @Inject constructor(
    val boat: SailingBoat,
    val pathFinder: SailingCollision
) {
    private val idleState = IdleState(boat)
    private val navigateState = NavigateHelmState(boat)
    private val alignState = AlignDirectionState(boat, pathFinder)
    private val setSailsState = SetSailsState(boat)
    private val sailingState = SailingState(boat, pathFinder)
    private val nearDestinationState = NearDestinationState(boat)
    private val avoidCollisionState = AvoidCollisionState(boat, pathFinder)
    private val unstuckState = UnstuckState(boat, pathFinder)

    //private val dockingState = DockingState(boat)
    private val reversingState = ReversingState(boat)

    private val context = BoatContext()
    private val machine = FiniteStateMachine(
        context = context,
        root = IDLE
    ).also {
        it.register(IDLE, idleState)
        it.register(NAVIGATE_HELM, navigateState)
        it.register(ALIGN_DIRECTION, alignState)
        it.register(SET_SAILS, setSailsState)
        it.register(SAILING, sailingState)
        it.register(NEAR_DESTINATION, nearDestinationState)
        it.register(AVOID_COLLISION, avoidCollisionState)
        it.register(UNSTUCK, unstuckState)
        //it.register(DOCKING, dockingState)
        it.register(REVERSING, reversingState)
    }.also {
        check(it.init()) {
            "Failed to start boat FSM root state '$IDLE' not registered"
        }
    }

    val state get() = machine.stateName
    val destination get() = context.destination
    val lastStuck get() = context.lastStuck
    val lastCoord get() = context.lastCoord
    val tries get() = context.tries
    val lastKnownHeading get() = context.lastKnownHeading
    val ticksWithoutMovement get() = context.ticksWithoutMovement
    val reachedEdge get() = context.reachedEdge

    fun assignDestination(
        coord: Coord,
        isWaypoint: Boolean = false
    ) {
        context.destination = coord
        context.isWaypoint = isWaypoint

        // Reset
        context.lastStuck = null
        context.lastCoord = null
        context.tries = 0
        context.lastKnownHeading = 0
        context.ticksWithoutMovement = 0
        context.reachedEdge = false
        machine.reset()
    }

    fun isDestinationSet() = destination != null

    fun distanceToDestination() = destination?.let { boat.distanceTo(it) } ?: Double.MAX_VALUE

    fun tick() = machine.tick()
}
