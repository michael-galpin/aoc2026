class Day6(private val parser: Day6Parser = Day6Parser()) : DaySolver {
    override val day = 6
    override val defaultInput = "input06.txt"

    override fun part1(rawInput: String): String =
        findCenter(parser.parse(rawInput))

    override fun part2(rawInput: String): String {
        val anchors = listOf("1" to (47 to 30), "2" to (29 to 59), "3" to (56 to 35))
        val (x, y) = findCoordinates(unfoldGrid(parser.parse(rawInput)), anchors, "2026")
        return "$x,$y"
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
            val nextRow = rows[r - 1].map { above ->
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

    override fun runTests() {
        val example = "7-8 6-9,8 1-4,6 5-7,6,2 9-2,4 3-1 8-3"
        val adj3 = parser.parse(example)
        check(findCenter(adj3) == "6")
        val coord7 = findCoordinates(
            unfoldGrid(adj3),
            listOf("1" to (11 to 20), "2" to (10 to 22), "3" to (12 to 20)),
            "7"
        )
        check(coord7 == (12 to 22))
        println("PASS Day 6 (Part 1 & Part 2)")
    }
}
