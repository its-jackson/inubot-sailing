package com.itsjackson.sailing.framework

import com.google.inject.Inject
import com.google.inject.Singleton
import com.itsjackson.script.sdk.framework.IConfigurationProvider
import com.itsjackson.script.sdk.framework.IContextProvider
import com.itsjackson.script.sdk.framework.IServiceProvider

@Singleton
class SailingContextProvider @Inject constructor() : IContextProvider {

}

@Singleton
class SailingServiceProvider @Inject constructor(
    val questDefinitionManager: QuestDefinitionManager,
    val stateDecisionManager: StateDecisionManager,
    val localBoatController: LocalBoatController,
    val waypointBoatController: WaypointBoatController
) : IServiceProvider {

}

class SailingConfigurationProvider @Inject constructor() : IConfigurationProvider {

}