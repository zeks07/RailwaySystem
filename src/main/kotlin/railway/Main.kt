package railway

fun main(args: Array<String>) {
    if (args.isEmpty()) {
        println("Usage: railway <input-file>")
        return
    }

    val builder = RailwayBuilder()
    val railwayNetwork = builder.buildFromFile(args[0])

    railwayNetwork.fold(
        onSuccess = { network ->
            network.construct()
            println("Station <id> (<unload> -> <load>) can expect <cargo type>")
            for (station in network.stations.values) {
                println("$station can expect ${station.incomingCargo}")
            }
        },
        onFailure = { println(it) }
    )
}