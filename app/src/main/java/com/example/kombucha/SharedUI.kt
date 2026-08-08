package com.example.kombucha

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

@Composable
fun TimelineViewGrid(startDate: Long, targetDays: Int, modifier: Modifier = Modifier) {
    val elapsedMillis = System.currentTimeMillis() - startDate
    val elapsedDays = (elapsedMillis / (1000 * 60 * 60 * 24)).toInt().coerceAtLeast(0)
    
    // For very long intervals (like 90 days), drawing 90 dots might be too much.
    // We cap the grid drawing for very large numbers or make them smaller, 
    // but for 30-90 days, grid cells are fine.
    
    val totalDots = targetDays.coerceAtLeast(elapsedDays + 2)
    
    Column(modifier = modifier) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.fillMaxWidth().heightIn(min = 20.dp, max = 120.dp)
        ) {
            items(totalDots) { index ->
                val isElapsed = index < elapsedDays
                val isOvershoot = index >= targetDays && isElapsed
                
                val color = when {
                    isOvershoot -> Color(0xFFE65100) // Deep Orange/Red for overshoot
                    isElapsed -> MaterialTheme.colorScheme.primary
                    else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)
                }
                
                Box(
                    modifier = Modifier
                        .aspectRatio(1f)
                        .clip(CircleShape)
                        .background(color)
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Tag $elapsedDays von $targetDays",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
        )
    }
}

@Composable
fun RecipeRow(label: String, value: String, onClick: (() -> Unit)? = null) {
    val modifier = if (onClick != null) Modifier.fillMaxWidth().clickable { onClick() }.padding(vertical = 8.dp)
                   else Modifier.fillMaxWidth().padding(vertical = 8.dp)
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyLarge)
        Text(text = value, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
    }
}

@Composable
fun QuantityPicker(
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    step: Float = 100f,
    unitLabel: String = "ml",
    modifier: Modifier = Modifier
) {
    var isFocused by remember { mutableStateOf(false) }
    var textValue by remember { mutableStateOf(TextFieldValue(if (value == value.toInt().toFloat()) value.toInt().toString() else value.toString())) }
    val haptic = LocalHapticFeedback.current
    val focusManager = LocalFocusManager.current
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(value, isFocused) {
        if (!isFocused) {
            textValue = TextFieldValue(if (value == value.toInt().toFloat()) value.toInt().toString() else value.toString())
        }
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        // Minus Button
        IconButton(
            onClick = {
                focusManager.clearFocus()
                val newValue = (value - step).coerceIn(valueRange)
                if (newValue != value) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onValueChange(newValue)
                }
            },
            modifier = Modifier.size(48.dp)
        ) {
            Text(
                text = "-",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        // Input Box with integrated Unit
        Row(
            modifier = Modifier
                .width(140.dp)
                .background(MaterialTheme.colorScheme.background, RoundedCornerShape(12.dp))
                .border(2.dp, if (isFocused) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                .padding(horizontal = 12.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            BasicTextField(
                value = textValue,
                onValueChange = {
                    textValue = it
                    val parsed = it.text.toFloatOrNull()
                    if (parsed != null) {
                        onValueChange(parsed.coerceIn(valueRange))
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.Bold, 
                    color = MaterialTheme.colorScheme.onBackground, 
                    textAlign = TextAlign.Right,
                    fontSize = 20.sp
                ),
                modifier = Modifier
                    .weight(1f)
                    .onFocusChanged { focusState ->
                        isFocused = focusState.isFocused
                        if (focusState.isFocused) {
                            // Delay clearing to ensure the IME is fully connected and tap gesture is processed
                            coroutineScope.launch {
                                delay(50)
                                textValue = TextFieldValue("")
                            }
                        } else {
                            textValue = TextFieldValue(if (value == value.toInt().toFloat()) value.toInt().toString() else value.toString())
                        }
                    },
                singleLine = true
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(unitLabel, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))
        }

        Spacer(modifier = Modifier.width(16.dp))

        // Plus Button
        IconButton(
            onClick = {
                focusManager.clearFocus()
                val newValue = (value + step).coerceIn(valueRange)
                if (newValue != value) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onValueChange(newValue)
                }
            },
            modifier = Modifier.size(48.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Add, 
                contentDescription = "Increase", 
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(32.dp)
            )
        }
    }
}
