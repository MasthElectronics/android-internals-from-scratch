# Episode 15: WindowManagerService — The Window Authority

Inspect the window stack on a Raspberry Pi 4 with adb: windows, layers, display size and rotation, tokens, SurfaceFlinger composition, and the power-related dumps that drive them.

**Watch:**

- **Part 1:** [https://youtu.be/G7d1PiBQZWQ?si=yMPQbxQuRvQBwBAV]
- **Part 2:** [https://youtu.be/dFCv4BqOeas?si=_qDz8j3lOWO5bij4]

## Requirements

- Raspberry Pi 4 running Android 14 (AOSP tag `android-14.0.0_r67`, lunch target `aosp_rpi4-ap2a-userdebug`)
- adb on the host, with the device connected
- AOSP source tree checked out at `~/aosp-android14` (used by the source-search steps)

## Commands

## 1. List the windows

```
adb shell dumpsys window windows | grep "Window #"
```

## 2. Find the WindowManagerService source

```
ls ~/aosp-android14/frameworks/base/services/core/java/com/android/server/wm/ | wc -l
grep -n "public class WindowManagerService" ~/aosp-android14/frameworks/base/services/core/java/com/android/server/wm/WindowManagerService.java
```

## 3. Inspect the displays

```
adb shell dumpsys window displays | head -30
```

## 4. Find the window type constants in the source

```
grep -n "TYPE_" ~/aosp-android14/frameworks/base/core/java/android/view/WindowManager.java | grep "public static final int" | head -20
```

## 5. Inspect window types and layers

```
adb shell dumpsys window windows | grep -E "Window #|ty="
adb shell dumpsys window windows | grep "mBaseLayer"
adb shell dumpsys window windows | grep -A 10 "Window #4"
```

## 6. Inspect window tokens

```
adb shell dumpsys window tokens | head -20
adb shell dumpsys window tokens | grep -A 15 "ActivityRecord"
```

## 7. Check the display size and density

```
adb shell wm size
adb shell wm density
```

## 8. Check display rotation

```
adb shell dumpsys window | grep -A 15 "DisplayRotation"
adb shell dumpsys window | grep "ROTATION_" | grep "nonDecorFrame"
adb shell dumpsys window | grep "mDisplayRotationWatchers"
```

## 9. Inspect SurfaceFlinger

```
adb shell dumpsys SurfaceFlinger | head -10
adb shell dumpsys SurfaceFlinger | grep -A 10 "Active Layers"
adb shell dumpsys SurfaceFlinger | grep -B 2 "composition=CLIENT"
adb shell dumpsys SurfaceFlinger | grep -A 3 "VSYNC period"
```

## 10. Inspect the window policy

```
adb shell dumpsys window policy | head -30
```

## 11. Inspect power state

```
adb shell dumpsys power | head -80
adb shell dumpsys power | grep -A 20 "Wake Locks"
adb shell dumpsys power | grep -i "doze"
```

## 12. Additional queries

```
adb shell dumpsys window windows | head -150
adb shell dumpsys window displays | head -100
adb shell dumpsys window animator | head -80
adb shell dumpsys window | grep -A 10 "mCurrentFocus"
adb shell dumpsys window tokens | head -60
adb shell dumpsys window windows | grep -A 40 "com.android.launcher3"
adb shell dumpsys window windows | grep -A 30 "StatusBar"
adb shell dumpsys window windows | grep -A 30 "InputMethod"
adb shell dumpsys SurfaceFlinger | head -100
```

## Notes

- Step 2 and step 4 `grep`/`ls` commands run on the host against `~/aosp-android14`. The other steps run through adb.
