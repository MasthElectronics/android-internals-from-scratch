# Episode 3: AOSP Build Environment Setup (Step-by-Step)

This episode checks the machine, installs the build dependencies, the repo tool, and Git, then verifies the toolchain for building Android 14 for Raspberry Pi 4.

**Watch:** [https://youtu.be/H6Ofp7ZOEuI?si=KOTwpQJrQKpqeqj3]

## Requirements

- Ubuntu 22.04.5 LTS (Jammy Jellyfish), or a Ubuntu VM
- 16 GB RAM minimum (32 GB recommended)
- 350 GB free disk space
- 4+ CPU cores (8+ recommended)
- Internet access and sudo rights

## Commands

## 1. Check the machine

Confirm the Ubuntu release, RAM, and free disk space.

```bash
lsb_release -a
free -h
df -h ~
```

## 2. Update the system

Refresh the package list and upgrade installed packages.

```bash
sudo apt update && sudo apt upgrade -y
```

## 3. Install the Android build dependencies

Install the packages required by the Android build system.

```bash
sudo apt install -y git-core gnupg flex bison build-essential zip curl zlib1g-dev gcc-multilib g++-multilib libc6-dev-i386 libncurses5-dev lib32ncurses5-dev x11proto-core-dev libx11-dev lib32z1-dev libgl1-mesa-dev libxml2-utils xsltproc unzip fontconfig python3 python3-pip
```

## 4. Install the raspberry-vanilla packages

Install the extra packages used by the Raspberry Pi build.

```bash
sudo apt-get install -y bc coreutils dosfstools e2fsprogs fdisk kpartx mtools ninja-build pkg-config python3-pip rsync
```

## 5. Install the Python packages for raspberry-vanilla

Install the Python build utilities.

```bash
sudo pip3 install meson mako jinja2 ply pyyaml dataclasses
```

## 6. Check the compilers and build tools

Confirm that the compiler, Python, and Make are installed.

```bash
gcc --version && python3 --version && make --version
```

## 7. Check Java

Print the installed Java and javac versions.

```bash
java -version
javac -version
```

Note: AOSP `android-14.0.0_r67` does not need a system JDK 11. The build uses the JDK 17 prebuilt inside the source tree (`prebuilts/jdk/jdk17`), so the version printed above does not change the build.

## 8. Install the repo tool

Install the repo launcher from Ubuntu packages, then check it.

```bash
sudo apt install repo
repo --version
```

## 9. Configure Git

Set your Git identity. Replace the placeholder values with your own name and email.

```bash
git config --global user.name "Your Name"
git config --global user.email "your@email.com"
```

## 10. Verify the complete setup

Print the version of every tool and confirm the Git identity.

```bash
git --version && java -version && javac -version && python3 --version && make --version && gcc --version && repo --version
git config --list | grep user
```

What you should see (tool versions from the script):

```
git version 2.34.1
Python 3.10.12
GNU Make 4.3
gcc 11.4.0
repo launcher version 2.17
```

## Notes

- `repo --version` prints `repo not installed` at the top. This is expected. The full repo client is downloaded by `repo init` in Episode 4.
- The Git identity is stored only on this machine. It does not need to match any online account.
