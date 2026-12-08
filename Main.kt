import java.io.File
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import kotlin.system.exitProcess

interface DaySolver {
    val day: Int
    val defaultInput: String
    fun part1(rawInput: String): String
    fun part2(rawInput: String): String
    fun runTests()
}

class Main(private val solvers: Map<Int, DaySolver>) {
    fun run(args: Array<String>) {
        if (args.isEmpty() || args.contains("-h") || args.contains("--help")) {
            printUsage()
            return
        }

        if (args[0] == "--test") {
            val dayNum = args.getOrNull(1)?.toIntOrNull()
            if (dayNum != null) {
                runDayTests(requireSolver(dayNum))
            } else {
                solvers.toSortedMap().values.forEach(::runDayTests)
                println("All day tests passed.")
            }
            return
        }

        if (args[0] == "--all") {
            for (solver in solvers.toSortedMap().values) {
                if (File(solver.defaultInput).isFile) {
                    runDay(solver, solver.defaultInput, "both")
                } else {
                    println("=== Day ${solver.day} === (skipped: ${solver.defaultInput} not found)")
                }
            }
            return
        }

        val dayNum = args[0].toIntOrNull() ?: fail("Invalid day '${args[0]}'.")
        val solver = requireSolver(dayNum)

        var part = "both"
        var source: String? = null
        var i = 1
        while (i < args.size) {
            when (val arg = args[i]) {
                "-p", "--part" -> {
                    part = args.getOrNull(i + 1)?.lowercase()
                        ?: fail("Missing value for $arg (expected 1, 2, or both).")
                    if (part !in setOf("1", "2", "both")) fail("Invalid part '$part'.")
                    i += 2
                }
                else -> {
                    if (source != null) fail("Unexpected extra argument: '$arg'.")
                    source = arg
                    i += 1
                }
            }
        }

        runDay(solver, source ?: solver.defaultInput, part)
    }

    private fun runDayTests(solver: DaySolver) {
        println("--- Testing Day ${solver.day} ---")
        solver.runTests()
    }

    private fun runDay(solver: DaySolver, source: String, part: String) {
        val rawInput = loadInput(source)
        println("=== Day ${solver.day} ($source) ===")
        if (part == "1" || part == "both") println("Part 1: ${solver.part1(rawInput)}")
        if (part == "2" || part == "both") println("Part 2: ${solver.part2(rawInput)}")
    }

    private fun requireSolver(day: Int): DaySolver =
        solvers[day] ?: fail("No solver registered for Day $day. Available: ${solvers.keys.sorted()}")

    private fun loadInput(source: String): String = when {
        source == "-" -> System.`in`.bufferedReader().readText()
        source.startsWith("http://") || source.startsWith("https://") -> fetchUrl(source)
        File(source).isFile -> File(source).readText()
        else -> fail("File not found: $source")
    }

    private fun fetchUrl(url: String): String {
        val req = HttpRequest.newBuilder(URI.create(url)).header("User-Agent", "aoc2026-kotlin")
        System.getenv("AOC_SESSION")?.trim()?.takeIf { it.isNotEmpty() }?.let {
            req.header("Cookie", "session=$it")
        }
        val res = HttpClient.newHttpClient().send(req.build(), HttpResponse.BodyHandlers.ofString())
        if (res.statusCode() != 200) {
            fail("HTTP ${res.statusCode()} from $url (set AOC_SESSION or pass a local file path).")
        }
        return res.body()
    }

    private fun fail(message: String): Nothing {
        System.err.println("Error: $message")
        exitProcess(1)
    }

    private fun printUsage() {
        println(
            """
            Usage:
              java -jar aoc2026.jar --test [day]
              java -jar aoc2026.jar --all
              java -jar aoc2026.jar <day> [--part 1|2|both] [file|-|url]
            """.trimIndent()
        )
    }
}

fun main(args: Array<String>) {
    val solvers = listOf<DaySolver>(
        Day1(), Day2(), Day3(), Day4(), Day5(), Day6(), Day7(), Day8()
    ).associateBy { it.day }
    Main(solvers).run(args)
}
