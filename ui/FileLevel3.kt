package com.example.pw22.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pw22.model.FileSortField
import com.example.pw22.model.PeriodFilter
import com.example.pw22.model.UnitCategory
import com.example.pw22.viewmodel.AnalyticsFileViewModel

/**
 * Просунутий рівень: аналітичний графік за даними з JSON-файлу,
 * фільтрація за періодом/типом станції та сортування.
 */
@Composable
fun FileLevel3(vm: AnalyticsFileViewModel = viewModel()) {
    val entries by vm.analyticsEntries.collectAsState()
    val period by vm.periodFilter.collectAsState()
    val typeFilter by vm.typeFilter.collectAsState()
    val sortField by vm.sortField.collectAsState()

    Box(modifier = Modifier.padding(14.dp), contentAlignment = Alignment.TopCenter) {
        Column(modifier = Modifier.widthIn(max = 560.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Просунутий: аналітика з файлів", style = MaterialTheme.typography.titleMedium)
                Button(onClick = { vm.seedDemoJson() }) { Text("Демо-JSON") }
            }

            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                PeriodFilter.entries.forEach { p ->
                    FilterChip(selected = period == p, onClick = { vm.setPeriodFilter(p) }, label = { Text(p.label) })
                }
            }

            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(selected = typeFilter == null, onClick = { vm.setTypeFilter(null) }, label = { Text("Усі типи") })
                UnitCategory.entries.forEach { t ->
                    FilterChip(selected = typeFilter == t, onClick = { vm.setTypeFilter(t) }, label = { Text(t.label) })
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FileSortField.entries.forEach { f ->
                    OutlinedButton(onClick = { vm.setSortField(f) }, modifier = Modifier.weight(1f)) {
                        Text(if (sortField == f) "✓ ${f.label}" else f.label)
                    }
                }
            }

            // Графік за відфільтрованими записами з файлу
            if (entries.isEmpty()) {
                Text("Немає записів за обраним періодом/типом. Додайте дані або натисніть «Демо-JSON».", color = MaterialTheme.colorScheme.error)
            } else {
                val maxMw = (entries.maxOf { it.powerMw.toFloat() } * 1.15f).coerceAtLeast(10f)
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(145.dp)
                        .background(Color(0xFFF3F6FA), RoundedCornerShape(8.dp))
                        .padding(12.dp)
                ) {
                    val slotW = size.width / entries.size.toFloat()
                    val barW = slotW * 0.55f
                    entries.forEachIndexed { idx, item ->
                        val h = (item.powerMw.toFloat() / maxMw) * size.height
                        drawRect(
                            color = Color(0xFF1565C0),
                            topLeft = Offset(idx * slotW + (slotW - barW) / 2f, size.height - h),
                            size = Size(barW, h)
                        )
                    }
                }
            }

            LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                items(entries, key = { it.id }) { e ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.fillMaxWidth().padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text(e.unitName, style = MaterialTheme.typography.titleSmall)
                                Text("${e.unitType.label} • ${e.dateText} [${e.periodTag}]", style = MaterialTheme.typography.bodySmall)
                            }
                            Text("${e.powerMw} МВт", style = MaterialTheme.typography.titleSmall)
                        }
                    }
                }
            }
        }
    }
}