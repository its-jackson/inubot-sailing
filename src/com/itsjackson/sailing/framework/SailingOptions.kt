package com.itsjackson.sailing.framework

import com.itsjackson.script.sdk.util.Query.interfaces
import com.itsjackson.script.sdk.util.firstOrNull
import org.rspeer.game.component.InterfaceAddress
import org.rspeer.game.component.Interfaces

object SailingOptions {
    private const val ROOT_INDEX = 937
    private const val ROOT_COMPONENT_INDEX = 0
    private const val COMBAT_INDEX = 593
    private const val SAILING_OPTIONS_INDEX = 46

    private const val SAILING_OPTIONS = "Sailing Options"
    private const val COMBAT_OPTIONS = "Combat Options"
    private const val VIEW = "View"

    private val sailingTabAddress = InterfaceAddress(
        ROOT_INDEX,
        ROOT_COMPONENT_INDEX
    )
    private val sailingOptionsAddress = InterfaceAddress(
        COMBAT_INDEX,
        SAILING_OPTIONS_INDEX
    )
    private val combatTabAddress = InterfaceAddress(
        COMBAT_INDEX,
        ROOT_COMPONENT_INDEX
    )

    fun isSailingTabOpen(): Boolean {
        return isSailingTabActive() && Interfaces.lookup(sailingTabAddress)?.isVisible == true
    }

    fun isCombatTabOpen(): Boolean {
        return isCombatTabActive() && Interfaces.lookup(combatTabAddress)?.isVisible == true
    }

    fun isSailingTabActive(): Boolean {
        return interfaces {
            actions(SAILING_OPTIONS)
            visible(true)
        }.firstOrNull() != null
    }

    fun isCombatTabActive(): Boolean {
        return interfaces {
            actions(COMBAT_OPTIONS)
            visible(true)
        }.firstOrNull() != null
    }

    fun openSailingTab(): Boolean {
        if (isSailingTabOpen()) {
            return true
        }
        return interfaces {
            actions(SAILING_OPTIONS)
            visible(true)
        }.firstOrNull()?.interact(SAILING_OPTIONS) ?: return false
    }

    fun openCombatTab(): Boolean {
        if (isCombatTabOpen()) {
            return true
        }
        return interfaces {
            actions(COMBAT_OPTIONS)
            visible(true)
        }.firstOrNull()?.interact(COMBAT_OPTIONS) ?: return false
    }

    fun clickViewSailingOptions(): Boolean {
        if (isSailingTabOpen()) {
            return true
        }
        if (isSailingTabActive()) {
            return true
        }
        if (!isCombatTabOpen()) {
            openCombatTab()
        }
        return Interfaces.lookup(sailingOptionsAddress)?.let {
            it.isVisible && it.interact(VIEW)
        } ?: return false
    }
}