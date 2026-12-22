package com.example.pw22.model

enum class UnitCategory(val label: String) {
    TRANSFORMER("Трансформатор"),
    FEEDER("Фідер 10 кВ"),
    BACKUP("Резерв АВР")
}

enum class PeriodFilter(val label: String) {
    ALL("Усі періоди"),
    TODAY("Сьогодні"),
    WEEK("За 7 днів")
}

enum class FileSortField(val label: String) {
    DATE("Дата"),
    POWER("Потужність"),
    TYPE("Тип")
}

data class CsvEnergyRecord(
    val sectionName: String,
    val powerMw: Double,
    val dateText: String
)

/**
 * Складна структура для серіалізації в JSON-файл.
 */
data class JsonSubstationArchive(
    val substationId: String,
    val savedAtMs: Long,
    val records: List<JsonEnergyEntry>
)

data class JsonEnergyEntry(
    val id: Long,
    val unitName: String,
    val unitType: UnitCategory,
    val powerMw: Double,
    val status: String,
    val dateText: String,
    val periodTag: String
)