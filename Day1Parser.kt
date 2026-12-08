import java.math.BigInteger

class Day1Parser {
    fun parse(rawInput: String): List<BigInteger> =
        rawInput.trim()
            .split(Regex("\\s+"))
            .filter { it.isNotEmpty() }
            .map(::BigInteger)
}
