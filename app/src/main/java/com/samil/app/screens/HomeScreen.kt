package com.samil.app.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.samil.app.AdViewModel

val SAMIL_CATEGORIES = listOf(
    "كاميرات",
    "عدسات",
    "إضاءة",
    "صوتيات",
    "حوامل وستاندات",
    "ملحقات"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(vm: AdViewModel, onCategory: (String) -> Unit, onAdd: () -> Unit) {
    Scaffold(
        topBar = { TopAppBar(title = { Text("صامل") }) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                text = { Text("أضف إعلان") },
                onClick = onAdd
            )
        }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().padding(16.dp)) {
            Text("اختر القسم", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(12.dp))
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(SAMIL_CATEGORIES) { cat ->
                    Card(Modifier.fillMaxWidth().height(96.dp).clickable { onCategory(cat) }) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(cat, style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
            }
        }
    }
}
