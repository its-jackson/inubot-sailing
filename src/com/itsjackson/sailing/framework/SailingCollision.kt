package com.itsjackson.sailing.framework

import com.google.inject.Singleton
import org.rspeer.game.coord.Coord
import java.lang.Math.toRadians
import kotlin.math.cos
import kotlin.math.sin

@Singleton
class SailingCollision {

    fun awareDirectionToward(
        boat: SailingBoat,
        target: Coord
    ): SailingDirection {
        val desired = boat.directionToward(target)
        val desiredDir = desired.case

        if (!willCollideAhead(boat, desiredDir)) {
            return desired
        }

        val safeDir = fullAngleSweepDirection(boat, desiredDir)
        return safeDir ?: boat.heading
    }

    fun fullAngleSweepDirection(
        boat: SailingBoat,
        dir: Int,
        skipStart: Boolean = false
    ): SailingDirection? {
        for (offset in 0..15) {
            val left = (dir - offset) and 15
            val right = (dir + offset) and 15

            if (skipStart) {
                if (left == dir || right == dir) {
                    continue
                }
            }

            if (!willCollideAhead(boat, left)) {
                return SailingDirection.fromAngle(left * 128)
            }
            if (!willCollideAhead(boat, right)) {
                return SailingDirection.fromAngle(right * 128)
            }
        }
        return null
    }

    fun willCollideAhead(
        boat: SailingBoat,
        dir: Int,
        sightOfRange: Int = 5
    ): Boolean {
        val collision = boat.collision
        val rayTraced = rayTraceCoords(boat, dir, sightOfRange)

        for (col in collision) {
            for (ray in rayTraced) {
                if (ray.x == col.x && ray.y == col.y) {
                    return true
                }
            }
        }

        return false
    }

    fun rayTraceCoords(
        boat: SailingBoat,
        dir: Int,
        sightOfRange: Int
    ): Set<Coord> {
        val coords = mutableSetOf<Coord>()

        val angleRadian = toRadians((270 - dir * 22.5) % 360)
        val dx = cos(angleRadian)
        val dy = sin(angleRadian)

        var x = boat.x.toDouble() + 0.5
        var y = boat.y.toDouble() + 0.5

        repeat(sightOfRange * 2) {
            x += dx * 0.5
            y += dy * 0.5
            val coord = Coord.from(x.toInt(), y.toInt())
            coords.add(coord)
        }

        return coords
    }
}