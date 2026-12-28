# Episode 13: Android Framework Services — The Engine Room (Part 1: AMS)

Inspect the running ActivityManagerService on a Raspberry Pi 4 with adb: its process, services, OOM priorities, broadcasts, providers, and focus.

**Watch:** [https://youtu.be/iS76QZmEX2o?si=Y3SMd-Rxis05eBpt]

## Requirements

- Raspberry Pi 4 running Android 14 (AOSP tag `android-14.0.0_r67`, lunch target `aosp_rpi4-ap2a-userdebug`)
- adb on the host, with the device connected
- AOSP source tree checked out at `~/aosp-android14` (used by the source-search steps)

## Commands

## 1. Find the ADJ constants in the AOSP source

```
grep "static final int.*_ADJ" frameworks/base/services/core/java/com/android/server/am/ProcessList.java
```

## 2. Find the system_server process

```
adb shell ps -A -o USER,PID,PPID,VSZ,RSS,STAT,NAME | grep system_server
```

## 3. List the registered system services

```
adb shell service list | wc -l
adb shell service list
adb shell service list | head -12
adb shell service check activity
adb shell service check window
adb shell service check audio
adb shell service check doesnotexist
adb shell service list | grep activity
```

## 4. Count the AMS source files

```
ls ~/aosp-android14/frameworks/base/services/core/java/com/android/server/am/ | wc -l
```

## 5. Read the OOM adjustment of system_server

```
adb shell cat /proc/721/oom_score_adj
```

## 6. Dump the process list

```
adb shell dumpsys activity processes | head -50
```

## 7. Dump the CachedAppOptimizer settings

```
adb shell dumpsys activity | grep -A 10 "CachedAppOptimizer settings"
```

## 8. Dump broadcasts and providers

```
adb shell dumpsys activity broadcasts | head -60
adb shell dumpsys activity providers | head -60
```

## 9. Check focus and configuration

```
adb shell dumpsys activity | grep "mFocusedApp"
adb shell dumpsys activity | grep "mCurConfiguration"
```

## 10. Dump package, window, and power state

```
adb shell dumpsys package com.android.settings | head -50
adb shell dumpsys window | head -80
adb shell dumpsys power | head -80
```

## 11. Additional queries

```
grep "PROCESS_STATE_" frameworks/base/core/java/android/app/ActivityManager.java | grep "public static final int"
adb shell dumpsys activity processes | head -100
adb shell dumpsys activity | head -100
adb shell dumpsys activity services | head -80
```

## Notes

- Replace `721` in the `/proc/721/` command with the system_server PID from step 2. PIDs change on each boot.
- Run steps 1 and 4 on the host, from a shell where `~/aosp-android14` is the AOSP tree.
- In the script's capture, step 5 returned `-900`.
