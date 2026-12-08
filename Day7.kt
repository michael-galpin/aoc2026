import kotlin.math.abs
import kotlin.math.roundToLong

class Day7(private val parser: Day7Parser = Day7Parser()) : DaySolver {
    override val day = 7
    override val defaultInput = "input07.txt"

    override fun part1(rawInput: String): String = formatCoord(solveLocation(parser.parse(rawInput), "SHOVEL"))

    override fun part2(rawInput: String): String = formatCoord(solveLocation(parser.parse(rawInput), "X"))

    fun solveLocation(
        allEqs: List<Triple<Map<String, Double>, Double, Double>>,
        target: String
    ): Pair<Long, Long> {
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

        val mat = Array(m) { row ->
            val arr = DoubleArray(n + 2)
            val (coeffs, bx, by) = eqs[row]
            for ((v, c) in coeffs) arr[varIndex.getValue(v)] = c
            arr[n] = bx
            arr[n + 1] = by
            arr
        }

        val pivotRowForCol = gaussJordanRref(mat, n)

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

    /**
     * Reduces augmented matrix [mat] (with [numVars] variable columns) to Reduced Row Echelon Form
     * in place using partial pivoting, and returns the pivot row index for each variable column (-1 if free).
     */
    fun gaussJordanRref(mat: Array<DoubleArray>, numVars: Int, eps: Double = 1e-9): IntArray {
        val numRows = mat.size
        val numCols = if (numRows == 0) 0 else mat[0].size
        val pivotRowForCol = IntArray(numVars) { -1 }
        var r = 0
        for (col in 0 until numVars) {
            if (r >= numRows) break
            var best = r
            for (i in r + 1 until numRows) {
                if (abs(mat[i][col]) > abs(mat[best][col])) best = i
            }
            if (abs(mat[best][col]) < eps) continue

            val tmp = mat[r]; mat[r] = mat[best]; mat[best] = tmp
            val piv = mat[r][col]
            for (j in col until numCols) mat[r][j] /= piv

            for (i in 0 until numRows) {
                if (i == r) continue
                val factor = mat[i][col]
                if (abs(factor) < eps) continue
                for (j in col until numCols) mat[i][j] -= factor * mat[r][j]
            }
            pivotRowForCol[col] = r
            r++
        }
        return pivotRowForCol
    }

    private fun formatCoord(coord: Pair<Long, Long>): String = "${coord.first},${coord.second}"

    override fun runTests() {
        val example = """
            A is at 10606,13707
            B is +17,-161 from A
            C is -91,+60 from D
            E is at 10379,13888
            G is +0,-0 from H
            SHOVEL is between F and C
            F is at 9960,13817
            D is between E and B
        """.trimIndent()
        check(part1(example) == "10185,13797") { "Day 7 example failed: ${part1(example)}" }

        val coupled = """
            A is at 0,0
            B is between A and X
            X is +10,+20 from B
        """.trimIndent()
        check(part2(coupled) == "20,40") { "Day 7 coupled failed: ${part2(coupled)}" }
        println("PASS Day 7 (prompt example & coupled system)")
    }
}
