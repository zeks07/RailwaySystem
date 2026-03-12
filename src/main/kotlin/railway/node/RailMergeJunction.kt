package railway.node

import railway.cargo.Cargo

class RailMergeJunction (
    incoming: List<RailwaySystemElement>,
    outgoing: RailwaySystemElement
) : RailwaySystemElement(incoming) {

    init {
        outgoing.removeIncomingTracks()
        outgoing.addIncomingTrackFrom(this)
    }

    override fun transfer(): Cargo {
        var result = Cargo.NO_TRAIN
        for (cargo in incoming) {
            result = result.merge(cargo.cargo)
        }
        return result
    }

    override fun restructure(): RailwaySystemElement? = null

    override fun toString(): String = "merge junction"
}