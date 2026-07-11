package com.ruffo.androidhermes

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AndroidHermesApp() }
    }
}

enum class HermesTab(val label: String) {
    Home("Home"),
    Permissions("Permission Center"),
    Audit("Audit"),
    Settings("Settings")
}

@Composable
fun AndroidHermesApp() {
    MaterialTheme {
        var selectedTab by remember { mutableStateOf(HermesTab.Home) }
        Scaffold(
            bottomBar = {
                NavigationBar {
                    HermesTab.entries.forEach { tab ->
                        NavigationBarItem(
                            selected = selectedTab == tab,
                            onClick = { selectedTab = tab },
                            label = { Text(tab.label) },
                            icon = { Text(tab.label.take(1)) }
                        )
                    }
                }
            }
        ) { padding ->
            Surface(modifier = Modifier.fillMaxSize().padding(padding)) {
                when (selectedTab) {
                    HermesTab.Home -> HomeScreen()
                    HermesTab.Permissions -> PermissionCenterScreen()
                    HermesTab.Audit -> PlaceholderScreen("Audit", "Review agent actions, approvals, and denied requests here.")
                    HermesTab.Settings -> PlaceholderScreen("Settings", "Configure local endpoint pairing, model providers, and privacy controls here.")
                }
            }
        }
    }
}

@Composable
fun HomeScreen() {
    Column(modifier = Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Android Hermes Agent", style = MaterialTheme.typography.headlineMedium)
        OnboardingTrustText()
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Status", style = MaterialTheme.typography.titleMedium)
                Text("MVP skeleton: platform adapters are isolated behind testable interfaces.")
                Text("Local endpoints stay disabled until explicitly paired and authorized.")
            }
        }
    }
}

@Composable
fun OnboardingTrustText() {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Trust and Control", style = MaterialTheme.typography.titleMedium)
            Text("Hermes only gets capabilities that you grant. Document access uses Android's picker, automation surfaces require explicit approvals, and endpoint access is localhost-only with expiring tokens.")
            Text("You can inspect actions in Audit and revoke permissions from Permission Center at any time.")
        }
    }
}

@Composable
fun PermissionCenterScreen(items: List<PermissionCenterItem> = defaultPermissionCenterItems()) {
    Column(modifier = Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Permission Center", style = MaterialTheme.typography.headlineMedium)
        Text("Review each capability before enabling it. Android may show additional system permission prompts.")
        items.forEach { item -> PermissionCenterRow(item) }
    }
}

@Composable
fun PermissionCenterRow(item: PermissionCenterItem) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Column(modifier = Modifier.weight(1f)) {
                Text(item.title, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                Text(item.description)
            }
            Button(onClick = item.onRequest) { Text(item.actionLabel) }
        }
    }
}

data class PermissionCenterItem(
    val title: String,
    val description: String,
    val actionLabel: String = "Review",
    val onRequest: () -> Unit = {}
)

fun defaultPermissionCenterItems(): List<PermissionCenterItem> = listOf(
    PermissionCenterItem("Documents", "Grant selected folders or files through Android's document picker."),
    PermissionCenterItem("Notifications", "Allow notification reading only when you choose to wire the system listener."),
    PermissionCenterItem("Local Endpoint", "Pair trusted localhost clients with scoped, expiring tokens."),
    PermissionCenterItem("Speech", "Enable speech capture or playback based on device availability.")
)

@Composable
fun PlaceholderScreen(title: String, message: String) {
    Column(modifier = Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(title, style = MaterialTheme.typography.headlineMedium)
        Text(message)
    }
}
