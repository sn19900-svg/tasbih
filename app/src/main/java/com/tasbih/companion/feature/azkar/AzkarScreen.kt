package com.tasbih.companion.feature.azkar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.tasbih.companion.domain.model.Dhikr

@Composable
fun AzkarScreen(
    onUseInCounter: () -> Unit,
    modifier: Modifier = Modifier,
    vm: AzkarViewModel = hiltViewModel()
) {
    val state by vm.uiState.collectAsState()
    val localSnackbar = remember { SnackbarHostState() }
    var editorOpen by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Dhikr?>(null) }
    var pendingDelete by remember { mutableStateOf<Dhikr?>(null) }

    LaunchedEffect(Unit) { vm.messages.collect { localSnackbar.showSnackbar(it) } }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(localSnackbar) },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                editing = null
                editorOpen = true
            }) {
                Icon(Icons.Default.Add, contentDescription = "إضافة ذكر")
            }
        }
    ) { inner ->
        if (state.items.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(inner), contentAlignment = Alignment.Center) {
                Text(
                    "لا توجد أذكار بعد. أضف ذكراً بالزر الدائري.",
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(inner),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.items, key = { it.dhikr.id }) { item ->
                    AzkarCard(
                        item = item,
                        onUse = {
                            vm.useInCounter(item.dhikr)
                            onUseInCounter()
                        },
                        onEdit = {
                            editing = item.dhikr
                            editorOpen = true
                        },
                        onDelete = { pendingDelete = item.dhikr }
                    )
                }
            }
        }
    }

    if (editorOpen) {
        DhikrEditorDialog(
            initialTitle = editing?.title ?: "",
            initialTarget = editing?.target ?: 33,
            isNew = editing == null,
            onDismiss = {
                editorOpen = false
                editing = null
            },
            onSave = { title, target ->
                vm.save(editing?.id, title, target)
                editorOpen = false
                editing = null
            }
        )
    }

    pendingDelete?.let { dhikr ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("حذف الذكر") },
            text = { Text("سيُحذف «${dhikr.title}» مع كل سجلّه. لا يمكن التراجع.") },
            confirmButton = {
                TextButton(onClick = {
                    vm.delete(dhikr.id)
                    pendingDelete = null
                }) { Text("حذف") }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text("إلغاء") }
            }
        )
    }
}
