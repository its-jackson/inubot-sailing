package com.itsjackson.sailing.framework

import com.google.inject.Singleton
import org.rspeer.game.Game
import org.rspeer.game.action.tree.HeadingAction
import org.rspeer.game.adapter.scene.WorldEntity
import org.rspeer.game.component.InterfaceAddress
import org.rspeer.game.component.Interfaces
import org.rspeer.game.coord.Coord
import org.rspeer.game.coord.CoordFine
import org.rspeer.game.coord.CoordView
import org.rspeer.game.coord.SceneContext
import org.rspeer.game.coord.shape.CoordArea
import org.rspeer.game.movement.sailing.Sailing.getBoatEntity
import kotlin.math.PI
import kotlin.math.atan2

@Singleton
class SailingBoat {
    private val boat: WorldEntity get() = getBoatEntity() ?: WorldEntity(Game.getWorldEntity(0))

    val coord: Coord get() = boat.coord
    val preciseX: Float get() = coord.preciseX
    val preciseY: Float get() = coord.preciseY
    val x: Int get() = coord.x
    val y: Int get() = coord.y
    val coordFine: CoordFine get() = boat.coordFine
    val coordView: CoordView get() = boat.coordView
    val sceneContext: SceneContext get() = boat.sceneContext
    val area: CoordArea get() = boat.coordArea
    val collision: Set<Coord> get() = boat.collision
    val moving: Boolean get() = boat.isMoving
    val headingAngle: Int get() = boat.angle
    val headingDirection16: Int get() = (headingAngle and 2047) / 128
    val heading: SailingDirection get() = SailingDirection.fromAngle(headingAngle)
    val tailDirection16 get() = (headingDirection16 + 8) % 16
    val tailAngle get() = (tailDirection16 * 128) % 2048
    val tail get() = SailingDirection.fromAngle(tailAngle)

    private val sailingInterfaceButtonOne = InterfaceAddress(ROOT_INDEX, COMP_INDEX, SUB_COMP_0)
    private val sailingInterfaceButtonTwo = InterfaceAddress(ROOT_INDEX, COMP_INDEX, SUB_COMP_1)
    private val sailingInterfaceButtonThree = InterfaceAddress(ROOT_INDEX, COMP_INDEX, SUB_COMP_2)

    private val helmObjQuery get() = SailingBoatEntities.getSceneObjects().filter {
        it.name == HELM
    }

    private val helmObj get() = helmObjQuery.firstOrNull()

    private val sailsObjQuery get() = SailingBoatEntities.getSceneObjects().filter {
        it.name == SAILS
    }

    private val sailsObj get() = sailsObjQuery.firstOrNull()

    private val salvagingHookQuery get() = SailingBoatEntities.getSceneObjects().filter {
        it.name == SALVAGING_HOOK
    }

    private val salvagingHookObj get() = salvagingHookQuery.firstOrNull()

    private val facilityHotspotQuery get() = SailingBoatEntities.getSceneObjects().filter {
        it.name == FACILITY_HOTSPOT
    }

    private val facilityHotspotObj get() = facilityHotspotQuery.firstOrNull()

    fun directionToward(coord: Coord): SailingDirection {
        val dx = coord.x - x
        val dy = coord.y - y
        if (dx == 0 && dy == 0) {
            return heading
        }

        val theta = atan2(dy.toDouble(), dx.toDouble())
        var rad = -(theta + PI / 2.0)
        if (rad < 0) {
            rad += 2.0 * PI
        }

        val raw = ((rad / (2.0 * PI)) * 2048.0).toInt() and 2047
        return SailingDirection.fromAngle(raw)
    }

    fun isOnBoat() = boat.provider != null

    fun isNear(coord: Coord, dist: Int = 5) = distanceTo(coord) <= dist

    fun distanceTo(coord: Coord) = boat.distance(coord)

    fun turn(direction: SailingDirection) = turn(direction.case)

