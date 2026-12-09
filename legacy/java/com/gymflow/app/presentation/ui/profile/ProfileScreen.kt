package com.gymflow.app.presentation.ui.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.gymflow.app.data.database.entity.Language
import com.gymflow.app.data.database.entity.Theme
import com.gymflow.app.data.database.entity.UserProfile
import com.gymflow.app.data.database.entity.WeightUnit
import com.gymflow.app.presentation.ui.common.GymFlowTheme
import com.gymflow.app.presentation.ui.common.SectionHeader
import com.gymflow.app.presentation.ui.common.StatTile
import kotlinx.coroutines.flow.collectAsStateWithLifecycle

@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val theme by viewModel.theme.collectAsStateWithLifecycle()
    val language by viewModel.language.collectAsStateWithLifecycle()
    val weightUnit by viewModel.weightUnit.collectAsStateWithLifecycle()
    val notificationsEnabled by viewModel.notificationsEnabled.collectAsStateWithLifecycle()
    val reminderTime by viewModel.reminderTime.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()

    var showResetDialog by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Top
        ) {
            TopAppBar(
                title = { Text("Profil") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = GymFlowTheme.colorScheme.surface,
                    titleContentColor = GymFlowTheme.colorScheme.onSurface
                )
            )

            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    androidx.compose.material3.CircularProgressIndicator()
                }
            } else {
                userProfile?.let { profile ->
                    androidx.compose.foundation.layout.Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                            .verticalScroll(androidx.compose.foundation.rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(24.dp)
                    ) {
                        // Profile header
                        ProfileHeader(profile = profile)

                        // Stats
                        SectionHeader(title = "İstatistikler") {
                            ProfileStats(profile = profile)
                        }

                        // Basic info
                        SectionHeader(title = "Kişisel Bilgiler") {
                            ProfileInfoSection(profile = profile, viewModel = viewModel)
                        }

                        // Preferences
                        SectionHeader(title = "Tercihler") {
                            PreferencesSection(
                                theme = theme,
                                language = language,
                                weightUnit = weightUnit,
                                notificationsEnabled = notificationsEnabled,
                                reminderTime = reminderTime,
                                onThemeChange = { viewModel.updateTheme(it) },
                                onLanguageChange = { viewModel.updateLanguage(it) },
                                onWeightUnitChange = { viewModel.updateWeightUnit(it) },
                                onNotificationsChange = { viewModel.updateNotifications(it) },
                                onReminderTimeChange = { viewModel.updateReminderTime(it) }
                            )
                        }

                        // Data management
                        SectionHeader(title = "Veri Yönetimi") {
                            DataManagementSection(
                                onExportClick = { showExportDialog = true },
                                onImportClick = { /* Handle import */ },
                                onResetClick = { showResetDialog = true }
                            )
                        }

                        // Danger zone
                        SectionHeader(title = "Tehlike Bölgesi") {
                            DangerZoneSection(
                                onDeleteAccount = { /* Handle delete */ }
                            )
                        }
                    }
                }
            }
        }

        // Reset dialog
        if (showResetDialog) {
            androidx.compose.material3.AlertDialog(
                onDismissRequest = { showResetDialog = false },
                title = { Text("Profili Sıfırla") },
                text = { Text("Tüm verileriniz silinecek ve onboarding'e dönülecektir. Bu işlem geri alınamaz.") },
                confirmButton = {
                    Button(onClick = { viewModel.resetProfile(); showResetDialog = false }, colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = GymFlowTheme.colorScheme.error)) {
                        Text("Sıfırla")
                    }
                },
                dismissButton = {
                    androidx.compose.material3.TextButton(onClick = { showResetDialog = false }) {
                        Text("İptal")
                    }
                }
            )
        }

        // Export dialog
        if (showExportDialog) {
            androidx.compose.material3.AlertDialog(
                onDismissRequest = { showExportDialog = false },
                title = { Text("Verileri Dışa Aktar") },
                text = { Text("Antrenman geçmişiniz JSON veya CSV formatında dışa aktarılabilir.") },
                confirmButton = {
                    Button(onClick = { /* Export logic */ showExportDialog = false }) {
                        Text("Dışa Aktar")
                    }
                },
                dismissButton = {
                    androidx.compose.material3.TextButton(onClick = { showExportDialog = false }) {
                        Text("İptal")
                    }
                }
            )
        }
    }
}

