package com.itsjackson.sailing.framework

import com.itsjackson.script.sdk.util.LocalPlayer
import jag.game.scene.RSWorldMatrix
import org.rspeer.game.Game
import org.rspeer.game.scene.Npcs
import org.rspeer.game.scene.SceneObjects

object SailingBoatEntities {

    fun getSceneObjects() = getMatrixEntities { matrix ->
        SceneObjects.getLoaded(matrix, true).results
    }

    fun getNpcs() = getMatrixEntities { matrix ->
        Npcs.getLoaded(matrix).results
    }

    // TODO: Can fetch others players matrices entities
    private inline fun <T> getMatrixEntities(
        loader: (matrix: RSWorldMatrix) -> List<T>
    ): List<T> {
        val localIndex = LocalPlayer.index?.toLong() ?: return emptyList()
        val matrices = Game.getLoadedMatrixes()
        val entities = mutableListOf<T>()

        for (matrix in matrices) {
            // skip if main matrix
            if (matrix.id == 0) {
                continue
            }
            // skip if not local
            if (matrix.players.lookup(localIndex) == null) {
                continue
            }
            // load local matrix
            val loaded = loader(matrix)
            entities.addAll(loaded)
        }
        return entities
    }
}
