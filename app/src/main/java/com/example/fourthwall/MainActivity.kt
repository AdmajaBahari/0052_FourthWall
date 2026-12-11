package com.example.fourthwall

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.fourthwall.ui.component.fourthWallBackground
import com.example.fourthwall.ui.navigation.AppNavHost
import com.example.fourthwall.ui.theme.FourthWallTheme

class MainActivity : ComponentActivity() {

    private val izinJaringanLokal =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mintaIzinJaringanLokal()

        val bar = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = bar, navigationBarStyle = bar)
        setContent {
            FourthWallTheme {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .fourthWallBackground()
                ) {
                    Scaffold(
                        containerColor = Color.Transparent,
                        contentColor = MaterialTheme.colorScheme.onBackground
                    ) { innerPadding ->
                        AppNavHost(modifier = Modifier.padding(innerPadding))
                    }
                }
            }
        }
    }

    // Wajib di Android 17 (API 37) ke atas untuk mengakses server di jaringan lokal.
    private fun mintaIzinJaringanLokal() {
        if (Build.VERSION.SDK_INT >= 37 &&
            checkSelfPermission(Manifest.permission.ACCESS_LOCAL_NETWORK)
            != PackageManager.PERMISSION_GRANTED
        ) {
            izinJaringanLokal.launch(Manifest.permission.ACCESS_LOCAL_NETWORK)
        }
    }
}