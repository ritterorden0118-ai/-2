package jp.example.yaberu

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val AlarmCream = Color(0xFFF7F9FC)
private val AlarmBlue = Color(0xFF8DB9E8)
private val AlarmInk = Color(0xFF263747)

class AlarmActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prepareFullScreen()
        showAlarm(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        showAlarm(intent)
    }

    private fun prepareFullScreen() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
            )
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }

    private fun showAlarm(alarmIntent: Intent?) {
        val taskId = alarmIntent?.getStringExtra("taskId").orEmpty()
        if (taskId.isBlank()) {
            finish()
            return
        }
        val date = alarmIntent?.getStringExtra("date") ?: ""
        val alarmType = alarmIntent?.getStringExtra("alarmType") ?: "start"
        val title = alarmIntent?.getStringExtra("title") ?: "予定の時間です"
        setContent {
            MaterialTheme(colorScheme = lightColorScheme(primary = AlarmBlue, background = AlarmCream, surface = AlarmCream, onSurface = AlarmInk)) {
                AlarmScreen(
                    title = title,
                    isStartAlarm = alarmType == "start",
                    onAction = { action ->
                        sendBroadcast(
                            Intent(this, AlarmActionReceiver::class.java)
                                .putExtra("action", action)
                                .putExtra("taskId", taskId)
                                .putExtra("date", date)
                                .putExtra("alarmType", alarmType)
                        )
                        finish()
                    }
                )
            }
        }
    }
}

@Composable
private fun AlarmScreen(title: String, isStartAlarm: Boolean, onAction: (String) -> Unit) {
    Surface(modifier = Modifier.fillMaxSize(), color = AlarmCream) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 28.dp, vertical = 36.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("やるベル", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = AlarmBlue)
            Spacer(Modifier.height(24.dp))
            Text(title, fontSize = 32.sp, fontWeight = FontWeight.Bold, color = AlarmInk, textAlign = TextAlign.Center)
            Spacer(Modifier.height(36.dp))
            if (isStartAlarm) {
                Button(onClick = { onAction("begin") }, modifier = Modifier.fillMaxWidth()) {
                    Text("始める", fontSize = 20.sp)
                }
                Spacer(Modifier.height(10.dp))
            }
            Button(onClick = { onAction("done") }, modifier = Modifier.fillMaxWidth()) {
                Text("済", fontSize = 20.sp)
            }
            Spacer(Modifier.height(10.dp))
            OutlinedButton(onClick = { onAction("snooze") }, modifier = Modifier.fillMaxWidth()) {
                Text("5分後", fontSize = 18.sp)
            }
            Spacer(Modifier.height(10.dp))
            OutlinedButton(onClick = { onAction("stop") }, modifier = Modifier.fillMaxWidth()) {
                Text("音の停止", fontSize = 18.sp)
            }
        }
    }
}