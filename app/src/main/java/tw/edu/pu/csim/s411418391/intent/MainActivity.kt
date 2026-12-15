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
import androidx.camera.core.ExperimentalGetImage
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
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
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

        // 4. 相機權限檢查、預覽與微笑辨識
        CameraPermission()
    }
}

@kotlin.OptIn(ExperimentalPermissionsApi::class)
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

@androidx.annotation.OptIn(ExperimentalGetImage::class)
@Composable
fun CameraPreview() {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // 影像分析結果
    var msg by remember { mutableStateOf("") }

    // 1. 初始化 ML Kit 人臉偵測器
    val detector = remember {
        val options = FaceDetectorOptions.Builder()
            .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
            .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_ALL)
            .build()
        FaceDetection.getClient(options)
    }

    val cameraController = remember(context, lifecycleOwner) {
        LifecycleCameraController(context).apply {
            cameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA

            // 處理即時影像分析
            setImageAnalysisAnalyzer(
                ContextCompat.getMainExecutor(context)
            ) { imageProxy ->
                // 2. 取出 Android 底層原生影像
                val mediaImage = imageProxy.image

                if (mediaImage != null) {
                    // 3. 轉換成 Google ML Kit 專用的輸入影像格式
                    val image = InputImage.fromMediaImage(
                        mediaImage,
                        imageProxy.imageInfo.rotationDegrees
                    )

                    // 4. 將影像送入 ML Kit 進行分析
                    detector.process(image)
                        .addOnSuccessListener { faces ->
                            val face = faces.firstOrNull() // 只取出畫面中偵測到的第一張人臉
                            if (face == null) {
                                msg = "👤 未偵測到人臉"
                            } else {
                                val smileProb = face.smilingProbability ?: 0f // 微笑機率
                                val smileProbPercent = (smileProb * 100).toInt()
                                msg = if (smileProb > 0.7f) {
                                    "😄 微笑中！ (${smileProbPercent}%)"
                                } else {
                                    "😐 請微笑 (${smileProbPercent}%)"
                                }
                            }
                        }
                        .addOnCompleteListener {
                            // 成功或失敗都會執行，確保影格資源被釋放
                            imageProxy.close()
                        }
                } else {
                    // 影像無效：立即釋放影格資源，避免相機緩衝區塞滿導致畫面卡死
                    imageProxy.close()
                }
            }
        }
    }

    // 使用 DisposableEffect 管理相機綁定與銷毀
    DisposableEffect(lifecycleOwner, cameraController) {
        cameraController.bindToLifecycle(lifecycleOwner)

        onDispose {
            cameraController.clearImageAnalysisAnalyzer()
            cameraController.unbind()
            detector.close()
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
