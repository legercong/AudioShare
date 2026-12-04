# AudioShare（64 位修改版）：Windows 电脑声音实时同步到安卓手机，手机当电脑音箱

[![License](https://img.shields.io/badge/license-Apache--2.0-blue.svg)](./LICENSE)

[English](./README.en.md) | 简体中文

**把安卓手机变成 Windows 电脑的无线音箱**：AudioShare 在电脑端通过 WASAPI loopback 实时采集系统声音，经 USB 数据线（ADB）或 Wi-Fi 推流到一台或多台安卓设备播放，支持按声道（立体声/左/右）分流、多设备同步播放和云端音乐远程控制（网易云/QQ/咪咕）。本修改版将 Android APK 编译为 64 位（arm64-v8a），并新增"手机单独发声"开关——连接后自动静音电脑，声音只在手机播放。

常见搜索场景：手机当电脑音箱、电脑声音同步到手机、Windows 音频无线传输到 Android、电脑音乐手机上播放、手机做电脑外放/音响、低延迟音频推流。

> **派生声明**：本仓库基于 [HeHang0/AudioShare](https://github.com/HeHang0/AudioShare) **v1.7.9** 修改而来，非原始项目。原始项目的著作权归作者 HeHang0 所有，本仓库遵循其 **Apache License 2.0** 开源协议分发，并保留原版权与许可声明（见 [LICENSE](./LICENSE)）。

## 下载

编译好的成品见 [Releases](https://github.com/legercong/AudioShare/releases/tag/v1.8.0-mod)：

- **手机版** [AudioShare.apk](https://github.com/legercong/AudioShare/releases/download/v1.8.0-mod/AudioShare.apk)（arm64-v8a，Android 5.0+；从旧 32 位版升级需先卸载）
- **电脑端** [AudioShare-Windows.zip](https://github.com/legercong/AudioShare/releases/download/v1.8.0-mod/AudioShare-Windows.zip)（Win10/11 免安装，解压后双击 `AudioShare.exe`）

## 本仓库相对原版的修改

1. **Android 端改为 64 位编译**
   + APK 的 ABI 由 `armeabi-v7a`（32 位）改为 `arm64-v8a`（64 位），可在 64 位系统上原生运行。
   + FLAC 解码扩展自带 arm64-v8a 原生库，其余依赖均为纯 Java，功能不受影响。
   + 注意：32 位旧版 APK 无法直接覆盖安装 64 位版本，需先卸载旧版。

2. **Windows 端新增"手机单独发声"开关**
   + 主界面音量行新增开关，**默认开启**：连接设备后自动静音电脑扬声器，仅手机发声；全部断开后自动恢复电脑发声。
   + 关闭开关则与原版行为一致：电脑与手机同时发声。
   + 静音采用系统端点静音（Mute）实现，WASAPI loopback 采集不受影响；开启"跟随系统"时，可直接拖动 Windows 音量条或使用键盘音量键同步调节手机音量。
   + 开关状态持久化保存，退出程序时自动恢复电脑发声。

3. **无线连接可靠性修复（Windows 端）**
   + Wi-Fi 握手应答与 Stop 请求均增加超时，修复连接失败时按钮无限转圈的问题。
   + 修复 UDP 自动发现监听循环因异常静默终止的 bug，修复广播消息长度过滤导致设备无法自动发现的问题；局域网内的手机现在会自动出现在设备列表（默认立体声），无需手动输入 IP 和端口。
   + 未填端口时默认使用 8088（音频端口），而非错误的 80。

4. **安卓端后台保活与端口设置**
   + 前台通知常驻显示（不再仅在播放时开启），抵抗系统后台冻结/查杀。
   + 新增"设置"入口：1 像素保活开关（息屏自动隐藏）、无障碍保活、Root 保活（自动加入省电白名单等）、忽略电池优化入口。
   + 音频端口与管理端口可在 app 内修改（默认 8088 / 8080），保存后自动重启服务生效。
   + 说明：手机界面显示两个地址——`IP:8088` 是 Windows 端连接用的音频端口；`http://IP:8080` 是浏览器打开的远程管理页面，两者用途不同。

## 功能特色（原版）

+ 实时传输: 将 Windows 电脑的声音实时传输到安卓设备，延迟低，音质高。
+ 多设备支持: 支持多台安卓设备同时连接，可根据不同声道播放不同的声音。
+ 两种连接方式: 支持 USB 数据线和 Wi-Fi 网络连接。
+ 远程控制: 支持远程控制播放云端音乐，使用 Musiche 项目，支持网易云、QQ、咪咕音乐播放。
+ 多机互联: 支持远程播放时多设备同步播放，可在设置界面禁用或开启。

## 使用教程

### Windows 端

1. 下载 AudioShare.exe、AudioShare.apk、adb.exe、AdbWinApi.dll、AdbWinUsbApi.dll（如果仅用于wifi连接或已经安装adb可忽略后面三个adb相关文件；本仓库未提供预编译产物，可自行构建，见下文"构建"）。
2. 打开 AudioShare.exe 软件。
3. 选择连接方式：
   + USB 连接: 将 Windows 电脑和安卓设备连接到同一根 USB 数据线。
   + Wi-Fi 连接: 确保 Windows 电脑和安卓设备连接到同一个 Wi-Fi 网络。
4. USB 连接: 选择 "USB 设备" 下拉菜单中的设备，然后点击 "连接" 按钮。
5. Wi-Fi 连接: 输入安卓设备的 IP 地址和端口号 (默认端口号为 8088)，然后点击 "连接" 按钮（使用WiFi连接时Windows端会自动检测当前局域网可用的Android设备）。
6. 连接成功后，您就可以在安卓设备上听到 Windows 电脑的声音了。
7. 如需电脑与手机同时发声，请在主界面关闭"手机单独发声"开关（本仓库新增，默认开启）。

![image](./images/windows.png)
![image](./images/windows-wifi.png)

### Android 端

1. 有条件可手动安装app至Android设备（无法连接时Windows端会尝试安装）。
2. 如果手动安装可打开app查看远程管理地址及Windows远程连接地址。
3. 如果您使用的是 USB 连接，请等待应用自动安装。
4. 如果您使用的是 Wi-Fi 连接，请确保您的 Windows 电脑和安卓设备连接到同一个 Wi-Fi 网络。
5. 连接成功后，您就可以在安卓设备上听到 Windows 电脑的声音了。

![image](./images/android.png)

## 高级功能

### 斐讯R1氛围灯

1. 授权app获取Android root权限。
2. 重启app后生效。
3. 可多设备同步氛围灯效果。

### 远程控制播放云端音乐

1. 访问Android app界面左上角上显示的远程管理地址，默认端口为8080（斐讯R1为8090）。
2. 打开远程管理页面可在设置界面选择登录网易云、QQ、咪咕音乐账号来查看个人歌单。
3. 详细介绍可见[Musiche项目](https://github.com/HeHang0/Musiche)。

### 多机互联

1. 在多个安卓设备上安装 AudioShare 应用。
2. 在所有设备上打开 AudioShare 应用后会自动发现局域网设备并连接
3. 默认会自动连接并同步播放，如需禁用多机互联功能可在设置界面关闭。

![image](./images/remote.png)

## 构建

+ **Android（64 位 APK）**：需要 JDK 17 与 Android SDK（platform 34），在 `android/` 目录执行 `./gradlew assembleRelease`，产物位于 `android/app/build/outputs/apk/release/app-release.apk`。
+ **Windows**：需要 .NET SDK，在 `windows/` 目录执行 `dotnet build -c Release -f net462`（net462 目标免安装运行时，Win10/11 可直接运行）。

## 原版项目

+ 原始仓库: [HeHang0/AudioShare](https://github.com/HeHang0/AudioShare)
+ 原版发布页: [Releases](https://github.com/HeHang0/AudioShare/releases)（本仓库仅修改代码，未提供原版发布页的预编译下载）

## 许可与致谢

+ 本项目遵循原始项目的 [Apache License 2.0](./LICENSE)。
+ 感谢原作者 [HeHang0](https://github.com/HeHang0) 开源 AudioShare 与 [Musiche](https://github.com/HeHang0/Musiche) 项目。
