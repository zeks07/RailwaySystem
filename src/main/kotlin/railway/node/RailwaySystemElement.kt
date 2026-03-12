package railway.node

import railway.RailwayNetwork
import railway.cargo.Cargo

sealed class RailwaySystemElement(
    incoming: List<RailwaySystemElement>,
) {
    val incoming = incoming.toMutableList()
    val outgoing = mutableListOf<RailwaySystemElement>()

    var cargo = Cargo.NO_TRAIN

    init {
        incoming.forEach { it.addOutgoingTrackTo(this) }
    }

    fun addIncomingTrackFrom(fromElement: RailwaySystemElement): RailwaySystemElement {
        incoming.add(fromElement)
        fromElement.addOutgoingTrackTo(this)
        return fromElement
    }

    fun <E : RailwaySystemElement> addOutgoingTrackTo(toElement: E): E {
        outgoing.add(toElement)
        return toElement
    }

    fun removeIncomingTracks() {
        for (element in incoming) {
            element.outgoing.remove(this)
        }
        incoming.clear()
    }

    fun upgrade(): RailwaySystemElement? {
        val old = setCargo(transfer())

        val newRailwayElement = restructure()
        if (newRailwayElement != null) return newRailwayElement

        return if (old == cargo) null else this
    }

    abstract fun transfer(): Cargo

    abstract fun restructure(): RailwaySystemElement?

    fun setCargo(cargo: Cargo): Cargo {
        val old = this.cargo
        if (old == cargo) return old
        this.cargo = cargo
        RailwayNetwork.upgradeInspection.addAll(outgoing)
        return old
    }
}