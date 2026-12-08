package tw.edu.pu.csim.s411418391.intent

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import tw.edu.pu.csim.s411418391.intent.ui.theme.IntentTheme

class DetailActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            IntentTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    DetailScreen(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun DetailScreen(modifier: Modifier = Modifier) {
    val activity = LocalActivity.current

    Column(modifier = modifier) {
        Text(text = "這是第二個 Activity 畫面！")

        Button(
            onClick = {
                activity?.finish()
            }
        ) {
            Text("關閉畫面返回主頁")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DetailScreenPreview() {
    IntentTheme {
        DetailScreen()
    }
}
