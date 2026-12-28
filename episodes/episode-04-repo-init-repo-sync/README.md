# Episode 4: Downloading AOSP Source Code (repo init & repo sync)

This episode creates the source directory, runs `repo init` with the Android 14 manifest, adds the raspberry-vanilla local manifest, and syncs the full source tree.

**Watch:** [https://youtu.be/ESgE3bNhix4?si=3QN3AvCk76y19dwq]

## Requirements

- Ubuntu 22.04.5 LTS (Jammy Jellyfish)
- About 350 GB free disk space (source about 250 GB)
- Stable internet connection
- Repo tool and Git identity set up (Episode 3)

## Commands

## 1. Create the AOSP directory

Create the source directory, move into it, and check the free disk space.

```bash
mkdir -p ~/aosp-android14
cd ~/aosp-android14
df -h ~
```

## 2. Initialize repo with the Android 14 manifest

Run `repo init` with the AOSP manifest and the Android 14 release tag, then inspect the workspace.

```bash
repo init -u https://android.googlesource.com/platform/manifest -b android-14.0.0_r67
ls -la
ls .repo/
head -30 .repo/manifest.xml
```

## 3. Add the raspberry-vanilla local manifest

Download the Raspberry Pi local manifest into `.repo/local_manifests/` and print it.

```bash
curl -o .repo/local_manifests/manifest_brcm_rpi.xml -L \
https://raw.githubusercontent.com/raspberry-vanilla/android_local_manifest/android-14.0/manifest_brcm_rpi.xml \
--create-dirs
cat .repo/local_manifests/manifest_brcm_rpi.xml
```

## 4. Sync the source code

Download all repositories listed in both manifests. This takes several hours. If it is interrupted, run the same command again to resume.

```bash
repo sync
```

## 5. Explore the synced source tree

List the top-level directories and the key areas of the tree.

```bash
ls ~/aosp-android14/
ls ~/aosp-android14/frameworks/base/services/core/java/com/android/server/ | head -10
ls ~/aosp-android14/device/
ls ~/aosp-android14/device/brcm/
ls ~/aosp-android14/kernel/
```

## 6. Verify the sync

Count the synced projects, list the Raspberry Pi projects, and check the total size.

```bash
repo list | wc -l
repo list | grep "rpi"
du -sh ~/aosp-android14/
```

What you should see (from the script):

- `repo list | wc -l` prints 800 or more.
- `du -sh` reports about 250 GB.

## Notes

- Run `repo sync` again if the connection drops or the terminal closes. Repo resumes from where it stopped.
- Keep the machine awake and the terminal open during the sync.
- Total space needed: about 350 GB free on the drive that holds your home directory.
