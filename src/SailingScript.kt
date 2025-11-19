import com.itsjackson.script.sdk.paint.ZeroFluxPaintScheme
import org.rspeer.game.script.Task
import org.rspeer.game.script.TaskScript
import org.rspeer.game.script.meta.ScriptMeta

@ScriptMeta(
    name = "Jack's Sailing",
    developer = "Jack",
    version = 1.0,
    desc = "",
    paint = ZeroFluxPaintScheme::class
)
class SailingScript : TaskScript() {

    override fun tasks(): Array<out Class<out Task>> {
        TODO("Not yet implemented")
    }
}