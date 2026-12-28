# Episode 18: Binder IPC, how one process talks to another

**Watch:** [ADD YOUTUBE LINK]

Run these from the Ubuntu VM with the Raspberry Pi connected over adb. PIDs, node numbers and fd numbers change on every run.

## 0. Setup

The demo app is the one from Episode 17 (release `ep17`, `InputDemo.apk`).

```
adb devices
adb shell pm path com.series.inputdemo
```

Copy the two trace scripts to the Pi (run inside this folder):

```
sed -i 's/\r$//' binder_fd_trace.sh binder_catch_call.sh
adb push binder_fd_trace.sh binder_catch_call.sh /data/local/tmp/
```

The scripts need root (a userdebug build). They turn kernel tracing on for a few seconds and then turn it off. `binder_fd_trace.sh` restarts the demo app.

## 1. Binder devices

```
adb shell ls -l /dev/binder /dev/hwbinder /dev/vndbinder
adb shell ls -l /dev/binderfs
```

## 2. servicemanager, the phone book

```
adb shell "service list | head -6"
adb shell "service list | grep -E '(activity|window|input|netd|audio|package):'"
adb shell service check activity
```

## 3. Call a service and catch the call

```
adb shell service call activity 1598968902
adb shell su 0 sh /data/local/tmp/binder_catch_call.sh
```

`1598968902` (hex `0x5f4e5446`) asks any Binder object for its interface name.

## 4. Which process hosts a service

```
adb shell dumpsys --pid audio
adb shell dumpsys --pid media.audio_flinger
adb shell dumpsys --pid SurfaceFlinger
adb shell dumpsys --pid media.player
adb shell dumpsys --pid netd
adb shell "ps -A -o USER,PID,NAME | grep -E 'system_server|audioserver|surfaceflinger|mediaserver|netd'"
```

## 5. Hardware services

```
adb shell "service list | grep 'android.hardware.*/'"     # AIDL HALs, on binder
adb shell "lshal 2>/dev/null | head -8"                   # HIDL HALs, on hwbinder
```

## 6. The receiver knows who is calling

```
adb shell "dumpsys activity | head -2"
adb shell "su 10000 dumpsys activity 2>&1 | head -2"      # Permission Denial
```

## 7. Threads, handles and the buffer

```
SS=$(adb shell pidof system_server)
APP=$(adb shell pidof com.series.inputdemo)
adb shell "su 0 grep -ih binder /proc/$SS/task/*/comm | sort"
adb shell "su 0 grep binderfs/binder /proc/$APP/maps"
adb shell "su 0 cat /dev/binderfs/binder_logs/proc/$APP" | sed -n '/^context binder/,$p' | grep ' ref ' | head -3
adb shell "su 0 grep -E 'proc .*$SS' /dev/binderfs/binder_logs/proc/$APP | head -5"
```

The mapping is 1016 KB: 1 MB minus two 4 KB pages (`BINDER_VM_SIZE`). Handle `desc 0` is always servicemanager.

## 8. How an open socket crosses processes

```
adb shell su 0 sh /data/local/tmp/binder_fd_trace.sh
```

The last four lines show the app's `addToDisplayAsUser` request (`code=0x2`), the reply from `system_server`, and the file descriptor sent (`fd_send`) and received (`fd_recv`) with different numbers.

One-way calls from `system_server` to the app (`flags=0x11`):

```
APP=$(adb shell pidof com.series.inputdemo)
adb shell "grep 'dest_proc=$APP ' /data/local/tmp/binder_trace.txt | grep 'flags=0x11' | grep 'binder:$SS' | head -3"
```

## 9. Source files (android-14.0.0_r67)

| File | Lines |
|---|---|
| `frameworks/base/core/java/android/view/ViewRootImpl.java` | 1454, 1476 |
| `frameworks/base/core/java/android/view/IWindowSession.aidl` | 55 |
| `frameworks/base/services/core/java/com/android/server/wm/Session.java` | 194, 219, 250 |
| `frameworks/base/services/core/java/com/android/server/wm/WindowState.java` | 2602-2606 |
| `InputChannelCore.aidl` (`find frameworks -name InputChannelCore.aidl`) | whole file |
| `frameworks/base/core/jni/android_view_InputChannel.cpp` | 207, 235 |
| `frameworks/native/libs/binder/Parcel.cpp` | 1532, 1571, 2347, 2377 |
| `frameworks/native/libs/binder/ProcessState.cpp` | 49, 572 |
| `frameworks/base/core/java/android/view/IWindow.aidl` | 43 |

## 10. What happens when a process dies

```
adb logcat -c
adb logcat -s ActivityManager ActivityTaskManager WindowManager
```

In a second terminal:

```
adb shell "su 0 grep -m1 BR_DEAD_BINDER /dev/binderfs/binder_logs/stats"
adb shell am force-stop com.series.inputdemo
adb shell "su 0 grep -m1 BR_DEAD_BINDER /dev/binderfs/binder_logs/stats"
adb shell am start -n com.series.inputdemo/.MainActivity
```

The counter goes up, and the log shows `Got obituary` and `DeadObjectException`.

## Challenges

1. Find the process that hosts `media.camera`, `installd` and `package`.
2. Expert: edit `binder_catch_call.sh` to call `package` instead of `activity`. Which `dest_proc` do you see, and which thread answers?
