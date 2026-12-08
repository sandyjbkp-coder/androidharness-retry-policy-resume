package com.aistudio.knowledgebase.vkrxpm.data.repository

import android.content.Context
import android.net.wifi.ScanResult
import android.net.wifi.WifiConfiguration
import android.net.wifi.WifiInfo
import android.net.wifi.WifiManager
import android.net.wifi.WifiNetworkSpecifier
import android.net.wifi.WifiNetworkSuggestion
import android.os.Build
import com.aistudio.knowledgebase.vkrxpm.data.model.WifiNetwork
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

/**
 * Repository for Wi-Fi scanning and connection management
 */
class WifiRepository(private val context: Context) {

    private val wifiManager = context.getSystemService(Context.WIFI_SERVICE) as WifiManager
    private val _scanResults = MutableStateFlow<List<WifiNetwork>>(emptyList())
    private val _isScanning = MutableStateFlow(false)
    private val _connectedNetwork = MutableStateFlow<WifiNetwork?>(null)
    private val _error = MutableStateFlow<String?>(null)

    val scanResults = _scanResults.asStateFlow()
    val isScanning = _isScanning.asStateFlow()
    val connectedNetwork = _connectedNetwork.asStateFlow()
    val error = _error.asStateFlow()

    private val scanChannel = Channel<Unit>(1)

    init {
        CoroutineScope(Dispatchers.IO).launch {
            scanChannel.consumeEach { performScan() }
        }
        updateConnectedNetwork()
    }

    /**
     * Trigger a Wi-Fi scan
     */
    fun requestScan() {
        scanChannel.trySend(Unit)
    }

    private fun performScan() {
        if (_isScanning.value) return
        
        _isScanning.value = true
        _error.value = null

        val success = wifiManager.startScan()
        if (!success) {
            _error.value = "Failed to start Wi-Fi scan"
            _isScanning.value = false
            return
        }

        // Results are available via broadcast receiver in real app
        // For now, read cached results
        val results = wifiManager.scanResults
            ?.map { convertScanResult(it) }
            ?.sortedByDescending { it.signalStrengthPercent }
            ?: emptyList()

        _scanResults.value = results
        _isScanning.value = false
        updateConnectedNetwork()
    }

    private fun convertScanResult(result: ScanResult): WifiNetwork {
        return WifiNetwork(
            ssid = result.SSID.replace("\"", ""),
            bssid = result.BSSID,
            frequency = result.frequency,
            level = result.level,
            capabilities = result.capabilities
        )
    }

    private fun updateConnectedNetwork() {
        val connectionInfo = wifiManager.connectionInfo
        if (connectionInfo != null && connectionInfo.networkId != -1) {
            val ssid = connectionInfo.SSID.replace("\"", "")
            val scanResult = wifiManager.scanResults
                ?.firstOrNull { it.SSID.replace("\"", "") == ssid }
            
            if (scanResult != null) {
                _connectedNetwork.value = convertScanResult(scanResult)
            } else {
                _connectedNetwork.value = WifiNetwork(
                    ssid = ssid,
                    bssid = connectionInfo.BSSID ?: "",
                    frequency = connectionInfo.frequency,
                    level = connectionInfo.rssi,
                    capabilities = ""
                )
            }
        }
    }

    /**
     * Get the best network based on signal strength
     */
    fun getBestNetwork(): WifiNetwork? {
        return _scanResults.value.maxByOrNull { it.signalStrengthPercent }
    }

    /**
     * Connect to a network (Android 10+ uses WifiNetworkSpecifier)
     */
    suspend fun connectToNetwork(ssid: String, password: String? = null): Boolean {
        return try {
            _error.value = null
            
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                connectWithSpecifier(ssid, password)
            } else {
                connectLegacy(ssid, password)
            }
        } catch (e: Exception) {
            _error.value = "Connection failed: ${e.message}"
            false
        }
    }

    @androidx.annotation.RequiresApi(Build.VERSION_CODES.Q)
    private suspend fun connectWithSpecifier(ssid: String, password: String?): Boolean {
        val specifier = WifiNetworkSpecifier.Builder()
            .setSsid(ssid)
            .setWpa2Passphrase(password ?: "")
            .build()

        val request = android.net.NetworkRequest.Builder()
            .addTransportType(android.net.NetworkCapabilities.TRANSPORT_WIFI)
            .setNetworkSpecifier(specifier)
            .build()

        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as android.net.ConnectivityManager
        
        return suspendCancellableCoroutine { cont ->
            val callback = object : android.net.ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: android.net.Network) {
                    connectivityManager.bindProcessToNetwork(network)
                    cont.resume(true)
                }

                override fun onUnavailable() {
                    cont.resume(false)
                }
            }
            
            connectivityManager.requestNetwork(request, callback)
            cont.invokeOnCancellation { connectivityManager.unregisterNetworkCallback(callback) }
        }
    }

    @Suppress("DEPRECATION")
    private fun connectLegacy(ssid: String, password: String?): Boolean {
        val config = WifiConfiguration().apply {
            this.SSID = "\"$ssid\""
            if (password.isNullOrEmpty()) {
                allowedKeyManagement.set(WifiConfiguration.KeyMgmt.NONE)
            } else {
                preSharedKey = "\"$password\""
            }
        }

        val networkId = wifiManager.addNetwork(config)
        if (networkId == -1) {
            _error.value = "Failed to add network configuration"
            return false
        }

        return wifiManager.enableNetwork(networkId, true)
    }

    /**
     * Add network as suggestion (Android 11+)
     */
    @androidx.annotation.RequiresApi(Build.VERSION_CODES.R)
    fun suggestNetwork(ssid: String, password: String?): Boolean {
        val suggestion = WifiNetworkSuggestion.Builder()
            .setSsid(ssid)
            .setWpa2Passphrase(password ?: "")
            .build()

        return wifiManager.addNetworkSuggestions(listOf(suggestion)) == 
            WifiManager.STATUS_NETWORK_SUGGESTIONS_SUCCESS
    }

    /**
     * Disconnect from current network
     */
    fun disconnect(): Boolean {
        return wifiManager.disconnect()
    }

    /**
     * Enable/disable Wi-Fi
     */
    fun setWifiEnabled(enabled: Boolean): Boolean {
        return wifiManager.setWifiEnabled(enabled)
    }

    fun isWifiEnabled(): Boolean {
        return wifiManager.isWifiEnabled
    }
}
