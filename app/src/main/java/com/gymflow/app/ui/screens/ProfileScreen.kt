@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.gymflow.app.ui.screens

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Scale
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gymflow.app.data.AgeRange
import com.gymflow.app.data.AppLanguage
import com.gymflow.app.data.AppTheme
import com.gymflow.app.data.ExperienceLevel
import com.gymflow.app.data.ProfileEntity
import com.gymflow.app.data.WeightUnit
import com.gymflow.app.data.WorkoutLocation
import com.gymflow.app.ui.LocalLanguage
import com.gymflow.app.ui.components.SelectChip
import com.gymflow.app.ui.components.SoftCard
import com.gymflow.app.ui.components.ToastMessage
import com.gymflow.app.ui.label
import com.gymflow.app.ui.langText
import com.gymflow.app.ui.viewmodel.ProfileViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    onOpenCalendar: () -> Unit,
    onRestartOnboarding: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    val language = LocalLanguage.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    ToastMessage(message) { viewModel.clearMessage() }

    var showAge by remember { mutableStateOf(false) }
    var showExperience by remember { mutableStateOf(false) }
    var showLocation by remember { mutableStateOf(false) }
    var showFrequency by remember { mutableStateOf(false) }
    var showMinutes by remember { mutableStateOf(false) }
    var showName by remember { mutableStateOf(false) }
    var showReminder by remember { mutableStateOf(false) }
    var showClearConfirm by remember { mutableStateOf(false) }

    var pendingJson by remember { mutableStateOf<String?>(null) }
    var pendingCsv by remember { mutableStateOf<String?>(null) }

    val createJson = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        val text = pendingJson
        pendingJson = null
        if (uri != null && text != null) {
            scope.launch {
                runCatching {
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(uri)?.use { it.write(text.toByteArray()) }
                    }
                    Toast.makeText(context, "Yedek kaydedildi / Backup saved", Toast.LENGTH_SHORT).show()
                }.onFailure {
                    Toast.makeText(context, "Dışa aktarma başarısız / Export failed", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val createCsv = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        val text = pendingCsv
        pendingCsv = null
        if (uri != null && text != null) {
            scope.launch {
                runCatching {
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(uri)?.use { it.write(text.toByteArray()) }
                    }
                    Toast.makeText(context, "CSV kaydedildi / CSV saved", Toast.LENGTH_SHORT).show()
                }.onFailure {
                    Toast.makeText(context, "Dışa aktarma başarısız / Export failed", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val importJson = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            scope.launch {
                val text = runCatching {
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                    }
                }.getOrNull()
                if (text == null) {
                    Toast.makeText(context, "Dosya okunamadı / Could not read file", Toast.LENGTH_SHORT).show()
                } else {
                    viewModel.import(text)
                }
            }
        }
    }

    val profile = state.profile
    val fileDate = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                langText(language, "Profil", "Profile"),
                style = MaterialTheme.typography.headlineMedium
            )
        }

        if (profile != null) {
            item {
                SoftCard(Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(58.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                profile.name.take(1).uppercase().ifBlank { "G" },
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                profile.name.ifBlank { langText(language, "İsimsiz sporcu", "Unnamed athlete") },
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                "${profile.ageRange.label(language)} · ${profile.experience.label(language)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        TextButton(onClick = { showName = true }) {
                            Text(langText(language, "Düzenle", "Edit"))
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Spacer(Modifier.height(12.dp))
                    ProfileLine(
                        title = langText(language, "Yaş aralığı", "Age range"),
                        value = profile.ageRange.label(language),
                        onClick = { showAge = true }
                    )
                    ProfileLine(
                        title = langText(language, "Deneyim", "Experience"),
                        value = profile.experience.label(language),
                        onClick = { showExperience = true }
                    )
                    ProfileLine(
                        title = langText(language, "Antrenman yeri", "Training place"),
                        value = profile.location.label(language),
                        onClick = { showLocation = true }
                    )
                    ProfileLine(
                        title = langText(language, "Haftalık sıklık", "Weekly frequency"),
                        value = "${profile.weeklyFrequency} ${langText(language, "gün", "days")}",
                        onClick = { showFrequency = true }
                    )
                    ProfileLine(
                        title = langText(language, "Seans süresi", "Session length"),
                        value = "${profile.sessionMinutes} ${langText(language, "dk", "min")}",
                        onClick = { showMinutes = true }
                    )
                }
            }
        }

        item {
            SettingsSection(
                title = langText(language, "Görünüm ve dil", "Appearance & language"),
                icon = Icons.Rounded.Language
            ) {
                Text(
                    langText(language, "Dil / Language", "Language / Dil"),
                    style = MaterialTheme.typography.titleSmall
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppLanguage.entries.forEach { item ->
                        SelectChip(
                            label = item.label,
                            selected = state.settings.language == item,
                            onClick = { viewModel.setLanguage(item) }
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    langText(language, "Tema", "Theme"),
                    style = MaterialTheme.typography.titleSmall
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppTheme.entries.forEach { item ->
                        SelectChip(
                            label = item.label(language),
                            selected = state.settings.theme == item,
                            onClick = { viewModel.setTheme(item) }
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    langText(language, "Ağırlık birimi", "Weight unit"),
                    style = MaterialTheme.typography.titleSmall
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    WeightUnit.entries.forEach { item ->
                        SelectChip(
                            label = item.symbol.uppercase(),
                            selected = state.settings.weightUnit == item,
                            onClick = { viewModel.setWeightUnit(item) }
                        )
                    }
                }
            }
        }

        item {
            SettingsSection(
                title = langText(language, "Dinlenme sayacı", "Rest timer"),
                icon = Icons.Rounded.Timer
            ) {
                Text(
                    langText(language, "Varsayılan dinlenme", "Default rest"),
                    style = MaterialTheme.typography.titleSmall
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(30, 60, 90, 120, 150).forEach { seconds ->
                        SelectChip(
                            label = "${seconds}s",
                            selected = state.settings.defaultRestSeconds == seconds,
                            onClick = { viewModel.setDefaultRest(seconds) }
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                SwitchRow(
                    title = langText(language, "Set sonrası otomatik başlat", "Start automatically after a set"),
                    subtitle = langText(language, "Tamamlanan setten sonra sayaç başlar.", "The timer starts after a completed set."),
                    checked = state.settings.autoStartRest,
                    onCheckedChange = viewModel::setAutoRest
                )
                SwitchRow(
                    title = langText(language, "Titreşim", "Vibration"),
                    subtitle = langText(language, "Süre bittiğinde titret.", "Vibrate when rest is over."),
                    checked = state.settings.restVibration,
                    onCheckedChange = viewModel::setRestVibration
                )
                SwitchRow(
                    title = langText(language, "Sesli bildirim", "Sound"),
                    subtitle = langText(language, "Süre bittiğinde bildirim sesi çal.", "Play a notification sound at the end."),
                    checked = state.settings.restSound,
                    onCheckedChange = viewModel::setRestSound
                )
            }
        }

        item {
            SettingsSection(
                title = langText(language, "Bildirimler", "Notifications"),
                icon = Icons.Rounded.Notifications
            ) {
                SwitchRow(
                    title = langText(language, "Antrenman hatırlatması", "Workout reminder"),
                    subtitle = langText(language, "Planlanan günlerde günlük hatırlatma.", "A daily reminder on planned days."),
                    checked = state.settings.notificationsEnabled,
                    onCheckedChange = viewModel::setNotifications
                )
                if (state.settings.notificationsEnabled) {
                    ProfileLine(
                        title = langText(language, "Hatırlatma saati", "Reminder time"),
                        value = String.format(
                            Locale.US,
                            "%02d:%02d",
                            state.settings.reminderHour,
                            state.settings.reminderMinute
                        ),
                        onClick = { showReminder = true }
                    )
                }
                SwitchRow(
                    title = langText(language, "Dokunsal geri bildirim", "Haptic feedback"),
                    subtitle = langText(language, "Butonlarda hafif titreşim.", "Light vibration on buttons."),
                    checked = state.settings.hapticFeedback,
                    onCheckedChange = viewModel::setHaptics
                )
                SwitchRow(
                    title = langText(language, "Önceki ağırlığı göster", "Show previous weight"),
                    subtitle = langText(language, "Antrenmanda son seti hatırlat.", "Show your last set during a workout."),
                    checked = state.settings.showPrevious,
                    onCheckedChange = viewModel::setShowPrevious
                )
            }
        }

        item {
            SettingsSection(
                title = langText(language, "Veriler", "Data"),
                icon = Icons.Rounded.Lock
            ) {
                DataRow(
                    icon = Icons.Rounded.Download,
                    title = langText(language, "JSON yedeği al", "Export JSON backup"),
                    subtitle = langText(language, "Profil, programlar ve antrenman geçmişi", "Profile, plans and workout history")
                ) {
                    scope.launch {
                        val text = viewModel.exportJson()
                        pendingJson = text
                        createJson.launch("gymflow-backup-$fileDate.json")
                    }
                }
                DataRow(
                    icon = Icons.Rounded.Download,
                    title = langText(language, "CSV geçmişi al", "Export CSV history"),
                    subtitle = langText(language, "Tablolar için set listesi", "Set list for spreadsheets")
                ) {
                    scope.launch {
                        val text = viewModel.exportCsv()
                        pendingCsv = text
                        createCsv.launch("gymflow-workouts-$fileDate.csv")
                    }
                }
                DataRow(
                    icon = Icons.Rounded.Upload,
                    title = langText(language, "Yedekten geri yükle", "Restore from backup"),
                    subtitle = langText(language, "GymFlow JSON dosyasını seç", "Pick a GymFlow JSON file")
                ) {
                    importJson.launch(arrayOf("application/json", "text/plain"))
                }
                DataRow(
                    icon = Icons.Rounded.DeleteOutline,
                    title = langText(language, "Tüm verileri sil", "Delete all data"),
                    subtitle = langText(language, "Profil ve antrenman geçmişi silinir", "Profile and workout history are removed"),
                    destructive = true
                ) { showClearConfirm = true }
            }
        }

        item {
            SettingsSection(
                title = langText(language, "Uygulama", "App"),
                icon = Icons.Rounded.Info
            ) {
                DataRow(
                    icon = Icons.Rounded.CalendarMonth,
                    title = langText(language, "Antrenman takvimi", "Workout calendar"),
                    subtitle = langText(language, "Tamamlanan günleri gör", "See your completed days")
                ) { onOpenCalendar() }
                Text(
                    langText(
                        language,
                        "GymFlow sürüm 1.0.0 · Tamamen çevrimdışı, hesap gerektirmez.",
                        "GymFlow version 1.0.0 · Fully offline, no account required."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 6.dp)
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    langText(
                        language,
                        "Egzersiz fotoğrafları: yuhonas/free-exercise-db (Unlicense). Yazı tipi: Inter (SIL OFL 1.1).",
                        "Exercise photos: yuhonas/free-exercise-db (Unlicense). Typeface: Inter (SIL OFL 1.1)."
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    langText(
                        language,
                        "GymFlow tıbbi tavsiye vermez. Ağrı veya sağlık sorununda bir uzmana danışın.",
                        "GymFlow does not provide medical advice. Consult a professional for pain or health issues."
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                TextButton(onClick = onRestartOnboarding) {
                    Text(langText(language, "Kurulumu yeniden çalıştır", "Run setup again"))
                }
            }
        }
        item { Spacer(Modifier.height(14.dp)) }
    }

    if (showName && profile != null) {
        NameDialog(
            initial = profile.name,
            language = language,
            onDismiss = { showName = false },
            onSave = {
                viewModel.setName(it)
                showName = false
            }
        )
    }
    if (showAge && profile != null) {
        ChoiceDialog(
            title = langText(language, "Yaş aralığı", "Age range"),
            options = AgeRange.entries,
            selected = profile.ageRange,
            label = { it.label(language) },
            onSelect = { viewModel.setAgeRange(it); showAge = false },
            onDismiss = { showAge = false }
        )
    }
    if (showExperience && profile != null) {
        ChoiceDialog(
            title = langText(language, "Deneyim", "Experience"),
            options = ExperienceLevel.entries,
            selected = profile.experience,
            label = { it.label(language) },
            onSelect = { viewModel.setExperience(it); showExperience = false },
            onDismiss = { showExperience = false }
        )
    }
    if (showLocation && profile != null) {
        ChoiceDialog(
            title = langText(language, "Antrenman yeri", "Training place"),
            options = WorkoutLocation.entries,
            selected = profile.location,
            label = { it.label(language) },
            onSelect = { viewModel.setLocation(it); showLocation = false },
            onDismiss = { showLocation = false }
        )
    }
    if (showFrequency && profile != null) {
        ChoiceDialog(
            title = langText(language, "Haftalık sıklık", "Weekly frequency"),
            options = (2..6).toList(),
            selected = profile.weeklyFrequency,
            label = { "$it ${langText(language, "gün", "days")}" },
            onSelect = { viewModel.setFrequency(it); showFrequency = false },
            onDismiss = { showFrequency = false }
        )
    }
    if (showMinutes && profile != null) {
        ChoiceDialog(
            title = langText(language, "Seans süresi", "Session length"),
            options = listOf(20, 30, 45, 60, 75, 90),
            selected = profile.sessionMinutes,
            label = { "$it ${langText(language, "dk", "min")}" },
            onSelect = { viewModel.setSessionMinutes(it); showMinutes = false },
            onDismiss = { showMinutes = false }
        )
    }
    if (showReminder) {
        ReminderDialog(
            hour = state.settings.reminderHour,
            minute = state.settings.reminderMinute,
            language = language,
            onDismiss = { showReminder = false },
            onSave = { hour, minute ->
                viewModel.setReminderTime(hour, minute)
                showReminder = false
            }
        )
    }
    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            title = { Text(langText(language, "Tüm veriler silinsin mi?", "Delete all data?")) },
            text = {
                Text(
                    langText(
                        language,
                        "Profil, programlar ve tüm antrenman geçmişi kalıcı olarak silinir. Egzersiz kütüphanesi korunur. Önce yedek alman önerilir.",
                        "Profile, plans and all workout history will be permanently deleted. The exercise library is kept. Export a backup first."
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.clearAll()
                    showClearConfirm = false
                    onRestartOnboarding()
                }) {
                    Text(langText(language, "Sil", "Delete"), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) {
                    Text(langText(language, "Vazgeç", "Cancel"))
                }
            }
        )
    }
}

@Composable
private fun SettingsSection(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    content: @Composable () -> Unit
) {
    SoftCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text(title, style = MaterialTheme.typography.titleMedium)
        }
        Spacer(Modifier.height(14.dp))
        content()
    }
}

@Composable
private fun ProfileLine(title: String, value: String, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.small)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Text(
            value,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
private fun SwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(
                subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun DataRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    destructive: Boolean = false,
    onClick: () -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.small)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            icon,
            null,
            tint = if (destructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.titleSmall,
                color = if (destructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
            )
            Text(
                subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun NameDialog(
    initial: String,
    language: AppLanguage,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var value by remember { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(langText(language, "İsmini düzenle", "Edit your name")) },
        text = {
            OutlinedTextField(
                value = value,
                onValueChange = { value = it.take(40) },
                singleLine = true,
                placeholder = { Text(langText(language, "Adın", "Your name")) }
            )
        },
        confirmButton = {
            TextButton(onClick = { onSave(value) }) {
                Text(langText(language, "Kaydet", "Save"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(langText(language, "Vazgeç", "Cancel"))
            }
        }
    )
}

@Composable
private fun <T> ChoiceDialog(
    title: String,
    options: List<T>,
    selected: T?,
    label: (T) -> String,
    onSelect: (T) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                options.forEach { option ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.small)
                            .clickable { onSelect(option) }
                            .padding(vertical = 12.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(label(option), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                        if (option == selected) {
                            Icon(Icons.Rounded.Check, null, tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(langText(LocalLanguage.current, "Kapat", "Close"))
            }
        }
    )
}

@Composable
private fun ReminderDialog(
    hour: Int,
    minute: Int,
    language: AppLanguage,
    onDismiss: () -> Unit,
    onSave: (Int, Int) -> Unit
) {
    var h by remember { mutableStateOf(hour) }
    var m by remember { mutableStateOf(minute) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(langText(language, "Hatırlatma saati", "Reminder time")) },
        text = {
            Column {
                Text(
                    String.format(Locale.US, "%02d:%02d", h, m),
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(langText(language, "Saat", "Hour"), style = MaterialTheme.typography.labelMedium)
                        Spacer(Modifier.height(6.dp))
                        Row {
                            TextButton(onClick = { h = (h + 23) % 24 }) { Text("−") }
                            Text("$h", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 10.dp))
                            TextButton(onClick = { h = (h + 1) % 24 }) { Text("+") }
                        }
                    }
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(langText(language, "Dakika", "Minute"), style = MaterialTheme.typography.labelMedium)
                        Spacer(Modifier.height(6.dp))
                        Row {
                            TextButton(onClick = { m = (m + 55) % 60 }) { Text("−") }
                            Text("$m", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 10.dp))
                            TextButton(onClick = { m = (m + 5) % 60 }) { Text("+") }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(h, m) }) {
                Text(langText(language, "Kaydet", "Save"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(langText(language, "Vazgeç", "Cancel"))
            }
        }
    )
}
