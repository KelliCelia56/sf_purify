package com.edeit.sfrec

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.*
import top.yukonga.miuix.kmp.preference.OverlayDropdownPreference
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeController

class ConfigActivity : ComponentActivity() {
    private val prefs by lazy { SettingsProvider.prefs(this) }
    private var splash by mutableStateOf(true)
    private var shelf by mutableStateOf(true)
    private var count by mutableIntStateOf(4)
    private var connection by mutableIntStateOf(R.string.checking)
    private var detail by mutableStateOf("")
    private var connected by mutableStateOf(false)
    private var request = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MiuixTheme(controller = remember { ThemeController(ColorSchemeMode.System) }) {
                SettingsPage()
            }
        }
    }
    override fun onResume() {
        super.onResume()
        val stored = SettingsProvider.settings(prefs)
        splash = stored.getBoolean("splash")
        shelf = stored.getBoolean("enabled")
        count = stored.getInt("count")
        send("query")
    }

    private fun save() {
        prefs.edit().putBoolean("splash", splash).putBoolean("enabled", shelf).putInt("count", count).apply()
        send("set")
    }

    private fun send(command: String) {
        val sequence = ++request
        val intent = Intent(SettingsProvider.ACTION).setPackage(SettingsProvider.TARGET)
            .putExtra("cmd", command)
        if (command != "query") intent.putExtra("settings", SettingsProvider.settings(prefs))
        sendOrderedBroadcast(intent, null, object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                if (sequence != request || isDestroyed) return
                val result = getResultExtras(false)
                val replied = resultCode == Activity.RESULT_OK && result != null
                connected = replied && result?.getBoolean("supported") == true
                connection = when {
                    !replied -> R.string.disconnected
                    !connected -> R.string.unsupported
                    else -> R.string.connected
                }
                detail = when {
                    !replied -> getString(R.string.offline_hint)
                    !connected -> getString(R.string.version_hint)
                    !shelf -> getString(R.string.shelf_off)
                    result!!.getInt("size") == 0 -> getString(R.string.empty_shelf)
                    !result.getBoolean("ok") -> getString(R.string.cache_failed)
                    command == "refresh" || command == "sync" -> getString(R.string.applied, result.getInt("size"))
                    else -> getString(R.string.pool, result.getInt("size"))
                }
            }
        }, null, Activity.RESULT_CANCELED, null, null)
    }

    @Composable private fun SettingsPage() {
        val scroll = MiuixScrollBehavior()
        val wide = LocalConfiguration.current.screenWidthDp >= 600
        val choices = (1..10).map { stringResource(R.string.book_count, it) }
        Scaffold(topBar = {
            TopAppBar(title = stringResource(R.string.app_name), expandable = !wide, scrollBehavior = scroll)
        }) { padding ->
            LazyColumn(modifier = Modifier.fillMaxSize().nestedScroll(scroll.nestedScrollConnection),
                contentPadding = padding) {
                item {
                    Group(R.string.launch_group) {
                        SwitchPreference(title = stringResource(R.string.skip_splash),
                            summary = stringResource(R.string.skip_hint), checked = splash,
                            onCheckedChange = { splash = it; save() })
                    }
                }
                item {
                    Group(R.string.shelf_group) {
                        SwitchPreference(title = stringResource(R.string.shelf_title),
                            summary = stringResource(R.string.shelf_hint), checked = shelf,
                            onCheckedChange = { shelf = it; save() })
                        OverlayDropdownPreference(title = stringResource(R.string.count_title), items = choices,
                            selectedIndex = count - 1, enabled = shelf, onSelectedIndexChange = { count = it + 1; save() })
                        BasicComponent(title = stringResource(R.string.refresh), enabled = connected && shelf,
                            onClick = { send("refresh") })
                        BasicComponent(title = stringResource(R.string.sync), enabled = connected && shelf,
                            onClick = { send("sync") })
                    }
                }
                item {
                    Group(R.string.host_group) {
                        BasicComponent(title = stringResource(connection), summary = detail,
                            onClick = { send("query") })
                        BasicComponent(title = stringResource(R.string.open_target), onClick = {
                            val launch = packageManager.getLaunchIntentForPackage(SettingsProvider.TARGET)
                            if (launch != null) startActivity(launch) else detail = getString(R.string.missing_app)
                        })
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }

    @Composable private fun Group(title: Int, content: @Composable () -> Unit) {
        SmallTitle(text = stringResource(title))
        Card(modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, bottom = 12.dp)) {
            Column { content() }
        }
    }
}
