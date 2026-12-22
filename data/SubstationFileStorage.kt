package com.example.pw22.data

import android.content.Context
import com.example.pw22.model.CsvEnergyRecord
import com.example.pw22.model.JsonEnergyEntry
import com.example.pw22.model.JsonSubstationArchive
import com.example.pw22.model.UnitCategory
import com.google.gson.GsonBuilder
import com.google.gson.JsonSyntaxException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Сховище для читання та запису аналітичних файлів CSV і JSON у внутрішній пам'яті пристрою.
 */
class SubstationFileStorage(context: Context) {
    private val csvFile = File(context.filesDir, "substation_energy.csv")
    private val jsonFile = File(context.filesDir, "substation_history.json")
    private val gson = GsonBuilder().setPrettyPrinting().create()

    suspend fun appendCsv(record: CsvEnergyRecord): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val safeSection = record.sectionName.replace(";", ",")
            val line = "$safeSection;${record.powerMw};${record.dateText}\n"
            csvFile.appendText(line)
        }
    }

    suspend fun readCsv(): Result<List<CsvEnergyRecord>> = withContext(Dispatchers.IO) {
        if (!csvFile.exists()) return@withContext Result.success(emptyList())
        runCatching {
            val parsed = mutableListOf<CsvEnergyRecord>()
            csvFile.readLines().forEachIndexed { idx, raw ->
                if (raw.isBlank()) return@forEachIndexed
                val parts = raw.split(";")
                if (parts.size != 3) {
                    throw IllegalStateException("Пошкоджений рядок CSV #${idx + 1}")
                }
                val mw = parts[1].toDoubleOrNull()
                    ?: throw IllegalStateException("Некоректне число у рядку CSV #${idx + 1}")
                parsed.add(CsvEnergyRecord(parts[0], mw, parts[2]))
            }
            parsed
        }
    }

    suspend fun saveJsonArchive(entries: List<JsonEnergyEntry>): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val archive = JsonSubstationArchive(
                substationId = "ПС-АУ-17",
                savedAtMs = System.currentTimeMillis(),
                records = entries
            )
            jsonFile.writeText(gson.toJson(archive))
        }
    }

    suspend fun readJsonArchive(): Result<List<JsonEnergyEntry>> = withContext(Dispatchers.IO) {
        if (!jsonFile.exists()) return@withContext Result.success(emptyList())
        try {
            val text = jsonFile.readText()
            if (text.isBlank()) return@withContext Result.success(emptyList())
            val archive = gson.fromJson(text, JsonSubstationArchive::class.java)
                ?: throw IllegalStateException("Порожній JSON-документ")
            Result.success(archive.records)
        } catch (e: JsonSyntaxException) {
            Result.failure(Exception("Помилка формату JSON: ${e.localizedMessage}"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun writeCorruptedJsonForTest() = withContext(Dispatchers.IO) {
        jsonFile.writeText("{broken_json_syntax")
    }

    fun sampleEntries(): List<JsonEnergyEntry> = listOf(
        JsonEnergyEntry(1L, "Трансформатор Т1", UnitCategory.TRANSFORMER, 36.2, "Робота", "2026-04-16", "TODAY"),
        JsonEnergyEntry(2L, "Фідер Північ", UnitCategory.FEEDER, 14.8, "Робота", "2026-04-16", "TODAY"),
        JsonEnergyEntry(3L, "Фідер Промзона", UnitCategory.FEEDER, 25.4, "Високе навантаження", "2026-04-12", "WEEK"),
        JsonEnergyEntry(4L, "ДГУ АВР-17", UnitCategory.BACKUP, 5.2, "Резерв", "2026-04-10", "WEEK")
    )
}