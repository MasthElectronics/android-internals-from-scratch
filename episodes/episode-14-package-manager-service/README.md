# Episode 14: PackageManagerService — The App Registry

Query the package registry on a Raspberry Pi 4 with adb: intent resolution, installed packages, permissions, APEX modules, shared UIDs, and the matching window state.

**Watch:**
    **Part 1:** [https://youtu.be/f7-YPYMAdMI?si=JG_pn6_U_Xr0NXo_]
    **Part 2:** [https://youtu.be/XePYLInCTew?si=urW7YBS4bcg6xEE_]
    **Part 3:** [https://youtu.be/46WB1S0mws4?si=cb6XBtqPaqZsrsOU]

## Requirements

- Raspberry Pi 4 running Android 14 (AOSP tag `android-14.0.0_r67`, lunch target `aosp_rpi4-ap2a-userdebug`)
- adb on the host, with the device connected
- AOSP source tree checked out at `~/aosp-android14` (used by the source-search steps)

## Commands

## 1. Resolve intents to activities

```
adb shell pm resolve-activity --brief -a android.intent.action.VIEW -d "http://google.com"
adb shell pm resolve-activity --brief -a android.intent.action.SEND -t "text/plain"
adb shell pm resolve-activity --brief -a android.intent.action.MAIN -c android.intent.category.HOME
```

## 2. Count and filter the installed packages

```
adb shell pm list packages | wc -l
adb shell pm list packages -3
```

## 3. Browse the PackageManagerService source

```
ls ~/aosp-android14/frameworks/base/services/core/java/com/android/server/pm/ | wc -l
grep -n "public class PackageManagerService" ~/aosp-android14/frameworks/base/services/core/java/com/android/server/pm/PackageManagerService.java
grep -n "public static PackageManagerService main" ~/aosp-android14/frameworks/base/services/core/java/com/android/server/pm/PackageManagerService.java
```

## 4. Check the package database

```
adb shell dumpsys package | grep -A 10 "Database versions"
adb shell dumpsys package | grep -A 40 "Known Packages"
```

## 5. Inspect the Launcher package

```
adb shell dumpsys package com.android.launcher3 | head -200
adb shell dumpsys package com.android.launcher3 | grep "android.intent.action.MAIN" -A 8
```

## 6. Inspect the Settings package

```
adb shell dumpsys package com.android.settings | grep "codePath\|dataDir"
adb shell dumpsys package com.android.settings | grep "declared permissions" -A 5
adb shell dumpsys package com.android.settings | head -30
```

## 7. List permission groups and the CAMERA permission

```
adb shell pm list permission-groups
adb shell dumpsys package | grep -A 5 "Permission \[android.permission.CAMERA\]"
```

## 8. List APEX packages

```
adb shell pm list packages --apex-only | head -20
adb shell pm list packages -f | grep apex | head -10
```

## 9. Inspect shared UIDs and versions

```
adb shell dumpsys package | grep "SharedUser" | head -15
adb shell pm list packages --show-versioncode | grep -v "versionCode:34" | head -15
```

## 10. Cross-check the window state

```
adb shell dumpsys window windows | head -100
adb shell dumpsys window displays | head -80
adb shell dumpsys window animator | head -50
adb shell dumpsys SurfaceFlinger | head -80
```

## 11. Additional queries

```
adb shell pm list packages | head -30
adb shell pm list packages -f | head -30
adb shell pm list packages -s | head -30
adb shell pm list packages --show-versioncode | head -20
adb shell dumpsys package | grep "SharedUser" | head -20
adb shell pm list permissions -g android.permission-group.CAMERA
adb shell pm list features | head -40
adb shell pm list libraries
```

## Notes

- Step 3 runs on the host, against the AOSP source tree at `~/aosp-android14`. The other steps run through adb.
