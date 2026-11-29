package com.samil.app.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.samil.app.AdViewModel
import com.samil.app.models.Ad

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryScreen(vm: AdViewModel, category: String, onAdClick: (String) -> Unit) {
    LaunchedEffect(category) { vm.loadByCategory(category) }

    Scaffold(topBar = { TopAppBar(title = { Text(category) }) }) { padding ->
        when {
            vm.error.value != null -> Box(
                Modifier.padding(padding).fillMaxSize().padding(24.dp),
                contentAlignment = Alignment.Center
            ) { Text(vm.error.value ?: "", color = MaterialTheme.colorScheme.error) }

            vm.isLoading.value -> Box(
                Modifier.padding(padding).fillMaxSize(),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator() }

            vm.ads.isEmpty() -> Box(
                Modifier.padding(padding).fillMaxSize(),
                contentAlignment = Alignment.Center
            ) { Text("لا توجد إعلانات في هذا القسم بعد") }

            else -> LazyColumn(
                Modifier.padding(padding).fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(vm.ads, key = { it.id }) { ad ->
                    AdCard(ad) { onAdClick(ad.id) }
                }
            }
        }
    }
}

@Composable
private fun AdCard(ad: Ad, onClick: () -> Unit) {
    Card(Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            if (ad.imageUrl.isNotBlank()) {
                AsyncImage(
                    model = ad.imageUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(72.dp).clip(RoundedCornerShape(8.dp))
                )
                Spacer(Modifier.width(12.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(ad.title, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                Text("${ad.price} ر.س", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(2.dp))
                Text(ad.condition, style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}
