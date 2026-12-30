package com.framepersecond.m3bitwarden.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.framepersecond.m3bitwarden.AppState
import com.framepersecond.m3bitwarden.MainTab
import com.framepersecond.m3bitwarden.data.ItemType
import com.framepersecond.m3bitwarden.ui.components.icon
import com.framepersecond.m3bitwarden.ui.components.label
import com.framepersecond.m3bitwarden.ui.icons.Symbols

/** Material 3 window size classes; the same breakpoints on phones, iPads and Android tablets. */
enum class WindowClass {
    Compact, Medium, Expanded, Large;

    companion object {
        fun of(width: Dp): WindowClass = when {
            width < 600.dp -> Compact
            width < 840.dp -> Medium
            width < 1200.dp -> Expanded
            else -> Large
        }
    }
}

val LocalWindowClass = compositionLocalOf { WindowClass.Compact }

/** True inside the item pane next to the list (tablets): no hero motion, own toolbar. */
val LocalInPane = compositionLocalOf { false }

/** The main destinations, shared by every navigation surface. */
data class Destination(val tab: MainTab, val label: String, val icon: ImageVector, val selectedIcon: ImageVector)

val Destinations = listOf(
    Destination(MainTab.Vault, "Tresor", Symbols.ShieldLock, Symbols.ShieldLockFill),
    Destination(MainTab.Codes, "Codes", Symbols.Timer, Symbols.Timer),
    Destination(MainTab.Generator, "Generator", Symbols.Password, Symbols.PasswordFill),
    Destination(MainTab.Settings, "Einstellungen", Symbols.Settings, Symbols.SettingsFill),
)

/**
 * Material 3 navigation rail for medium and larger windows (Android tablets): icons with labels
 * below, or a wide rail with labels beside them on large windows, plus the new-item button.
 */
@Composable
fun SideRail(state: AppState, wide: Boolean, onNew: (ItemType) -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxHeight().width(if (wide) 240.dp else 96.dp).padding(vertical = 16.dp, horizontal = if (wide) 12.dp else 8.dp),
        horizontalAlignment = if (wide) Alignment.Start else Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        var menu by remember { mutableStateOf(false) }
        Box {
        Surface(
            onClick = { menu = true },
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            shadowElevation = 3.dp,
            modifier = Modifier.padding(bottom = 24.dp).height(56.dp).let { if (wide) it else it.width(56.dp) },
        ) {
            Row(Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                Icon(Symbols.Add, "Neuer Eintrag")
                if (wide) {
                    Spacer(Modifier.width(12.dp))
                    Text("Neuer Eintrag", style = MaterialTheme.typography.titleMedium)
                }
            }
        }
        NewItemMenu(menu, { menu = false }, onNew)
        }
        Destinations.forEach { d ->
            val selected = state.selectedTab == d.tab
            val pill by animateColorAsState(if (selected) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent, spring(stiffness = 500f))
            val fg = if (selected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
            if (wide) {
                Row(
                    Modifier.fillMaxWidth().height(56.dp).clip(RoundedCornerShape(50)).background(pill)
                        .clickable(role = Role.Tab) { state.selectTab(d.tab) }.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(if (selected) d.selectedIcon else d.icon, null, tint = fg)
                    Spacer(Modifier.width(12.dp))
                    Text(d.label, style = MaterialTheme.typography.labelLarge, color = fg)
                }
            } else {
                Column(
                    Modifier.clip(RoundedCornerShape(16.dp)).clickable(role = Role.Tab) { state.selectTab(d.tab) }.padding(vertical = 6.dp).width(80.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(Modifier.width(56.dp).height(32.dp).clip(RoundedCornerShape(50)).background(pill), contentAlignment = Alignment.Center) {
                        Icon(if (selected) d.selectedIcon else d.icon, d.label, tint = fg)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(d.label, style = MaterialTheme.typography.labelMedium, color = fg, maxLines = 1)
                }
            }
        }
    }
}

/**
 * Samsung One UI tablet navigation: a side panel with the app's large title on top (One UI's
 * "viewing area"), roomy rounded destinations and the new-item button below them.
 */
@Composable
fun OneUiSidePanel(state: AppState, onNew: (ItemType) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxHeight().width(280.dp).padding(start = 16.dp, end = 8.dp, top = 48.dp, bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("Bitwarden", fontSize = 34.sp, lineHeight = 40.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 12.dp, bottom = 24.dp))
        Destinations.forEach { d ->
            val selected = state.selectedTab == d.tab
            val bg by animateColorAsState(if (selected) MaterialTheme.colorScheme.surface else Color.Transparent, spring(stiffness = 500f))
            val fg = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
            Row(
                Modifier.fillMaxWidth().height(52.dp).clip(RoundedCornerShape(26.dp)).background(bg)
                    .clickable(role = Role.Tab) { state.selectTab(d.tab) }.padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(if (selected) d.selectedIcon else d.icon, null, tint = fg)
                Spacer(Modifier.width(16.dp))
                Text(d.label, fontSize = 16.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal, color = fg)
            }
        }
        var menu by remember { mutableStateOf(false) }
        Box {
        Surface(
            onClick = { menu = true },
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.padding(top = 16.dp).fillMaxWidth().height(52.dp),
        ) {
            Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                Icon(Symbols.Add, null, Modifier.size(22.dp))
                Spacer(Modifier.width(8.dp))
                Text("Neuer Eintrag", fontWeight = FontWeight.Bold)
            }
        }
        NewItemMenu(menu, { menu = false }, onNew)
        }
    }
}

/** The item types to create, opened from a side navigation's new-item button. */
@Composable
private fun NewItemMenu(expanded: Boolean, onDismiss: () -> Unit, onPick: (ItemType) -> Unit) {
    DropdownMenu(expanded = expanded, onDismissRequest = onDismiss) {
        ItemType.entries.forEach { type ->
            DropdownMenuItem(
                text = { Text(type.label) },
                leadingIcon = { Icon(type.icon, null) },
                onClick = { onDismiss(); onPick(type) },
            )
        }
    }
}

/** The item pane next to the list: a rounded surface, as in M3's list-detail layout. */
@Composable
fun DetailPane(modifier: Modifier = Modifier, oneUi: Boolean, content: @Composable () -> Unit) {
    Surface(
        modifier.fillMaxHeight().padding(PaddingValues(top = 12.dp, end = 12.dp, bottom = 12.dp)),
        shape = RoundedCornerShape(if (oneUi) 26.dp else 28.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) { content() }
}
