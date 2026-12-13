# Alarm feature strings in UWINFLY 1.1.43

## Method and scope
The supplied XAPK was extracted locally. The ARM64 split's `lib/arm64-v8a/libapp.so` was inspected using printable-string extraction (`strings -a`). This is a static string inventory, not a full decompilation of Dart AOT code.

## Strings observed
The following exact strings/identifiers were present in the AOT library:

| String | What can safely be inferred |
|---|---|
| `Alarm Sensitivity Settings` | A UI label exists in this app binary. |
| `alarmSensitivityStandard` | Localization/resource key for a Standard option. |
| `alarmSensitivityAlert` | Localization/resource key for an Alert option. |
| `alarmSensitivityDescription` | Description resource key. |
| `alarmSensitivitySetTo` | Message/resource key for a sensitivity setting result. |
| `settingAlarmSensitivityTo` | Message/resource key for a setting-in-progress state. |
| `Failed to set sensitivity: @error` | Error text for a failed sensitivity-setting operation. |
| `alarmVolumeDescription` | Description resource key for alarm volume. |
| `alarmVolumeSetToMute` | Message/resource key for a mute result. |
| `Adjust or mute the vehicle alarm sound.` | User-facing description of sound adjustment/muting. |
| `setVolume` | Method/channel string; exact implementation is not established by the string alone. |
| `Mute` | UI/localization string. |
| `setSensitivity` | Method/channel string; exact transport is not established. |
| `vibration_sensitivity` | Identifier/resource string. |

Other nearby strings include `Emergency Sensitivity`, `setEmergencySensitivity`, and `Failed to set sensitivity: @error`; these may refer to separate emergency/dashcam functionality and must not be conflated with the vehicle movement alarm.

## Critical caveats
- Presence in the app binary does not prove the T85 firmware supports these settings.
- Presence of a UI string does not prove that the option is available for every vehicle model.
- The strings do not reveal BLE UUID usage, packet format, encryption, authentication, or command values.
- The earlier interpretation that "Silent" sensitivity disables detection is not established by this static inventory. Do not implement that assumption.
- The app's "Mute" label suggests a sound-muting UI concept, but the actual effect on siren and detection must be tested on the owner's scooter.

## Next analysis
Inspect localization resources and Dart AOT call sites around these identifiers where tooling permits; compare supported model/configuration gating; capture official-app BLE traffic during an authorized setting change if the option is accessible on a compatible model. Do not guess or send writes.
