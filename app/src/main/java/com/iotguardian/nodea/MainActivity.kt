package com.iotguardian.nodea

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.iotguardian.nodea.config.AppConfig

/** 메인 화면 - 서비스 시작/중지 + 상태 대시보드 */
class MainActivity : ComponentActivity() {
    private var isRunning by mutableStateOf(false)

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions.all { it.value }) startService()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { GuardianScreen() }
    }

    @Composable
    fun GuardianScreen() {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("IoT Guardian", style = MaterialTheme.typography.headlineLarge)
                Text("Node A - 센서 노드 (눈)", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(32.dp))

                // 상태 카드
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("상태", style = MaterialTheme.typography.titleSmall)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(if (isRunning) "실행 중" else "중지됨",
                            color = if (isRunning) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.error)
                        Text("HTTP 서버: 포트 ${AppConfig.SERVER_PORT}")
                        Text("C 폰: ${AppConfig.BRAIN_IP}:${AppConfig.BRAIN_PORT}")
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // 시작/중지 버튼
                Button(
                    onClick = { if (isRunning) stopService() else requestPermissions() },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isRunning) MaterialTheme.colorScheme.error
                                        else MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text(if (isRunning) "서비스 중지" else "서비스 시작",
                        style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }

    private fun requestPermissions() {
        val perms = mutableListOf(Manifest.permission.CAMERA)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            perms.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        val needed = perms.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }
        if (needed.isEmpty()) startService()
        else permissionLauncher.launch(needed.toTypedArray())
    }

    private fun startService() {
        val intent = Intent(this, GuardianService::class.java)
        ContextCompat.startForegroundService(this, intent)
        isRunning = true
    }

    private fun stopService() {
        stopService(Intent(this, GuardianService::class.java))
        isRunning = false
    }
}
