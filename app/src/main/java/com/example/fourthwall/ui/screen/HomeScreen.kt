package com.example.fourthwall.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun HomeScreen(
    nama: String,
    role: String,
    onOpenManhwa: () -> Unit,
    onOpenGenre: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isAdmin = role == "admin"
    // Menu dengan aksi null belum dibuat.
    val menus: List<Pair<String, (() -> Unit)?>> = if (isAdmin) {
        listOf("Kelola Manhwa" to onOpenManhwa, "Kelola Genre" to onOpenGenre)
    } else {
        listOf(
            "Daftar Manhwa" to onOpenManhwa,
            "Daftar Genre" to onOpenGenre,
            "Progres Baca" to null,
            "Catatan" to null,
            "Koleksi" to null
        )
    }
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = "Halo, $nama", style = MaterialTheme.typography.headlineMedium)
        Text(text = if (isAdmin) "Masuk sebagai Admin" else "Masuk sebagai User")

        menus.forEach { (label, action) ->
            Card(
                onClick = { action?.invoke() },
                enabled = action != null,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = label, modifier = Modifier.padding(16.dp))
            }
        }

        OutlinedButton(onClick = onLogout, modifier = Modifier.fillMaxWidth()) {
            Text("Keluar")
        }
    }
}