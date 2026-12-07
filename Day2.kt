import java.io.File
import kotlin.system.exitProcess

private const val COLORS = "roygbv"

fun totalDistance(program: String): Long {
    var pos = 0
    var dist = 0L
    for (ch in program) {
        if (ch.isWhitespace()) continue
        val next = COLORS.indexOf(ch)
        require(next >= 0) { "Invalid waypoint color: '$ch'" }
        dist += ((next - pos + 5) % 6) + 1
        pos = next
    }
    return dist
}

fun maxRearrangedDistance(program: String): Long {
    val counts = LongArray(6)
    for (ch in program) {
        if (ch.isWhitespace()) continue
        val idx = COLORS.indexOf(ch)
        require(idx >= 0) { "Invalid waypoint color: '$ch'" }
        counts[idx]++
    }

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

private fun runTests() {
    val part1Cases = listOf("obbvb" to 16L, "roygbv" to 11L, "vbgyor" to 30L, "vvvvvv" to 35L, "" to 0L)
    val part2Cases = listOf(
        "rybryb" to 32L,
        "vrvbvg" to 33L,
        "groovyyoyo" to 55L,
        "roygbvroygbvroygbv" to 103L,
        "" to 0L
    )
    for ((p, exp) in part1Cases) {
        val got = totalDistance(p)
        check(got == exp) { "Part 1 FAIL '$p': expected $exp, got $got" }
        println("Part 1 PASS '$p' -> $got")
    }
    for ((p, exp) in part2Cases) {
        val got = maxRearrangedDistance(p)
        check(got == exp) { "Part 2 FAIL '$p': expected $exp, got $got" }
        println("Part 2 PASS '$p' -> $got")
    }
    println("All ${part1Cases.size + part2Cases.size} tests passed.")
}

fun main(args: Array<String>) {
    val arg = args.firstOrNull()
    if (arg == null || arg == "--test") {
        runTests()
        return
    }

    val program = when {
        arg == "-" -> System.`in`.bufferedReader().readText()
        File(arg).isFile -> File(arg).readText()
        arg.all { it in COLORS } -> arg
        else -> {
            System.err.println("File not found: $arg")
            exitProcess(1)
        }
    }

    println("Part 1 distance: ${totalDistance(program)}")
    println("Part 2 distance: ${maxRearrangedDistance(program)}")
}
