# Episode 8: Flashing Android to Raspberry Pi 4

This episode flashes the image from Episode 7 to a microSD card with Balena Etcher, boots the Raspberry Pi 4, and checks the running Android 14 system over ADB. You will be able to confirm the device product, Android version, and kernel architecture.

**Watch:** [https://youtu.be/tHGTKp4LnzI?si=u_6yQEcLf2uyVfqE]

## Requirements

- Raspberry Pi 4 (2 GB RAM minimum).
- microSD card, 32 GB minimum. The episode uses 64 GB. A 16 GB card fails in Balena Etcher.
- microSD card reader (USB 3.0 recommended).
- Micro-HDMI to HDMI adapter and a display cable to the monitor.
- USB-C cable from the Pi to the Ubuntu laptop (power and ADB).
- USB mouse (no touchscreen).
- Balena Etcher from https://etcher.balena.io/.
- The built image `RaspberryVanillaAOSP14-20260418-rpi4.img` from Episode 7.
- `adb` on the Ubuntu host.

## Commands

## 1. Flash the image with Balena Etcher

Etcher is a GUI tool, so no terminal command is used. Select this image file in "Flash from file":

```
~/aosp-android14/out/target/product/rpi4/RaspberryVanillaAOSP14-20260418-rpi4.img
```

Then select the SD card as the target and click "Flash!". Etcher verifies the write after it finishes.

## 2. Connect the Pi and check ADB

Disconnect the USB-C power supply and connect the same cable to the laptop. Then run:

```
adb devices
```

## 3. Read the device properties

```
adb shell getprop ro.product.name
adb shell getprop ro.build.version.release
adb shell uname -a
```

What you should see: `aosp_rpi4`, then `14`, then a `uname` line with `aarch64`.

## Notes

- Use micro-HDMI port 0, the port closest to the USB-C connector. Port 1 gives no display on this build.
- The USB-C port is both the power input and the ADB connection.
