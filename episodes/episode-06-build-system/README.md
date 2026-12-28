# Episode 6: Android Build System – Soong, Ninja & Blueprint

This episode covers the Soong build system, Ninja, and `Android.bp` files. You will be able to read module definitions, load the build environment, start an image build, and build a single module with `mm` and `mmm`.

**Watch:** [https://youtu.be/jlzivKIi4VI?si=N2eESpkf96Y7W6pW]

## Requirements

- Ubuntu host with the AOSP Android 14 tree synced to `~/aosp-android14` (Episode 4).
- A previous build in `~/aosp-android14/out/` (Episode 3). The Ninja file check and the `out/` listings need it.
- The build runs for hours. This episode only starts it.

## Commands

## 1. Read the old Make entry point and the Soong directory

```
cat ~/aosp-android14/build/make/core/main.mk | head -30
ls ~/aosp-android14/build/soong/
```

## 2. Check the generated Ninja files

```
ls ~/aosp-android14/out/*.ninja | head -5
```

## 3. Read Android.bp module definitions

```
cat ~/aosp-android14/packages/apps/Settings/Android.bp
cat ~/aosp-android14/system/core/libutils/Android.bp
cat ~/aosp-android14/system/logging/logcat/Android.bp
grep -rl '"liblog"' ~/aosp-android14/system/logging/ | head -10
```

## 4. Load the environment and select the target

```
cd ~/aosp-android14
. build/envsetup.sh
lunch aosp_rpi4-ap2a-userdebug
```

## 5. Start the image build

```
make bootimage systemimage vendorimage -j$(nproc)
```

Let it run until the Ninja progress lines appear, then stop it. The full build is not run in this episode.

## 6. Build a single module with mm and mmm

```
cd ~/aosp-android14/packages/apps/Settings
mm
mm
cd ~/aosp-android14
mmm packages/apps/Settings
```

What you should see: the second `mm` prints `ninja: no work to do`.

## 7. Inspect the output directory

```
ls ~/aosp-android14/out/
ls ~/aosp-android14/out/target/product/rpi4/
```

## 8. Clean the output

Delete all of `out/`:

```
make clean
```

Delete only the Settings module output:

```
make clean-Settings
```

## Notes

- Run steps 4 to 6 in the same shell session. `lunch`, `mm`, and `mmm` exist only after `. build/envsetup.sh`.
- `make clean` deletes the whole `out/` directory. The next build starts from zero.
