import kotlin.math.ceil
import kotlin.math.sqrt

class Day8(private val parser: Day8Parser = Day8Parser()) : DaySolver {
    override val day = 8
    override val defaultInput = "input08.txt"

    private val part2Offset = 100_000_000_000_000L

    override fun part1(rawInput: String): String {
        val (seed, start, length) = parser.parse(rawInput)
        return generatePassword(seed, start, length)
    }

    override fun part2(rawInput: String): String {
        val (seed, start, length) = parser.parse(rawInput)
        return generatePassword(seed, start + part2Offset, length)
    }

    // Triangular number T(k) = 1 + 2 + ... + k = k * (k + 1) / 2.
    // Divides the even factor by 2 first to avoid intermediate Long overflow.
    private fun tri(k: Long): Long =
        if (k % 2L == 0L) (k / 2L) * (k + 1L) else k * ((k + 1L) / 2L)

    /**
     * Returns the character at 1-based position [pos1Based] without building the extended string.
     *
     * Step n appends n characters (the reverse of positions n..(2n - 1)), so after step n
     * the string has length s + T(n). By finding which step produced position p, we map p
     * back to the earlier position it was copied from and repeat until p falls inside the seed.
     */
    fun charAt(seed: String, pos1Based: Long): Char {
        val s = seed.length.toLong()
        var p = pos1Based

        while (p > s) {
            // Number of generated characters past the initial seed.
            val d = p - s

            // Find the unique step n such that T(n - 1) < d <= T(n), meaning step n wrote position p.
            // Solve n*(n + 1)/2 >= d with the quadratic formula, then adjust with exact Long math
            // to guard against Double rounding errors at large p.
            var n = ceil((-1.0 + sqrt(1.0 + 8.0 * d)) / 2.0).toLong().coerceAtLeast(1L)
            while (tri(n) < d) n++
            while (n > 1L && tri(n - 1L) >= d) n--

            // Length of the string right before step n appended its n characters.
            val prevLen = s + tri(n - 1L)

            // 0-based offset of p inside step n's appended block (0 is first appended char, n-1 is last).
            val offset = p - prevLen - 1L

            // Step n copied 1-based range [n .. 2n - 1] in reverse order, so offset 0 came from
            // (2n - 1), offset 1 came from (2n - 2), ..., offset k came from (2n - 1) - k.
            p = (2L * n - 1L) - offset
        }

        return seed[(p - 1L).toInt()]
    }

    fun generatePassword(seed: String, start: Long, length: Int): String =
        buildString(length) {
            for (i in 0 until length) append(charAt(seed, start + i))
        }

    override fun runTests() {
        val example = """
            Seed: abcde
            Password start: 60
            Password length: 8
        """.trimIndent()
        check(part1(example) == "dceacbed") { "Day 8 Part 1 failed: ${part1(example)}" }
        check(part2(example) == "edebcaac") { "Day 8 Part 2 failed: ${part2(example)}" }
        println("PASS Day 8 (Part 1 & Part 2)")
    }
}
