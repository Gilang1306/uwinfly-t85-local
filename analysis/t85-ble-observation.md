# T85 BLE observations

Evidence: owner-provided nRF Connect screenshot captured while connected to the owner's T85.

## Connection
- Device display name: `U-WINFLY-034339`
- Bluetooth address: intentionally redacted in this public repository.
- nRF Connect state: CONNECTED and BONDED.
- GATT view: CLIENT.

## Visible GATT entries
| Service / characteristic | UUID | Properties shown |
|---|---|---|
| Generic Access | `0x1800` | Primary service |
| Generic Attribute | `0x1801` | Primary service |
| Service Changed | `0x2A05` | INDICATE |
| Immediate Alert | `0x1802` | Primary service |
| Vendor/unknown service | `4cdb77cb-5d67-4dc4-a921-f1039acc90a2` | Primary service |
| Unknown characteristic | `0x2B06` | NOTIFY, WRITE |
| Unknown characteristic | `0xDEAD` | INDICATE, WRITE |

The screenshot also shows Client Characteristic Configuration descriptors (`0x2902`) for notification/indication configuration.

## Interpretation
- The 128-bit service UUID is a candidate vendor-specific service.
- `0x2B06` and `0xDEAD` are shown by nRF Connect as 16-bit UUIDs. Their semantic role is unknown.
- WRITE means the GATT characteristic exposes a write property; it does not reveal a valid payload or establish that arbitrary writes are safe.
- NOTIFY and INDICATE permit server-to-client updates; they do not reveal the packet schema.
- Standard services `0x1800`, `0x1801`, and `0x1802` should not be mistaken for the vendor's alarm configuration protocol.

## Safe next capture
1. Reconnect with nRF Connect.
2. Enable notifications on the candidate characteristic(s), if available.
3. Do not use Write or Write Without Response.
4. Capture raw notification bytes and timestamps while the scooter is stationary.
5. Note exactly which harmless state changed immediately before each notification.
6. Redact device addresses, serials, QR codes, and account information before publishing.

No command payload, alarm sensitivity value, or mute command has been identified or tested.
