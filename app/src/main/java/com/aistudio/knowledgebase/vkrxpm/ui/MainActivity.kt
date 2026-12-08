package com.aistudio.knowledgebase.vkrxpm.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.spacedBy
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material.icons.outlined.Computer
import androidx.compose.material.icons.outlined.DesktopMac
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.aistudio.knowledgebase.vkrxpm.R
import com.aistudio.knowledgebase.vkrxpm.viewmodel.MainViewModel
import com.aistudio.knowledgebase.vkrxpm.viewmodel.WifiViewModel
import com.aistudio.knowledgebase.vkrxpm.ui.theme.SampleAppTheme
import com.aistudio.knowledgebase.vkrxpm.web.WebViewScreen

class MainActivity : ComponentActivity() {

    private val mainViewModel: MainViewModel by viewModels()
    private val wifiViewModel: WifiViewModel by viewModels { WifiViewModelFactory(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SampleAppTheme {
                val selectedTab by remember { mutableStateOf(0) } // 0=Compose, 1=WebView, 2=Wi-Fi

                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = { Text("AndroidHarness") },
                            actions = {
                                IconButton(onClick = { selectedTab = 0 }) {
                                    Icon(
                                        DesktopMac,
                                        contentDescription = "Compose Demo"
                                    )
                                }
                                IconButton(onClick = { selectedTab = 1 }) {
                                    Icon(
                                        Computer,
                                        contentDescription = "WebView Demo"
                                    )
                                }
                                IconButton(onClick = { selectedTab = 2 }) {
                                    Icon(
                                        Wifi,
                                        contentDescription = "Wi-Fi Scanner"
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
                        when (selectedTab) {
                            0 -> {
                                Text(text = "Compose Demo", style = MaterialTheme.typography.titleMedium)
                                Divider(modifier = Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.outline, thickness = 1.dp)
                                MainScreen(viewModel = mainViewModel)
                            }
                            1 -> {
                                Text(text = "WebView Mode", style = MaterialTheme.typography.titleMedium)
                                Divider(modifier = Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.outline, thickness = 1.dp)
                                WebViewScreen(modifier = Modifier.fillMaxSize())
                            }
                            2 -> {
                                Text(text = "Wi-Fi Scanner", style = MaterialTheme.typography.titleMedium)
                                Divider(modifier = Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.outline, thickness = 1.dp)
                                WifiScreen(context = this, viewModel = wifiViewModel)
                            }
                        }
                    }
                }
            }
        }
    }
}
