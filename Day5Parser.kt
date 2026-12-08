import java.math.BigInteger

class Day5Parser {
    private val buttonRegex = Regex("\\[([^\\]]+)]")

    fun parseButton(spec: String): (BigInteger) -> BigInteger {
        return when {
            spec == "oct" -> { v -> BigInteger(v.toString(8)) }
            spec == "bksp" -> { v -> v / BigInteger.TEN }
            spec.startsWith("*") -> {
                val factor = BigInteger(spec.drop(1))
                return { v -> v * factor }
            }
            spec.startsWith("/") -> {
                val divisor = BigInteger(spec.drop(1))
                return { v -> v / divisor }
            }
            "->" in spec -> {
                val (from, to) = spec.split("->", limit = 2)
                return { v -> BigInteger(v.toString().replace(from, to)) }
            }
            else -> {
                val append = BigInteger(spec)
                return { v -> if (v == BigInteger.ZERO) append else BigInteger("$v$spec") }
            }
        }
    }

    fun parse(rawInput: String): List<(BigInteger) -> BigInteger> =
        buttonRegex.findAll(rawInput).map { parseButton(it.groupValues[1].trim()) }.toList()
}
