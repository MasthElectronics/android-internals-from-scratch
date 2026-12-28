# Episode 2: AOSP Architecture Explained with Source Code

This episode maps each Android architecture layer to its directory in the AOSP source tree and checks the running system services with ADB.

**Watch:** [https://youtu.be/-_JhmYdlbFw?si=uliBzoHjuMzIBqGb]

## Requirements

- AOSP android-14.0.0_r67 source tree on the host (see Notes for the path)
- ADB on your computer and the Raspberry Pi 4 running Android (for step 4)

## Commands

## 1. Open the AOSP source tree

Move into the source tree and list the top-level directories.

```bash
cd ~/aosp
ls
```

## 2. Application layer: system apps

List the system apps, then open the Settings app.

```bash
cd packages/apps
ls
cd Settings
ls
```

## 3. Framework layer: system services

List the core system services.

```bash
cd ~/aosp/frameworks
ls
cd base
ls
cd services/core/java/com/android/server
ls
```

## 4. Check the running services on the device

List the Android system services running on the Raspberry Pi.

```bash
adb shell service list
```

## 5. Native libraries layer

List the native components under system/core.

```bash
cd ~/aosp/system/core
ls
```

## 6. Hardware Abstraction Layer

List the HAL interface definitions.

```bash
cd ~/aosp/hardware/interfaces
ls
```

## 7. Linux kernel layer

List the kernel directory.

```bash
cd ~/aosp/kernel
ls
```

## Notes

- This episode uses `~/aosp` as the source tree path. Episode 4 syncs the source to `~/aosp-android14`. Use the path that matches your checkout.
