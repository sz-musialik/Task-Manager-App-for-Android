package com.example.taskmanagercompose.ui.screens.settings

import android.app.AlertDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ColorPickerDialog(
    initialColorHex: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val parsedColor = android.graphics.Color.parseColor(initialColorHex)

    var redValue by remember { mutableStateOf(android.graphics.Color.red(parsedColor).toFloat()) }
    var greenValue by remember { mutableStateOf(android.graphics.Color.green(parsedColor).toFloat()) }
    var blueValue by remember { mutableStateOf(android.graphics.Color.blue(parsedColor).toFloat()) }

    val currentNewColorHex = String.format(
        java.util.Locale.getDefault(),
        "#%02X%02X%02X",
        redValue.toInt(),
        greenValue.toInt(),
        blueValue.toInt()
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Zmień kolor") },
        text = {
            Column( modifier = Modifier.fillMaxWidth() ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp)
                ) {
                    // Old color
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .background(
                                Color(android.graphics.Color.parseColor(initialColorHex)),
                                shape = RoundedCornerShape(8.dp)
                            )
                    )

                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = "Zamiana",
                        tint = Color.Gray,
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .size(28.dp)
                    )

                    // New color
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .background(
                                Color(android.graphics.Color.parseColor(currentNewColorHex)),
                                shape = RoundedCornerShape(8.dp)
                            )
                    )
                }
                Spacer(modifier = Modifier.padding(8.dp))

                // Red Slider
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("R: ${redValue.toInt()}", modifier = Modifier.width(50.dp), fontWeight = FontWeight.Bold, color = Color(android.graphics.Color.parseColor("#E54A50")))
                    Slider(
                        value = redValue,
                        onValueChange = { redValue = it },
                        valueRange = 0f..255f,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Green Slider
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("G: ${greenValue.toInt()}", modifier = Modifier.width(50.dp), fontWeight = FontWeight.Bold, color = Color(android.graphics.Color.parseColor("#359D73")))
                    Slider(
                        value = greenValue,
                        onValueChange = { greenValue = it },
                        valueRange = 0f..255f,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Blue Slider
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("B: ${blueValue.toInt()}", modifier = Modifier.width(50.dp), fontWeight = FontWeight.Bold, color = Color(android.graphics.Color.parseColor("#1887AB")))
                    Slider(
                        value = blueValue,
                        onValueChange = { blueValue = it },
                        valueRange = 0f..255f,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.padding(4.dp))

                Text(
                    text = "Kod HEX: $currentNewColorHex",
                    fontSize = 12.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(currentNewColorHex) }
            ) {
                Text("Zapisz")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Anuluj")
            }
        }
    )


}