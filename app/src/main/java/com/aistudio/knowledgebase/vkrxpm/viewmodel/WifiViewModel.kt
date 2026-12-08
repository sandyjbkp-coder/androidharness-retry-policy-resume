package com.aistudio.knowledgebase.vkrxpm.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aistudio.knowledgebase.vkrxpm.data.model.WifiNetwork
import com.aistudio.knowledgebase.vkrxpm.data.repository.WifiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel for Wi-Fi management
 */
class WifiViewModel(private val context: Context) : ViewModel() {

    private val wifiRepository = WifiRepository(context)

    // Exposed state flows
    val scanResults = wifiRepository.scanResults
    val isScanning = wifiRepository.isScanning
    val connectedNetwork = wifiRepository.connectedNetwork
    val error = wifiRepository.error

    // Best network (auto-updated)
    private val _bestNetwork = MutableStateFlow<WifiNetwork?>(null)
    val bestNetwork = _bestNetwork.asStateFlow()

    init {
        observeBestNetwork()
        requestScan()
    }

    private fun observeBestNetwork() {
        viewModelScope.launch {
            scanResults.collect { results ->
                _bestNetwork.value = results.maxByOrNull { it.signalStrengthPercent }
            }
        }
    }

    fun requestScan() {
        wifiRepository.requestScan()
    }

    suspend fun connectToNetwork(ssid: String, password: String? = null): Boolean {
        return wifiRepository.connectToNetwork(ssid, password)
    }

    fun suggestNetwork(ssid: String, password: String? = null): Boolean {
        return wifiRepository.suggestNetwork(ssid, password)
    }

    fun disconnect() {
        wifiRepository.disconnect()
    }

    fun setWifiEnabled(enabled: Boolean) {
        wifiRepository.setWifiEnabled(enabled)
    }

    fun isWifiEnabled(): Boolean {
        return wifiRepository.isWifiEnabled()
    }

    fun getBestNetwork(): WifiNetwork? {
        return wifiRepository.getBestNetwork()
    }
}
