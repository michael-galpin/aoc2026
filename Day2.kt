class Day2(private val parser: Day2Parser = Day2Parser()) : DaySolver {
    override val day = 2
    override val defaultInput = "input02.txt"

    override fun part1(rawInput: String): String =
        totalDistance(parser.parse(rawInput)).toString()

    override fun part2(rawInput: String): String =
        maxRearrangedDistance(parser.parse(rawInput)).toString()

    fun totalDistance(waypoints: IntArray): Long {
        var pos = 0
        var dist = 0L
        for (next in waypoints) {
            dist += ((next - pos + 5) % 6) + 1
            pos = next
        }
        return dist
    }

    fun maxRearrangedDistance(waypoints: IntArray): Long {
        val counts = LongArray(6)
        for (idx in waypoints) counts[idx]++

        var pos = 0
        var dist = 0L
        while (true) {
            if (counts[pos] > 0) {
                dist += counts[pos] * 6
                counts[pos] = 0
            }
            val step = (5 downTo 1).firstOrNull { counts[(pos + it) % 6] > 0 } ?: break
            pos = (pos + step) % 6
            dist += step
            counts[pos]--
        }
        return dist
    }

    override fun runTests() {
        val part1Cases = listOf("obbvb" to "16", "roygbv" to "11", "vbgyor" to "30", "vvvvvv" to "35", "" to "0")
        val part2Cases = listOf(
            "rybryb" to "32",
            "vrvbvg" to "33",
            "groovyyoyo" to "55",
            "roygbvroygbvroygbv" to "103",
            "" to "0"
        )
        for ((p, exp) in part1Cases) check(part1(p) == exp) { "Part 1 FAIL '$p': expected $exp, got ${part1(p)}" }
        for ((p, exp) in part2Cases) check(part2(p) == exp) { "Part 2 FAIL '$p': expected $exp, got ${part2(p)}" }
        println("PASS Day 2 (${part1Cases.size} Part 1, ${part2Cases.size} Part 2)")
    }
}
