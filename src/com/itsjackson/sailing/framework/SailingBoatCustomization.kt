package com.itsjackson.sailing.framework

import com.itsjackson.script.sdk.util.Query.allInterfaces

/**
 * This class will eventually be able to interact with all interfaces
 *  inside the boat customization screen, for upgrading the player's sailing boat.
 */
object SailingBoatCustomization {
    private const val ROOT_INTERFACE_INDEX = 939

    // STORAGE
    private const val CARGO_HOLD = "Cargo hold"
    private const val BUILD = "Build"

    // SIDE BAR
    private const val ALL_OPTIONS = "All options"
    private const val VIEW = "View"

    private val viewAllOptionsQuery get() = allInterfaces {
        groups(ROOT_INTERFACE_INDEX)
        names { it.stripTags().equals(ALL_OPTIONS, ignoreCase = true) }
        actions { it.contains(VIEW, ignoreCase = true) }
        visible(true)
    }

    fun isOpenAndVisible() = allInterfaces {
        groups(ROOT_INTERFACE_INDEX)
        visible(true)
    }.any()

    fun isViewingAllOptions() = viewAllOptionsQuery.any()

    fun clickViewAllOptions(): Boolean {
        val inter = viewAllOptionsQuery.firstOrNull() ?: return false
        return inter.interact(VIEW)
    }

    fun clickBuildCargoHold(): Boolean {
        val inter = allInterfaces {
            groups(ROOT_INTERFACE_INDEX)
            names { it.stripTags().equals(CARGO_HOLD, ignoreCase = true) }
            actions { it.contains(BUILD, ignoreCase = true) }
            visible(true)
        }.firstOrNull() ?: return false

        return inter.interact(BUILD)
    }

    private fun String.stripTags() = replace(Regex("<.*?>"), "")
}