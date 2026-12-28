# Episode 9: Android Boot Sequence Explained

This episode walks through the Android boot sequence on a Raspberry Pi 4 and shows how to inspect each stage from the host with ADB.

**Watch:** [https://youtu.be/2_Yk9gquhhg?si=FQjTpDGZDd9AT2Ke]

## Requirements

- Raspberry Pi 4 running the Android 14 build (aosp_rpi4-ap2a-userdebug)
- Host machine with `adb` installed and USB access to the device
- Display connected to the Pi's micro-HDMI port 0 (for the boot screen)

## Commands

## 1. Check the kernel and device details

Read the kernel command line, kernel version, CPU, memory, and kernel build info.

```bash
adb shell cat /proc/cmdline
adb shell uname -r
adb shell cat /proc/cpuinfo | head -30
adb shell cat /proc/meminfo | head -10
adb shell cat /proc/version
```

## 2. Inspect init and its scripts

Confirm that init is running as PID 1 and list the init script directories.

```bash
adb shell ps -A | grep -w init
adb shell ls /system/etc/init/
adb shell ls /vendor/etc/init/
adb shell grep -r "zygote" /system/etc/init/ 2>/dev/null | head -10
```

## 3. Inspect Zygote, SystemServer, and Launcher

Check the processes and services that start after init.

```bash
adb shell ps -A | grep -E "zygote"
adb shell ps -A | grep -E "zygote|system_server|launcher" | awk '{print $2, $3, $9}'
adb shell ps -A | grep system_server
adb shell service list | head -3
adb shell service list | grep -E "activity|package|window|power"
adb shell ps -A | grep launcher3
```

## 4. Reboot the device

Reboot the Pi so the boot sequence can be observed from the start.

```bash
adb reboot
```

## Notes

- PIDs change on each boot. Re-run the `ps` commands after every reboot and use the new values.
