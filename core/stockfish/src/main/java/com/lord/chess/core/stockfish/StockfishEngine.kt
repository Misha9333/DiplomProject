package com.lord.chess.core.stockfish

import android.content.Context
import java.io.BufferedReader
import java.io.File
import java.io.FileNotFoundException
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout

class StockfishEngine(
    private val context: Context,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val executableName: String = "libstockfish.so",
) : UciEngine {
    override val usesNativeEngine: Boolean = true

    private val mutex = Mutex()
    private var process: Process? = null
    private var reader: BufferedReader? = null
    private var writer: OutputStreamWriter? = null

    override suspend fun bestMove(fen: String, config: EngineConfig): EngineMove = mutex.withLock {
        ensureStarted()
        BotConfigMapper.uciOptionCommands(config).forEach { send(it) }
        send("isready")
        readUntil(timeoutMillis = 3_000L) { it == "readyok" }

        send("position fen $fen")
        send(BotConfigMapper.goCommand(config))

        val timeout = config.moveTimeMillis.coerceAtLeast(1_000L) + 5_000L
        val line = readUntil(timeoutMillis = timeout) { it.startsWith("bestmove ") }
        parseBestMove(line)
    }

    override suspend fun newGame() = mutex.withLock {
        ensureStarted()
        send("ucinewgame")
        send("isready")
        readUntil(timeoutMillis = 3_000L) { it == "readyok" }
        Unit
    }

    override fun close() {
        runCatching { writer?.write("quit\n") }
        runCatching { writer?.flush() }
        runCatching { process?.destroy() }
        writer = null
        reader = null
        process = null
    }

    private suspend fun ensureStarted() {
        if (process?.isAlive == true) return

        val executable = findExecutable()
            ?: throw EngineNotAvailableException()

        withContext(dispatcher) {
            process = ProcessBuilder(executable.absolutePath)
                .redirectErrorStream(true)
                .start()
            reader = BufferedReader(InputStreamReader(process!!.inputStream))
            writer = OutputStreamWriter(process!!.outputStream)
        }

        send("uci")
        readUntil(timeoutMillis = 5_000L) { it == "uciok" }
    }

    private fun findExecutable(): File? {
        val nativeLibrary = File(context.applicationInfo.nativeLibraryDir, executableName)
        if (nativeLibrary.exists()) return nativeLibrary

        val cachedCopy = File(context.filesDir, "engines/$executableName")
        if (cachedCopy.exists()) return cachedCopy

        return try {
            context.assets.open(executableName).use { input ->
                cachedCopy.parentFile?.mkdirs()
                cachedCopy.outputStream().use { output -> input.copyTo(output) }
            }
            cachedCopy.setExecutable(true)
            cachedCopy
        } catch (_: FileNotFoundException) {
            null
        }
    }

    private suspend fun send(command: String) {
        withContext(dispatcher) {
            val output = writer ?: error("Stockfish process is not started.")
            output.write(command)
            output.write('\n'.code)
            output.flush()
        }
    }

    private suspend fun readUntil(
        timeoutMillis: Long,
        predicate: (String) -> Boolean,
    ): String = withContext(dispatcher) {
        withTimeout(timeoutMillis) {
            val input = reader ?: error("Stockfish process is not started.")

            while (true) {
                val line = input.readLine()
                    ?: error("Stockfish process closed unexpectedly.")

                if (predicate(line)) return@withTimeout line
            }

            error("Unreachable")
        }
    }

    private fun parseBestMove(line: String): EngineMove {
        val parts = line.split(" ")
        val bestMove = parts.getOrNull(1)
            ?: error("Cannot parse best move from: $line")
        if (bestMove == "(none)") {
            return EngineMove(bestMove = bestMove)
        }
        val ponderMove = parts
            .indexOf("ponder")
            .takeIf { it >= 0 }
            ?.let { index -> parts.getOrNull(index + 1) }
        return EngineMove(bestMove = bestMove, ponderMove = ponderMove)
    }

    companion object {
        fun isBinaryAvailable(context: Context, executableName: String = "libstockfish.so"): Boolean {
            val nativeLibrary = File(context.applicationInfo.nativeLibraryDir, executableName)
            if (nativeLibrary.exists()) return true

            val cachedCopy = File(context.filesDir, "engines/$executableName")
            if (cachedCopy.exists()) return true

            return try {
                context.assets.open(executableName).close()
                true
            } catch (_: FileNotFoundException) {
                false
            }
        }
    }
}
