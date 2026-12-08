class Day4Parser {
    fun parse(rawInput: String): List<String> =
        rawInput.lines().map { it.trim() }.filter { it.isNotEmpty() }
}
