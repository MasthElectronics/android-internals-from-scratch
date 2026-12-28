# Episode 17: The Input Subsystem, from touch to onClick()

This folder has everything you need to repeat the commands from the episode.

## 1. Get the demo app

Two ways. Pick one.

**A. Install the ready-made APK** (fastest)
1. Download `InputDemo.apk` from the Releases page of this repository (release `ep17`).
2. Install it on the Pi:
   ```
   adb install InputDemo.apk
   adb shell am start -n com.series.inputdemo/.MainActivity
   ```

**B. Build it yourself in the AOSP tree**
1. Copy the `InputDemo` folder from this episode into your AOSP tree:
   ```
   cp -r InputDemo ~/aosp-android14/packages/apps/InputDemo
   ```
2. Build it:
   ```
   cd ~/aosp-android14
   source build/envsetup.sh
   lunch aosp_rpi4-ap2a-userdebug
   m InputDemo
   ```
3. The APK is created at:
   ```
   out/target/product/rpi4/system/app/InputDemo/InputDemo.apk
   ```
4. Install it:
   ```
   adb install out/target/product/rpi4/system/app/InputDemo/InputDemo.apk
   adb shell am start -n com.series.inputdemo/.MainActivity
   ```

The app has three things to test: a **Click me** button (logs each event and the `onClick` stack), a **Freeze main thread 8 s** button (used to cause an ANR), and a label.

## 2. Find your input devices

```
adb shell getevent -p | grep -E "add device|name:"
```

Note the event file of your **mouse** (for example `/dev/input/event3`) and of your **keyboard** (the one named just "...Keyboard", not "Control").

## 3. Watch the raw events from the kernel

Terminal 1:
```
adb shell getevent -lt /dev/input/event3
```
It prints nothing until you move or click the mouse. Each line is a kernel event: `EV_KEY`, `EV_REL`, `EV_SYN`, and so on.

## 4. Watch what the app receives

Terminal 2:
```
adb logcat -c
adb logcat -s InputDemo | grep -v onUserInteraction
```
Click "Click me" once. You get about six `InputDemo` lines (hover exit, touch down, button press, button release, touch up, hover enter) followed by `onClick`. The `delta=` value is the milliseconds from the kernel timestamp to the app.

## 5. Other useful commands

```
adb shell pidof system_server                       # the system_server process id
adb shell dumpsys input | grep -A3 -E "^  FocusedApplications:|^  FocusedWindows:"
adb shell input keyevent KEYCODE_HOME               # injected key (shows deviceId=-1, scanCode=0)
adb shell input tap 500 500                         # injected tap
adb shell ls -l /data/anr                           # ANR reports, after the freeze button
```

## 6. Reset

```
adb uninstall com.series.inputdemo
```

Note: the `deviceId` numbers and process ids change on every boot. Read your own numbers and use them in place of the ones shown in the episode.
