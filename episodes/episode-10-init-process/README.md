# Episode 10: The Android Init Process - PID 1 Unveiled

This episode shows how init runs as PID 1 on the Raspberry Pi 4, how its scripts are laid out, and where its source lives in AOSP.

**Watch:** [https://youtu.be/uzAouCS9Y4k?si=_fGZ9_T5LcAfI7J4]

## Requirements

- Raspberry Pi 4 running the Android 14 build, connected over ADB
- Host machine with `adb` installed
- Ubuntu host with an AOSP android-14.0.0_r67 checkout (the source commands use `~/aosp-android14`)

## Commands

## 1. Confirm that init is PID 1

Check the process list and the binary behind PID 1.

```bash
adb shell ps -A | head -1
adb shell ps -A | grep init
adb shell ps -A | grep -w init
adb shell ls -l /proc/1/exe
adb shell cat /proc/1/cmdline
```

## 2. Inspect the init binary and init script folders

List the init binary and the init script directories on the device.

```bash
adb shell ls -l /system/bin/init
adb shell file /system/bin/init
adb shell ls -la /system/etc/init/ | head -20
adb shell ls -la /system/etc/init/
adb shell ls -la /vendor/etc/init/
```

## 3. Read the init scripts on the device

Read the main init script and the boot stat script.

```bash
adb shell cat /system/etc/init/hw/init.rc | head -150
adb shell cat /system/etc/init/hw/init.rc | grep -A 40 "on early-init"
adb shell cat /system/etc/init/bootstat.rc | head -50
adb shell cat /system/etc/init/bootstat.rc
adb shell cat /system/etc/init/hw/init.zygote64_32.rc
```

## 4. Check init services and boot time

Read init service states and the boot time properties.

```bash
adb shell getprop | grep init.svc | head -20
adb shell getprop ro.boottime.init
adb shell getprop | grep ro.boottime.init
adb shell getprop ro.boottime.init.selinux
adb shell getprop ro.boottime.init.cold_boot_wait
adb logcat -d | grep "init    :" | head -30
```

## 5. Read the init source code

Run these on the host, from the AOSP checkout.

```bash
cd ~/aosp-android14/system/core/init
ls -la
ls -lh init.cpp service.cpp action.cpp property_service.cpp
cat init.cpp | head -100
find . -name "*.cpp" -o -name "*.h" | xargs wc -l | tail -1
cat README.md | head -80
```

## Notes

- `~/aosp-android14` is the location of your AOSP checkout on the Ubuntu host. Change it if your checkout is somewhere else.
- The episode shows PID 1 as init. A second init process runs in a vendor subcontext, and its PID is shown differently in the script. Use `ps -A | grep -w init` to see the PIDs on your device.
- PIDs change on each boot.
