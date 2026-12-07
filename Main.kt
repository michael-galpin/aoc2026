import java.io.File
import java.math.BigInteger
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import kotlin.system.exitProcess

private const val DEFAULT_URL = "https://adventofcode.com/2026/day/1/input"

fun main(args: Array<String>) {
    val part = args.indexOfFirst { it == "-p" || it == "--part" }
        .takeIf { it >= 0 }?.let { args.getOrNull(it + 1)?.lowercase() } ?: "both"
    require(part in setOf("1", "2", "both")) { "Invalid --part '$part' (expected 1, 2, or both)." }

    val source = args.filterIndexed { i, arg ->
        arg != "-p" && arg != "--part" && args.getOrNull(i - 1) !in setOf("-p", "--part")
    }.firstOrNull() ?: DEFAULT_URL

    val freqs = readInput(source).trim().split(Regex("\\s+"))
        .filter { it.isNotEmpty() }
        .map(::BigInteger)
        .groupingBy { it }
        .eachCount()

    if (freqs.size < 3) {
        System.err.println("Need at least 3 distinct numbers, found ${freqs.size}.")
        exitProcess(1)
    }

    if (part == "1" || part == "both") printResult("Part 1 (most frequent)", freqs, descending = true)
    if (part == "2" || part == "both") printResult("Part 2 (least frequent)", freqs, descending = false)
}

private fun printResult(label: String, freqs: Map<BigInteger, Int>, descending: Boolean) {
    val cmp = compareBy<Map.Entry<BigInteger, Int>> { it.value }.thenBy { it.key }
    val top3 = freqs.entries.sortedWith(if (descending) cmp.reversed() else cmp).take(3)
    val product = top3.fold(BigInteger.ONE) { acc, (n, _) -> acc * n }
    println("$label: ${top3.joinToString { "${it.key} (${it.value}x)" }} -> $product")
}

private fun readInput(source: String): String = when {
    source == "-" -> System.`in`.bufferedReader().readText()
    source.startsWith("http://") || source.startsWith("https://") -> fetchUrl(source)
    else -> File(source).readText()
}

private fun fetchUrl(url: String): String {
    val req = HttpRequest.newBuilder(URI.create(url)).header("User-Agent", "aoc2026-day1-kotlin")
    System.getenv("AOC_SESSION")?.trim()?.takeIf { it.isNotEmpty() }?.let { req.header("Cookie", "session=$it") }
    val res = HttpClient.newHttpClient().send(req.build(), HttpResponse.BodyHandlers.ofString())
    check(res.statusCode() == 200) { "HTTP ${res.statusCode()} from $url (set AOC_SESSION or pass a file path)." }
    return res.body()
}
