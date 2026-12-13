package com.uwinfly.local

import android.Manifest
import android.app.Activity
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCallback
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.bluetooth.le.BluetoothLeScanner
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.core.app.ActivityCompat
import java.util.UUID

/**
 * Initial read-only BLE discovery screen.
 *
 * This app intentionally does not write application data to any vehicle
 * characteristic. It only scans, connects, discovers GATT metadata, and
 * displays notifications/properties for protocol research.
 */
class MainActivity : Activity() {
    private val requestCode = 4101
    private lateinit var output: TextView
    private var scanner: BluetoothLeScanner? = null
    private var gatt: BluetoothGatt? = null
    private val seen = linkedMapOf<String, BluetoothDevice>()

    private val scanCallback = object : ScanCallback() {
        override fun onScanResult(callbackType: Int, result: ScanResult) {
            val device = result.device
            val address = runCatching { device.address }.getOrDefault("unknown")
            seen[address] = device
            runOnUiThread {
                append("FOUND: ${runCatching { device.name }.getOrNull() ?: result.scanRecord?.deviceName ?: "(unnamed)"}  $address  RSSI=${result.rssi}")
                append("Tap Connect using the device address shown above only after confirming it is your vehicle.")
            }
        }

        override fun onScanFailed(errorCode: Int) {
            runOnUiThread { append("Scan failed: $errorCode") }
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
        val scanButton = Button(this).apply {
            text = "Scan BLE devices"
            setOnClickListener { startScan() }
        }
        val stopButton = Button(this).apply {
            text = "Stop scan"
            setOnClickListener { stopScan() }
        }
        output = TextView(this).apply {
            textSize = 13f
            text = "Read-only discovery build. No vehicle commands are sent.\n"
            setTextIsSelectable(true)
        }
        root.addView(title)
        root.addView(scanButton)
        root.addView(stopButton)
        val scroll = ScrollView(this).apply {
            addView(output, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        }
        root.addView(scroll, LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f)
        setContentView(root)

        val manager = getSystemService(BLUETOOTH_SERVICE) as BluetoothManager
        scanner = manager.adapter?.bluetoothLeScanner
        if (!hasBlePermissions()) requestBlePermissions()
    }

    private fun hasBlePermissions(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
            (ActivityCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_SCAN) == PackageManager.PERMISSION_GRANTED &&
             ActivityCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED)

    private fun requestBlePermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT),
                requestCode
            )
        }
    }

    private fun startScan() {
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
        seen.clear()
        append("Scanning for BLE peripherals for 12 seconds...")
        try {
            scanner?.startScan(scanCallback)
            output.postDelayed({ stopScan() }, 12_000)
        } catch (security: SecurityException) {
            append("Bluetooth permission missing: ${security.message}")
        }
    }

    private fun stopScan() {
        if (!hasBlePermissions()) return
        try {
            scanner?.stopScan(scanCallback)
            append("Scan stopped. Devices found: ${seen.size}")
            seen.forEach { (address, device) ->
                val name = runCatching { device.name }.getOrNull() ?: "(unnamed)"
                append("DEVICE: $name | $address")
                append("To connect, use the Connect button in the next development iteration; no writes are available in this build.")
            }
        } catch (security: SecurityException) {
            append("Cannot stop scan: ${security.message}")
        }
    }

    private fun append(message: String) {
        output.append("\n$message\n")
    }

    override fun onDestroy() {
        stopScan()
        gatt?.close()
        gatt = null
        super.onDestroy()
    }
}
