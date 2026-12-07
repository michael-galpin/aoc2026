import java.io.File
import kotlin.system.exitProcess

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

fun totalInstructions(barcodes: List<String>): Long = barcodes.sumOf { minInstructions(it).toLong() }

private fun runTests() {
    val promptExamples = listOf(
        "rgbrgbrgbr" to 3,
        "?rv" to 2,
        "o??v???y" to 5,
        "??bg?v??" to 4,
        "??b?????" to 1,
        "???" to 1
    )
    val edgeCases = listOf(
        "r?b" to 3,
        "r??b" to 2,
        "r??r" to 1,
        "r" to 1,
        "?" to 1,
        "roygbv" to 6,
        "rgbrgbb" to 7
    )
    for ((barcode, expected) in promptExamples + edgeCases) {
        val actual = minInstructions(barcode)
        check(actual == expected) { "FAIL '$barcode': expected $expected, got $actual" }
        println("PASS '$barcode' -> $actual")
    }
    val promptTotal = totalInstructions(promptExamples.map { it.first })
    check(promptTotal == 16L) { "FAIL prompt total: expected 16, got $promptTotal" }
    println("PASS prompt total -> $promptTotal")

    val part2Example = listOf(
        "rro??", "?g", "?g???", "??r?????", "??g?", "??", "yy?v?o",
        "???v", "b?g??", "?y??v?or", "????r?o", "??", "?????", "?r??v?r"
    ).joinToString("")
    val part2Actual = minInstructions(part2Example)
    check(part2Actual == 16) { "FAIL Part 2 example: expected 16, got $part2Actual" }
    println("PASS Part 2 example -> $part2Actual")

    println("All ${promptExamples.size + edgeCases.size + 2} tests passed.")
}

fun main(args: Array<String>) {
    val arg = args.firstOrNull()
    if (arg == null || arg == "--test") {
        runTests()
        return
    }

    val lines = when {
        arg == "-" -> System.`in`.bufferedReader().readLines()
        File(arg).isFile -> File(arg).readLines()
        else -> {
            System.err.println("File not found: $arg")
            exitProcess(1)
        }
    }.map { it.trim() }.filter { it.isNotEmpty() }

    println("Part 1 (separate barcodes): ${totalInstructions(lines)}")
    println("Part 2 (single barcode):    ${minInstructions(lines.joinToString(""))}")
}
