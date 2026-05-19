package com.example.anthar_jalawatchnaturalresources.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.anthar_jalawatchnaturalresources.data.BorewellLog
import com.example.anthar_jalawatchnaturalresources.ui.components.VerticalScale
import com.example.anthar_jalawatchnaturalresources.ui.viewmodel.BorewellViewModel
import kotlin.random.Random
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BorewellLogScreen(viewModel: BorewellViewModel, onBack: () -> Unit) {
    val currentLocation by viewModel.currentLocation.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var id by remember { mutableStateOf("BH-${Random.nextInt(10, 99)}") }
    var depth by remember { mutableStateOf("") }
    var year by remember { mutableStateOf("") }
    var yield by remember { mutableStateOf("") }
    var waterQuality by remember { mutableStateOf("Good") }
    var notes by remember { mutableStateOf("") }

    val depthValue = depth.toDoubleOrNull() ?: 0.0

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Log Borewell Data") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF004D40),
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { padding ->
        Row(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(text = "New Entry", style = MaterialTheme.typography.titleLarge, color = Color(0xFF004D40))

                if (currentLocation != null) {
                    Text(
                        text = "📍 Live Location: ${String.format("%.4f", currentLocation?.latitude)}, ${String.format("%.4f", currentLocation?.longitude)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                } else {
                    Text(
                        text = "⏳ Detecting location...",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                OutlinedTextField(
                    value = id,
                    onValueChange = { id = it },
                    label = { Text("Borewell ID") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = depth,
                    onValueChange = { depth = it },
                    label = { Text("Depth (in feet)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = year,
                    onValueChange = { year = it },
                    label = { Text("Year of Digging") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = yield,
                    onValueChange = { yield = it },
                    label = { Text("Current Yield (inch)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Water Quality", style = MaterialTheme.typography.labelLarge)
                OutlinedTextField(
                    value = waterQuality,
                    onValueChange = { waterQuality = it },
                    label = { Text("Quality (Good/Moderate/Poor)") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes (Optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3
                )

                Button(
                    onClick = {
                        if (depth.isEmpty() || year.isEmpty() || yield.isEmpty()) {
                            scope.launch { snackbarHostState.showSnackbar("Please fill all required fields") }
                            return@Button
                        }
                        val log = BorewellLog(
                            id = id,
                            depth = depthValue,
                            yearOfDigging = year.toIntOrNull() ?: 2024,
                            yield = yield.toDoubleOrNull() ?: 0.0,
                            waterQuality = waterQuality,
                            notes = notes,
                            latitude = currentLocation?.latitude ?: 12.9716,
                            longitude = currentLocation?.longitude ?: 77.5946
                        )
                        viewModel.addLog(log)
                        scope.launch { 
                            snackbarHostState.showSnackbar("Log saved successfully!")
                        }
                        // Clear fields
                        depth = ""
                        year = ""
                        yield = ""
                        notes = ""
                        id = "BH-${Random.nextInt(10, 99)}"
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF004D40))
                ) {
                    Text("Save Community Log")
                }
                
                Spacer(modifier = Modifier.height(24.dp))
            }

            VerticalScale(depth = depthValue)
        }
    }
}
