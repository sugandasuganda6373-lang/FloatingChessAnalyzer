package com.example.floatingchess

import android.content.Context
import java.io.File

class StockfishEngine(private val context: Context) {
    private var process: Process? = null

    @Synchronized fun analyze(fen: String): String {
        if (!fen.matches(Regex("^[rnbqkpRNBQKP1-8/]+ [wb] (KQkq|-|[KQkq]+) (-|[a-h][36]) \\d+ \\d+$"))) {
            return "That FEN doesn't look valid. Copy the full FEN string and try again."
        }
        return try {
            val engineFile = File(context.filesDir, "stockfish")
            if (!engineFile.exists()) return "Stockfish engine is missing from this build."
            engineFile.setExecutable(true)
            process = ProcessBuilder(engineFile.absolutePath).redirectErrorStream(true).start()
            val writer = process!!.outputStream.bufferedWriter()
            val reader = process!!.inputStream.bufferedReader()
            fun send(s: String) { writer.write(s); writer.newLine(); writer.flush() }
            fun waitFor(token: String, maxLines: Int = 10000): List<String> {
                val lines = mutableListOf<String>()
                repeat(maxLines) {
                    val line = reader.readLine() ?: return lines
                    lines.add(line)
                    if (line.contains(token)) return lines
                }
                return lines
            }
            send("uci"); waitFor("uciok")
            send("isready"); waitFor("readyok")
            send("ucinewgame")
            send("position fen $fen")
            send("go depth 12")
            val lines = waitFor("bestmove", 100000)
            val best = lines.lastOrNull { it.startsWith("bestmove ") } ?: return "No best move returned."
            val info = lines.lastOrNull { it.startsWith("info ") && it.contains(" score ") }
            val score = info?.let {
                Regex("score (cp|mate) (-?\\d+)").find(it)?.let { m ->
                    if (m.groupValues[1] == "mate") "Mate in ${m.groupValues[2]}"
                    else "Evaluation: ${"%.2f".format(m.groupValues[2].toInt() / 100.0)}"
                }
            } ?: "Evaluation unavailable"
            "${best.substringBefore(" ponder")}\n$score\nDepth 12"
        } catch (e: Exception) {
            "Engine error: ${e.message ?: "unknown error"}"
        } finally {
            try { process?.destroy() } catch (_: Exception) {}
            process = null
        }
    }

    fun close() { try { process?.destroy() } catch (_: Exception) {} }
}
