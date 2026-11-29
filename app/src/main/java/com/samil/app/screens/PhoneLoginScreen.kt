package com.samil.app.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.samil.app.AuthViewModel

@Composable
fun PhoneLoginScreen(vm: AuthViewModel, onSent: () -> Unit) {
    val ctx = LocalContext.current
    var number by remember { mutableStateOf("+966") }

    Column(
        Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("صامل", style = MaterialTheme.typography.headlineLarge)
        Spacer(Modifier.height(8.dp))
        Text("تطبيق بيع المونتاج المستعملة")
        Spacer(Modifier.height(32.dp))

        OutlinedTextField(
            value = number,
            onValueChange = { number = it },
            label = { Text("رقم الهاتف") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(16.dp))

        Button(
            onClick = { vm.sendCode(number, ctx as android.app.Activity, onSent) },
            enabled = !vm.isLoading.value && number.length >= 10,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (vm.isLoading.value) CircularProgressIndicator(Modifier.size(20.dp))
            else Text("إرسال رمز التحقق")
        }

        vm.error.value?.let {
            Spacer(Modifier.height(12.dp))
            Text(it, color = MaterialTheme.colorScheme.error)
        }
    }
}
