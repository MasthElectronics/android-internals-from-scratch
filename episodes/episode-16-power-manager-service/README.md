# Episode 16: PowerManagerService — Wakefulness, Wake Locks & Doze

Query the power state of a Raspberry Pi 4 with adb: wakefulness, wake locks, suspend blockers, screen timeouts, the Doze state machine, and the sleep and wake keys.

**Watch:**

- **Part 1:** [https://youtu.be/8z5kZKTOx0o?si=n0cmM464Y5R7CC49]
- **Part 2:** [https://youtu.be/upsRpRvWeRs?si=Rwnull7j_CATar7D]
- **Part 3:** [https://youtu.be/8gNge7ESohw?si=mnNZf8few6nfwYx1]
- **Part 4:** [https://youtu.be/_sG1DHMpVCw?si=5ckxXMessFu0SQ9p]
- **Part 5:** [https://youtu.be/58nx8VaT3Mg?si=Q9uzsqut09brQpQX]

## Requirements

- Raspberry Pi 4 running Android 14 (AOSP tag `android-14.0.0_r67`, lunch target `aosp_rpi4-ap2a-userdebug`)
- adb on the host, with the device connected
- AOSP source tree checked out at `~/aosp-android14` (used by the source-search steps)
- Steps 9 and 14 change device state (stay-on setting, sleep and wake keys) and are meant to run live

## Commands

## 1. Prepare the device before recording

```
adb shell settings put global stay_on_while_plugged_in 1
adb shell input keyevent KEYCODE_WAKEUP
```

## 2. Check the screen timeout and the power service

```
adb shell settings get system screen_off_timeout
adb shell dumpsys power | grep -A 4 "Display Group User Activity"
adb shell dumpsys power | grep -i "mWakefulness="
adb shell ps -A | grep -E "zygote|system_server"
adb shell service list | grep -iE "power|deviceidle"
```

## 3. Locate the power services in the AOSP source

```
grep -n "PowerManagerService\|DeviceIdleController" frameworks/base/services/java/com/android/server/SystemServer.java
grep -n "startBootstrapServices\|startCoreServices\|startOtherServices" frameworks/base/services/java/com/android/server/SystemServer.java
grep -rn "int WAKEFULNESS_AWAKE" frameworks/base --include=*.java
```

## 4. Check wakefulness and the last sleep reason

```
adb shell dumpsys power | grep -E "mWakefulness|mLastSleepReason"
grep -n "GO_TO_SLEEP_REASON_" frameworks/base/core/java/android/os/PowerManager.java | head -20
grep -n "@deprecated" frameworks/base/core/java/android/os/PowerManager.java | head
```

## 5. Inspect wake locks

```
adb shell dumpsys power | grep -E "Wake Locks|mWakeLockSummary"
adb shell dumpsys power | grep -A 40 "Wake Lock Log"
grep -rn "ON_AFTER_RELEASE" frameworks/base/services/core/java/com/android/server/wm/*.java
adb shell dumpsys window displays | grep -E "mHoldScreenWindow|mLastWakeLockHoldingWindow"
```

## 6. Inspect alarms that hold wake locks

```
adb shell dumpsys power | grep "\*alarm\*" | tail -12
grep -n '\*alarm\*' $(find frameworks/base -name AlarmManagerService.java)
grep -n "TIME_TICK" frameworks/base/apex/jobscheduler/service/java/com/android/server/alarm/AlarmManagerService.java | head
```

## 7. Inspect suspend blockers and screen timeouts

```
adb shell dumpsys power | grep -A 7 "Suspend Blockers"
adb shell dumpsys power | grep -E "mHoldingWakeLockSuspendBlocker|mHoldingDisplaySuspendBlocker"
adb shell dumpsys power | grep -E "Screen off timeout|Screen dim duration|mMinimumScreenOffTimeoutConfig|mMaximumScreenDimDurationConfig|mMaximumScreenDimRatioConfig"
```

## 8. Check the power source and the stay-on setting

```
adb shell settings get global stay_on_while_plugged_in
adb shell dumpsys power | grep -E "mIsPowered|mPlugType|mBatteryLevel|mStayOn|mStayOnWhilePluggedInSetting"
grep -n "WAKE_LOCK_STAY_AWAKE" frameworks/base/services/core/java/com/android/server/power/PowerManagerService.java
adb shell dumpsys battery
```

## 9. Demo: turn off stay-on, then wake the device

```
adb shell dumpsys power | grep -E "mWakefulness=|mStayOn=|mHoldingDisplaySuspendBlocker"
adb shell settings put global stay_on_while_plugged_in 0
adb shell dumpsys power | grep -E "mWakefulness=|mStayOn=|mLastSleepReason|mHoldingDisplaySuspendBlocker"
adb shell settings put global stay_on_while_plugged_in 1
adb shell dumpsys power | grep -E "mWakefulness=|mStayOn=|mLastSleepReason|mHoldingDisplaySuspendBlocker"
adb shell input keyevent KEYCODE_WAKEUP
adb shell dumpsys power | grep -E "mWakefulness=|mHoldingDisplaySuspendBlocker"
```

What you should see (from the script, after the first check):

```
mWakefulness=Awake
mStayOn=true
mHoldingDisplaySuspendBlocker=true
```

## 10. Inspect battery saving and the power policy

```
adb shell dumpsys power | grep -A 4 "Battery saving stats"
adb shell dumpsys power | grep -A 22 "Policy 'default full'"
adb shell dumpsys power | grep -A 20 "Policy 'effective'" | head -12
```

## 11. Inspect the Doze state machine

```
adb shell dumpsys deviceidle | grep -E "mLightEnabled|mDeepEnabled|mForceIdle|mScreenOn|mCharging|mState=|mLightState"
grep -n "config_enableAutoPowerModes\|mDeepEnabled =\|mLightEnabled =" frameworks/base/apex/jobscheduler/service/java/com/android/server/DeviceIdleController.java
grep -rn "config_enableAutoPowerModes" frameworks/base/core/res/res/values/config.xml device/ vendor/ 2>/dev/null | head
adb shell dumpsys deviceidle | grep -E "mUseMotionSensor|mMotionSensor|mHasGps|mHasFused"
grep -n "static final int STATE_" frameworks/base/apex/jobscheduler/service/java/com/android/server/DeviceIdleController.java
adb shell dumpsys deviceidle | grep -E "inactive_to=|idle_pending_to=|max_idle_pending_to=|idle_pending_factor|sensing_to=|locating_to=|idle_to=|max_idle_to=|idle_factor=|min_deep_maintenance_time|quick_doze_delay_to"
```

## 12. Inspect the Doze whitelists

```
adb shell dumpsys deviceidle | grep -A 8 "Whitelist (except idle) system apps"
adb shell dumpsys deviceidle | grep -A 6 "Whitelist system apps"
adb shell dumpsys deviceidle | grep -A 6 "Whitelist all app ids"
adb shell pm list packages -U | grep -E "uid:(10022|10024|10025|10035|10069|10082)"
adb shell dumpsys power | grep "mDeviceIdleWhitelist"
```

## 13. Inspect the power button behavior

```
adb shell dumpsys window policy | grep -E "mShortPressOnPowerBehavior|mLongPressOnPowerBehavior|mShortPressOnSleepBehavior"
```

## 14. Demo: sleep and wake with keys

```
adb shell settings get global stay_on_while_plugged_in
adb shell input keyevent KEYCODE_WAKEUP
adb shell dumpsys power | grep -E "mWakefulness=|mStayOn="
adb shell input keyevent KEYCODE_SLEEP
adb shell dumpsys power | grep -E "mWakefulness=|mStayOn=|mLastSleepReason|mHoldingDisplaySuspendBlocker"
adb shell dumpsys window | grep -E "mAwake=|screenState=|interactiveState="
adb shell input keyevent KEYCODE_WAKEUP
adb shell dumpsys power | grep -E "mWakefulness=|mHoldingDisplaySuspendBlocker"
```

What you should see (from the script):

- After the stay-on check: `1`, then `mWakefulness=Awake` and `mStayOn=true`.
- While asleep, the window check shows `screenState=SCREEN_STATE_OFF`, `interactiveState=INTERACTIVE_STATE_SLEEP`, and `mAwake=false`.

## 15. Additional queries

```
adb shell dumpsys deviceidle
grep -n "isBeingKeptAwakeLocked" -A 12 frameworks/base/services/core/java/com/android/server/power/PowerManagerService.java
```

## Notes

- PIDs change on each boot. Use the `ps` output from step 2 for the zygote and system_server PIDs.
- Step 1 sets `stay_on_while_plugged_in` to `1`. Step 9 sets it to `0` and then back to `1`. Leave the setting at `1` after the demo.
- Steps 3, 4, 5, 6, 8, 11, and 15 search the AOSP tree on the host at `~/aosp-android14`. The other steps run through adb.
