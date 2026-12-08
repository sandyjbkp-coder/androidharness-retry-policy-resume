package com.aistudio.knowledgebase.vkrxpm.ui

import android.Manifest
import android.app.AlertDialog
import android.content.Context
import android.content.pm.PackageManager
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material.icons.filled.SignalWifi4Bar
import androidx.compose.material.icons.filled.SignalWifi3Bar
import androidx.compose.material.icons.filled.SignalWifi2Bar
import androidx.compose.material.icons.filled.SignalWifi1Bar
import androidx.compose.material.icons.filled.SignalWifi0Bar
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.tint
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.aistudio.knowledgebase.vkrxpm.R
import com.aistudio.knowledgebase.vkrxpm.data.model.WifiNetwork
import com.aistudio.knowledgebase.vkrxpm.viewmodel.WifiViewModel
import kotlinx.coroutines.launch

@Composable
fun WifiScreen(
    context: Context,
    viewModel: WifiViewModel = viewModel(factory = WifiViewModelFactory(context))
) {
    val scanResults by viewModel.scanResults.collectAsState()
    val isScanning by viewModel.isScanning.collectAsState()
    val connectedNetwork by viewModel.connectedNetwork.collectAsState()
    val bestNetwork by viewModel.bestNetwork.collectAsState()
    val error by viewModel.error.collectAsState()
    val isWifiEnabled by remember { mutableStateOf(viewModel.isWifiEnabled()) }

    var showPasswordDialog by remember { mutableStateOf<WifiNetwork?>(null) }
    var password by remember { mutableStateOf("") }

    // Request permissions on first launch
    androidx.compose.runtime.LaunchedEffect(Unit) {
        requestPermissions(context)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Top
        ) {
            // Top App Bar
            TopAppBar(
                title = { Text("Wi-Fi Networks") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surfaceContainer
                ),
                actions = {
                    IconButton(
                        onClick = { viewModel.setWifiEnabled(!isWifiEnabled) },
                        enabled = !isScanning
                    ) {
                        Icon(
                            imageVector = if (isWifiEnabled) Icons.Filled.Wifi else Icons.Filled.WifiOff,
                            contentDescription = if (isWifiEnabled) "Disable Wi-Fi" else "Enable Wi-Fi",
                            tint = androidx.compose.material3.MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(onClick = { viewModel.requestScan() }, enabled = !isScanning && isWifiEnabled) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = "Refresh",
                            tint = androidx.compose.material3.MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            )

            // Scanning indicator
            if (isScanning) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator()
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(16.dp))
                    Text("Scanning for networks...")
                }
            }

            // Error message
            error?.let { msg ->
                androidx.compose.material3.Text(
                    text = msg,
                    color = androidx.compose.material3.MaterialTheme.colorScheme.error,
                    modifier = Modifier.fillMaxWidth().padding(16.dp)
                )
            }

            // Connected network header
            connectedNetwork?.let { network ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    colors = androidx.compose.material3.CardDefaults.cardColors(
                        containerColor = androidx.compose.material3.MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    WifiNetworkItem(
                        network = network,
                        isConnected = true,
                        onClick = { showPasswordDialog = network }
                    )
                }
            }

            // Best network recommendation
            bestNetwork?.let { network ->
                if (connectedNetwork == null || connectedNetwork.ssid != network.ssid) {
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                        colors = androidx.compose.material3.CardDefaults.cardColors(
                            containerColor = androidx.compose.material3.MaterialTheme.colorScheme.secondaryContainer
                        )
                    ) {
                        WifiNetworkItem(
                            network = network,
                            isBest = true,
                            onClick = { showPasswordDialog = network }
                        )
                    }
                }
            }

            // All networks list
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Available Networks (${scanResults.size})",
                style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
                modifier = Modifier.fillMaxWidth().padding(16.dp)
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(scanResults.filter { connectedNetwork?.ssid != it.ssid && bestNetwork?.ssid != it.ssid }) { network ->
                    WifiNetworkItem(
                        network = network,
                        onClick = { showPasswordDialog = network }
                    )
                }
            }
        }

        // Password Dialog
        showPasswordDialog?.let { network ->
            PasswordDialog(
                network = network,
                password = password,
                onPasswordChange = { password = it },
                onConnect = {
                    viewModel.viewModelScope.launch {
                        val success = viewModel.connectToNetwork(network.ssid, password.takeIf { it.isNotBlank() })
                        if (success) {
                            showPasswordDialog = null
                            password = ""
                        }
                    }
                },
                onDismiss = {
                    showPasswordDialog = null
                    password = ""
                }
            )
        }
    }
}

@Composable
fun WifiNetworkItem(
    network: WifiNetwork,
    isConnected: Boolean = false,
    isBest: Boolean = false,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = if (isConnected) androidx.compose.material3.MaterialTheme.colorScheme.primaryContainer
            else if (isBest) androidx.compose.material3.MaterialTheme.colorScheme.secondaryContainer
            else androidx.compose.material3.MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = network.ssid,
                        style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
                        fontWeight = if (isConnected || isBest) FontWeight.Bold else FontWeight.Normal
                    )
                    if (isConnected) {
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "Connected",
                            tint = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    } else if (isBest) {
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.Filled.Info,
                            contentDescription = "Best signal",
                            tint = androidx.compose.material3.MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${network.securityType} • ${network.frequencyBand} • ${network.signalStrengthPercent}% (${network.signalDescription})",
                        style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
                        color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Icon(
                    imageVector = getSignalIcon(network.signalStrengthPercent),
                    contentDescription = "Signal: ${network.signalStrengthPercent}%",
                    tint = androidx.compose.material3.MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(24.dp)
                )
                if (network.securityType != "Open") {
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(4.dp))
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = "Secured",
                        tint = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun PasswordDialog(
    network: WifiNetwork,
    password: String,
    onPasswordChange: (String) -> Unit,
    onConnect: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Connect to ${network.ssid}") },
        text = {
            if (network.securityType != "Open") {
                Column {
                    Text("Security: ${network.securityType}")
                    Text("Signal: ${network.signalStrengthPercent}% (${network.signalDescription})")
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))
                    TextField(
                        value = password,
                        onValueChange = onPasswordChange,
                        label = { Text("Password") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            } else {
                Text("This is an open network. Connect without password?")
            }
        },
        confirmButton = {
            Button(onClick = onConnect) { Text("Connect") }
        },
        dismissButton = {
            Button(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

fun getSignalIcon(percent: Int) = when {
    percent >= 80 -> Icons.Filled.SignalWifi4Bar
    percent >= 60 -> Icons.Filled.SignalWifi3Bar
    percent >= 40 -> Icons.Filled.SignalWifi2Bar
    percent >= 20 -> Icons.Filled.SignalWifi1Bar
    else -> Icons.Filled.SignalWifi0Bar
}

class WifiViewModelFactory(private val context: Context) : androidx.lifecycle.ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
        return WifiViewModel(context) as T
    }
}

private fun requestPermissions(context: Context) {
    val permissions = arrayOf(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION,
        Manifest.permission.NEARBY_WIFI_DEVICES
    )
    // In real app, use ActivityCompat.requestPermissions from Activity
    // This is just a placeholder for the compose screen
}
