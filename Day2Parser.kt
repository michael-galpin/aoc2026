class Day2Parser {
    companion object {
        const val COLORS = "roygbv"
    }

    fun parse(rawInput: String): IntArray {
        val indices = mutableListOf<Int>()
        for (ch in rawInput) {
            if (ch.isWhitespace()) continue
            val idx = COLORS.indexOf(ch)
            require(idx >= 0) { "Invalid waypoint color: '$ch'" }
            indices.add(idx)
        }
        return indices.toIntArray()
    }
}
