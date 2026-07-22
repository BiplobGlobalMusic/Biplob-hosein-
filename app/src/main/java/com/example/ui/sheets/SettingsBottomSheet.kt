package com.example.ui.sheets

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.repository.SearchEngine
import com.example.ui.viewmodel.ActiveSheet
import com.example.ui.viewmodel.BrowserUiState
import com.example.ui.viewmodel.BrowserViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsBottomSheet(
    uiState: BrowserUiState,
    viewModel: BrowserViewModel,
    onDismiss: () -> Unit
) {
    val settings = uiState.userSettings

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            Text(
                text = "Browser Settings",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Search Engine Selection
            Text(text = "Search Engine", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(8.dp))
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    SearchEngine.values().forEach { engine ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            RadioButton(
                                selected = settings.searchEngine == engine,
                                onClick = { viewModel.userPreferences.updateSearchEngine(engine) }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(engine.displayName, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Privacy & Shield Toggles
            Text(text = "Privacy & Security", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(8.dp))
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Ad Blocker
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Ad Blocker", fontWeight = FontWeight.SemiBold)
                            Text("Blocks annoying ad banners and tracker scripts", fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
                        }
                        Switch(
                            checked = settings.adBlockEnabled,
                            onCheckedChange = { viewModel.userPreferences.updateAdBlock(it) },
                            modifier = Modifier.testTag("ad_blocker_switch")
                        )
                    }

                    Divider(modifier = Modifier.padding(vertical = 12.dp))

                    // Popup Blocker
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Block Popups", fontWeight = FontWeight.SemiBold)
                            Text("Prevents sites from opening unwanted new windows", fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
                        }
                        Switch(
                            checked = settings.popupBlockerEnabled,
                            onCheckedChange = { viewModel.userPreferences.updatePopupBlocker(it) }
                        )
                    }

                    Divider(modifier = Modifier.padding(vertical = 12.dp))

                    // Desktop Mode Default
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Desktop Mode Default", fontWeight = FontWeight.SemiBold)
                            Text("Always request desktop version of websites", fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
                        }
                        Switch(
                            checked = settings.desktopSiteDefault,
                            onCheckedChange = { viewModel.userPreferences.updateDesktopDefault(it) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // App Theme Mode
            Text(text = "Appearance Theme", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                listOf("SYSTEM", "LIGHT", "DARK").forEach { themeMode ->
                    FilterChip(
                        selected = settings.appTheme == themeMode,
                        onClick = { viewModel.userPreferences.updateAppTheme(themeMode) },
                        label = { Text(themeMode, fontSize = 12.sp) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Action: Clear Browsing Data
            OutlinedButton(
                onClick = { viewModel.clearBrowsingData() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.CleaningServices, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Clear History, Cookies & Cache", color = MaterialTheme.colorScheme.error)
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Action: About Screen
            TextButton(
                onClick = { viewModel.showSheet(ActiveSheet.ABOUT) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Info, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("About Nova Browser & Version Info")
            }
        }
    }
}
