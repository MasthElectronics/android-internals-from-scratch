# Episode 11: Zygote: The App Incubator Process

This episode shows how Zygote starts, preloads framework classes, and forks new app processes on the Raspberry Pi 4, with the matching source in AOSP.

**Watch:** [https://youtu.be/j7YLRx0rDlw?si=r0oaue3wRSVUfFwB]

## Requirements

- Raspberry Pi 4 running the Android 14 build, connected over ADB
- Host machine with `adb` installed
- Ubuntu host with an AOSP android-14.0.0_r67 checkout (the source commands use `~/aosp-android14`)
- Settings app available on the device (used to demonstrate app forking)

## Commands

## 1. Check the Zygote process tree

List the processes that belong to Zygote, SystemServer, and the Android apps.

```bash
adb shell ps -A -o USER,PID,PPID,NAME | grep -E "USER|zygote|system_server|com.android" | head -20
adb shell ps -A -o USER,PID,PPID,NAME | grep -E "zygote|system_server"
adb shell ps -A | grep zygote
adb shell cat /system/etc/init/hw/init.zygote64_32.rc
```

## 2. Read the Zygote source code

Run these on the host, from the AOSP checkout.

```bash
cd ~/aosp-android14/frameworks/base/core/java/com/android/internal/os/
ls -lh Zygote*.java
head -100 ZygoteInit.java
grep -n "public static void main" ZygoteInit.java
grep -A 30 "private static void preloadClasses" ZygoteInit.java
grep -A 20 "private static Runnable forkSystemServer" ZygoteInit.java
cd ~/aosp-android14/frameworks/base/core/jni/
ls -lh com_android_internal_os_Zygote.cpp
grep -A 15 "nativeForkAndSpecialize" com_android_internal_os_Zygote.cpp
```

## 3. Inspect the preloaded class list

Check the size and contents of the preloaded class list, and the preload log lines.

```bash
adb shell ls -l /system/etc/preloaded-classes
adb shell wc -l /system/etc/preloaded-classes
adb shell head -30 /system/etc/preloaded-classes
adb shell tail -50 /system/etc/preloaded-classes | head -20
adb logcat -d | grep -i "Zygote" | grep -i "preload"
adb logcat -d | grep -E "Zygote.*preload"
```

## 4. Check the Zygote socket and fork logs

Confirm the Zygote sockets and the fork messages in the log.

```bash
adb shell ls -l /dev/socket/ | grep zygote
adb logcat -d | grep "Zygote" | grep -E "ZygoteInit|Forked"
adb logcat -d | grep "Zygote" | grep -i "fork"
adb logcat -d | grep -E "Zygote|ZygoteInit|ZygoteServer" | head -50
```

## 5. Launch Settings and watch it fork

Stop Settings, start it again, and check the new process and its parent.

```bash
adb shell ps -A | grep com.android.settings
adb shell am force-stop com.android.settings
adb shell ps -A | grep com.android.settings
adb shell am start -W -n com.android.settings/.Settings
adb shell ps -A -o USER,PID,PPID,NAME | grep com.android.settings
adb shell ps -A | grep "com.android" | head -15
```

## 6. Check memory use of the processes

Report the total memory use of SystemServer, SystemUI, and Settings.

```bash
adb shell dumpsys meminfo system_server | grep -E "TOTAL PSS|TOTAL RSS"
adb shell dumpsys meminfo com.android.systemui | grep -E "TOTAL PSS|TOTAL RSS"
adb shell dumpsys meminfo com.android.settings | grep -E "TOTAL PSS|TOTAL RSS"
```

## 7. Read the Zygote properties

Check the Zygote init service state and boot time properties.

```bash
adb shell getprop ro.boottime.zygote
adb shell getprop ro.boottime.zygote_secondary
adb shell getprop | grep -E "zygote|dalvik.vm"
adb shell getprop | grep init.svc.zygote
```

## Notes

- PIDs change on each boot. The Settings PID also changes each time it is force-stopped and started again.
- Before the demo, stop Settings and clear the log buffer with `adb logcat -c` so the new fork messages are easy to find.
