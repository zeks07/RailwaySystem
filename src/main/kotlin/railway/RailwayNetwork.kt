package railway

import railway.node.Depot
import railway.node.RailwaySystemElement
import railway.node.Station

class RailwayNetwork(
    val stations: Map<Int, Station>,
    val depot: Depot
) {
    val size: Int get() = stations.size

    operator fun get(id: Int): Station? = stations[id]

    companion object {
        val upgradeInspection = linkedSetOf<RailwaySystemElement>()
    }

    fun construct() {
        upgradeInspection.addAll(stations.values)

        while (upgradeInspection.isNotEmpty()) {
            val construction = upgradeInspection.removeLast()

            val building = construction.upgrade() ?: continue

            if (building != construction) {
                upgradeInspection.addAll(construction.outgoing)
                upgradeInspection.add(building)
            }
        }
    }
}