    fun turn(direction: Int) {
        require(direction in 0..15) { "Direction ($direction) not supported" }
        Game.queueAction(HeadingAction(direction))
    }

    fun buildFacilityHotspot() = facilityHotspotObj?.let {
        it.containsAction(BUILD) && it.interact(BUILD)
    } ?: false

    fun canDeploySalvagingHook() = salvagingHookObj?.containsAction(DEPLOY) == true

    fun deploySalvagingHook() = salvagingHookObj?.let {
        it.containsAction(DEPLOY) && it.interact(DEPLOY)
    } ?: false

    fun canTrimSails() = sailsObj?.containsAction(TRIM) == true

    fun trimSails() = sailsObj?.let {
        it.containsAction(TRIM) && it.interact(TRIM)
    } ?: false

    fun navigateHelm() = helmObj?.let {
        it.containsAction(NAVIGATE) && it.interact(NAVIGATE)
    } ?: false

    fun stopNavigatingHelm() = helmObj?.let {
        it.containsAction(STOP_NAVIGATING) && it.interact(STOP_NAVIGATING)
    } ?: false

    fun isNavigatingHelm() = helmObj?.actions?.contains(STOP_NAVIGATING) == true

    fun canRaiseSpeed(): Boolean {
        if (isReversing()) {
            return false
        }

        val buttonOneUnsetSails = Interfaces.lookup(sailingInterfaceButtonOne)
            .containsAction(UN_SET_SAILS)
        val buttonTwoUnsetSails = Interfaces.lookup(sailingInterfaceButtonTwo)
            .containsAction(UN_SET_SAILS)

        if (buttonOneUnsetSails && buttonTwoUnsetSails) {
            return true
        }
        return false
    }

    fun isSailing() = Interfaces.lookup(sailingInterfaceButtonOne)
        .containsAction(UN_SET_SAILS)

    fun isReversing() = Interfaces.lookup(sailingInterfaceButtonOne)
        .containsAction(STOP_BOAT)

    fun isIdling() = !(isSailing() || isReversing())

    fun setSails() = clickSailingButton(SET_SAILS, sailingInterfaceButtonOne)

    fun unSetSails() = clickSailingButton(UN_SET_SAILS, sailingInterfaceButtonOne)

    fun reverse() = clickSailingButton(REVERSE, sailingInterfaceButtonTwo)

    fun raiseSpeed() = clickSailingButton(RAISE_SPEED, sailingInterfaceButtonThree)

    fun lowerSpeed() = clickSailingButton(LOWER_SPEED, sailingInterfaceButtonTwo)

    fun stop() = clickSailingButton(STOP_BOAT, sailingInterfaceButtonOne)

    private fun clickSailingButton(
        action: String,
        address: InterfaceAddress
    ): Boolean {
        when {
            !isNavigatingHelm() -> return false
            !SailingOptions.isSailingTabActive() -> SailingOptions.clickViewSailingOptions()
            !SailingOptions.isSailingTabOpen() -> SailingOptions.openSailingTab()
        }

        val component = Interfaces.lookup(address) ?: return false
        return component.interact(action)
    }

    private companion object {
        const val HELM = "Helm"
        const val SAILS = "Sails"
        const val NAVIGATE = "Navigate"
        const val TRIM = "Trim"
        const val SALVAGING_HOOK = "Salvaging hook"
        const val DEPLOY = "Deploy"
        const val FACILITY_HOTSPOT = "Facility hotspot"
        const val BUILD = "Build"
        const val STOP_NAVIGATING = "Stop-navigating"
        const val SET_SAILS = "Set sails"
        const val UN_SET_SAILS = "Un-set sails"
        const val REVERSE = "Reverse"
        const val RAISE_SPEED = "Raise speed"
        const val LOWER_SPEED = "Lower speed"
        const val STOP_BOAT = "Stop boat"
        const val ROOT_INDEX = 937
        const val COMP_INDEX = 25
        const val SUB_COMP_0 = 0
        const val SUB_COMP_1 = 1
        const val SUB_COMP_2 = 2
    }
}