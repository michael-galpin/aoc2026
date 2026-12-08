class Day7Parser {
    private val atRe = Regex("""^([A-Z]+) is at ([+-]?\d+),([+-]?\d+)$""")
    private val fromRe = Regex("""^([A-Z]+) is ([+-]?\d+),([+-]?\d+) from ([A-Z]+)$""")
    private val betweenRe = Regex("""^([A-Z]+) is between ([A-Z]+) and ([A-Z]+)$""")

    fun parse(rawInput: String): List<Triple<Map<String, Double>, Double, Double>> {
        return rawInput.lines()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .map { s ->
                atRe.matchEntire(s)?.let { m ->
                    val (name, x, y) = m.destructured
                    return@map Triple(mapOf(name to 1.0), x.toDouble(), y.toDouble())
                }
                fromRe.matchEntire(s)?.let { m ->
                    val (yName, dx, dy, xName) = m.destructured
                    val coeffs = mutableMapOf<String, Double>()
                    coeffs[yName] = (coeffs[yName] ?: 0.0) + 1.0
                    coeffs[xName] = (coeffs[xName] ?: 0.0) - 1.0
                    return@map Triple(coeffs, dx.toDouble(), dy.toDouble())
                }
                betweenRe.matchEntire(s)?.let { m ->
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
}
