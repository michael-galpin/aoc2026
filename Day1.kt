import java.math.BigInteger

class Day1(private val parser: Day1Parser = Day1Parser()) : DaySolver {
    override val day = 1
    override val defaultInput = "input01.txt"

    override fun part1(rawInput: String): String =
        frequencyProduct(parser.parse(rawInput), mostFrequent = true).toString()

    override fun part2(rawInput: String): String =
        frequencyProduct(parser.parse(rawInput), mostFrequent = false).toString()

    fun frequencyProduct(numbers: List<BigInteger>, mostFrequent: Boolean): BigInteger {
        val freqs = numbers.groupingBy { it }.eachCount()
        require(freqs.size >= 3) { "Need at least 3 distinct numbers, found ${freqs.size}." }
        val cmp = compareBy<Map.Entry<BigInteger, Int>> { it.value }.thenBy { it.key }
        val selected = freqs.entries.sortedWith(if (mostFrequent) cmp.reversed() else cmp).take(3)
        return selected.fold(BigInteger.ONE) { acc, (n, _) -> acc * n }
    }

    override fun runTests() {
        val sample = "10 20 10 30 10 20 30 40"
        check(part1(sample) == "6000") { "Day 1 Part 1 failed: ${part1(sample)}" }
        check(part2(sample) == "24000") { "Day 1 Part 2 failed: ${part2(sample)}" }
        println("PASS Day 1 (Part 1 & Part 2)")
    }
}