@Composable
fun ProfileHeader(profile: UserProfile) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = GymFlowTheme.colorScheme.primaryContainer
        )
    ) {
        androidx.compose.foundation.layout.Column(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontals,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Avatar
            Box(
                modifier = Modifier.size(80.dp)
                    .background(GymFlowTheme.colorScheme.primary, androidx.compose.foundation.shape.CircleShape)
            ) {
                Text(
                    text = profile.name.firstOrNull()?.uppercase() ?: "?",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = GymFlowTheme.colorScheme.onPrimary,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            Text(
                text = profile.name,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = GymFlowTheme.colorScheme.onPrimaryContainer
            )

            Text(
                text = "${profile.experienceLevel.displayNameTr} • ${profile.ageRange.displayNameTr} • ${profile.workoutLocation.displayNameTr}",
                fontSize = 14.sp,
                color = GymFlowTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
fun ProfileStats(profile: UserProfile) {
    androidx.compose.foundation.layout.Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        StatTile(
            title = "Hedefler",
            value = profile.goals.size.toString(),
            icon = androidx.compose.material.icons.Icons.Default.Flag,
            color = GymFlowTheme.colorScheme.primary
        )
        StatTile(
            title = "Ekipman",
            value = profile.availableEquipment.size.toString(),
            icon = androidx.compose.material.icons.Icons.Default.FitnessCenter,
            color = GymFlowTheme.colorScheme.tertiary
        )
        StatTile(
            title = "Haftalık",
            value = "${profile.weeklyFrequency} gün",
            icon = androidx.compose.material.icons.Icons.Default.CalendarToday,
            color = GymFlowTheme.colorScheme.error
        )
    }
}

@Composable
fun ProfileInfoSection(profile: UserProfile, viewModel: ProfileViewModel) {
    Card(modifier = Modifier.fillMaxWidth()) {
        androidx.compose.foundation.layout.Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            InfoRow(label = "İsim", value = profile.name, onClick = { /* Edit name */ })
            InfoRow(label = "Yaş Aralığı", value = profile.ageRange.displayNameTr)
            InfoRow(label = "Antrenman Yeri", value = profile.workoutLocation.displayNameTr)
            InfoRow(label = "Deneyim", value = profile.experienceLevel.displayNameTr)
            InfoRow(label = "Haftalık Sıklık", value = "${profile.weeklyFrequency} gün")
            InfoRow(label = "Seans Süresi", value = profile.sessionDuration.displayNameTr)
            InfoRow(label = "Antrenman Günleri", value = profile.workoutDays.sorted().joinToString(", ") { day ->
                arrayOf("", "Pzt", "Sal", "Çar", "Per", "Cum", "Cmt", "Paz")[day]
            })
            InfoRow(label = "Ekipmanlar", value = profile.availableEquipment.joinToString(", ") { it.displayNameTr })
            if (profile.hasLimitations) {
                InfoRow(label = "Kısıtlamalar", value = profile.limitationsDescription)
            }
        }
    }
}

@Composable
fun InfoRow(label: String, value: String, onClick: (() -> Unit)? = null) {
    androidx.compose.foundation.layout.Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
            .pointerInput(Unit) { onClick?.let { androidx.compose.foundation.gestures.detectTapGestures(onTap = it) } }
    ) {
        Text(text = label, fontSize = 14.sp, color = GymFlowTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
        Text(text = value, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = GymFlowTheme.colorScheme.onSurface)
        if (onClick != null) {
            Icon(imageVector = androidx.compose.material.icons.Icons.Default.Edit, contentDescription = "Düzenle", tint = GymFlowTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp).padding(start = 8.dp))
        }
    }
}

@Composable
fun PreferencesSection(
    theme: Theme,
    language: Language,
    weightUnit: WeightUnit,
    notificationsEnabled: Boolean,
    reminderTime: String,
    onThemeChange: (Theme) -> Unit,
    onLanguageChange: (Language) -> Unit,
    onWeightUnitChange: (WeightUnit) -> Unit,
    onNotificationsChange: (Boolean) -> Unit,
    onReminderTimeChange: (String) -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        androidx.compose.foundation.layout.Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Theme
            SettingRow(
                title = "Tema",
                subtitle = theme.getDisplayName(language),
                trailing = {
                    androidx.compose.material3.Menu(
                        expanded = false,
                        onDismissRequest = {}
                    ) {
                        Theme.values().forEach { t ->
                            androidx.compose.material3.DropdownMenuItem(
                                text = { Text(t.getDisplayName(language)) },
                                onClick = { onThemeChange(t) }
                            )
                        }
                    }
                }
            )

            // Language
            SettingRow(
                title = "Dil",
                subtitle = language.displayName,
                trailing = {
                    androidx.compose.material3.Menu(
                        expanded = false,
                        onDismissRequest = {}
                    ) {
                        Language.values().forEach { l ->
                            androidx.compose.material3.DropdownMenuItem(
                                text = { Text(l.displayName) },
                                onClick = { onLanguageChange(l) }
                            )
                        }
                    }
                }
            )

            // Weight unit
            SettingRow(
                title = "Ağırlık Birimi",
                subtitle = weightUnit.displayName,
                trailing = {
                    androidx.compose.material3.Menu(
                        expanded = false,
                        onDismissRequest = {}
                    ) {
                        WeightUnit.values().forEach { w ->
                            androidx.compose.material3.DropdownMenuItem(
                                text = { Text(w.displayName) },
                                onClick = { onWeightUnitChange(w) }
                            )
                        }
                    }
                }
            )

            // Notifications
            SettingRow(
                title = "Bildirimler",
                subtitle = if (notificationsEnabled) "Açık" else "Kapalı",
                trailing = {
                    Switch(
                        checked = notificationsEnabled,
                        onCheckedChange = onNotificationsChange,
                        colors = androidx.compose.material3.SwitchDefaults.colors(
                            checkedThumbColor = GymFlowTheme.colorScheme.primary,
                            checkedTrackColor = GymFlowTheme.colorScheme.primaryContainer
                        )
                    )
                }
            )

            // Reminder time
            SettingRow(
                title = "Hatırlatıcı Saati",
                subtitle = reminderTime,
                trailing = {
                    Button(onClick = { /* Show time picker */ }) {
                        Text(text = reminderTime, fontSize = 14.sp)
                    }
                }
            )
        }
    }
}

