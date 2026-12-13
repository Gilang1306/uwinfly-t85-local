# BLE protocol investigation plan

## Objective
Identify the T85's locally accessible telemetry and alarm configuration protocol without relying on Uwinfly cloud registration, where the device itself permits it.

## Phase 1 — read-only discovery
- Capture the full GATT tree, including every service and characteristic.
- Record characteristic properties, descriptors, and readable initial values.
- Subscribe to notifications/indications without sending application writes.
- Capture raw payloads with timestamps.

## Phase 2 — correlate telemetry
While stationary, capture distinct states where safe: ignition/display on/off, battery state changes only if naturally available, and lock/armed status using normal official-app controls. Keep a timestamped event log. Do not ride while testing or change safety-critical settings.

## Phase 3 — compare official app behavior
If an alarm setting is available in the official app on a supported vehicle, capture traffic around one setting change using a passive BLE logger. Compare before/after packets. Do not attempt to bypass account authorization or replay unknown commands.

## Phase 4 — implement app
- First: BLE scan/connect, GATT inventory, notification log.
- Second: read-only telemetry parsers after packet formats are demonstrated.
- Third: alarm controls only after the exact command, response, authentication requirements, and safe fallback behavior are established.

## Required capture format
For each event, record:
- Local timestamp (include timezone).
- Peripheral identifier (redacted in public report).
- Service UUID.
- Characteristic UUID.
- Direction (notification/indication/read/write).
- Raw bytes as hex.
- User action/state change that preceded the packet.
- Whether the official app was connected at the same time.

## Safety constraints
- Do not guess BLE write payloads.
- Do not modify immobilizer, throttle, motor controller, brake, or firmware settings.
- Do not perform OTA or factory reset experiments.
- Do not test alarm behavior in a way that could disable theft protection without a recovery path.
