import java.io.File
import kotlin.system.exitProcess

fun parseGraph(input: String): Map<String, Set<String>> {
    val adj = mutableMapOf<String, MutableSet<String>>()
    for (token in input.trim().split(Regex("\\s+"))) {
        if (token.isEmpty()) continue
        val (u, rest) = token.split("-", limit = 2)
        val uSet = adj.getOrPut(u) { mutableSetOf() }
        for (v in rest.split(",")) {
            if (v.isEmpty()) continue
            uSet.add(v)
            adj.getOrPut(v) { mutableSetOf() }.add(u)
        }
    }
    return adj
}

fun findCenter(adj: Map<String, Set<String>>): String {
    var frontier = adj.entries.filter { it.value.size < 4 }.map { it.key }
    val visited = frontier.toMutableSet()
    var lastLayer = frontier

    while (frontier.isNotEmpty()) {
        lastLayer = frontier
        val next = mutableListOf<String>()
        for (u in frontier) {
            for (v in adj.getValue(u)) {
                if (visited.add(v)) next.add(v)
            }
        }
        frontier = next
    }

    check(lastLayer.size == 1) { "Expected a unique center, found ${lastLayer.size}: $lastLayer" }
    return lastLayer.single()
}

fun unfoldGrid(adj: Map<String, Set<String>>): Map<String, Pair<Int, Int>> {
    val start = adj.entries.first { it.value.size == 2 }.key
    val visited = mutableSetOf(start)
    val row0 = mutableListOf(start)

    // Walk along one border from the starting corner to the next corner
    var cur = adj.getValue(start).first()
    visited.add(cur)
    row0.add(cur)
    while (adj.getValue(cur).size != 2) {
        cur = adj.getValue(cur).single { it !in visited && adj.getValue(it).size < 4 }
        visited.add(cur)
        row0.add(cur)
    }

    val n = row0.size
    val rows = mutableListOf<List<String>>(row0)
    for (r in 1 until n) {
        val prevRow = rows[r - 1]
        val nextRow = prevRow.map { above ->
            val below = adj.getValue(above).single { it !in visited }
            visited.add(below)
            below
        }
        rows.add(nextRow)
    }

    check(visited.size == adj.size) { "Unfolded ${visited.size} lights, expected ${adj.size}" }
    return buildMap(adj.size) {
        for (r in 0 until n) {
            for (c in 0 until n) put(rows[r][c], r to c)
        }
    }
}

fun findCoordinates(
    localPos: Map<String, Pair<Int, Int>>,
    anchors: List<Pair<String, Pair<Int, Int>>>,
    targetId: String
): Pair<Int, Int> {
    val transforms: List<(Pair<Int, Int>) -> Pair<Int, Int>> = buildList {
        for (sr in listOf(1, -1)) {
            for (sc in listOf(1, -1)) {
                add { (r, c) -> (sr * r) to (sc * c) }
                add { (r, c) -> (sr * c) to (sc * r) }
            }
        }
    }

    val (firstId, firstWorld) = anchors.first()
    val firstLocal = localPos.getValue(firstId)

    val matches = transforms.mapNotNull { transform ->
        val (u0, v0) = transform(firstLocal)
        val tx = firstWorld.first - u0
        val ty = firstWorld.second - v0
        val ok = anchors.all { (id, world) ->
            val (u, v) = transform(localPos.getValue(id))
            u + tx == world.first && v + ty == world.second
        }
        if (ok) {
            val (ut, vt) = transform(localPos.getValue(targetId))
            (ut + tx) to (vt + ty)
        } else null
    }.distinct()

    check(matches.size == 1) { "Expected unique orientation match, found ${matches.size}: $matches" }
    return matches.single()
}

private fun runTests() {
    val example = "7-8 6-9,8 1-4,6 5-7,6,2 9-2,4 3-1 8-3"
    val adj3 = parseGraph(example)
    val center3 = findCenter(adj3)
    check(center3 == "6") { "FAIL Part 1 3x3 example: expected 6, got $center3" }
    println("PASS Part 1 3x3 example -> $center3")

    val coord7 = findCoordinates(
        unfoldGrid(adj3),
        listOf("1" to (11 to 20), "2" to (10 to 22), "3" to (12 to 20)),
        "7"
    )
    check(coord7 == (12 to 22)) { "FAIL Part 2 3x3 example: expected (12, 22), got $coord7" }
    println("PASS Part 2 3x3 example -> ${coord7.first},${coord7.second}")

    // 5x5 grid with IDs 1..25 (center is 13)
    val edges5 = buildList {
        for (r in 0 until 5) {
            for (c in 0 until 5) {
                val id = r * 5 + c + 1
                val nbrs = mutableListOf<Int>()
                if (c + 1 < 5) nbrs.add(id + 1)
                if (r + 1 < 5) nbrs.add(id + 5)
                if (nbrs.isNotEmpty()) add("$id-${nbrs.joinToString(",")}")
            }
        }
    }.joinToString("\n")
    val center5 = findCenter(parseGraph(edges5))
    check(center5 == "13") { "FAIL 5x5 grid: expected 13, got $center5" }
    println("PASS Part 1 5x5 grid -> $center5")
    println("All 3 tests passed.")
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
        else -> {
            System.err.println("File not found: $arg")
            exitProcess(1)
        }
    }

    val adj = parseGraph(input)
    println("Lights: ${adj.size}")
    println("Part 1 - Center light ID: ${findCenter(adj)}")

    val anchors = listOf("1" to (47 to 30), "2" to (29 to 59), "3" to (56 to 35))
    val coord = findCoordinates(unfoldGrid(adj), anchors, "2026")
    println("Part 2 - Light 2026 coordinates: ${coord.first},${coord.second}")
}
