package com.pulsevault.presentation

import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.fragment.app.FragmentActivity
import android.widget.Toast
import android.os.Bundle
import androidx.compose.ui.unit.dp
import com.pulsevault.data.security.PulseBiometricManager
import com.pulsevault.presentation.theme.PulseVaultTheme

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val biometricManager = PulseBiometricManager(this)
        
        setContent {
            PulseVaultTheme {
                var isAuthenticated by remember { mutableStateOf(false) }
                
                LaunchedEffect(Unit) {
                    biometricManager.authenticate(
                        onSuccess = { isAuthenticated = true },
                        onError = { _, msg -> 
                            Toast.makeText(this@MainActivity, "Authentication error: $msg", Toast.LENGTH_LONG).show()
                        }
                    )
                }

                Surface(color = MaterialTheme.colorScheme.background) {
                    if (isAuthenticated) {
                        DashboardScreen()
                    } else {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                            Text("Locked. Authenticate to enter.", style = MaterialTheme.typography.headlineMedium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DashboardScreen() {
    Column(modifier = Modifier.padding(16.dp)) {
        Text("PulseVault Dashboard", style = MaterialTheme.typography.headlineLarge)
        Spacer(modifier = Modifier.height(16.dp))
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Heart Rate", style = MaterialTheme.typography.titleMedium)
                Text("-- BPM", style = MaterialTheme.typography.displayMedium, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}
