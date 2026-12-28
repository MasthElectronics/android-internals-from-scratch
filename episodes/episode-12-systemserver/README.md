# Episode 12: SystemServer: The Heart of Android

This episode inspects the SystemServer process on the Raspberry Pi 4, lists its services, reads boot logs, and reads the SystemServer source in AOSP.

**Watch:** [https://youtu.be/WP4CBfBVoBM?si=0vFS6WLk7Ym6gxmT]

## Requirements

- Raspberry Pi 4 running the Android 14 build, connected over ADB
- Host machine with `adb` installed
- Ubuntu host with an AOSP android-14.0.0_r67 checkout (the source commands use `~/aosp-android14`)
- VS Code with the `code` command on the host (used to open source files)
- Micro-HDMI display connected to the Pi's port 0

## Commands

## 1. Inspect the SystemServer process

Find SystemServer and its parent Zygote process.

```bash
adb shell ps -A | grep system_server
adb shell ps -A -o USER,PID,PPID,NAME | grep system_server
adb shell ps -A -o USER,PID,PPID,NAME | grep -E "zygote|system_server"
```

## 2. List and check services

List the registered services and check specific ones.

```bash
adb shell service list
adb shell service list | wc -l
adb shell service list | head -30
adb shell service list | grep activity
adb shell service check activity
adb shell service check power
```

Expected: `service list | wc -l` prints 247 (246 services plus a header line). `service check power` prints `Service power: found`.

## 3. Dump service state

Query the state of several services with `dumpsys`.

```bash
adb shell dumpsys activity | head -40
adb shell dumpsys activity top | head -10
adb shell dumpsys activity settings
adb shell dumpsys package | head -40
adb shell dumpsys package | grep "Package \["
adb shell dumpsys window | head -40
adb shell dumpsys power | grep "Display Power"
```

## 4. Read the SystemServer boot logs

Search the log buffer for SystemServer and boot phase messages.

```bash
adb logcat -d | grep "SystemServer" | head -30
adb logcat -d | grep "phase"
```

## 5. Read the SystemServer source code

Run these on the host, from the AOSP checkout.

```bash
cd ~/aosp-android14/frameworks/base/services/java/com/android/server/
ls -lh SystemServer.java
wc -l SystemServer.java
grep -n "ServiceManager.addService" SystemServer.java
find ~/aosp-android14/frameworks/base/services -name "ActivityManagerService.java"
```

## 6. Read the boot phase code

Open the boot phase definitions and the ActivityManagerService source on the host.

```bash
cd ~/aosp-android14/frameworks/base/services/core/java/com/android/server/
code SystemService.java
code ~/aosp-android14/frameworks/base/services/core/java/com/android/server/am/ActivityManagerService.java
```

## 7. Launch Settings and watch ActivityManager

Clear the log, start Settings, and check the new process and the activity state.

```bash
adb shell am force-stop com.android.settings
adb logcat -c
adb shell am start -n com.android.settings/.Settings
adb logcat -d | grep "ActivityManager.*Settings"
adb shell ps | grep settings
adb shell dumpsys activity top | head -10
```

## Notes

- PIDs change on each boot. The script's example values (SystemServer 723, Zygote 347, Settings 2040) will differ on your device. Use the `ps` commands to get the current values.
- The `find` and `code` commands use `~/aosp-android14`, the location of your AOSP checkout on the Ubuntu host. Use the path that `find` prints for `ActivityManagerService.java`.
- The service count is 246 services. `service list` prints one header line before them.
