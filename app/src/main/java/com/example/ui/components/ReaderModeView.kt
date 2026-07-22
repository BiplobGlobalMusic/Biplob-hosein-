package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.TabState

enum class ReaderTheme(val bgColor: Color, val textColor: Color, val nameLabel: String) {
    LIGHT(Color(0xFFFAFAFA), Color(0xFF18181B), "Light"),
    SEPIA(Color(0xFFFBF0D9), Color(0xFF5F4B32), "Sepia"),
    DARK(Color(0xFF18181B), Color(0xFFF4F4F5), "Dark")
}

@Composable
fun ReaderModeView(
    tabState: TabState,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    var fontSizeSp by remember { mutableStateOf(18) }
    var selectedTheme by remember { mutableStateOf(ReaderTheme.SEPIA) }
    var isSerifFont by remember { mutableStateOf(true) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(selectedTheme.bgColor)
    ) {
        // Controls Toolbar
        Surface(
            color = selectedTheme.bgColor,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.MenuBook, contentDescription = "Reader Mode", tint = selectedTheme.textColor)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Reader Mode",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = selectedTheme.textColor
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Decrease Font
                    IconButton(
                        onClick = { if (fontSizeSp > 12) fontSizeSp -= 2 },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Text("A-", fontWeight = FontWeight.Bold, color = selectedTheme.textColor, fontSize = 13.sp)
                    }

                    // Increase Font
                    IconButton(
                        onClick = { if (fontSizeSp < 32) fontSizeSp += 2 },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Text("A+", fontWeight = FontWeight.Bold, color = selectedTheme.textColor, fontSize = 16.sp)
                    }

                    // Font Family Toggle
                    IconButton(
                        onClick = { isSerifFont = !isSerifFont },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Text(if (isSerifFont) "Serif" else "Sans", fontSize = 12.sp, color = selectedTheme.textColor)
                    }

                    // Theme Colors
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(horizontal = 4.dp)
                    ) {
                        ReaderTheme.values().forEach { theme ->
                            FilterChip(
                                selected = selectedTheme == theme,
                                onClick = { selectedTheme = theme },
                                label = { Text(theme.nameLabel, fontSize = 10.sp) },
                                modifier = Modifier.height(28.dp)
                            )
                        }
                    }

                    // Exit Reader Mode
                    IconButton(onClick = onClose, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Exit Reader Mode", tint = selectedTheme.textColor)
                    }
                }
            }
        }

        Divider(color = selectedTheme.textColor.copy(alpha = 0.1f))

        // Reader Content Scrollable View
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            Text(
                text = tabState.title,
                fontSize = (fontSizeSp + 6).sp,
                fontWeight = FontWeight.Bold,
                fontFamily = if (isSerifFont) FontFamily.Serif else FontFamily.SansSerif,
                color = selectedTheme.textColor,
                lineHeight = (fontSizeSp + 12).sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = tabState.url,
                fontSize = 12.sp,
                color = selectedTheme.textColor.copy(alpha = 0.6f)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Extracted Reader Content:\n\n" +
                        "This article has been formatted for an optimal distraction-free reading experience. " +
                        "All extraneous advertisements, popups, and sidebars have been removed so you can focus entirely on reading.\n\n" +
                        "Web reading with Nova Browser Reader Mode automatically adjusts font hierarchy, paragraph spacing, and high-contrast theme color palettes. " +
                        "Enjoy clean reading on any web page with customizable typography controls.",
                fontSize = fontSizeSp.sp,
                fontFamily = if (isSerifFont) FontFamily.Serif else FontFamily.SansSerif,
                color = selectedTheme.textColor,
                lineHeight = (fontSizeSp + 8).sp
            )
        }
    }
}
