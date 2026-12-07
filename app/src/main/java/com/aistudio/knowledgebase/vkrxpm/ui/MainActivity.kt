package com.aistudio.knowledgebase.vkrxpm.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Computer
import androidx.compose.material.icons.outlined.DesktopMac
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Modifier
import com.aistudio.knowledgebase.vkrxpm.R
import com.aistudio.knowledgebase.vkrxpm.viewmodel.MainViewModel
import com.aistudio.knowledgebase.vkrxpm.ui.theme.SampleAppTheme
import com.aistudio.knowledgebase.vkrxpm.web.WebViewScreen

@OptIn(ExperimentalMaterial3Api::class)
class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SampleAppTheme {
                var viewLocal by remember { mutableStateOf(false) }

                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = { Text("AndroidHarness") },
                            actions = {
                                IconButton(
                                    onClick = { viewLocal = !viewLocal }
                                ) {
                                    Icon(
                                        imageVector = if (viewLocal) Icons.Outlined.DesktopMac else Icons.Outlined.Computer,
                                        contentDescription = if (viewLocal) "Compose" else "WebView"
                                    )
                                }
                            }
                        )
                    }
                ) { innerPadding ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Section selector
                        Text(
                            text = if (viewLocal) "WebView Mode" else "Compose Mode",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Divider(
                            modifier = Modifier.fillMaxWidth(),
                            color = MaterialTheme.colorScheme.outline,
                            thickness = 1.dp
                        )

                        // Conditional content
                        if (viewLocal) {
                            WebViewScreen(
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            MainScreen(viewModel = viewModel)
                        }
                    }
                }
            }
        }
    }
}
