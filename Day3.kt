import java.io.File
import kotlin.system.exitProcess

fun countSquares(grid: List<String>): Long {
    val h = grid.size
    var count = 0L
    for (r in 0 until h) {
        val row = grid[r]
        val cols = row.indices.filter { row[it] == '#' }
        for (i in cols.indices) {
            val c1 = cols[i]
            for (j in i + 1 until cols.size) {
                val c2 = cols[j]
                val r2 = r + (c2 - c1)
                if (r2 < h && c2 < grid[r2].length && grid[r2][c1] == '#' && grid[r2][c2] == '#') {
                    count++
                }
            }
        }
    }
    return count
}

fun countAllSquares(grid: List<String>): Long {
    val h = grid.size
    val w = grid.maxOfOrNull { it.length } ?: 0
    val isTree = BooleanArray(h * w)
    val treeR = IntArray(h * w)
    val treeC = IntArray(h * w)
    var n = 0
    for (r in 0 until h) {
        val row = grid[r]
        for (c in row.indices) {
            if (row[c] == '#') {
                isTree[r * w + c] = true
                treeR[n] = r
                treeC[n] = c
                n++
            }
        }
    }

    var count = 0L
    for (i in 0 until n) {
        val r1 = treeR[i]
        val c1 = treeC[i]
        for (j in i + 1 until n) {
            val r2 = treeR[j]
            val c2 = treeC[j]
            val dr = r2 - r1
            val dc = c2 - c1
            if (dc <= 0) continue
            val r4 = r1 + dc
            val c4 = c1 - dr
            val r3 = r2 + dc
            val c3 = c2 - dr
            if (r3 < h && r4 < h && c4 >= 0 && c3 >= 0 && c3 < w && c4 < w &&
                isTree[r3 * w + c3] && isTree[r4 * w + c4]
            ) {
                count++
            }
        }
    }
    return count
}

private fun runTests() {
    val part1Cases = listOf(
        listOf("#...#", ".....", ".....", ".....", "#...#") to 1L,
        listOf(".#..#", ".....", ".....", ".#..#", ".....") to 1L,
        listOf(".....", ".....", ".##..", ".##..", ".....") to 1L,
        listOf("#.###", ".##.#", "##.##", ".#.#.", ".##.#") to 1L,
        listOf("#..#", ".##.", ".##.", "#..#") to 2L,
        listOf("#...#", ".....", "..#.#", ".....", "#.#.#") to 2L,
        listOf("#...#..", ".......", "..#...#", ".......", "#...#..", ".......", "..#...#") to 2L,
        listOf(".##..", ".##.#", ".....", "#.##.", "..##.") to 2L,
        listOf("#.#.#", ".....", "#.#.#", ".....", "#.#.#") to 5L,
        listOf("#####", "#####", "#####", "#####", "#####") to 30L
    )
    val part2Cases = listOf(
        listOf("#...#", ".....", ".....", ".....", "#...#") to 1L,
        listOf(".#...", "....#", ".....", "#....", "...#.") to 1L,
        listOf("..#..", ".....", "#...#", ".....", "..#..") to 1L,
        listOf("....#..", ".......", "#......", ".......", "......#", ".......", "..#....") to 1L,
        listOf("#..#..#", ".......", ".......", "#..#..#", ".......", ".......", "#..#..#") to 6L,
        listOf("..#....", "....#..", ".#....#", "...#...", "#....#.", "..#....", "....#..") to 6L,
        listOf("#.###", ".##.#", "##.##", ".#.#.", ".##.#") to 5L,
        List(7) { "#######" } to 196L
    )
    part1Cases.forEachIndexed { i, (g, exp) ->
        val got = countSquares(g)
        check(got == exp) { "Part 1 #${i + 1} FAIL: expected $exp, got $got" }
    }
    part2Cases.forEachIndexed { i, (g, exp) ->
        val got = countAllSquares(g)
        check(got == exp) { "Part 2 #${i + 1} FAIL: expected $exp, got $got" }
    }
    println("All ${part1Cases.size} Part 1 and ${part2Cases.size} Part 2 tests passed.")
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
    }.filter { it.isNotBlank() }

    println("Part 1 (grid-aligned squares): ${countSquares(lines)}")
    println("Part 2 (all rotated squares):  ${countAllSquares(lines)}")
}
