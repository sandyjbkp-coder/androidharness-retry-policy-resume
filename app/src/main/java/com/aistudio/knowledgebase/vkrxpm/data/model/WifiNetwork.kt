package com.aistudio.knowledgebase.vkrxpm.data.model

/**
 * Represents a Wi-Fi network scan result
 */
data class WifiNetwork(
    val ssid: String,
    val bssid: String,
    val frequency: Int,
    val level: Int,  // RSSI in dBm
    val capabilities: String,
    val timestamp: Long = System.currentTimeMillis()
) {
    /**
     * Signal strength as percentage (0-100)
     */
    val signalStrengthPercent: Int
        get() {
            // RSSI typically ranges from -100 (worst) to -30 (best)
            return when {
                level >= -30 -> 100
                level <= -100 -> 0
                else -> ((level + 100) * 100 / 70).coerceIn(0, 100)
            }
        }

    /**
     * Human readable signal description
     */
    val signalDescription: String
        get() = when {
            signalStrengthPercent >= 80 -> "Excellent"
            signalStrengthPercent >= 60 -> "Good"
            signalStrengthPercent >= 40 -> "Fair"
            signalStrengthPercent >= 20 -> "Weak"
            else -> "Very Weak"
        }

    /**
     * Security type from capabilities
     */
    val securityType: String
        get() = when {
            capabilities.contains("WPA3") -> "WPA3"
            capabilities.contains("WPA2") -> "WPA2"
            capabilities.contains("WPA") -> "WPA"
            capabilities.contains("WEP") -> "WEP"
            capabilities.contains("SAE") -> "WPA3"
            capabilities.contains("OWE") -> "OWE (Open)"
            else -> "Open"
        }

    val frequencyBand: String
        get() = when {
            frequency >= 2400 && frequency <= 2500 -> "2.4 GHz"
            frequency >= 5000 && frequency <= 6000 -> "5 GHz"
            frequency >= 5900 && frequency <= 7200 -> "6 GHz"
            else -> "$frequency MHz"
        }

    override fun toString(): String {
        return "$ssid ($signalStrengthPercent%, $securityType, $frequencyBand)"
    }
}
