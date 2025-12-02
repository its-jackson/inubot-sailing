package com.itsjackson.sailing.framework

import com.google.inject.Inject
import com.google.inject.Singleton
import org.rspeer.game.coord.Coord

@Singleton
class WaypointBoatController @Inject constructor(
    private val localController: LocalBoatController
) {
    private val waypoints: MutableList<Coord> = mutableListOf()
    private var currentWaypointIndex: Int = 0
    private var finalDestination: Coord? = null
    private var lastTickResult: FStatus? = null

    private var travelDone = false

    fun isTravelComplete() = travelDone

    fun assignDestination(
        destination: Coord,
        generatedWaypoints: List<Coord>
    ) {
        waypoints.clear()
        waypoints.addAll(generatedWaypoints)
        finalDestination = destination
        currentWaypointIndex = 0
        travelDone = false

        if (waypoints.isNotEmpty()) {
            localController.assignDestination(waypoints[0], true)
        } else {
            localController.assignDestination(destination, false)
        }
    }

    fun tick() {
        if (travelDone) {
            return
        }
        if (lastTickResult == FStatus.SUCCESS &&
            currentWaypointIndex >= waypoints.size &&
            !localController.isDestinationSet()
        ) {
            travelDone = true
            return
        }

        if (!localController.isDestinationSet() || localController.distanceToDestination() <= 5.0) {
            val nextIndex = currentWaypointIndex + 1
            val nextWaypoint = waypoints.getOrNull(nextIndex)
            when {
                nextWaypoint != null -> {
                    currentWaypointIndex = nextIndex
                    localController.assignDestination(nextWaypoint, true)
                }
                finalDestination != null && localController.isDestinationSet().not() -> {
                    currentWaypointIndex = nextIndex
                    localController.assignDestination(finalDestination!!, false)
                }
            }
        }

        lastTickResult = localController.tick()
    }
}
