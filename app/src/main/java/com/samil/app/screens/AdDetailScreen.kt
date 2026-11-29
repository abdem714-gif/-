package com.samil.app.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.samil.app.AdViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdDetailScreen(vm: AdViewModel, adId: String, onBack: () -> Unit) {
    val ad = vm.ads.firstOrNull { it.id == adId }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(ad?.title ?: "إعلان") },
                navigationIcon = {
                    TextButton(onClick = onBack) { Text("رجوع") }
                }
            )
        }
    ) { padding ->
        if (ad == null) {
            Box(
                Modifier.padding(padding).fillMaxSize(),
                contentAlignment = Alignment.Center
            ) { Text("الإعلان غير متاح") }
        } else {
            Column(
                Modifier.padding(padding).fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                if (ad.imageUrl.isNotBlank()) {
                    AsyncImage(
                        model = ad.imageUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().height(220.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    Spacer(Modifier.height(16.dp))
                }

                Text(ad.title, style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(8.dp))
                Text("${ad.price} ر.س", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(8.dp))
                Text("الحالة: ${ad.condition}", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(16.dp))
                Text(ad.description, style = MaterialTheme.typography.bodyLarge)
                Spacer(Modifier.height(24.dp))
                HorizontalDivider()
                Spacer(Modifier.height(16.dp))
                Text("البائع: ${ad.sellerPhone}", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
