# Android Internals from Scratch

Companion code and commands for the YouTube series **Android Internals from Scratch**.
We build and explore Android from source on a Raspberry Pi 4 (Android 14, AOSP `android-14.0.0_r67`).

Each episode has its own folder under [episodes/](episodes/) with:
- the commands used in the episode, with what the output means
- the source code of any demo app used in the episode
- build and install steps

## Episodes

| Episode | Topic | Folder |
|---|---|---|
| 1 | What is Android Really? | [episode-01-what-is-android](episodes/episode-01-what-is-android/) |
| 2 | AOSP Architecture Explained with Source Code | [episode-02-aosp-architecture](episodes/episode-02-aosp-architecture/) |
| 3 | AOSP Build Environment Setup | [episode-03-build-environment-setup](episodes/episode-03-build-environment-setup/) |
| 4 | Downloading AOSP Source Code (repo init & repo sync) | [episode-04-repo-init-repo-sync](episodes/episode-04-repo-init-repo-sync/) |
| 5 | Understanding the AOSP Source Tree | [episode-05-aosp-source-tree](episodes/episode-05-aosp-source-tree/) |
| 6 | Android Build System: Soong, Ninja & Blueprint | [episode-06-build-system](episodes/episode-06-build-system/) |
| 7 | Building the Android Image | [episode-07-building-android-image](episodes/episode-07-building-android-image/) |
| 8 | Flashing Android to Raspberry Pi 4 | [episode-08-flashing-raspberry-pi](episodes/episode-08-flashing-raspberry-pi/) |
| 9 | Android Boot Sequence Explained | [episode-09-boot-sequence](episodes/episode-09-boot-sequence/) |
| 10 | The Android Init Process: PID 1 Unveiled | [episode-10-init-process](episodes/episode-10-init-process/) |
| 11 | Zygote: The App Incubator | [episode-11-zygote](episodes/episode-11-zygote/) |
| 12 | SystemServer: The Heart of Android | [episode-12-systemserver](episodes/episode-12-systemserver/) |
| 13 | Framework Services: ActivityManagerService | [episode-13-activity-manager-service](episodes/episode-13-activity-manager-service/) |
| 14 | PackageManagerService: The App Registry | [episode-14-package-manager-service](episodes/episode-14-package-manager-service/) |
| 15 | WindowManagerService: The Window Authority | [episode-15-window-manager-service](episodes/episode-15-window-manager-service/) |
| 16 | PowerManagerService: Wakefulness, Wake Locks & Doze | [episode-16-power-manager-service](episodes/episode-16-power-manager-service/) |
| 17 | The Input Subsystem: from touch to onClick() | [episode-17-input-subsystem](episodes/episode-17-input-subsystem/) |

## Requirements

- Ubuntu with the AOSP tree for `android-14.0.0_r67`
- Raspberry Pi 4 running an image built from [raspberry-vanilla/android_local_manifest (android-14.0)](https://github.com/raspberry-vanilla/android_local_manifest/tree/android-14.0)
- Android platform tools (`adb`) on your PATH, with USB debugging enabled on the Pi

## Licence

Code in this repository is provided as-is for learning. AOSP code is covered by its own licences.
