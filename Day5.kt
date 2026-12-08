import java.math.BigInteger

class Day5(private val parser: Day5Parser = Day5Parser()) : DaySolver {
    override val day = 5
    override val defaultInput = "input05.txt"

    override fun part1(rawInput: String): String =
        sumReachable(parser.parse(rawInput), maxPresses = 3).toString()

    override fun part2(rawInput: String): String =
        sumReachable(parser.parse(rawInput), maxValue = BigInteger.valueOf(9999)).toString()

    fun reachableNumbers(
        buttons: List<(BigInteger) -> BigInteger>,
        maxPresses: Int? = null,
        maxValue: BigInteger? = null
    ): Set<BigInteger> {
        val visited = mutableSetOf(BigInteger.ZERO)
        var frontier: Set<BigInteger> = setOf(BigInteger.ZERO)
        var steps = 0
        while (frontier.isNotEmpty() && (maxPresses == null || steps < maxPresses)) {
            val next = mutableSetOf<BigInteger>()
            for (v in frontier) {
                for (btn in buttons) {
                    val nv = btn(v)
                    if (maxValue != null && nv > maxValue) continue
                    if (visited.add(nv)) next.add(nv)
                }
            }
            frontier = next
            steps++
        }
        return visited
    }

    private fun sumReachable(
        buttons: List<(BigInteger) -> BigInteger>,
        maxPresses: Int? = null,
        maxValue: BigInteger? = null
    ): BigInteger = reachableNumbers(buttons, maxPresses, maxValue).fold(BigInteger.ZERO, BigInteger::add)

    override fun runTests() {
        fun bi(n: Long) = BigInteger.valueOf(n)

        check(parser.parseButton("3")(bi(0)) == bi(3) && parser.parseButton("3")(bi(3)) == bi(33))
        check(parser.parseButton("*11")(bi(123)) == bi(1353))
        check(parser.parseButton("/7")(bi(118)) == bi(16))
        check(parser.parseButton("1->8")(bi(101)) == bi(808))
        check(parser.parseButton("0->8")(bi(0)) == bi(8))
        check(parser.parseButton("oct")(bi(123)) == bi(173))
        check(parser.parseButton("bksp")(bi(26)) == bi(2) && parser.parseButton("bksp")(bi(2)) == bi(0))

        val example = "[9] [*9] [/2] [1->9] [oct] [bksp]"
        check(part1(example) == "4268") { "Day 5 Part 1 failed: ${part1(example)}" }
        check(part2(example) == "35332647") { "Day 5 Part 2 failed: ${part2(example)}" }
        println("PASS Day 5 (button rules, Part 1 & Part 2)")
    }
}
