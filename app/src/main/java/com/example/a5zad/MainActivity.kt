package com.example.a5zad

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.a5zad.ui.theme._5zadTheme

class MainActivity : ComponentActivity() {

    private var seconds by mutableIntStateOf(0)
    private var isRunning by mutableStateOf(false)

    private val tickReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            seconds = intent?.getIntExtra(TimerService.EXTRA_SECONDS, 0) ?: 0
        }
    }

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* разрешение запрошено */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    android.Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        setContent {
            _5zadTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    TimerScreen(
                        seconds = seconds,
                        isRunning = isRunning,
                        onStart = { startTimer() },
                        onStop = { stopTimer() },
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        val filter = IntentFilter(TimerService.ACTION_TICK)
        registerReceiver(tickReceiver, filter, RECEIVER_NOT_EXPORTED)
    }

    override fun onPause() {
        super.onPause()
        unregisterReceiver(tickReceiver)
    }

    private fun startTimer() {
        seconds = 0
        isRunning = true
        val intent = Intent(this, TimerService::class.java)
        startForegroundService(intent)
    }

    private fun stopTimer() {
        isRunning = false
        val intent = Intent(this, TimerService::class.java)
        stopService(intent)
    }
}

@Composable
fun TimerScreen(
    seconds: Int,
    isRunning: Boolean,
    onStart: () -> Unit,
    onStop: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "$seconds",
            fontSize = 96.sp,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        Text(
            text = "секунд",
            fontSize = 24.sp,
            modifier = Modifier.padding(bottom = 48.dp)
        )
        Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
            Button(
                onClick = onStart,
                enabled = !isRunning
            ) {
                Text(text = "Старт", fontSize = 18.sp)
            }
            Button(
                onClick = onStop,
                enabled = isRunning
            ) {
                Text(text = "Стоп", fontSize = 18.sp)
            }
        }
    }
}