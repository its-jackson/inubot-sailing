package com.itsjackson.sailing.framework

/**
 * Angle is 0–2047 (full 360 degrees)
 *
 * 0–15 direction slices
 * (each slice = 2048 / 16 = 128)
 *
 * Already know that: Direction 0 = SOUTH
 */
enum class SailingDirection(val case: Int) {
    SOUTH(0),
    SOUTH_SOUTH_WEST(1),
    SOUTH_WEST(2),
    WEST_SOUTH_WEST(3),
    WEST(4),
    WEST_NORTH_WEST(5),
    NORTH_WEST(6),
    NORTH_NORTH_WEST(7),
    NORTH(8),
    NORTH_NORTH_EAST(9),
    NORTH_EAST(10),
    EAST_NORTH_EAST(11),
    EAST(12),
    EAST_SOUTH_EAST(13),
    SOUTH_EAST(14),
    SOUTH_SOUTH_EAST(15);

    companion object {
        fun fromAngle(angle: Int): SailingDirection {
            // perform bitwise op AND to ensure value is valid
            val normalized = (angle and 2047)
            // compute the slice equal to the angle
            val slice = (normalized / (2048 / 16))
            return values()[slice]
        }
    }
}