@Composable
fun SettingRow(
    title: String,
    subtitle: String,
    trailing: @Composable () -> Unit
) {
    androidx.compose.foundation.layout.Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        androidx.compose.foundation.layout.Column {
            Text(text = title, fontSize = 16.sp, color = GymFlowTheme.colorScheme.onSurface)
            Text(text = subtitle, fontSize = 12.sp, color = GymFlowTheme.colorScheme.onSurfaceVariant)
        }
        trailing()
    }
}

@Composable
fun DataManagementSection(
    onExportClick: () -> Unit,
    onImportClick: () -> Unit,
    onResetClick: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        androidx.compose.foundation.layout.Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DataActionRow(
                title = "Verileri Dışa Aktar",
                subtitle = "JSON veya CSV formatında",
                icon = androidx.compose.material.icons.Icons.Default.Download,
                onClick = onExportClick
            )
            DataActionRow(
                title = "Verileri İçe Aktar",
                subtitle = "Yedekten geri yükle",
                icon = androidx.compose.material.icons.Icons.Default.Upload,
                onClick = onImportClick
            )
            DataActionRow(
                title = "Profili Sıfırla",
                subtitle = "Baştan başla",
                icon = androidx.compose.material.icons.Icons.Default.Refresh,
                onClick = onResetClick,
                isDestructive = true
            )
        }
    }
}

@Composable
fun DataActionRow(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    isDestructive: Boolean = false
) {
    androidx.compose.material3.ListItem(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        headContent = {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isDestructive) GymFlowTheme.colorScheme.error else GymFlowTheme.colorScheme.primary
            )
        },
        headlineContent = {
            Text(
                text = title,
                fontSize = 16.sp,
                color = if (isDestructive) GymFlowTheme.colorScheme.error else GymFlowTheme.colorScheme.onSurface
            )
        },
        supportingContent = {
            Text(text = subtitle, fontSize = 13.sp, color = GymFlowTheme.colorScheme.onSurfaceVariant)
        }
    )
}

@Composable
fun DangerZoneSection(onDeleteAccount: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        androidx.compose.foundation.layout.Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Bu işlemler geri alınamaz!",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = GymFlowTheme.colorScheme.error
            )
            DataActionRow(
                title = "Hesabı Sil",
                subtitle = "Tüm verileriniz kalıcı olarak silinir",
                icon = androidx.compose.material.icons.Icons.Default.DeleteForever,
                onClick = onDeleteAccount,
                isDestructive = true
            )
        }
    }
}