class Day4(private val parser: Day4Parser = Day4Parser()) : DaySolver {
    override val day = 4
    override val defaultInput = "input04.txt"

    override fun part1(rawInput: String): String =
        parser.parse(rawInput).sumOf { minInstructions(it).toLong() }.toString()

    override fun part2(rawInput: String): String =
        minInstructions(parser.parse(rawInput).joinToString("")).toString()

    fun minInstructions(barcode: String): Int {
        val n = barcode.length
        for (p in 1..n) {
            var valid = true
            for (r in 0 until p) {
                var seen = '?'
                var i = r
                while (i < n) {
                    val ch = barcode[i]
                    if (ch != '?') {
                        if (seen == '?') seen = ch else if (seen != ch) { valid = false; break }
                    }
                    i += p
                }
                if (!valid) break
            }
            if (valid) return p
        }
        return n
    }

    override fun runTests() {
        val promptExamples = listOf(
            "rgbrgbrgbr" to 3, "?rv" to 2, "o??v???y" to 5,
            "??bg?v??" to 4, "??b?????" to 1, "???" to 1
        )
        val edgeCases = listOf(
            "r?b" to 3, "r??b" to 2, "r??r" to 1, "r" to 1, "?" to 1, "roygbv" to 6, "rgbrgbb" to 7
        )
        for ((barcode, expected) in promptExamples + edgeCases) {
            check(minInstructions(barcode) == expected) { "FAIL '$barcode'" }
        }
        check(part1(promptExamples.joinToString("\n") { it.first }) == "16")

        val part2Example = listOf(
            "rro??", "?g", "?g???", "??r?????", "??g?", "??", "yy?v?o",
            "???v", "b?g??", "?y??v?or", "????r?o", "??", "?????", "?r??v?r"
        ).joinToString("\n")
        check(part2(part2Example) == "16")
        println("PASS Day 4 (${promptExamples.size + edgeCases.size + 2} tests)")
    }
}
