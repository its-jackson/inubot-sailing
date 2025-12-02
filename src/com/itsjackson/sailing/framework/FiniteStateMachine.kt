package com.itsjackson.sailing.framework

interface FState<C> {
    val name: String

    fun onEnter(context: C) {}
    fun onExit(context: C) {}
    fun tick(context: C): FResult
}

sealed interface FTransition {
    object Stay : FTransition
    data class To(val key: String) : FTransition
}

enum class FStatus {
    SUCCESS,
    FAILURE,
    RUNNING
}

data class FResult(
    val status: FStatus,
    val transition: FTransition,
)

class FiniteStateMachine<S : FState<C>, C>(
    private val context: C,
    private val root: String,
    states: Map<String, S> = mapOf()
) {
    private val stateMap: MutableMap<String, S> = states.toMutableMap()
    private var current: S? = null

    val stateName: String get() = current?.name ?: "uninitialized"

    fun init(): Boolean {
        if (current != null) {
            return true
        }

        val rootState = stateMap[root] ?: return false
        current = rootState
        current?.onEnter(context)
        return true
    }

    fun tick(): FStatus {
        val cur = current ?: error("FSM not initialized. Call init() after registering states")
        val result = cur.tick(context)
        val status = result.status
        val transition = result.transition

        if (transition is FTransition.To) {
            val key = transition.key
            val next = stateMap[key] ?: error("State '${key}' not registered")
            cur.onExit(context)
            next.onEnter(context)
            current = next
        }
        return status
    }

    fun reset(): Boolean {
        val root = stateMap[root] ?: return false
        current?.onExit(context)
        current = root
        current?.onEnter(context)
        return true
    }

    fun register(key: String, state: S): Boolean {
        if (stateMap.contains(key)) {
            return false
        }
        stateMap[key] = state
        return true
    }

    fun remove(key: String): Boolean {
        val cur = current
        if (cur != null && cur === stateMap[key]) return false
        if (key == root) return false
        return stateMap.remove(key) != null
    }

    fun replace(key: String, state: S) {
        stateMap[key] = state
        if (current === stateMap[key]) {
            current?.onExit(context)
            current = stateMap[key]
            current?.onEnter(context)
        }
    }
}