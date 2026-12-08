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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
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

        // 4. 相機權限檢查（版本 3：判斷第一次使用或永久拒絕）
        CameraPermission()
    }
}

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun CameraPermission(modifier: Modifier = Modifier) {
    // 宣告權限狀態
    val cameraPermissionState = rememberPermissionState(
        android.Manifest.permission.CAMERA
    )

    val context = LocalContext.current

    // 記錄 App 這次或過去是否在 UI 上發動過權限請求
    var hasRequestedPermission by remember {
        mutableStateOf(false)
    }

    Column(modifier = modifier) {
        when {
            // 情況 A：已授權
            cameraPermissionState.status.isGranted -> {
                Text("✅ 權限已允許，可以使用相機！")
            }

            // 情況 B：使用者點過拒絕 (Rationale = true)
            // 代表需要向使用者解釋為什麼需要這個權限，再讓他們點一次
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

            // 情況 C：初次開啟 App 或是其他未授權狀態 (shouldShowRationale 為 false)
            // 需透過 hasRequestedPermission 拆分為「第一次」與「永久拒絕」
            else -> {
                if (!hasRequestedPermission) {
                    // C-1：初次開啟 App
                    Button(
                        onClick = {
                            hasRequestedPermission = true
                            cameraPermissionState.launchPermissionRequest()
                        }
                    ) {
                        Text("請求相機權限")
                    }
                } else {
                    // C-2：點擊過請求但 shouldShowRationale 仍為 false -> 代表被「永久拒絕」
                    Text("❌ 相機權限已被永久關閉，請前往系統設定手動開啟。")
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            // 開啟手機系統設定頁面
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

@Preview(showBackground = true)
@Composable
fun MainScreenPreview() {
    IntentTheme {
        MainScreen()
    }
}
