import java.io.File
import kotlin.math.abs
import kotlin.math.roundToLong
import kotlin.system.exitProcess

private val AT_RE = Regex("""^([A-Z]+) is at ([+-]?\d+),([+-]?\d+)$""")
private val FROM_RE = Regex("""^([A-Z]+) is ([+-]?\d+),([+-]?\d+) from ([A-Z]+)$""")
private val BETWEEN_RE = Regex("""^([A-Z]+) is between ([A-Z]+) and ([A-Z]+)$""")

private fun parseEquations(lines: List<String>): List<Triple<Map<String, Double>, Double, Double>> {
    return lines.map { line ->
        val s = line.trim()
        AT_RE.matchEntire(s)?.let { m ->
            val (name, x, y) = m.destructured
            return@map Triple(mapOf(name to 1.0), x.toDouble(), y.toDouble())
        }
        FROM_RE.matchEntire(s)?.let { m ->
            val (yName, dx, dy, xName) = m.destructured
            val coeffs = mutableMapOf<String, Double>()
            coeffs[yName] = (coeffs[yName] ?: 0.0) + 1.0
            coeffs[xName] = (coeffs[xName] ?: 0.0) - 1.0
            return@map Triple(coeffs, dx.toDouble(), dy.toDouble())
        }
        BETWEEN_RE.matchEntire(s)?.let { m ->
            val (z, x, y) = m.destructured
            val coeffs = mutableMapOf<String, Double>()
            coeffs[z] = (coeffs[z] ?: 0.0) + 2.0
            coeffs[x] = (coeffs[x] ?: 0.0) - 1.0
            coeffs[y] = (coeffs[y] ?: 0.0) - 1.0
            return@map Triple(coeffs, 0.0, 0.0)
        }
        error("Unrecognized instruction: $s")
    }
}

fun solveLocation(lines: List<String>, target: String = "SHOVEL"): Pair<Long, Long> {
    val allEqs = parseEquations(lines)

    // Restrict to the connected component containing `target`
    val adj = mutableMapOf<String, MutableSet<String>>()
    for ((coeffs, _, _) in allEqs) {
        val vars = coeffs.keys.toList()
        for (v in vars) adj.getOrPut(v) { mutableSetOf() }.addAll(vars)
    }
    require(target in adj) { "Target '$target' not found in instructions." }

    val comp = linkedSetOf(target)
    val queue = ArrayDeque<String>().apply { add(target) }
    while (queue.isNotEmpty()) {
        val u = queue.removeFirst()
        for (v in adj[u].orEmpty()) {
            if (comp.add(v)) queue.add(v)
        }
    }

    val varIndex = comp.withIndex().associate { (i, v) -> v to i }
    val eqs = allEqs.filter { (coeffs, _, _) -> coeffs.keys.all { it in varIndex } }
    val n = varIndex.size
    val m = eqs.size

    // Build augmented matrix [A | bx | by]
    val mat = Array(m) { row ->
        val arr = DoubleArray(n + 2)
        val (coeffs, bx, by) = eqs[row]
        for ((v, c) in coeffs) arr[varIndex.getValue(v)] = c
        arr[n] = bx
        arr[n + 1] = by
        arr
    }

    // Gauss-Jordan elimination to RREF with partial pivoting
    val eps = 1e-9
    val pivotRowForCol = IntArray(n) { -1 }
    var r = 0
    for (col in 0 until n) {
        if (r >= m) break
        var best = r
        for (i in r + 1 until m) {
            if (abs(mat[i][col]) > abs(mat[best][col])) best = i
        }
        if (abs(mat[best][col]) < eps) continue

        val tmp = mat[r]; mat[r] = mat[best]; mat[best] = tmp
        val piv = mat[r][col]
        for (j in col until n + 2) mat[r][j] /= piv

        for (i in 0 until m) {
            if (i == r) continue
            val factor = mat[i][col]
            if (abs(factor) < eps) continue
            for (j in col until n + 2) mat[i][j] -= factor * mat[r][j]
        }
        pivotRowForCol[col] = r
        r++
    }

    val targetCol = varIndex.getValue(target)
    val pr = pivotRowForCol[targetCol]
    check(pr >= 0) { "Target '$target' is underdetermined." }
    for (j in 0 until n) {
        if (j != targetCol) check(abs(mat[pr][j]) < 1e-6) {
            "Target '$target' depends on free variable at col $j."
        }
    }

    val rx = mat[pr][n]
    val ry = mat[pr][n + 1]
    val lx = rx.roundToLong()
    val ly = ry.roundToLong()
    check(abs(rx - lx) < 1e-4 && abs(ry - ly) < 1e-4) {
        "Non-integer coordinates for '$target': ($rx, $ry)"
    }
    return lx to ly
}

private fun runTests() {
    val example = """
        A is at 10606,13707
        B is +17,-161 from A
        C is -91,+60 from D
        E is at 10379,13888
        G is +0,-0 from H
        SHOVEL is between F and C
        F is at 9960,13817
        D is between E and B
    """.trimIndent().lines()

    val ans = solveLocation(example, "SHOVEL")
    check(ans == (10185L to 13797L)) { "FAIL example: expected (10185, 13797), got $ans" }
    println("PASS prompt example -> ${ans.first},${ans.second}")

    // Test coupled / bidirectional equations (A=0,0; B is between A and C; C is +10,+20 from B -> B=10,20, C=20,40)
    val coupled = listOf(
        "A is at 0,0",
        "B is between A and SHOVEL",
        "SHOVEL is +10,+20 from B"
    )
    val ansCoupled = solveLocation(coupled, "SHOVEL")
    check(ansCoupled == (20L to 40L)) { "FAIL coupled: expected (20, 40), got $ansCoupled" }
    println("PASS coupled equations -> ${ansCoupled.first},${ansCoupled.second}")
    println("All 2 tests passed.")
}

fun main(args: Array<String>) {
    val arg = args.firstOrNull()
    if (arg == null || arg == "--test") {
        runTests()
        return
    }
    if (arg == "-h" || arg == "--help") {
        println("Usage: java -jar day7.jar <file|-> [target]")
        return
    }

    val target = args.getOrNull(1) ?: "SHOVEL"
    val lines = when {
        arg == "-" -> System.`in`.bufferedReader().readLines()
        File(arg).isFile -> File(arg).readLines()
        else -> {
            System.err.println("File not found: $arg")
            exitProcess(1)
        }
    }.filter { it.isNotBlank() }

    val (x, y) = solveLocation(lines, target)
    println("$target coordinates: $x,$y")
}
