# XAPK inventory — UWINFLY 1.1.43

## Input
- Filename: `UWINFLY_1.1.43_APKPure.xapk`
- SHA-256: `838908bee67d4b78a678c132e1b0c3b864f45eab0d974e755a5d842b1b057a4b`
- Package: `com.uwinfly.consumer`
- Version name: `1.1.43`
- Version code: `58`
- Minimum SDK: `24`
- Target SDK: `36`
- Manifest total uncompressed size: `113,330,180` bytes

## Archive entries
| Entry | Purpose |
|---|---|
| `com.uwinfly.consumer.apk` | Base APK |
| `config.en.apk` | English resources |
| `config.fr.apk` | French resources |
| `config.xxhdpi.apk` | Density resources |
| `config.arm64_v8a.apk` | ARM64 native libraries |
| `icon.png` | App icon |
| `manifest.json` | XAPK metadata |

## ARM64 native libraries
The ARM64 split contains:
- `libapp.so` — 18,547,592 bytes
- `libflutter.so` — 11,747,864 bytes
- `libdartjni.so` — 131,432 bytes
- `libbarhopper_v3.so` — 4,946,720 bytes
- `libmpv.so` — 12,369,680 bytes
- Additional media/image-processing libraries.

The presence of Flutter engine and app libraries supports identifying the application as Flutter-based. The Dart AOT library is not equivalent to recoverable Dart source code.

## Relevant manifest permissions
The XAPK manifest lists Internet, fine/coarse/background location, camera, microphone, network state, nearby Wi-Fi, notifications, Bluetooth, Bluetooth admin, Bluetooth scan/connect/advertise, wake lock, and vibration permissions.

## Reproduction
```bash
sha256sum UWINFLY_1.1.43_APKPure.xapk
unzip -l UWINFLY_1.1.43_APKPure.xapk
```

Do not add the proprietary XAPK, APK splits, or extracted native binaries to this public repository.
