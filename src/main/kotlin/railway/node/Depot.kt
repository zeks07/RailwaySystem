package railway.node

import railway.cargo.Cargo

class Depot(cargo: Cargo, station: Station) : RailwaySystemElement(emptyList()) {
    init {
        this.cargo = cargo
        station.addIncomingTrackFrom(this)
    }

    override fun transfer(): Cargo = cargo

    override fun restructure(): RailwaySystemElement? = null
}