package com.bbr.mygymtracker.ui.screen.activeworkout

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.bbr.mygymtracker.domain.model.UnitSystem
import com.bbr.mygymtracker.domain.util.PlateCalculator
import com.bbr.mygymtracker.domain.util.UnitConverter

private val plateColors = mapOf(
    25_000L to Color(0xFFEF4444),   // Red - 25kg
    20_000L to Color(0xFF3B82F6),   // Blue - 20kg
    15_000L to Color(0xFFF59E0B),   // Yellow - 15kg
    10_000L to Color(0xFF10B981),   // Green - 10kg
    5_000L to Color(0xFFE5E7EB),    // White/Light - 5kg
    2_500L to Color(0xFFEF4444),    // Red - 2.5kg
    2_000L to Color(0xFF3B82F6),    // Blue - 2kg
    1_250L to Color(0xFFF59E0B),    // Yellow - 1.25kg
    1_000L to Color(0xFF10B981),    // Green - 1kg
    500L to Color(0xFFE5E7EB),      // Light - 0.5kg
    // Imperial
    45_359L to Color(0xFFEF4444),   // 45lbs
    35_380L to Color(0xFF3B82F6),   // 35lbs
    25_401L to Color(0xFFF59E0B),   // 25lbs
    11_340L to Color(0xFF10B981),   // 10lbs (11340g)
    4_536L to Color(0xFFE5E7EB),    // 5lbs (actually stored differently)
    2_268L to Color(0xFF9CA3AF),    // 2.5lbs
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlateCalculatorCard(
    unitSystem: UnitSystem,
    onClose: () -> Unit,
    onApply: (Long) -> Unit
) {
    var selectedBarGrams by remember { mutableLongStateOf(20_000L) }
    val platesOnSide = remember { mutableStateMapOf<Long, Int>() }
    var targetWeightText by remember { mutableStateOf("") }

    val availablePlates = when (unitSystem) {
        UnitSystem.METRIC -> PlateCalculator.metricPlates
        UnitSystem.IMPERIAL -> PlateCalculator.imperialPlates
    }

    val sideWeight = platesOnSide.entries.sumOf { it.key * it.value }
    val totalWeight = selectedBarGrams + sideWeight * 2

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Plate Calculator",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onClose, modifier = Modifier.size(24.dp)) {
                    Icon(Icons.Default.Close, contentDescription = "Close", modifier = Modifier.size(18.dp))
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Bar weight chips
            Text("Bar", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(4.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                PlateCalculator.standardBars.forEach { bar ->
                    FilterChip(
                        selected = selectedBarGrams == bar.weightGrams,
                        onClick = { selectedBarGrams = bar.weightGrams },
                        label = { Text(bar.name, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Target weight input
            OutlinedTextField(
                value = targetWeightText,
                onValueChange = { targetWeightText = it },
                label = { Text("Target Weight (${UnitConverter.weightUnitLabel(unitSystem)})") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Plate chips with +/- controls
            Text(
                "Plates (per side)",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                availablePlates.forEach { plateGrams ->
                    val count = platesOnSide[plateGrams] ?: 0
                    val label = PlateCalculator.plateDisplayWeight(plateGrams, unitSystem)
                    val color = plateColors[plateGrams] ?: MaterialTheme.colorScheme.surfaceVariant

                    PlateChipWithControls(
                        label = label,
                        count = count,
                        color = color,
                        onAdd = { platesOnSide[plateGrams] = count + 1 },
                        onRemove = { if (count > 0) platesOnSide[plateGrams] = count - 1 }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Visual barbell
            PlateBarVisual(
                platesOnSide = platesOnSide.toMap(),
                unitSystem = unitSystem
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Total display + apply
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Total", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        UnitConverter.formatWeight(totalWeight, unitSystem),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                androidx.compose.material3.Button(
                    onClick = { onApply(totalWeight) },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Apply")
                }
            }
        }
    }
}

@Composable
private fun PlateChipWithControls(
    label: String,
    count: Int,
    color: Color,
    onAdd: () -> Unit,
    onRemove: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(
                if (count > 0) color.copy(alpha = 0.15f)
                else MaterialTheme.colorScheme.surfaceVariant
            )
            .border(
                width = 1.dp,
                color = if (count > 0) color else MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(8.dp)
            )
            .padding(start = 4.dp, end = 4.dp, top = 2.dp, bottom = 2.dp)
    ) {
        // Minus button
        IconButton(onClick = onRemove, modifier = Modifier.size(24.dp), enabled = count > 0) {
            Icon(Icons.Default.Remove, contentDescription = "Remove", modifier = Modifier.size(14.dp))
        }

        // Plate label + count
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(color),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    label,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
            }
            if (count > 0) {
                Text(
                    "x$count",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        // Plus button
        IconButton(onClick = onAdd, modifier = Modifier.size(24.dp)) {
            Icon(Icons.Default.Add, contentDescription = "Add", modifier = Modifier.size(14.dp))
        }
    }
}

@Composable
private fun PlateBarVisual(
    platesOnSide: Map<Long, Int>,
    unitSystem: UnitSystem
) {
    val sortedPlates = platesOnSide.entries
        .filter { it.value > 0 }
        .sortedByDescending { it.key }
        .flatMap { (weight, count) -> List(count) { weight } }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        // Left collar
        Box(
            modifier = Modifier
                .width(20.dp)
                .height(6.dp)
                .background(MaterialTheme.colorScheme.onSurfaceVariant, RoundedCornerShape(1.dp))
        )

        // Left plates (reversed)
        sortedPlates.reversed().forEach { plateGrams ->
            val color = plateColors[plateGrams] ?: MaterialTheme.colorScheme.primary
            val plateHeight = plateHeightFor(plateGrams)
            Spacer(modifier = Modifier.width(1.dp))
            Box(
                modifier = Modifier
                    .width(10.dp)
                    .height(plateHeight)
                    .background(color, RoundedCornerShape(2.dp))
            )
        }

        // Bar center
        Box(
            modifier = Modifier
                .width(40.dp)
                .height(8.dp)
                .background(MaterialTheme.colorScheme.onSurfaceVariant, RoundedCornerShape(2.dp))
        )

        // Right plates
        sortedPlates.forEach { plateGrams ->
            val color = plateColors[plateGrams] ?: MaterialTheme.colorScheme.primary
            val plateHeight = plateHeightFor(plateGrams)
            Box(
                modifier = Modifier
                    .width(10.dp)
                    .height(plateHeight)
                    .background(color, RoundedCornerShape(2.dp))
            )
            Spacer(modifier = Modifier.width(1.dp))
        }

        // Right collar
        Box(
            modifier = Modifier
                .width(20.dp)
                .height(6.dp)
                .background(MaterialTheme.colorScheme.onSurfaceVariant, RoundedCornerShape(1.dp))
        )
    }
}

private fun plateHeightFor(plateGrams: Long): Dp {
    return when {
        plateGrams >= 20_000 -> 44.dp
        plateGrams >= 15_000 -> 38.dp
        plateGrams >= 10_000 -> 32.dp
        plateGrams >= 5_000 -> 26.dp
        plateGrams >= 2_000 -> 20.dp
        else -> 16.dp
    }
}
