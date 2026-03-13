package com.example.alarm

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.alarm.data.AlarmScheduler
import com.example.alarm.ui.theme.AlarmTheme

class RingingActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val alarmId = intent.getLongExtra(EXTRA_ALARM_ID, -1L)
        val label = intent.getStringExtra(EXTRA_LABEL).orEmpty()

        setContent {
            val scheduler = remember { AlarmScheduler(this) }
            AlarmTheme {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(text = "⏰ Alarm", style = MaterialTheme.typography.headlineLarge)
                    Text(text = if (label.isBlank()) "Saatnya bangun!" else label)

                    Button(onClick = { finish() }, modifier = Modifier.padding(top = 16.dp)) {
                        Text("Dismiss")
                    }

                    Button(
                        onClick = {
                            scheduler.snooze(alarmId, 10)
                            finish()
                        },
                        modifier = Modifier.padding(top = 12.dp)
                    ) {
                        Text("Snooze 10 menit")
                    }
                }
            }
        }
    }

    companion object {
        const val EXTRA_ALARM_ID = "extra_alarm_id"
        const val EXTRA_LABEL = "extra_label"

        fun createIntent(alarmId: Long, label: String, context: android.content.Context): Intent {
            return Intent(context, RingingActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(EXTRA_ALARM_ID, alarmId)
                putExtra(EXTRA_LABEL, label)
            }
        }
    }
}
