package com.tasbih.companion.feature.counter

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun CounterScreen(
    onOpenAzkar: () -> Unit,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
    vm: CounterViewModel = hiltViewModel()
) {
    val state by vm.uiState.collectAsState()
    var showPicker by remember { mutableStateOf(false) }
    val target = state.dhikr?.target ?: 0

    LaunchedEffect(Unit) {
        vm.events.collect { event ->
            when (event) {
                is CounterEvent.TargetReached ->
                    snackbarHostState.showSnackbar("أتممت هدف «${event.title}»")
                is CounterEvent.ResetDone ->
                    snackbarHostState.showSnackbar("تم تصفير عدّ اليوم")
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.30f),
                        MaterialTheme.colorScheme.background
                    )
                )
            )
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "رفيق التسبيح",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(18.dp))
        Text(
            text = state.dhikr?.title ?: "لم تختر ذكراً بعد",
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center
        )
        if (target > 0) {
            Spacer(Modifier.height(4.dp))
            Text(
                "هدف اليوم $target تسبيحة",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(22.dp))
        CounterRing(
            count = state.count,
            progress = state.targetPercent,
            enabled = state.dhikr != null,
            onTap = { vm.onTap() }
        )
        Spacer(Modifier.height(18.dp))
        Text(state.count.toString(), style = MaterialTheme.typography.displayLarge)
        Text(
            "اضغط في أي مكان داخل الدائرة",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(18.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = { showPicker = true }) { Text("ذكر آخر") }
            OutlinedButton(onClick = { vm.resetTodayCount() }) { Text("تصفير اليوم") }
        }
        Spacer(Modifier.height(22.dp))
        GoalCard(
            dailyTotal = state.dailyTotal,
            dailyGoal = state.dailyGoal,
            progress = state.goalPercent
        )
        Spacer(Modifier.height(28.dp))
    }

    if (showPicker) {
        DhikrPickerSheet(
            items = state.allDhikr,
            activeId = state.dhikr?.id,
            onPick = {
                vm.choose(it)
                showPicker = false
            },
            onAddNew = {
                showPicker = false
                onOpenAzkar()
            },
            onDismiss = { showPicker = false }
        )
    }
}
