package com.uwinfly.local

import android.Manifest
import android.app.Activity
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCallback
import android.bluetooth.BluetoothProfile
import android.bluetooth.BluetoothManager
import android.bluetooth.le.BluetoothLeScanner
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

/**
 * Read-only BLE discovery utility.
 * Scans, connects, discovers GATT metadata, and logs notifications.
 * It deliberately exposes no characteristic-write operation.
 */
class MainActivity : Activity() {
    private val requestCode = 4101
    private lateinit var output: TextView
    private lateinit var addressInput: EditText
    private var scanner: BluetoothLeScanner? = null
    private var gatt: BluetoothGatt? = null
    private val mainHandler = Handler(Looper.getMainLooper())
    private var isScanning = false
    private val scanTimeout = Runnable { stopScan("12-second timeout") }
    private val seen = linkedMapOf<String, BluetoothDevice>()

    private val scanCallback = object : ScanCallback() {
        override fun onScanResult(callbackType: Int, result: ScanResult) {
            val device = result.device
            val address = runCatching { device.address }.getOrDefault("unknown")
            seen[address] = device
            val name = runCatching { device.name }.getOrNull()
                ?: result.scanRecord?.deviceName ?: "(unnamed)"
            runOnUiThread {
                append("FOUND: $name | $address | RSSI=${result.rssi}")
                addressInput.setText(address)
            }
        }

        override fun onScanFailed(errorCode: Int) {
            runOnUiThread {
                isScanning = false
                mainHandler.removeCallbacks(scanTimeout)
                val reason = when (errorCode) {
                    1 -> "ALREADY_STARTED (scan session already active)"
                    2 -> "APPLICATION_REGISTRATION_FAILED"
                    3 -> "INTERNAL_ERROR"
                    4 -> "FEATURE_UNSUPPORTED"
                    5 -> "OUT_OF_HARDWARE_RESOURCES"
                    6 -> "SCANNING_TOO_FREQUENTLY"
                    else -> "UNKNOWN_ERROR"
                }
                append("Scan failed: $errorCode — $reason")
            }
        }
    }

