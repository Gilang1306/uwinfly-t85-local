# Uwinfly T85 Local

Independent Android companion-app research for the owner's Uwinfly T85.

## Goal

Build a local-first Android app that does not require Uwinfly account login or cloud vehicle registration for functions that the vehicle exposes over Bluetooth. Initial priority:

1. Alarm sensitivity configuration.
2. Alarm sound mute/unmute while retaining motion detection (must be verified on-device).
3. Battery telemetry, voltage, speed, and other locally available data.

## Repository status

Research and protocol discovery. This repository does not yet contain a validated T85 command implementation.

## Verified input artifact

- File: `UWINFLY_1.1.43_APKPure.xapk`
- Package: `com.uwinfly.consumer`
- Version: `1.1.43` (version code `58`)
- SHA-256: `838908bee67d4b78a678c132e1b0c3b864f45eab0d974e755a5d842b1b057a4b`
- XAPK splits: base, English, French, xxhdpi, ARM64-v8a.
- ARM64 split includes Flutter native libraries; `libapp.so` is 18,547,592 bytes.

The source XAPK is not redistributed in this public repository.

## T85 BLE evidence

From the owner's nRF Connect screenshot:

- Device advertised/display name: `U-WINFLY-034339` (example identifier; do not treat as universal model identity).
- Bonded and connected state was visible.
- Vendor-specific service UUID: `4cdb77cb-5d67-4dc4-a921-f1039acc90a2`.
- Characteristic `0xDEAD`: `INDICATE, WRITE`.
- Characteristic `0x2B06`: `NOTIFY, WRITE`.

These are observed GATT properties only. Characteristic semantics, packet framing, authentication, and supported commands remain unknown. Do not send experimental writes.

## APK static-string findings

The ARM64 Flutter AOT library contains UI/localization strings associated with alarm settings, including:

- `Alarm Sensitivity Settings`
- `alarmSensitivityStandard`
- `alarmSensitivityAlert`
- `alarmSensitivityDescription`
- `alarmSensitivitySetTo`
- `settingAlarmSensitivityTo`
- `Failed to set sensitivity: @error`
- `alarmVolumeDescription`
- `alarmVolumeSetToMute`
- `Adjust or mute the vehicle alarm sound.`
- `setVolume`

This establishes that the analyzed app binary contains these strings. It does **not** establish that the T85 firmware exposes the settings, that these are Bluetooth commands, or that "Silent" sensitivity preserves motion detection. The exact meaning of each option must be confirmed in UI context and on the owner's vehicle.

## Important architecture distinction

The XAPK contains Flutter assets and an ARM64 Flutter AOT library. A plain Java/Kotlin decompile will not reconstruct the original Dart source. Current work is static inventory/string analysis plus BLE observations; no full Dart source decompilation is claimed.

## Public repository safety

Do not commit vendor APK/XAPK files, extracted proprietary binaries (including `libapp.so`), credentials, tokens, QR codes, serial numbers, or personal vehicle identifiers. Redact Bluetooth addresses and account details. Commit original notes, scripts, and independently written app code only.

## Next protocol-capture steps

1. Capture full GATT service/characteristic list from the owner's T85.
2. Subscribe to notifications on candidate characteristics without writing.
3. Record notification payloads and timestamps during safe, stationary state changes.
4. If official-app interaction is captured, compare before/after traffic and identify the specific command-response pair.
5. Implement read-only telemetry first; only implement alarm writes after the exact documented payload and safe behavior are confirmed.

See:
- [XAPK inventory](analysis/xapk-inventory-1.1.43.md)
- [T85 BLE observations](analysis/t85-ble-observation.md)
- [Alarm feature strings](analysis/alarm-feature-strings.md)
- [Protocol investigation plan](analysis/protocol-investigation.md)
