# Episode 1: What is Android Really?

This episode shows the Raspberry Pi 4 test setup and uses ADB to inspect the running Android system: kernel, processes, and system properties.

**Watch:** [https://youtu.be/Y9sFwLRmvck?si=uZDv2dtVWt9hkgC6]

## Requirements

- Raspberry Pi 4 booted into the Android image on a microSD card (64 GB card in the script)
- Micro HDMI display output, USB Type-C power
- ADB installed on your computer

## Commands

## 1. Connect to the device and open an ADB shell

Check that the device is visible, then open a shell on it.

```bash
adb devices
adb shell
```

## 2. Check the Linux kernel (run inside `adb shell`)

Confirm that Android runs on a Linux kernel.

```bash
uname -a
cat /proc/version
```

## 3. Inspect processes (run inside `adb shell`)

Look at running processes, Zygote, and System Server.

```bash
ps -A | head
ps -A | grep zygote
ps -A | grep system_server
```

## 4. Read system properties (run inside `adb shell`)

Read the property store and the Android release version.

```bash
getprop | head
getprop ro.build.version.release
```

## Notes

- Run steps 2 to 4 inside the shell opened in step 1.
