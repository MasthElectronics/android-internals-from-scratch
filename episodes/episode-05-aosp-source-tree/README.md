# Episode 5: Understanding AOSP Source Tree

This episode walks the top-level layout of the AOSP tree. You will be able to find any Android layer in the source and open its key files from the terminal.

**Watch:** [https://youtu.be/rU5_PGAtqyo?si=4ee94vz7ti9uH58f]

## Requirements

- Ubuntu host with the AOSP Android 14 tree synced to `~/aosp-android14` (Episode 4), about 250 GB on disk.
- No build is needed. The commands only read files.

## Commands

## 1. Check the size of two key framework files

```
wc -l ~/aosp-android14/frameworks/base/core/java/android/app/Activity.java
wc -l ~/aosp-android14/frameworks/base/services/java/com/android/server/SystemServer.java
```

What you should see: `Activity.java` is over 8000 lines.

## 2. List the system layer and init

```
ls ~/aosp-android14/system/
ls ~/aosp-android14/system/core/
ls ~/aosp-android14/system/core/init/
ls ~/aosp-android14/system/logging/liblog/
```

## 3. Read the Raspberry Pi architecture settings

```
grep -E "TARGET_ARCH|TARGET_CPU" ~/aosp-android14/device/brcm/rpi4/BoardConfig.mk
```

What you should see: `TARGET_ARCH := arm64` and `TARGET_CPU_ABI := arm64-v8a`.

## Notes

- All paths assume the source tree is at `~/aosp-android14`.
- The other folders in this episode are browsed in a file manager. The commands above are the only terminal steps.
