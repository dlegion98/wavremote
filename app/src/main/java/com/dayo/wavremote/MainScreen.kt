package com.dayo.wavremote

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.Router
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Router
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.HorizontalDivider
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.rounded.SpaceDashboard
import androidx.compose.material.icons.outlined.SpaceDashboard
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.NetworkWifi
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.semantics.Role

private data class TabSpec(val tab: Tab, val label: String, val on: ImageVector, val off: ImageVector)

private val TABS = listOf(
    TabSpec(Tab.HOME, "Overview", Icons.Rounded.SpaceDashboard, Icons.Outlined.SpaceDashboard),
    TabSpec(Tab.DEVICES, "Devices", Icons.Rounded.Devices, Icons.Outlined.Devices),
    TabSpec(Tab.WIFI, "Wi-Fi", Icons.Rounded.Wifi, Icons.Outlined.Wifi),
    TabSpec(Tab.MORE, "More", Icons.Rounded.Tune, Icons.Outlined.Tune),
)

@Composable
fun MainScreen(vm: AppViewModel) {
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(vm.message) {
        vm.message?.let {
            snackbar.showSnackbar(it)
            vm.message = null
        }
    }

    // Live refresh of the visible tab every 10 s.
    LaunchedEffect(vm.tab) {
        while (true) {
            delay(10_000)
            when (vm.tab) {
                Tab.HOME -> vm.refreshOverview(quiet = true)
                Tab.DEVICES -> vm.refreshDevices(quiet = true)
                else -> {}
            }
        }
    }

    val wide = LocalWide.current
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = { if (!wide) BottomTabBar(vm) },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        Row(Modifier.fillMaxSize().padding(padding)) {
            // Unfolded: tabs move to a rail down the left edge instead of the bottom bar.
            if (wide) SideRail(vm)
            Column(Modifier.weight(1f).fillMaxHeight()) {
                if (vm.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
                if (vm.away) Row(
                    Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.primaryContainer)
                        .clickable { vm.openSettings(SettingsPage.AWAY) }
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.Public, null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(10.dp))
                    Text("Away from home, connected through Tailscale or your VPN", style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer)
                }
                AnimatedContent(
                    targetState = vm.tab,
                    transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(100)) },
                    label = "tab",
                ) { tab ->
                    when (tab) {
                        Tab.HOME -> DashboardHome(vm)
                        Tab.DEVICES -> DevicesTab(vm)
                        // Single-column tabs stay a readable width when the phone is unfolded.
                        Tab.WIFI -> CenteredColumn(READABLE_WIDTH + 80.dp) { WifiTab(vm) }
                        Tab.MORE -> CenteredColumn(READABLE_WIDTH + 80.dp) { MoreTab(vm) }
                    }
                }
            }
        }
    }
}

/** Flat tab bar: hairline top border, accent marker over the active tab, no pill indicator. */
@Composable
private fun BottomTabBar(vm: AppViewModel) {
    Column(Modifier.background(MaterialTheme.colorScheme.surfaceContainerLow)) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Row(Modifier.fillMaxWidth().navigationBarsPadding().height(62.dp)) {
            TABS.forEach { t ->
                val sel = vm.tab == t.tab
                val c by animateColorAsState(
                    if (sel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    tween(200), label = "tabColor")
                val marker by animateDpAsState(if (sel) 32.dp else 0.dp, tween(220), label = "tabMarker")
                Column(
                    Modifier.weight(1f).fillMaxHeight()
                        .selectable(selected = sel, role = Role.Tab, onClick = { vm.tab = t.tab }),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(Modifier.width(marker).height(3.dp).background(MaterialTheme.colorScheme.primary))
                    Spacer(Modifier.height(7.dp))
                    Icon(if (sel) t.on else t.off, contentDescription = null, tint = c, modifier = Modifier.size(24.dp))
                    Spacer(Modifier.height(3.dp))
                    Text(t.label, style = MaterialTheme.typography.labelSmall, color = c,
                        fontWeight = if (sel) FontWeight.SemiBold else FontWeight.Medium)
                }
            }
        }
    }
}

/** The same tabs as a flat rail down the left edge, for wide screens. Accent marker on the left of the active tab. */
@Composable
private fun SideRail(vm: AppViewModel) {
    Row(Modifier.fillMaxHeight().background(MaterialTheme.colorScheme.surfaceContainerLow)) {
        Column(
            Modifier.width(88.dp).fillMaxHeight().padding(top = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            TABS.forEach { t ->
                val sel = vm.tab == t.tab
                val c by animateColorAsState(
                    if (sel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    tween(200), label = "railColor")
                val marker by animateDpAsState(if (sel) 32.dp else 0.dp, tween(220), label = "railMarker")
                Box(
                    Modifier.fillMaxWidth().height(72.dp)
                        .selectable(selected = sel, role = Role.Tab, onClick = { vm.tab = t.tab }),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(Modifier.align(Alignment.CenterStart).width(3.dp).height(marker)
                        .background(MaterialTheme.colorScheme.primary))
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(if (sel) t.on else t.off, contentDescription = null, tint = c, modifier = Modifier.size(26.dp))
                        Spacer(Modifier.height(4.dp))
                        Text(t.label, style = MaterialTheme.typography.labelMedium, color = c,
                            fontWeight = if (sel) FontWeight.SemiBold else FontWeight.Medium)
                    }
                }
            }
        }
        Box(Modifier.width(1.dp).fillMaxHeight().background(MaterialTheme.colorScheme.outlineVariant))
    }
}

@Composable
fun Loading() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
}

