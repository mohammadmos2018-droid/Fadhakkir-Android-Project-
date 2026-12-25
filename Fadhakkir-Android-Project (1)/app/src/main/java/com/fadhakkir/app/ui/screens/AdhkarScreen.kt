package com.fadhakkir.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fadhakkir.app.data.AdhkarRepository
import com.fadhakkir.app.data.DhikrItem
import com.fadhakkir.app.ui.theme.LocalUthmanicFont

@Composable
fun AdhkarScreen() {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = الصباح، 1 = المساء
    val counters = remember { mutableStateMapOf<String, Int>() }
    val itemsList = if (selectedTab == 0) AdhkarRepository.morningAdhkar else AdhkarRepository.eveningAdhkar

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("أذكار الصباح") }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("أذكار المساء") }
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(itemsList, key = { it.id }) { dhikr ->
                val count = counters[dhikr.id] ?: 0
                DhikrCounterCard(
                    item = dhikr,
                    currentCount = count,
                    onIncrement = {
                        if (count < dhikr.targetCount) {
                            counters[dhikr.id] = count + 1
                        }
                    },
                    onReset = { counters[dhikr.id] = 0 }
                )
            }
        }
    }
}

@Composable
private fun DhikrCounterCard(
    item: DhikrItem,
    currentCount: Int,
    onIncrement: () -> Unit,
    onReset: () -> Unit
) {
    val uthmanicFont = LocalUthmanicFont.current
    val isDone = currentCount >= item.targetCount

    ElevatedCard(
        onClick = onIncrement,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = if (isDone) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isDone) {
                        Icon(
                            Icons.Rounded.CheckCircle,
                            contentDescription = "مكتمل",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(onClick = onReset) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "إعادة العداد")
                    }
                }
            }

            if (item.isQuranic) {
                Text(
                    text = item.text,
                    fontFamily = uthmanicFont,
                    fontSize = 22.sp,
                    lineHeight = 38.sp,
                    textAlign = TextAlign.Justify
                )
            } else {
                Text(
                    text = item.text,
                    style = MaterialTheme.typography.bodyLarge,
                    lineHeight = 30.sp
                )
            }

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.reference,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f)
                )
                AssistChip(
                    onClick = onIncrement,
                    label = { Text("$currentCount / ${item.targetCount}") }
                )
            }
        }
    }
}
