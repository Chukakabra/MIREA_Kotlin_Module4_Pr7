package com.example.module4_7

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Bundle
import android.os.IBinder
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {

    private var randomNumberService: RandomNumberService? = null
    private var isBound = false

    private val _currentNumber = mutableStateOf(0)

    private val listener = object : RandomNumberService.NumberUpdateListener {
        override fun onNumberUpdated(number: Int) {
            _currentNumber.value = number
        }
    }

    private val connection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            val binder = service as RandomNumberService.LocalBinder
            randomNumberService = binder.getService()
            randomNumberService?.subscribe(listener)
            isBound = true
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            randomNumberService?.unsubscribe(listener)
            randomNumberService = null
            isBound = false
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                RandomNumberScreen(
                    currentNumber = _currentNumber.value,
                    isBound = isBound,
                    onBindClick = { bindToService() },
                    onUnbindClick = { unbindFromService() }
                )
            }
        }
    }

    private fun bindToService() {
        val intent = Intent(this, RandomNumberService::class.java)
        bindService(intent, connection, Context.BIND_AUTO_CREATE)
    }

    private fun unbindFromService() {
        if (isBound) {
            randomNumberService?.unsubscribe(listener)
            unbindService(connection)
            isBound = false
            _currentNumber.value = 0
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (isBound) {
            unbindService(connection)
        }
    }
}

@Composable
fun RandomNumberScreen(
    currentNumber: Int,
    isBound: Boolean,
    onBindClick: () -> Unit,
    onUnbindClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Случайное число",
            fontSize = 24.sp,
            modifier = Modifier.padding(bottom = 32.dp)
        )

        Card(
            modifier = Modifier
                .size(200.dp)
                .padding(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isBound)
                    MaterialTheme.colorScheme.primaryContainer
                else
                    MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Box(
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isBound) currentNumber.toString() else "---",
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Button(
                onClick = onBindClick,
                enabled = !isBound,
                modifier = Modifier.weight(1f)
            ) {
                Text("Подключиться")
            }

            Button(
                onClick = onUnbindClick,
                enabled = isBound,
                modifier = Modifier.weight(1f)
            ) {
                Text("Отключиться")
            }
        }

        if (isBound) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Сервис подключен",
                color = MaterialTheme.colorScheme.primary,
                fontSize = 14.sp
            )
        } else {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Сервис отключен",
                color = MaterialTheme.colorScheme.error,
                fontSize = 14.sp
            )
        }
    }
}