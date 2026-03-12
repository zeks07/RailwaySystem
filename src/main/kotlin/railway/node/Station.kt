package railway.node

import railway.cargo.Cargo

class Station(
    val id: Int,
    val unload: Int,
    val load: Int,
    incoming: List<RailwaySystemElement> = emptyList()
) : RailwaySystemElement(incoming) {

    val incomingCargo get() = if (incoming.isEmpty()) Cargo.NO_TRAIN else incoming[0].cargo

    override fun transfer(): Cargo =
        incomingCargo.unload(unload).load(load)

    override fun restructure(): RailwaySystemElement? {
        if (incoming.size >= 2)
            return RailMergeJunction(incoming, this)

        return null
    }

    override fun toString(): String = "Station $id ($unload -> $load)"
}