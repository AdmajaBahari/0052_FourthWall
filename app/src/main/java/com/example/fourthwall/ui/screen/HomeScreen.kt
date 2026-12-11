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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.fourthwall.ui.theme.FourthWallTheme

@Composable
fun HomeScreen(
    nama: String,
    role: String,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isAdmin = role == "admin"
    val menus = if (isAdmin) {
        listOf("Kelola Manhwa", "Kelola Genre")
    } else {
        listOf("Progres Baca", "Catatan", "Koleksi")
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = "Halo, $nama", style = MaterialTheme.typography.headlineMedium)
        Text(text = if (isAdmin) "Masuk sebagai Admin" else "Masuk sebagai User")

        menus.forEach { menu ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Text(text = menu, modifier = Modifier.padding(16.dp))
            }
        }

        OutlinedButton(onClick = onLogout, modifier = Modifier.fillMaxWidth()) {
            Text("Keluar")
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenAdminPreview() {
    FourthWallTheme {
        HomeScreen(nama = "Administrator", role = "admin", onLogout = {})
    }
}