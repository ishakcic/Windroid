package com.windroid.feature.files

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ViewList
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.windroid.core.ui.components.MicaSurface
import com.windroid.core.ui.components.Win11Button
import com.windroid.core.ui.components.Win11SearchBox
import com.windroid.core.ui.components.Win11Toggle
import com.windroid.core.ui.theme.Win11Theme

@Composable
fun FileExplorerScreen(
    viewModel: FileExplorerViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()
    val isRooted by viewModel.isRooted.collectAsState()
    val colors = Win11Theme.colors
    var showNewFolderDialog by remember { mutableStateOf(false) }
    var newFolderName by remember { mutableStateOf("") }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val filtered = remember(state.items, state.searchQuery) {
        if (state.searchQuery.isBlank()) state.items
        else state.items.filter { it.name.contains(state.searchQuery, ignoreCase = true) }
    }

    Column(modifier = Modifier.fillMaxSize().background(colors.surface)) {
        // Ust Toolbar + Adres cubugu + Arama
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.surfaceAlt)
                .border(1.dp, colors.border)
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Win11Button("", icon = Icons.Rounded.ArrowUpward, onClick = viewModel::navigateUp)
            Win11Button("", icon = Icons.Rounded.Refresh, onClick = { viewModel.navigateTo(state.currentPath) })
            Text(
                text = state.currentPath,
                style = Win11Theme.typography.body,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(4.dp))
                    .background(colors.cardBg)
                    .border(1.dp, colors.border, RoundedCornerShape(4.dp))
                    .padding(horizontal = 10.dp, vertical = 7.dp),
            )
            Win11SearchBox(
                value = state.searchQuery,
                onValueChange = viewModel::updateSearch,
                placeholder = "Ara...",
                leadingIcon = Icons.Rounded.Search,
                modifier = Modifier.width(180.dp),
            )
            Win11Button("", icon = Icons.Rounded.CreateNewFolder, onClick = { showNewFolderDialog = true })
            Win11Button(
                "",
                icon = Icons.Rounded.Delete,
                enabled = state.selectedItem != null,
                onClick = { showDeleteConfirm = true },
            )
            Win11Button(
                "",
                icon = if (state.isGridMode) Icons.Rounded.ViewList else Icons.Rounded.GridView,
                onClick = viewModel::toggleGridMode,
            )
        }

        Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
            // SOL NAVIGASYON PANELI
            MicaSurface(
                modifier = Modifier.width(190.dp).fillMaxHeight(),
                shape = RoundedCornerShape(0.dp),
                tint = colors.surfaceAlt,
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    item { Text("Hizli Erisim", style = Win11Theme.typography.caption, color = colors.textSecondary) }
                    items(viewModel.repository.quickAccessPaths()) { (label, path) ->
                        SidebarNavItem(label = label, selected = state.currentPath == path) { viewModel.navigateTo(path) }
                    }
                    item {
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("ROOT Modu", style = Win11Theme.typography.bodyStrong, color = colors.textPrimary)
                            Win11Toggle(
                                checked = state.rootMode,
                                enabled = isRooted,
                                onCheckedChange = viewModel::toggleRootMode,
                            )
                        }
                    }
                    if (state.rootMode && isRooted) {
                        items(viewModel.repository.rootPartitionPaths) { (label, path) ->
                            SidebarNavItem(label = label, selected = state.currentPath == path) { viewModel.navigateTo(path) }
                        }
                    }
                }
            }

            // ORTA DOSYA LISTESI
            Column(modifier = Modifier.weight(1f).fillMaxHeight().padding(10.dp)) {
                state.error?.let {
                    Text(it, style = Win11Theme.typography.caption, color = colors.danger, modifier = Modifier.padding(bottom = 6.dp))
                }
                if (state.isGridMode) {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 110.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(filtered, key = { it.path }) { item ->
                            val selected = item.path == state.selectedItem?.path
                            Column(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (selected) colors.hoverBg else Color.Transparent)
                                    .clickable {
                                        if (selected) viewModel.openItem(item) else viewModel.selectItem(item)
                                    }
                                    .padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Icon(
                                    imageVector = if (item.isDirectory) Icons.Rounded.Folder else Icons.Rounded.Description,
                                    contentDescription = null,
                                    tint = if (item.isDirectory) colors.accent else colors.textSecondary,
                                    modifier = Modifier.size(34.dp),
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(item.name, style = Win11Theme.typography.caption, color = colors.textPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        items(filtered, key = { it.path }) { item ->
                            val selected = item.path == state.selectedItem?.path
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(if (selected) colors.hoverBg else Color.Transparent)
                                    .clickable {
                                        if (selected) viewModel.openItem(item) else viewModel.selectItem(item)
                                    }
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = if (item.isDirectory) Icons.Rounded.Folder else Icons.Rounded.Description,
                                    contentDescription = null,
                                    tint = if (item.isDirectory) colors.accent else colors.textSecondary,
                                    modifier = Modifier.size(20.dp),
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(item.name, style = Win11Theme.typography.body, color = colors.textPrimary, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    if (item.isDirectory) "Klasor" else "${item.sizeBytes / 1024} KB",
                                    style = Win11Theme.typography.caption,
                                    color = colors.textSecondary,
                                )
                            }
                        }
                    }
                }
            }

            // SAG ONIZLEME PANELI
            if (state.showPreviewPane && state.selectedItem != null) {
                val sel = state.selectedItem!!
                Column(
                    modifier = Modifier
                        .width(210.dp)
                        .fillMaxHeight()
                        .background(colors.surfaceAlt)
                        .border(1.dp, colors.border)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(sel.name, style = Win11Theme.typography.subtitle, color = colors.textPrimary, maxLines = 2)
                    Text(if (sel.isDirectory) "Klasor" else "${sel.sizeBytes} bayt", style = Win11Theme.typography.caption, color = colors.textSecondary)
                    state.previewText?.let { preview ->
                        Text(preview, style = Win11Theme.typography.micro, color = colors.textPrimary, maxLines = 20, overflow = TextOverflow.Ellipsis)
                    }
                    Spacer(Modifier.weight(1f))
                    Win11Button(text = "Ac", primary = true, onClick = { viewModel.openItem(sel) }, modifier = Modifier.fillMaxWidth())
                }
            }
        }
    }

    if (showNewFolderDialog) {
        AlertDialog(
            onDismissRequest = { showNewFolderDialog = false },
            containerColor = colors.cardBg,
            title = { Text("Yeni Klasor", color = colors.textPrimary) },
            text = {
                Win11SearchBox(value = newFolderName, onValueChange = { newFolderName = it }, placeholder = "Klasor adi", modifier = Modifier.fillMaxWidth())
            },
            confirmButton = {
                Win11Button("Olustur", primary = true, onClick = {
                    viewModel.createFolder(newFolderName)
                    newFolderName = ""
                    showNewFolderDialog = false
                })
            },
            dismissButton = { Win11Button("Iptal", onClick = { showNewFolderDialog = false }) },
        )
    }

    if (showDeleteConfirm && state.selectedItem != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = colors.cardBg,
            title = { Text("Silme Onayi", color = colors.textPrimary) },
            text = { Text("'${state.selectedItem?.name}' kalici olarak silinsin mi?", color = colors.textSecondary) },
            confirmButton = {
                Win11Button("Sil", primary = true, onClick = {
                    viewModel.deleteSelected(confirmed = true)
                    showDeleteConfirm = false
                })
            },
            dismissButton = { Win11Button("Iptal", onClick = { showDeleteConfirm = false }) },
        )
    }
}

@Composable
private fun SidebarNavItem(label: String, selected: Boolean, onClick: () -> Unit) {
    val colors = Win11Theme.colors
    Text(
        text = label,
        style = Win11Theme.typography.body,
        color = if (selected) colors.accent else colors.textPrimary,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(4.dp))
            .background(if (selected) colors.hoverBg else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        maxLines = 1,
    )
}
