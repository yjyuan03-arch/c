package tw.edu.pu.csim.s411418391.intent

import android.app.SearchManager
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.camera.core.CameraSelector
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.accompanist.permissions.shouldShowRationale
import tw.edu.pu.csim.s411418391.intent.ui.theme.IntentTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            IntentTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    MainScreen(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun MainScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current

    Column(modifier = modifier.padding(16.dp)) {
        Text(text = "這是第一個 Activity 畫面！")

        Spacer(modifier = Modifier.height(8.dp))

        // 1. 開啟 DetailActivity
        Button(
            onClick = {
                val intent = Intent(context, DetailActivity::class.java)
                context.startActivity(intent)
            }
        ) {
            Text("開啟 DetailActivity")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 2. 開啟 靜宜大學 首頁
        Button(
            onClick = {
                val intent = Intent().apply {
                    action = Intent.ACTION_VIEW
                    data = Uri.parse("https://www.pu.edu.tw")
                }
                try {
                    context.startActivity(intent)
                } catch (e: Exception) {
                    Toast.makeText(
                        context,
                        "未找到支援的瀏覽器應用程式",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        ) {
            Text("開啟 靜宜大學 首頁")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 3. 查詢：楊子青
        Button(
            onClick = {
                val intent = Intent().apply {
                    action = Intent.ACTION_WEB_SEARCH
                    putExtra(SearchManager.QUERY, "楊子青")
                }
                try {
                    context.startActivity(intent)
                } catch (e: Exception) {
                    Toast.makeText(
                        context,
                        "找不到支援搜尋的應用程式",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        ) {
            Text("查詢：楊子青")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 4. 相機權限檢查、預覽與影像分析
        CameraPermission()
    }
}

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun CameraPermission(modifier: Modifier = Modifier) {
    val cameraPermissionState = rememberPermissionState(
        android.Manifest.permission.CAMERA
    )

    val context = LocalContext.current

    var hasRequestedPermission by remember {
        mutableStateOf(false)
    }

    Column(modifier = modifier) {
        when {
            // 情況 A：已授權
            cameraPermissionState.status.isGranted -> {
                // Text("✅ 權限已允許，可以使用相機！")
                CameraPreview()
            }

            // 情況 B：使用者點過拒絕 (Rationale = true)
            cameraPermissionState.status.shouldShowRationale -> {
                Text("⚠️ 需要相機權限才能自拍及辨識。")
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = {
                        hasRequestedPermission = true
                        cameraPermissionState.launchPermissionRequest()
                    }
                ) {
                    Text("再次請求授權")
                }
            }

            // 情況 C：初次開啟 App 或是永久拒絕
            else -> {
                if (!hasRequestedPermission) {
                    Button(
                        onClick = {
                            hasRequestedPermission = true
                            cameraPermissionState.launchPermissionRequest()
                        }
                    ) {
                        Text("請求相機權限")
                    }
                } else {
                    Text("❌ 相機權限已被永久關閉，請前往系統設定手動開啟。")
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            val intent = Intent().apply {
                                action = Settings.ACTION_APPLICATION_DETAILS_SETTINGS
                                data = Uri.fromParts(
                                    "package",
                                    context.packageName,
                                    null
                                )
                            }
                            context.startActivity(intent)
                        }
                    ) {
                        Text("前往系統設定開啟")
                    }
                }
            }
        }
    }
}

@Composable
fun CameraPreview() {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // 影像分析結果
    var msg by remember { mutableStateOf("") }

    val cameraController = remember(context, lifecycleOwner) {
        LifecycleCameraController(context).apply {
            cameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA

            // 處理即時影像分析：為相機控制器設定一個影像分析器
            setImageAnalysisAnalyzer(
                // 指定影像分析的執行緒 (Executor) 為 Android 主執行緒
                ContextCompat.getMainExecutor(context)
            ) { imageProxy -> // 相機傳給你的影格資料包
                msg = "解析度：${imageProxy.width} x ${imageProxy.height}"
                msg += "；旋轉角度：${imageProxy.imageInfo.rotationDegrees}"

                // 釋放這幀影像資源，才會再傳送新影格過來分析
                imageProxy.close()
            }
        }
    }

    // 使用 DisposableEffect 管理相機綁定與銷毀，防止記憶體洩漏
    DisposableEffect(lifecycleOwner, cameraController) {
        cameraController.bindToLifecycle(lifecycleOwner)

        onDispose {
            // 移除目前在相機控制器上設定的影像分析器，並停止發送影像影格
            cameraController.clearImageAnalysisAnalyzer()
            cameraController.unbind()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AndroidView(
            factory = { ctx ->
                PreviewView(ctx).apply {
                    controller = cameraController
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        // 顯示分析結果
        if (msg.isNotEmpty()) {
            Text(
                text = msg,
                color = Color.White,
                fontSize = 14.sp,
                modifier = Modifier
                    .padding(16.dp)
                    .background(Color(0x4a1D1B20))
                    .padding(12.dp)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MainScreenPreview() {
    IntentTheme {
        MainScreen()
    }
}
