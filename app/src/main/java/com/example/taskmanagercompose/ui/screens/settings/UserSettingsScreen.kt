package com.example.taskmanagercompose.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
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
fun UserSettingsScreen(
    userSettings: UserSettings,
    modifier: Modifier = Modifier
) {
    var editingEmojiIndex by remember { mutableStateOf<Int?>(null) }
    var editingColorIndex by remember { mutableStateOf<Int?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Ustawienia",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(vertical = 16.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        var textState by remember { mutableStateOf(userSettings.username) }

        OutlinedTextField(
            value = textState,
            onValueChange = {
                textState = it
                userSettings.saveUsername(it)
            },
            label = { Text("Twoje imię") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text("Motyw aplikacji", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val themes = listOf("Systemowy", "Jasny", "Ciemny")
            themes.forEachIndexed { index, label ->
                val isSelected = userSettings.themeMode == index
                OutlinedButton(
                    onClick = { userSettings.saveThemeMode(index) },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
                    )
                ) {
                    Text(label, fontSize = 14.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text("Ikony zadań", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            userSettings.customEmojis.forEachIndexed { index, emoji ->
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(1f)
                        .padding(4.dp)
                        .clickable { editingEmojiIndex = index }
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Text(
                            text = emoji,
                            fontSize = 32.sp,
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text("Kolory zadań", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
        Spacer(modifier = Modifier.height(8.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            userSettings.customColors.forEachIndexed { index, colorHex ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(4.dp)
                        .aspectRatio(1f)
                        .height(40.dp)
                        .background(
                            Color(android.graphics.Color.parseColor(colorHex)),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clickable { editingColorIndex = index }
                )
            }
        }

        // Emoji Picker
        if (editingEmojiIndex != null) {
            EmojiPickerDialog(
                initialEmoji = userSettings.customEmojis[editingEmojiIndex!!],
                onDismiss = { editingEmojiIndex = null },
                onConfirm = { selectedEmoji ->
                    userSettings.updateEmojiAt(editingEmojiIndex!!, selectedEmoji)
                    editingEmojiIndex = null
                }
            )
        }

        // Color Picker
        if (editingColorIndex != null) {
            ColorPickerDialog(
                initialColorHex = userSettings.customColors[editingColorIndex!!],
                onDismiss = { editingColorIndex = null },
                onConfirm = { generatedColorHex ->
                    userSettings.updateColorAt(editingColorIndex!!, generatedColorHex)
                    editingColorIndex = null
                }
            )
        }
    }
}