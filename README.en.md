# AudioShare (64-bit mod): Stream Windows PC audio to Android phones in real time - use your phone as PC speakers

[![License](https://img.shields.io/badge/license-Apache--2.0-blue.svg)](./LICENSE)

English | [简体中文](./README.md)

**Turn your Android phone into wireless speakers for your Windows PC.** AudioShare captures system audio on Windows via WASAPI loopback and streams it in real time to one or more Android devices over USB (ADB) or Wi-Fi, with per-channel routing (stereo / left / right), multi-device synchronized playback, and remote cloud-music control (NetEase / QQ / Migu). This fork builds the Android APK for 64-bit (arm64-v8a) and adds a "Phone only" toggle that mutes the PC so sound plays only on the phones.

> **Derived work notice**: This repository is a modified version based on [HeHang0/AudioShare](https://github.com/HeHang0/AudioShare) **v1.7.9** and is not the original project. Copyright of the original project belongs to its author HeHang0. This repository is distributed under the original **Apache License 2.0**, retaining the original copyright and license notices (see [LICENSE](./LICENSE)).

## Downloads

Prebuilt binaries are available in [Releases](https://github.com/legercong/AudioShare/releases/tag/v1.8.0-mod):

- **Android** [AudioShare.apk](https://github.com/legercong/AudioShare/releases/download/v1.8.0-mod/AudioShare.apk) (arm64-v8a, Android 5.0+; uninstall the old 32-bit build before installing)
- **Windows** [AudioShare-Windows.zip](https://github.com/legercong/AudioShare/releases/download/v1.8.0-mod/AudioShare-Windows.zip) (no install needed on Win10/11, just run `AudioShare.exe`)

## Changes in this repository (vs. original)

1. **Android built for 64-bit**
   + APK ABI changed from `armeabi-v7a` (32-bit) to `arm64-v8a` (64-bit), running natively on 64-bit systems.
   + The FLAC extension ships an arm64-v8a native library and the rest of the dependencies are pure Java, so functionality is unaffected.
   + Note: a 32-bit build cannot be installed over a 64-bit build; uninstall the old version first.

2. **Windows "Phone only" toggle**
   + A new toggle is added on the volume row, **enabled by default**: when a device is connected the PC speaker is muted and only the phones play; it auto-restores when all devices disconnect.
   + Turning it off keeps the original behavior: PC and phones play together.
   + Muting uses the system endpoint mute, so WASAPI loopback capture is unaffected; with "Follow system" on, you can drag the Windows volume slider or use the keyboard volume keys to control the phone volume.
   + The toggle state is persisted, and PC audio is restored on exit.

3. **Wi-Fi connection reliability (Windows)**
   + Timeouts added to the handshake ack and Stop request, fixing the infinite spinner when connecting fails.
   + Fixed the UDP discovery loop dying silently on exceptions, and the broadcast message length filter that blocked auto-discovery. Phones on the LAN now appear in the device list automatically (stereo by default) - no manual IP/port entry needed.
   + Missing port in an address now defaults to 8088 (audio port) instead of the wrong 80.

4. **Android keep-alive & port settings**
   + The foreground notification is now always on (previously only during playback) to resist OEM background freezing.
   + New in-app Settings: 1-pixel keep-alive toggle (hidden on screen off), accessibility keep-alive, root keep-alive (battery whitelist etc.), and a shortcut to ignore battery optimization.
   + Audio and management ports can be changed in the app (defaults 8088 / 8080); the service restarts automatically to apply.
   + Note: the phone screen shows two addresses - `IP:8088` is the audio port for the Windows app, while `http://IP:8080` is the browser remote-management page.

AudioShare is an application that allows you to transfer real-time sound from your Windows computer to Android devices for playback. It supports multiple Android devices to connect simultaneously and can play different sounds according to different channels. You can connect your device through a USB data cable or Wi Fi network.

## Features

+ Real time transmission: Real time transmission of sound from Windows computers to Android devices with low latency and high sound quality.
+ Multi device support: Supports multiple Android devices to connect simultaneously, and can play different sounds according to different channels.
+ Two connection methods: supports USB data cable and Wi Fi network connection.
+ Remote control: supports remote control of playing cloud music, using the Musiche project, and supports NetEase Cloud, QQ, and Migu music playback.
+ Multi machine interconnection: supports synchronous playback of multiple devices during remote playback, which can be disabled or enabled in the settings interface.

## User Guide

### Windows

1. Download AudioShare.exe, AudioShare.apk, adb.exe, AdbWinApi.dll, AdbWinUsbApi.dll(ignore the last three adb related files if only used for wifi connections or if adb is already installed) from the [Release Page](https://github.com/HeHang0/AudioShare/releases/latest).
2. Open AudioShare.exe application.
3. Choose connection method：
   + USB: Connect the Windows computer and Android device to the same USB cable.
   + Wi-Fi: Ensure that Windows computers and Android devices are connected to the same Wi Fi network.
4. USB Connection: Select the device from the "USB Device" dropdown menu, and then click the "Connect" button.
5. Wi-Fi Connection: Enter the IP address and port number of the Android device (default port number is 8088), and then click the "Connect" button (Windows will automatically detect the available Android devices on the local area network when using WiFi connection).
6. After a successful connection, you can hear the sound of your Windows computer on your Android device.
![image](./images/windows.png)
![image](./images/windows-wifi.png)

### Android Device

1. If possible, you can manually install the app to an Android device (Windows will try to install it when unable to connect).
2. If manually installed, you can open the app to view the remote management address and Windows remote connection address.
3. If you are using a USB connection, please wait for the application to automatically install.
4. If you are using a Wi Fi connection, make sure that your Windows computer and Android device are connected to the same Wi Fi network.
5. After a successful connection, you can hear the sound of your Windows computer on your Android device.
![image](./images/android.png)

## Advanced

### Phicomm R1 atmosphere light

1. Authorize the app to obtain Android root privileges.
2. It takes effect after restarting the app.
3. Multiple devices can synchronize atmosphere lighting effect.

### Remote control for playing cloud music

1. Access the remote management address displayed in the upper left corner of the Android app interface, with a default port of 8080 (Phicomm R1 is 8090).
2. Open the remote management page and select to log in to NetEase Cloud, QQ, or Migu Music accounts in the settings interface to view personal playlists.
3. Detailed introduction can be found in [Musiche project](https://github.com/HeHang0/Musiche).

### Multi interconnection

1. Install the AudioShare app on multiple Android devices.
2. After opening the AudioShare application on all devices, it will automatically discover local area network devices and connect them
3. By default, it will automatically connect and synchronize playback. If you need to disable the multi machine interconnection function, you can turn it off in the settings interface.
![image](./images/remote.png)

### Download

+ [Original releases](https://github.com/HeHang0/AudioShare/releases/latest) (this repository only modifies code; no prebuilt binaries from the original release page are provided)

## License & Credits

+ This project is distributed under the original [Apache License 2.0](./LICENSE).
+ Thanks to [HeHang0](https://github.com/HeHang0) for the original AudioShare and [Musiche](https://github.com/HeHang0/Musiche) projects.
