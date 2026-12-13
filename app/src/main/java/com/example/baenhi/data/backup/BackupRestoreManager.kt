package com.example.baenhi.data.backup

import android.content.Context
import android.net.Uri
import com.example.baenhi.data.database.CalculationHistoryEntity
import com.example.baenhi.data.database.CaltapeEntity
import com.example.baenhi.data.database.EventEntity
import com.example.baenhi.data.repository.AppRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter

class BackupRestoreManager(private val repository: AppRepository) {

    private companion object {
        /** Safety cap so a huge/hostile file cannot flood the database. */
        const val MAX_RESTORE_ITEMS = 10_000
    }

    suspend fun exportBackup(context: Context, uri: Uri): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val root = JSONObject()
            root.put("version", 1)
            root.put("appName", "Baenhi")
            root.put("exportedAt", System.currentTimeMillis())

            // Events
            val events = repository.getAllEventsList()
            val eventsArray = JSONArray()
            for (e in events) {
                val obj = JSONObject()
                obj.put("dateString", e.dateString)
                obj.put("title", e.title)
                obj.put("description", e.description)
                obj.put("timeString", e.timeString)
                obj.put("createdAt", e.createdAt)
                eventsArray.put(obj)
            }
            root.put("events", eventsArray)

            // Caltape
            val tapes = repository.getAllTapeItemsList()
            val tapeArray = JSONArray()
            for (t in tapes) {
                val obj = JSONObject()
                obj.put("stepIndex", t.stepIndex)
                obj.put("operator", t.operator)
                obj.put("operand", t.operand)
                obj.put("runningTotal", t.runningTotal)
                obj.put("note", t.note)
                obj.put("timestamp", t.timestamp)
                tapeArray.put(obj)
            }
            root.put("caltape", tapeArray)

            // Calculator History
            val history = repository.getAllCalcHistoryList()
            val historyArray = JSONArray()
            for (h in history) {
                val obj = JSONObject()
                obj.put("expression", h.expression)
                obj.put("result", h.result)
                obj.put("timestamp", h.timestamp)
                obj.put("isScientific", h.isScientific)
                historyArray.put(obj)
            }
            root.put("calcHistory", historyArray)

            context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                OutputStreamWriter(outputStream).use { writer ->
                    writer.write(root.toString(2))
                }
            } ?: return@withContext Result.failure(Exception("Unable to open output stream"))

            Result.success(Unit)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun restoreBackup(context: Context, uri: Uri): Result<Int> = withContext(Dispatchers.IO) {
        try {
            val jsonString = context.contentResolver.openInputStream(uri)?.use { inputStream ->
                BufferedReader(InputStreamReader(inputStream)).use { reader ->
                    reader.readText()
                }
            } ?: return@withContext Result.failure(Exception("Unable to open input stream"))

            val root = JSONObject(jsonString)
            require(listOf("events", "caltape", "calcHistory").any { root.has(it) }) { "Not a Baenhi backup" }
            val count = repository.transaction {
                var totalRestored = 0

                // Restore Events
                if (root.has("events")) {
                    val eventsArray = root.getJSONArray("events")
                    for (i in 0 until minOf(eventsArray.length(), MAX_RESTORE_ITEMS)) {
                        val obj = eventsArray.optJSONObject(i) ?: continue
                        val dateString = obj.optString("dateString", "")
                        val title = obj.optString("title", "").trim()
                        // Skip junk rows from a hand-edited/corrupt backup instead
                        // of inserting events that can never be displayed.
                        val validDate = runCatching { java.time.LocalDate.parse(dateString) }.isSuccess
                        if (!validDate || title.isEmpty()) continue
                        repository.insertEvent(
                            EventEntity(
                                dateString = dateString,
                                title = title,
                                description = obj.optString("description", ""),
                                timeString = obj.optString("timeString", ""),
                                createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                            )
                        )
                        totalRestored++
                    }
                }

                // Restore Caltape
                if (root.has("caltape")) {
                    val tapeArray = root.getJSONArray("caltape")
                    for (i in 0 until minOf(tapeArray.length(), MAX_RESTORE_ITEMS)) {
                        val obj = tapeArray.optJSONObject(i) ?: continue
                        if (!obj.optDouble("operand", 0.0).isFinite() ||
                            !obj.optDouble("runningTotal", 0.0).isFinite()
                        ) continue
                        repository.insertTapeItem(
                            CaltapeEntity(
                                stepIndex = obj.optInt("stepIndex", i),
                                operator = obj.optString("operator", "+"),
                                operand = obj.optDouble("operand", 0.0),
                                runningTotal = obj.optDouble("runningTotal", 0.0),
                                note = obj.optString("note", ""),
                                timestamp = obj.optLong("timestamp", System.currentTimeMillis())
                            )
                        )
                        totalRestored++
                    }
                }

                // Restore History
                if (root.has("calcHistory")) {
                    val historyArray = root.getJSONArray("calcHistory")
                    for (i in 0 until minOf(historyArray.length(), MAX_RESTORE_ITEMS)) {
                        val obj = historyArray.optJSONObject(i) ?: continue
                        if (obj.optString("expression", "").isBlank()) continue
                        repository.insertCalcHistory(
                            CalculationHistoryEntity(
                                expression = obj.optString("expression", ""),
                                result = obj.optString("result", ""),
                                timestamp = obj.optLong("timestamp", System.currentTimeMillis()),
                                isScientific = obj.optBoolean("isScientific", false)
                            )
                        )
                        totalRestored++
                    }
                }

                totalRestored
            }
            Result.success(count)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
