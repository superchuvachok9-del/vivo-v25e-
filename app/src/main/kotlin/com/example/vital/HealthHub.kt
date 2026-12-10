package com.example.vital

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun HealthHubScreen(
    modifier: Modifier = Modifier,
    initialCategory: String? = null,
    onInitialCategoryConsumed: () -> Unit = {}
) {
    var selectedSection by remember { mutableIntStateOf(if (initialCategory != null) 1 else 0) }

    LaunchedEffect(initialCategory) {
        if (initialCategory != null) selectedSection = 1
    }

    Column(modifier.fillMaxSize().background(VitalColors.background)) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 19.dp, vertical = 10.dp)
                .clip(RoundedCornerShape(15.dp)).background(VitalColors.surfaceSoft).padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            listOf("Обзор", "Библиотека").forEachIndexed { index, label ->
                val selected = selectedSection == index
                Box(
                    Modifier.weight(1f).clip(RoundedCornerShape(12.dp))
                        .background(if (selected) VitalColors.surface else Color.Transparent)
                        .clickable { selectedSection = index }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(label, color = if (selected) VitalColors.textPrimary else VitalColors.textSecondary,
                        style = MaterialTheme.typography.labelLarge)
                }
            }
        }
        Box(Modifier.weight(1f).fillMaxWidth()) {
            if (selectedSection == 0) {
                HealthScreen(Modifier.fillMaxSize()) { selectedSection = 1 }
            } else {
                DataScreen(Modifier.fillMaxSize(), initialCategory) {
                    onInitialCategoryConsumed()
                }
            }
        }
    }
}
