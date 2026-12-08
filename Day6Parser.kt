class Day6Parser {
    fun parse(rawInput: String): Map<String, Set<String>> {
        val adj = mutableMapOf<String, MutableSet<String>>()
        for (token in rawInput.trim().split(Regex("\\s+"))) {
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
}
