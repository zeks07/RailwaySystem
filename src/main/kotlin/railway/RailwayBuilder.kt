package railway

import railway.cargo.Cargo
import railway.node.Depot
import railway.node.Station
import java.io.File

class RailwayBuilder {
    fun buildFromFile(path: String): Result<RailwayNetwork> =
        buildFromFile(File(path))

    fun buildFromFile(file: File): Result<RailwayNetwork> {
        if (!file.exists()) return Result.failure(
            IllegalArgumentException("File does not exist: ${file.path}")
        )
        return build(file.readLines())
    }

    fun build(lines: List<String>): Result<RailwayNetwork> {
        val errors = mutableListOf<BuilderError>()
        val stations = mutableMapOf<Int, Station>()
        val tracks = mutableListOf<Pair<Int, Int>>()

        val trimmed = lines.map { it.trim() }.filter { it.isNotEmpty() }
        if (trimmed.isEmpty()) return Result.failure(
            IllegalStateException("Input file is empty")
        )

        val (expectedStations, expectedTacks) = readHeader(trimmed[0], 1)
            .getOrElse { return Result.failure(it) }

        val stationLines = trimmed.drop(1).take(expectedStations)
        var lineNumber = 2

        for (line in stationLines) {
            buildStation(line, lineNumber).fold(
                onSuccess = { station ->
                    if (stations.containsKey(station.id)) {
                        errors += BuilderError.DuplicateStation(lineNumber, station.id)
                    } else {
                        stations[station.id] = station
                    }
                },
                onFailure = { errors += it as BuilderError }
            )
            lineNumber++
        }

        val trackLines = trimmed.drop(1 + expectedStations).take(expectedTacks)

        for (line in trackLines) {
            buildTracks(line, lineNumber).fold(
                onSuccess = { (from, to) ->
                    if (!stations.containsKey(from)) errors += BuilderError.UnknownStation(lineNumber, from)
                    if (!stations.containsKey(to)) errors += BuilderError.UnknownStation(lineNumber, to)
                    tracks.add(from to to)
                },
                onFailure = { errors += it as BuilderError }
            )
            lineNumber++
        }

        val depotLine = trimmed.drop(1 + expectedStations + trackLines.size)
        var stationWithDepot = -1
        buildDepot(depotLine[0], 1 + expectedStations + trackLines.size).fold(
            onSuccess = { id -> stationWithDepot = id},
            onFailure = { errors += it as BuilderError }
        )

        if (expectedStations != stations.size)
            errors += BuilderError.StationCountMismatch(1, expectedStations, stations.size)

        if (expectedTacks != tracks.size)
            errors += BuilderError.TrackCountMismatch(1 + expectedStations, expectedTacks, tracks.size)

        if (errors.isNotEmpty()) {
            val msg = errors.joinToString("\n") { "  $it" }
            return Result.failure(IllegalStateException("Input file is invalid:\n$msg"))
        }

        for ((from, to) in tracks) {
            stations[from]?.outgoing?.add(stations[to]!!)
            stations[to]?.incoming?.add(stations[from]!!)
        }

        val depot = Depot(Cargo.CargoSet(), stations[stationWithDepot]!!)

        return Result.success(RailwayNetwork(stations, depot))
    }

    fun readHeader(line: String, lineNumber: Int): Result<Pair<Int, Int>> {
        val parts = line.split(" ")
        if (parts.size != 2) return Result.failure(BuilderError.InvalidHeader(lineNumber, line))
        val stations = parts[0].toIntOrNull() ?: return Result.failure(BuilderError.InvalidHeader(lineNumber, line))
        val tracks = parts[1].toIntOrNull() ?: return Result.failure(BuilderError.InvalidHeader(lineNumber, line))
        return Result.success(stations to tracks)
    }

    fun buildStation(line: String, lineNumber: Int): Result<Station> {
        val parts = line.split(" ")
        if (parts.size != 3) return Result.failure(BuilderError.InvalidStation(lineNumber, line))
        val id = parts[0].toIntOrNull() ?: return Result.failure(BuilderError.InvalidStation(lineNumber, line))
        val unload = parts[1].toIntOrNull() ?: return Result.failure(BuilderError.InvalidStation(lineNumber, line))
        val load = parts[2].toIntOrNull() ?: return Result.failure(BuilderError.InvalidStation(lineNumber, line))
        return Result.success(Station(id, unload, load))
    }

    fun buildTracks(line: String, lineNumber: Int): Result<Pair<Int, Int>> {
        val parts = line.split(" ")
        if (parts.size != 2) return Result.failure(BuilderError.InvalidTrack(lineNumber, line))
        val from = parts[0].toIntOrNull() ?: return Result.failure(BuilderError.InvalidTrack(lineNumber, line))
        val to = parts[1].toIntOrNull() ?: return Result.failure(BuilderError.InvalidTrack(lineNumber, line))
        return Result.success(from to to)
    }

    fun buildDepot(line: String, lineNumber: Int): Result<Int> {
        val id = line.toIntOrNull() ?: return Result.failure(BuilderError.InvalidDepot(lineNumber, line))
        return Result.success(id)
    }
}