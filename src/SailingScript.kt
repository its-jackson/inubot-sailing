import com.itsjackson.sailing.framework.SailingStateTreeRoutine
import com.itsjackson.script.sdk.paint.ZeroFluxPaintScheme
import org.rspeer.commons.ArrayUtils
import org.rspeer.game.coord.Coord
import org.rspeer.game.script.Task
import org.rspeer.game.script.TaskScript
import org.rspeer.game.script.meta.ScriptMeta
import org.rspeer.game.script.meta.paint.CoordOverlayBinding
import org.rspeer.game.script.meta.paint.PaintBinding
import java.util.function.Supplier

@ScriptMeta(
    name = "Jack's Sailing",
    developer = "Jack",
    version = 0.06,
    desc = "Completes the pandemonium quest and navigates the sea.",
    paint = ZeroFluxPaintScheme::class
)
class SailingScript : TaskScript() {
    private val sailingRoutine = injector.getInstance(SailingStateTreeRoutine::class.java)

    private val boatController get() = sailingRoutine.boatController
    private val boat get() = boatController.boat
    private val pathFinder get() = boatController.pathFinder

    @PaintBinding("AI State")
    private val treeState: Supplier<String> = Supplier {
        sailingRoutine.state
    }

    @PaintBinding("Boat State")
    private val controllerState: Supplier<String> = Supplier {
        sailingRoutine.boatController.state
    }

    @PaintBinding("Boat Destination")
    private val controllerDestination: Supplier<String> = Supplier {
        boatController.destination.toString()
    }

    @PaintBinding("Boat Coord")
    private val coord: Supplier<String> = Supplier {
        boatController.boat.coord.toString()
    }

    @PaintBinding("Boat Moving")
    private val moving: Supplier<Boolean> = Supplier {
        boat.moving
    }

    @PaintBinding("Boat HeadingDir16")
    private val direction: Supplier<Int> = Supplier {
        boat.headingDirection16
    }

    @PaintBinding("Boat Heading")
    private val heading: Supplier<String> = Supplier {
        boat.heading.toString()
    }

    @PaintBinding("Boat TailDir16")
    private val tailDirection: Supplier<Int> = Supplier {
        boat.tailDirection16
    }

    @PaintBinding("Boat Tail")
    private val tail: Supplier<String> = Supplier {
        boat.tail.toString()
    }

    @PaintBinding("Debug Destination Distance")
    private val distance: Supplier<Double> = Supplier {
        boatController.distanceToDestination()
    }

    @CoordOverlayBinding("Debug Destination", color = "#0400ff", debug = true)
    private val debugCoord: Supplier<Coord?> = Supplier {
        boatController.destination
    }

    @CoordOverlayBinding("Ray Trace Heading", color = "#000000", debug = true)
    private val rayTraceHeading: Supplier<Set<Coord>> = Supplier {
        pathFinder.rayTraceCoords(boat, boat.headingDirection16, 5)
    }

    @CoordOverlayBinding("Ray Trace Tail", color = "#000000", debug = true)
    private val rayTraceTail: Supplier<Set<Coord>> = Supplier {
        pathFinder.rayTraceCoords(boat, boat.tailDirection16, 5)
    }

    @CoordOverlayBinding("Collision", color = "#ff0000", debug = true)
    private val collision: Supplier<Set<Coord>> = Supplier {
        boat.collision
    }

    @CoordOverlayBinding("Center", debug = true)
    private val center: Supplier<Coord> = Supplier {
        boat.coord
    }

    override fun tasks(): Array<out Class<out Task>> {
        return ArrayUtils.getTypeSafeArray(SailingStateTreeRoutine::class.java)
    }
}