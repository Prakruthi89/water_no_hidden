package com.example.anthar_jalawatchnaturalresources.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.anthar_jalawatchnaturalresources.data.BorewellLog
import com.example.anthar_jalawatchnaturalresources.ui.viewmodel.BorewellViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyLogsScreen(viewModel: BorewellViewModel, onBack: () -> Unit, onNavigateToDetails: (BorewellLog) -> Unit) {
    val logs = viewModel.logs

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Borewell Logs") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        if (logs.isEmpty()) {
            Box(modifier = Modifier.padding(padding).fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                Text("No logs found. Add your first borewell log!", color = Color.Gray)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(logs) { log ->
                    BorewellListItem(log) { onNavigateToDetails(log) }
                }
            }
        }
    }
}
