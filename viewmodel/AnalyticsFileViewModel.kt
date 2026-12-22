package com.example.pw22.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.pw22.data.SubstationFileStorage
import com.example.pw22.model.CsvEnergyRecord
import com.example.pw22.model.FileSortField
import com.example.pw22.model.JsonEnergyEntry
import com.example.pw22.model.PeriodFilter
import com.example.pw22.model.UnitCategory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AnalyticsFileViewModel(application: Application) : AndroidViewModel(application) {
    private val storage = SubstationFileStorage(application)

    private val _csvRecords = MutableStateFlow<List<CsvEnergyRecord>>(emptyList())
    val csvRecords: StateFlow<List<CsvEnergyRecord>> = _csvRecords.asStateFlow()

    private val _jsonRecords = MutableStateFlow<List<JsonEnergyEntry>>(emptyList())

    private val _periodFilter = MutableStateFlow(PeriodFilter.ALL)
    val periodFilter: StateFlow<PeriodFilter> = _periodFilter.asStateFlow()

    private val _typeFilter = MutableStateFlow<UnitCategory?>(null)
    val typeFilter: StateFlow<UnitCategory?> = _typeFilter.asStateFlow()

    private val _sortField = MutableStateFlow(FileSortField.DATE)
    val sortField: StateFlow<FileSortField> = _sortField.asStateFlow()

    private val _statusMessage = MutableStateFlow("Готово до роботи з файлами")
    val statusMessage: StateFlow<String> = _statusMessage.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    val analyticsEntries: StateFlow<List<JsonEnergyEntry>> = combine(
        _jsonRecords,
        _periodFilter,
        _typeFilter,
        _sortField
    ) { list, period, type, sort ->
        val filtered = list.filter { item ->
            val okPeriod = when (period) {
                PeriodFilter.ALL -> true
                PeriodFilter.TODAY -> item.periodTag == "TODAY"
                PeriodFilter.WEEK -> item.periodTag == "TODAY" || item.periodTag == "WEEK"
            }
            val okType = type == null || item.unitType == type
            okPeriod && okType
        }
        when (sort) {
            FileSortField.DATE -> filtered.sortedByDescending { it.dateText }
            FileSortField.POWER -> filtered.sortedByDescending { it.powerMw }
            FileSortField.TYPE -> filtered.sortedBy { it.unitType.label }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        loadCsvFromFile()
        loadJsonFromFile()
    }

    fun addCsvRecord(section: String, powerText: String, date: String) {
        val power = powerText.toDoubleOrNull()
        if (section.isBlank() || power == null || power < 0 || date.isBlank()) {
            _errorMessage.value = "Перевірте поля: секція, додатна потужність та дата"
            return
        }
        viewModelScope.launch {
            storage.appendCsv(CsvEnergyRecord(section.trim(), power, date.trim()))
                .onSuccess {
                    _errorMessage.value = null
                    _statusMessage.value = "Запис збережено у CSV"
                    loadCsvFromFile()
                }
                .onFailure { _errorMessage.value = "Помилка запису CSV: ${it.message}" }
        }
    }

    fun loadCsvFromFile() {
        viewModelScope.launch {
            storage.readCsv()
                .onSuccess {
                    _csvRecords.value = it
                    _errorMessage.value = null
                }
                .onFailure { _errorMessage.value = it.message }
        }
    }

    fun addJsonEntry(name: String, type: UnitCategory, powerText: String, status: String, date: String, periodTag: String) {
        val power = powerText.toDoubleOrNull()
        if (name.isBlank() || power == null || power < 0 || date.isBlank()) {
            _errorMessage.value = "Некоректні дані для JSON-запису"
            return
        }
        val entry = JsonEnergyEntry(
            id = System.currentTimeMillis(),
            unitName = name.trim(),
            unitType = type,
            powerMw = power,
            status = status.ifBlank { "Робота" },
            dateText = date.trim(),
            periodTag = periodTag
        )
        val updated = listOf(entry) + _jsonRecords.value
        viewModelScope.launch {
            storage.saveJsonArchive(updated)
                .onSuccess {
                    _jsonRecords.value = updated
                    _errorMessage.value = null
                    _statusMessage.value = "Оновлено JSON-файл (${updated.size} записів)"
                }
                .onFailure { _errorMessage.value = "Помилка запису JSON: ${it.message}" }
        }
    }

    fun loadJsonFromFile() {
        viewModelScope.launch {
            storage.readJsonArchive()
                .onSuccess {
                    _jsonRecords.value = it
                    _errorMessage.value = null
                    _statusMessage.value = "Прочитано з JSON: ${it.size} записів"
                }
                .onFailure { _errorMessage.value = it.message }
        }
    }

    fun seedDemoJson() {
        viewModelScope.launch {
            val demo = storage.sampleEntries()
            storage.saveJsonArchive(demo).onSuccess {
                _jsonRecords.value = demo
                _errorMessage.value = null
                _statusMessage.value = "Збережено демонстраційні дані в JSON"
            }
        }
    }

    fun simulateJsonParseError() {
        viewModelScope.launch {
            storage.writeCorruptedJsonForTest()
            loadJsonFromFile()
        }
    }

    fun setPeriodFilter(period: PeriodFilter) { _periodFilter.value = period }
    fun setTypeFilter(type: UnitCategory?) { _typeFilter.value = type }
    fun setSortField(field: FileSortField) { _sortField.value = field }
}