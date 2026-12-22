package com.example.pw22.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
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
import com.example.pw22.model.UnitCategory
import com.example.pw22.viewmodel.AnalyticsFileViewModel

@Composable
fun FileLevel2(vm: AnalyticsFileViewModel = viewModel()) {
    val entries by vm.analyticsEntries.collectAsState()
    val statusMsg by vm.statusMessage.collectAsState()
    val error by vm.errorMessage.collectAsState()

    var unitName by remember { mutableStateOf("") }
    var power by remember { mutableStateOf("") }
    var unitType by remember { mutableStateOf(UnitCategory.TRANSFORMER) }
    var dateText by remember { mutableStateOf("2026-04-16") }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Середній: складний JSON-архів (Gson)", style = MaterialTheme.typography.titleMedium)
        Text(statusMsg, style = MaterialTheme.typography.bodySmall)
        OutlinedTextField(value = unitName, onValueChange = { unitName = it }, label = { Text("Назва об'єкта") }, modifier = Modifier.fillMaxWidth())
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = power, onValueChange = { power = it }, label = { Text("Потужність (МВт)") }, modifier = Modifier.weight(1f))
            OutlinedTextField(value = dateText, onValueChange = { dateText = it }, label = { Text("Дата") }, modifier = Modifier.weight(1f))
        }
        Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            UnitCategory.entries.forEach { cat ->
                FilterChip(selected = unitType == cat, onClick = { unitType = cat }, label = { Text(cat.label) })
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Button(
                onClick = { vm.addJsonEntry(unitName, unitType, power, "Робота", dateText, "TODAY"); unitName = ""; power = "" },
                modifier = Modifier.weight(1f)
            ) { Text("У JSON") }
            OutlinedButton(onClick = { vm.loadJsonFromFile() }, modifier = Modifier.weight(1f)) { Text("Зчитати") }
            OutlinedButton(onClick = { vm.simulateJsonParseError() }, modifier = Modifier.weight(1f)) { Text("Тест збою") }
        }
        if (error != null) Text(error!!, color = MaterialTheme.colorScheme.error)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(entries, key = { it.id }) { e ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("${e.unitName} (${e.unitType.label})", style = MaterialTheme.typography.titleSmall)
                        Text("${e.powerMw} МВт • ${e.status} • ${e.dateText}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}