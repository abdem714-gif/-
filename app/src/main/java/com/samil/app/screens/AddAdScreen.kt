package com.samil.app.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.samil.app.AdViewModel
import com.samil.app.models.Ad

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddAdScreen(vm: AdViewModel, onDone: () -> Unit) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(SAMIL_CATEGORIES.first()) }
    var condition by remember { mutableStateOf("مستعمل") }
    var imageUrl by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }

    Scaffold(topBar = { TopAppBar(title = { Text("أضف إعلان") }) }) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("عنوان الإعلان") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("الوصف") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = price,
                onValueChange = { input -> price = input.filter { it.isDigit() || it == '.' } },
                label = { Text("السعر") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
                OutlinedTextField(
                    value = category,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("القسم") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    SAMIL_CATEGORIES.forEach { item ->
                        DropdownMenuItem(
                            text = { Text(item) },
                            onClick = {
                                category = item
                                expanded = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = condition,
                onValueChange = { condition = it },
                label = { Text("الحالة") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = imageUrl,
                onValueChange = { imageUrl = it },
                label = { Text("رابط الصورة (اختياري)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(8.dp))

            Button(
                onClick = {
                    vm.addAd(
                        Ad(
                            title = title.trim(),
                            description = description.trim(),
                            price = price.toDoubleOrNull() ?: 0.0,
                            imageUrl = imageUrl.trim(),
                            category = category,
                            condition = condition.trim()
                        )
                    ) { onDone() }
                },
                enabled = title.isNotBlank() && !vm.isLoading.value,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (vm.isLoading.value) CircularProgressIndicator(Modifier.size(20.dp))
                else Text("نشر الإعلان")
            }

            vm.error.value?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }
        }
    }
}
