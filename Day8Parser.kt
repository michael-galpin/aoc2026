class Day8Parser {
    fun parse(rawInput: String): Triple<String, Long, Int> {
        val map = rawInput.lines()
            .map { it.trim() }
            .filter { ":" in it }
            .associate { line ->
                val (k, v) = line.split(":", limit = 2)
                k.trim().lowercase() to v.trim()
            }
        return Triple(
            map.getValue("seed"),
            map.getValue("password start").toLong(),
            map.getValue("password length").toInt()
        )
    }
}