/** Label/value pair used inside sheets and dense groups. */
@Composable
fun InfoRow(label: String, value: String?, onClick: (() -> Unit)? = null) {
    Row(
        Modifier.fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f))
        Spacer(Modifier.width(12.dp))
        Text(value ?: "—", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
    }
}

/** Header used at the top of each tab, with an optional refresh action. */
@Composable
fun TabHeader(title: String, subtitle: String? = null, onRefresh: (() -> Unit)? = null) {
    Row(Modifier.fillMaxWidth().padding(start = 4.dp, top = 12.dp), verticalAlignment = Alignment.Top) {
        ScreenTitle(title, subtitle, Modifier.weight(1f))
        if (onRefresh != null) IconButton(onClick = onRefresh) {
            Icon(Icons.Rounded.Refresh, contentDescription = "Refresh", tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

// ================================================================ More

@Composable
private fun NodeTile(name: String, sub: String, status: String, color: androidx.compose.ui.graphics.Color, onClick: () -> Unit) {
    Column(
        Modifier.width(150.dp).card().clickable(onClick = onClick).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBadge(Icons.Rounded.Router, color, size = 40.dp)
            Spacer(Modifier.weight(1f))
            StatusDot(color)
        }
        Column {
            Text(name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
            Text(sub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            Text(status, style = MaterialTheme.typography.labelSmall, color = color)
        }
    }
}

@Composable
private fun MoreTab(vm: AppViewModel) {
    var confirmReboot by remember { mutableStateOf(false) }
    var confirmLogout by remember { mutableStateOf(false) }
    var confirmAll by remember { mutableStateOf(false) }
    var restartNode by remember { mutableStateOf<MeshNode?>(null) }
    LaunchedEffect(Unit) { if (vm.meshNodes == null) vm.refreshMesh(quiet = true) }
    val wav = Wav.colors

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { TabHeader("More", onRefresh = { vm.refreshMesh() }) }

        item {
            GroupLabel("Mesh points (tap one to restart it)")
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                NodeTile("Main router", vm.host ?: "", "Online", wav.signal) { confirmReboot = true }
                vm.meshNodes?.forEach { n ->
                    NodeTile(n.name, n.ip ?: "", meshLinkLabel(n.rssi),
                        if ((n.rssi ?: -60) < -73) wav.activity else wav.signal) { restartNode = n }
                }
                if (vm.meshNodes?.isEmpty() == true) NodeTile("No satellites", "Add one in web settings", "Not paired",
                    MaterialTheme.colorScheme.outline) { vm.openWebSettings() }
            }
        }

        item {
            GroupLabel("Settings")
            CategoryGrid(vm)
        }

        item {
            GroupLabel("App")
            AppUpdateCard(vm)
        }

        item {
            GroupLabel("Manage")
            Group {
                GroupRow("All settings", "Wi-Fi, guests, internet, ports, VPN, time, firmware",
                    icon = Icons.Rounded.Settings, onClick = { vm.openSettings() })
                GroupDivider()
                GroupRow("Restart router", "Everyone is offline for about 2 minutes",
                    icon = Icons.Rounded.RestartAlt, iconTint = wav.activity, onClick = { confirmReboot = true })
                GroupDivider()
                GroupRow("Restart everything", "Every mesh point, then the router. About 3 minutes",
                    icon = Icons.Rounded.RestartAlt, iconTint = wav.fault, onClick = { confirmAll = true })
                GroupDivider()
                GroupRow("Web settings", "The router's own pages",
                    icon = Icons.Rounded.OpenInBrowser, iconTint = MaterialTheme.colorScheme.secondary,
                    onClick = vm::openWebSettings)
            }
        }

        item {
            Group {
                GroupRow("Sign out", icon = Icons.Rounded.Logout, iconTint = wav.fault, titleColor = wav.fault,
                    onClick = { confirmLogout = true })
            }
        }
    }

    if (confirmReboot) {
        AlertDialog(
            onDismissRequest = { confirmReboot = false },
            title = { Text("Restart the router?") },
            text = { Text("All devices lose internet for about 2 minutes while it restarts.") },
            confirmButton = { TextButton(onClick = { confirmReboot = false; vm.reboot() }) { Text("Restart") } },
            dismissButton = { TextButton(onClick = { confirmReboot = false }) { Text("Cancel") } },
        )
    }
    restartNode?.let { n ->
        AlertDialog(
            onDismissRequest = { restartNode = null },
            title = { Text("Restart ${n.name}?") },
            text = { Text("Devices near it lose Wi-Fi for about 2 minutes while it restarts. Everything else keeps working.") },
            confirmButton = { TextButton(onClick = { restartNode = null; vm.restartNode(n) }) { Text("Restart") } },
            dismissButton = { TextButton(onClick = { restartNode = null }) { Text("Cancel") } },
        )
    }
    if (confirmAll) {
        AlertDialog(
            onDismissRequest = { confirmAll = false },
            title = { Text("Restart everything?") },
            text = { Text("Every mesh point and the main router restart. All devices lose internet for about 3 minutes.") },
            confirmButton = { TextButton(onClick = { confirmAll = false; vm.restartEverything() }) { Text("Restart all") } },
            dismissButton = { TextButton(onClick = { confirmAll = false }) { Text("Cancel") } },
        )
    }
    if (confirmLogout) {
        AlertDialog(
            onDismissRequest = { confirmLogout = false },
            title = { Text("Sign out?") },
            text = { Text("You'll need the router password to sign in again.") },
            confirmButton = { TextButton(onClick = { confirmLogout = false; vm.logout(forget = true) }) { Text("Sign out") } },
            dismissButton = { TextButton(onClick = { confirmLogout = false }) { Text("Cancel") } },
        )
    }
}
