package com.fni421.studytasktracker.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.fni421.studytasktracker.viewmodel.AssistantViewModel

// PLACEHOLDER: Alamin replaces everything in this file.
// Keep the function signature exactly as it is (shared contract, brief section 4.4).
@Composable
fun AssistantScreen(
    viewModel: AssistantViewModel,
    onBack: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Assistant (placeholder)")
        Button(onClick = onBack) { Text("Back") }
    }
}
