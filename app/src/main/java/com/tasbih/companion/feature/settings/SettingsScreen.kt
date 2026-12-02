package com.tasbih.companion.feature.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.tasbih.companion.domain.model.ThemeMode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    vm: SettingsViewModel = hiltViewModel()
) {
    val settings by vm.settings.collectAsState()
    val localSnackbar = remember { SnackbarHostState() }
    var goalText by remember { mutableStateOf(settings.dailyGoal.toString()) }
    var confirmWipe by remember { mutableStateOf(false) }

    LaunchedEffect(settings.dailyGoal) {
        if (goalText != settings.dailyGoal.toString()) goalText = settings.dailyGoal.toString()
    }

    LaunchedEffect(Unit) { vm.messages.collect { localSnackbar.showSnackbar(it) } }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(localSnackbar) }
    ) { inner ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(inner)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text("الإعدادات", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(16.dp))

            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("اهتزاز خفيف مع كل ضغطة", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "اهتزازة قصيرة عند العدّ",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(checked = settings.vibrationEnabled, onCheckedChange = { vm.setVibration(it) })
                }
            }

            Spacer(Modifier.height(12.dp))

            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(Modifier.padding(16.dp)) {
                    Text("مظهر التطبيق", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)) {
                        ThemeMode.values().forEach { mode ->
                            FilterChip(
                                selected = settings.themeMode == mode,
                                onClick = { vm.setThemeMode(mode) },
                                label = {
                                    Text(
                                        when (mode) {
                                            ThemeMode.SYSTEM -> "حسب النظام"
                                            ThemeMode.LIGHT -> "فاتح"
                                            ThemeMode.DARK -> "داكن"
                                        }
                                    )
                                }
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("ألوان من نظامك", style = MaterialTheme.typography.bodyLarge)
                            Text(
                                "تتبع ألوان خلفيتك على أندرويد 12 وما بعده",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = settings.dynamicColor,
                            onCheckedChange = { vm.setDynamicColor(it) }
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(Modifier.padding(16.dp)) {
                    Text("الهدف اليومي", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "مجموع التسبيحات في اليوم لكل الأذكار",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = goalText,
                        onValueChange = { input -> goalText = input.filter { it.isDigit() }.take(6) },
                        label = { Text("عدد التسبيحات") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))
                    Button(onClick = { vm.setDailyGoal(goalText) }, modifier = Modifier.fillMaxWidth()) {
                        Text("حفظ الهدف")
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                Column(Modifier.padding(16.dp)) {
                    Text("مسح السجل", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "يحذف كل أعداد الأذكار المحفوظة، مع الإبقاء على قائمة الأذكار.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = { confirmWipe = true },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("مسح كل الإحصاءات") }
                }
            }

            Spacer(Modifier.height(20.dp))
            Text(
                "رفيق التسبيح 1.0 — يعمل بالكامل بدون إنترنت، ولا يطلب أي صلاحية سوى الاهتزاز.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(40.dp))
        }
    }

    if (confirmWipe) {
        AlertDialog(
            onDismissRequest = { confirmWipe = false },
            title = { Text("تأكيد المسح") },
            text = { Text("سيُحذف سجل التسبيحات نهائياً من هذا الجهاز.") },
            confirmButton = {
                TextButton(onClick = { vm.wipeHistory(); confirmWipe = false }) { Text("مسح") }
            },
            dismissButton = { TextButton(onClick = { confirmWipe = false }) { Text("إلغاء") } }
        )
    }
}
