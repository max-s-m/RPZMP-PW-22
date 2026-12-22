package com.example.pw22.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pw22.viewmodel.AnalyticsFileViewModel

@Composable
fun FileLevel1(vm: AnalyticsFileViewModel = viewModel()) {
    val rows by vm.csvRecords.collectAsState()
    val error by vm.errorMessage.collectAsState()
    var section by remember { mutableStateOf("") }
    var power by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("2026-04-16") }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Базовий: запис і читання CSV", style = MaterialTheme.typography.titleMedium)
        OutlinedTextField(value = section, onValueChange = { section = it }, label = { Text("Секція / фідер") }, modifier = Modifier.fillMaxWidth())
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = power, onValueChange = { power = it }, label = { Text("МВт") }, modifier = Modifier.weight(1f))
            OutlinedTextField(value = date, onValueChange = { date = it }, label = { Text("Дата") }, modifier = Modifier.weight(1f))
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { vm.addCsvRecord(section, power, date); section = ""; power = "" },
                modifier = Modifier.weight(1f)
            ) { Text("Зберегти у CSV") }
            OutlinedButton(onClick = { vm.loadCsvFromFile() }, modifier = Modifier.weight(1f)) { Text("Прочитати CSV") }
        }
        if (error != null) Text(error!!, color = MaterialTheme.colorScheme.error)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            items(rows) { r ->
                Text("${r.sectionName} — ${r.powerMw} МВт (${r.dateText})", modifier = Modifier.padding(vertical = 4.dp))
                HorizontalDivider()
            }
        }
    }
}