    private val gattCallback = object : BluetoothGattCallback() {
        override fun onConnectionStateChange(g: BluetoothGatt, status: Int, newState: Int) {
            runOnUiThread {
                append("GATT connection status=$status state=$newState")
                if (status == BluetoothGatt.GATT_SUCCESS &&
                    newState == BluetoothProfile.STATE_CONNECTED) {
                    append("Connected. Discovering services...")
                    try {
                        g.discoverServices()
                    } catch (security: SecurityException) {
                        append("Missing Bluetooth permission: ${security.message}")
                    }
                } else if (newState == BluetoothProfile.STATE_DISCONNECTED) {
                    append("Disconnected.")
                }
            }
        }

        override fun onServicesDiscovered(g: BluetoothGatt, status: Int) {
            runOnUiThread {
                append("Service discovery status=$status")
                if (status != BluetoothGatt.GATT_SUCCESS) return@runOnUiThread
                g.services.forEach { service ->
                    append("SERVICE ${service.uuid}")
                    service.characteristics.forEach { characteristic ->
                        val p = characteristic.properties
                        val flags = buildList {
                            if (p and 0x02 != 0) add("READ")
                            if (p and 0x04 != 0) add("WRITE_NO_RESPONSE")
                            if (p and 0x08 != 0) add("WRITE")
                            if (p and 0x10 != 0) add("NOTIFY")
                            if (p and 0x20 != 0) add("INDICATE")
                        }.joinToString(", ")
                        append("  CHAR ${characteristic.uuid} [$flags]")
                        characteristic.descriptors.forEach { descriptor ->
                            append("    DESC ${descriptor.uuid}")
                        }
                    }
                }
            }
        }

        override fun onCharacteristicChanged(
            g: BluetoothGatt,
            characteristic: android.bluetooth.BluetoothGattCharacteristic
        ) {
            val bytes = characteristic.value ?: byteArrayOf()
            val hex = bytes.joinToString(" ") { "%02X".format(it) }
            runOnUiThread { append("NOTIFY ${characteristic.uuid}: $hex") }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 24, 24, 24)
        }
        val title = TextView(this).apply {
            text = "Uwinfly T85 Local — BLE Inspector"
            textSize = 20f
        }
        addressInput = EditText(this).apply {
            hint = "BLE device MAC address"
            setSingleLine(true)
        }
        val scanButton = Button(this).apply {
            text = "Scan BLE devices (12 seconds)"
            setOnClickListener { startScan() }
        }
        val stopButton = Button(this).apply {
            text = "Stop scan"
            setOnClickListener { stopScan() }
        }
        val connectButton = Button(this).apply {
            text = "Connect and inspect GATT (read-only)"
            setOnClickListener { connectToAddress() }
        }
        output = TextView(this).apply {
            textSize = 13f
            text = "Read-only research build. No characteristic writes or vehicle commands are sent.\n"
            setTextIsSelectable(true)
        }
        root.addView(title)
        root.addView(addressInput)
        root.addView(scanButton)
        root.addView(stopButton)
        root.addView(connectButton)
        val scroll = ScrollView(this).apply {
            addView(output)
        }
        root.addView(scroll, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f))
        setContentView(root)

        val manager = getSystemService(BLUETOOTH_SERVICE) as BluetoothManager
        scanner = manager.adapter?.bluetoothLeScanner
        if (!hasBlePermissions()) requestBlePermissions()
    }

    private fun hasBlePermissions(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
            (checkSelfPermission(Manifest.permission.BLUETOOTH_SCAN) == PackageManager.PERMISSION_GRANTED &&
             checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED)

    private fun requestBlePermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            requestPermissions(
                arrayOf(Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT),
                requestCode
            )
        }
    }

    private fun startScan() {
        if (isScanning) {
            append("Scan is already running. Wait or press Stop scan.")
            return
        }
        if (!hasBlePermissions()) {
            requestBlePermissions()
            return
        }
        val adapter = (getSystemService(BLUETOOTH_SERVICE) as BluetoothManager).adapter
        if (adapter == null || !adapter.isEnabled) {
            append("Bluetooth is unavailable or turned off.")
            return
        }
        scanner = adapter.bluetoothLeScanner
        val activeScanner = scanner
        if (activeScanner == null) {
            append("BLE scanner unavailable. Check that Bluetooth is enabled.")
            return
        }
        seen.clear()
        append("Scanning for BLE peripherals for 12 seconds...")
        try {
            activeScanner.startScan(scanCallback)
            isScanning = true
            mainHandler.removeCallbacks(scanTimeout)
            mainHandler.postDelayed(scanTimeout, 12_000)
        } catch (security: SecurityException) {
            isScanning = false
            mainHandler.removeCallbacks(scanTimeout)
            append("Bluetooth permission missing: ${security.message}")
        } catch (error: Exception) {
            isScanning = false
            mainHandler.removeCallbacks(scanTimeout)
            append("Could not start BLE scan: ${error.message}")
        }
    }

    private fun stopScan(reason: String = "manually") {
        mainHandler.removeCallbacks(scanTimeout)
        if (!isScanning) return
        isScanning = false
        if (!hasBlePermissions()) {
            append("Scan ended, but permission is unavailable to stop the scanner cleanly.")
            return
        }
        try {
            scanner?.stopScan(scanCallback)
            append("Scan stopped ($reason). Devices found: ${seen.size}")
        } catch (security: SecurityException) {
            append("Cannot stop scan: ${security.message}")
        } catch (error: Exception) {
            append("Error stopping scan: ${error.message}")
        }
    }

    private fun connectToAddress() {
        if (!hasBlePermissions()) {
            requestBlePermissions()
            return
        }
        val address = addressInput.text.toString().trim()
        if (address.isBlank()) {
            append("Enter or scan your own vehicle's BLE address first.")
            return
        }
        try {
            gatt?.close()
            val adapter = (getSystemService(BLUETOOTH_SERVICE) as BluetoothManager).adapter
            val device = adapter.getRemoteDevice(address)
            append("Connecting to ${device.name ?: "(unnamed)"} at $address")
            gatt = device.connectGatt(this, false, gattCallback)
        } catch (error: Exception) {
            append("Connection error: ${error.message}")
        }
    }

    private fun append(message: String) {
        output.append("\n$message\n")
    }

    override fun onDestroy() {
        stopScan("activity closed")
        mainHandler.removeCallbacksAndMessages(null)
        gatt?.close()
        gatt = null
        super.onDestroy()
    }
}
