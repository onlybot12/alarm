package com.example.alarm

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.alarm.data.AlarmScheduler
import com.example.alarm.ui.navigation.AlarmNavHost
import com.example.alarm.ui.theme.AlarmTheme
import com.example.alarm.viewmodel.AlarmViewModel
import com.example.alarm.viewmodel.AlarmViewModelFactory

class MainActivity : ComponentActivity() {

    private val requestNotificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) {}

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        askNotificationPermissionIfNeeded()

        setContent {
            val app = application as AlarmApplication
            val scheduler = AlarmScheduler(this)
            val vm: AlarmViewModel = viewModel(
                factory = AlarmViewModelFactory(app.repository, scheduler)
            )
            AlarmTheme {
                AlarmNavHost(viewModel = vm)
            }
        }
    }

    private fun askNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            requestNotificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}
