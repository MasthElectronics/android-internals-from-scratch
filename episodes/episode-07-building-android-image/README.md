# Episode 7: Building Android Image – The Full Build

This episode runs the full AOSP build for the Raspberry Pi 4 and inspects the output. You will be able to build `boot.img`, `system.img`, and `vendor.img` from source and find the output images.

**Watch:** [https://youtu.be/I87lYnHsGn8?si=Yb4riP-bLXxFkldK]

## Requirements

- Ubuntu host with the AOSP Android 14 tree synced to `~/aosp-android14` (Episode 4).
- Plan for 5 to 6 hours of compilation on the reference machine.

## Commands

## 1. Check the out/ directory (optional clean start)

```
cd ~/aosp-android14
ls ~/aosp-android14/out/ 2>/dev/null && echo "out/ exists" || echo "out/ is clean"
make clean
```

`make clean` is only needed if you want a full rebuild from zero. It deletes all of `out/`.

## 2. Load the environment and select the target

```
cd ~/aosp-android14
. build/envsetup.sh
type lunch
lunch aosp_rpi4-ap2a-userdebug
```

What you should see: `type lunch` prints `lunch is a function`.

## 3. Build the three images

```
make bootimage systemimage vendorimage -j$(nproc)
```

## 4. Inspect the output images

```
ls -lh ~/aosp-android14/out/target/product/rpi4/*.img
file ~/aosp-android14/out/target/product/rpi4/RaspberryVanillaAOSP14-20260418-rpi4.img
ls ~/aosp-android14/out/target/product/rpi4/system/
ls ~/aosp-android14/out/target/product/rpi4/vendor/
```

## Notes

- Run steps 2 and 3 in the same shell session. `lunch` and `make` need the environment from `. build/envsetup.sh`.
- The image build takes 5 to 6 hours on the reference machine.
- The `RaspberryVanillaAOSP14-20260418-rpi4.img` name is the one used in the episode. Your file name can differ.
