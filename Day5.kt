import java.io.File
import java.math.BigInteger
import kotlin.system.exitProcess

private val BUTTON_REGEX = Regex("\\[([^\\]]+)]")

fun parseButton(spec: String): (BigInteger) -> BigInteger {
    return when {
        spec == "oct" -> { v -> BigInteger(v.toString(8)) }
        spec == "bksp" -> { v -> v / BigInteger.TEN }
        spec.startsWith("*") -> {
            val factor = BigInteger(spec.drop(1))
            return { v -> v * factor }
        }
        spec.startsWith("/") -> {
            val divisor = BigInteger(spec.drop(1))
            return { v -> v / divisor }
        }
        "->" in spec -> {
            val (from, to) = spec.split("->", limit = 2)
            return { v -> BigInteger(v.toString().replace(from, to)) }
        }
        else -> {
            val append = BigInteger(spec)
            return { v -> if (v == BigInteger.ZERO) append else BigInteger("$v$spec") }
        }
    }
}

fun parseButtons(input: String): List<(BigInteger) -> BigInteger> =
    BUTTON_REGEX.findAll(input).map { parseButton(it.groupValues[1].trim()) }.toList()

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

fun sumReachable(input: String, maxPresses: Int? = 3, maxValue: BigInteger? = null): BigInteger =
    reachableNumbers(parseButtons(input), maxPresses, maxValue).fold(BigInteger.ZERO, BigInteger::add)

private fun runTests() {
    fun bi(n: Long) = BigInteger.valueOf(n)

    // Individual button tests from the prompt
    val b3 = parseButton("3")
    check(b3(bi(0)) == bi(3) && b3(bi(3)) == bi(33))
    val bm11 = parseButton("*11")
    check(bm11(bi(0)) == bi(0) && bm11(bi(123)) == bi(1353))
    val bd7 = parseButton("/7")
    check(bd7(bi(118)) == bi(16) && bd7(bi(16)) == bi(2))
    val br18 = parseButton("1->8")
    check(br18(bi(101)) == bi(808))
    val br08 = parseButton("0->8")
    check(br08(bi(0)) == bi(8))
    val boct = parseButton("oct")
    check(boct(bi(123)) == bi(173) && boct(bi(173)) == bi(255))
    val bbksp = parseButton("bksp")
    check(bbksp(bi(26)) == bi(2) && bbksp(bi(2)) == bi(0) && bbksp(bi(0)) == bi(0))
    println("PASS individual button rules")

    // Full prompt example
    val example = "[9] [*9] [/2] [1->9] [oct] [bksp]"
    val expectedSet = setOf(
        0, 1, 2, 4, 5, 8, 9, 11, 13, 36, 40, 49, 81, 89, 99, 119, 121, 143, 729, 819, 891, 999
    ).map { bi(it.toLong()) }.toSet()
    val actualSet = reachableNumbers(parseButtons(example), 3)
    check(actualSet == expectedSet) { "FAIL example set:\nexpected=$expectedSet\nactual=$actualSet" }
    val actualSum = actualSet.fold(BigInteger.ZERO, BigInteger::add)
    check(actualSum == bi(4268)) { "FAIL example sum: expected 4268, got $actualSum" }
    println("PASS Part 1 example (${actualSet.size} numbers, sum = $actualSum)")

    val part2Set = reachableNumbers(parseButtons(example), maxPresses = null, maxValue = bi(9999))
    val part2Sum = part2Set.fold(BigInteger.ZERO, BigInteger::add)
    check(part2Sum == bi(35332647)) { "FAIL Part 2 example sum: expected 35332647, got $part2Sum" }
    println("PASS Part 2 example (${part2Set.size} numbers, sum = $part2Sum)")
}

fun main(args: Array<String>) {
    val arg = args.firstOrNull()
    if (arg == null || arg == "--test") {
        runTests()
        return
    }

    val input = when {
        arg == "-" -> System.`in`.bufferedReader().readText()
        File(arg).isFile -> File(arg).readText()
        "[" in arg -> arg
        else -> {
            System.err.println("File not found: $arg")
            exitProcess(1)
        }
    }

    val buttons = parseButtons(input)
    val part1 = reachableNumbers(buttons, maxPresses = 3)
    val part2 = reachableNumbers(buttons, maxPresses = null, maxValue = BigInteger.valueOf(9999))
    println("Part 1 (<= 3 presses): ${part1.size} numbers, sum = ${part1.fold(BigInteger.ZERO, BigInteger::add)}")
    println("Part 2 (<= 4 digits):  ${part2.size} numbers, sum = ${part2.fold(BigInteger.ZERO, BigInteger::add)}")
}
