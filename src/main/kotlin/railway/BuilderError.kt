package railway

sealed class BuilderError(val lineNumber: Int, message: String) : Throwable(message) {
    class InvalidHeader(lineNumber: Int, line: String)
        : BuilderError(lineNumber, "Invalid header: expected '<s> <t>', got $line")

    class InvalidStation(lineNumber: Int, line: String)
        : BuilderError(lineNumber, "Invalid station: expected '<s> <c_unload> <c_load>', got $line")

    class InvalidTrack(lineNumber: Int, line: String)
        : BuilderError(lineNumber, "Invalid track: expected '<s_from> <s_to>', got $line")

    class InvalidDepot(lineNumber: Int, line: String)
        : BuilderError(lineNumber, "Invalid depot: expected '<s>', got $line")

    class DuplicateStation(lineNumber: Int, id: Int)
        : BuilderError(lineNumber, "Duplicate station id: $id")

    class UnknownStation(lineNumber: Int, id: Int)
        : BuilderError(lineNumber, "Unknown station id: $id")

    class StationCountMismatch(lineNumber: Int, expected: Int, actual: Int)
        : BuilderError(lineNumber, "Station count mismatch: expected $expected, got $actual")

    class TrackCountMismatch(lineNumber: Int, expected: Int, actual: Int)
        : BuilderError(lineNumber, "Track count mismatch: expected $expected, got $actual")

    override fun toString(): String = "Line $lineNumber: $message"
}