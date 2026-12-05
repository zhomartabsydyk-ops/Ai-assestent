package com.atlas.assistant

import android.Manifest
import android.app.role.RoleManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.atlas.assistant.ui.SurfaceDark

class Step(
    val title: String,
    val why: String,
    val isDone: (Context) -> Boolean,
    val runtimePerms: Array<String>? = null,
    val intent: ((Context) -> Intent)? = null,
)

private fun Context.has(p: String) =
    ContextCompat.checkSelfPermission(this, p) == PackageManager.PERMISSION_GRANTED

private fun isAccessibilityOn(c: Context): Boolean {
    val me = ComponentName(c, AtlasAccessibilityService::class.java)
    val enabled = Settings.Secure.getString(
        c.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
    ) ?: return false
    return enabled.split(':').any { ComponentName.unflattenFromString(it) == me }
}

private fun isBatteryFree(c: Context) =
    (c.getSystemService(Context.POWER_SERVICE) as PowerManager)
        .isIgnoringBatteryOptimizations(c.packageName)

private fun isDefaultAssistant(c: Context): Boolean {
    if (Build.VERSION.SDK_INT < 29) return false
    val rm = c.getSystemService(RoleManager::class.java)
    return rm.isRoleAvailable(RoleManager.ROLE_ASSISTANT) &&
        rm.isRoleHeld(RoleManager.ROLE_ASSISTANT)
}

private fun assistantIntent(c: Context): Intent {
    if (Build.VERSION.SDK_INT >= 29) {
        val rm = c.getSystemService(RoleManager::class.java)
        if (rm.isRoleAvailable(RoleManager.ROLE_ASSISTANT))
            return rm.createRequestRoleIntent(RoleManager.ROLE_ASSISTANT)
    }
    return Intent(Settings.ACTION_VOICE_INPUT_SETTINGS)
}

fun buildSteps(): List<Step> = buildList {
    add(Step("Микрофон", "Слушать твои команды",
        isDone = { it.has(Manifest.permission.RECORD_AUDIO) },
        runtimePerms = arrayOf(Manifest.permission.RECORD_AUDIO)))

    if (Build.VERSION.SDK_INT >= 33)
        add(Step("Уведомления", "Показывать, что Атлас слушает",
            isDone = { it.has(Manifest.permission.POST_NOTIFICATIONS) },
            runtimePerms = arrayOf(Manifest.permission.POST_NOTIFICATIONS)))

    add(Step("Контакты и звонки", "Звонить по имени",
        isDone = { it.has(Manifest.permission.READ_CONTACTS) && it.has(Manifest.permission.CALL_PHONE) },
        runtimePerms = arrayOf(Manifest.permission.READ_CONTACTS, Manifest.permission.CALL_PHONE)))

    add(Step("Работа в фоне", "Не засыпать при выключенном экране",
        isDone = ::isBatteryFree,
        intent = { Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, Uri.parse("package:${it.packageName}")) }))

    add(Step("Управление экраном", "Нажимать и листать в других приложениях",
        isDone = ::isAccessibilityOn,
        intent = { Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS) }))

    add(Step("Ассистент по умолчанию", "Запуск Атласа как Bixby",
        isDone = ::isDefaultAssistant,
        intent = ::assistantIntent))
}

@Composable
fun PermissionsScreen(refresh: Int, onAllDone: () -> Unit) {
    val ctx = LocalContext.current
    val steps = remember { buildSteps() }
    var tick by remember { mutableIntStateOf(0) }

    val permLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()) { tick++ }
    val intentLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()) { tick++ }

    val done = remember(refresh, tick) { steps.map { it.isDone(ctx) } }
    val next = steps.indices.firstOrNull { !done[it] }?.let { steps[it] }

    fun run(s: Step) {
        try {
            s.runtimePerms?.let { permLauncher.launch(it) }
            s.intent?.let { intentLauncher.launch(it(ctx)) }
        } catch (e: Exception) {
            intentLauncher.launch(Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:${ctx.packageName}")))
        }
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Разрешения для Атласа", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(12.dp))

        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            itemsIndexed(steps) { i, s ->
                Card(
                    Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SurfaceDark)
                ) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(s.title, style = MaterialTheme.typography.titleMedium)
                            Text(s.why, style = MaterialTheme.typography.bodySmall)
                        }
                        if (done[i]) Text("✅")
                        else Button(onClick = { run(s) }) { Text("Разрешить") }
                    }
                }
            }
        }

        Button(
            onClick = { if (next == null) onAllDone() else run(next) },
            modifier = Modifier.fillMaxWidth()
        ) { Text(if (next == null) "Готово, запустить Атласа" else "Дальше") }
    }
}
