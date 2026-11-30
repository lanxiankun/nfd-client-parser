# 安装与升级

[返回首页](../README.md) · [最新正式版](https://github.com/qaiu/nfd-client-parser/releases/latest) · [使用与排障](usage.md)

## 选择安装包

| 平台或用途 | 文件名 |
| --- | --- |
| Android 内置解析版，ARM64 手机 | `nfd-android-embedded-<版本>-arm64-v8a.apk` |
| Android 内置解析版，x86_64 设备或模拟器 | `nfd-android-embedded-<版本>-x86_64.apk` |
| Android Termux 版 | `nfd-android-<版本>-<ABI>.apk`。ABI 可选 arm64-v8a、armeabi-v7a、x86_64、x86；不确定时可选 universal。 |
| Windows x64 | `NFDClient-<版本>-windows-x64.msi` 或 `.zip` |
| macOS Apple Silicon / Intel | `NFDClient-<版本>-macos-arm64.dmg` 或 `-macos-x64.dmg`，也有 ZIP 包。 |
| Linux x64 / arm64 | `NFDClient-<版本>-linux-x64.deb` 或 `-linux-arm64.deb`，也有 tar.gz 包。 |
| Termux 守护进程 | `nfd-termux-daemon-<版本>.tar.gz`。单独下载用于手动安装。 |
| 内置运行时对应源码 | `nfd-android-runtime-source.tar` |
| 校验文件 | `SHA256SUMS.txt` |

内置解析版适用于 Android 8.0 及以上的 ARM64、x86_64 设备，打开应用会自动启动引擎。首次使用 Termux 版时，请完成[守护进程安装](termux.md)。iOS 目前处于规划阶段。

## Android 签名与覆盖安装

从 v0.3.6 起，正式发布的 Android APK 使用发布签名。从 v0.3.5 或更早的调试签名包升级时，请先保存下载文件及应用数据，然后卸载旧包再安装。其他调试构建之间也可能因签名不同而无法覆盖。

内置版和 Termux 版使用同一个 Android 应用 ID。切换版本时，新旧 APK 的签名必须一致，各自的守护进程数据留在原来的存储位置。

## 桌面端首次打开

桌面安装包自带 Java 运行时。

- **Windows** 使用 MSI 安装，或解压 ZIP 后运行 `NFDClient.exe`。Windows 11 on Arm 使用 x64 包，由系统仿真运行。遇到 SmartScreen 提示时，可在核对来源和校验值后点「更多信息 → 仍要运行」。
- **macOS** 将应用拖入「应用程序」。当前包未签名及公证。确认来源和校验值后，可在系统「隐私与安全性」里允许打开。
- **Linux** 用 `sudo apt install ./NFDClient-<版本>-linux-x64.deb` 安装对应架构的 DEB 包，或解压 tar.gz 后运行 `NFDClient/bin/NFDClient`。DEB 在 Ubuntu 22.04 上构建，适用于 Ubuntu 22.04+ / Debian 12+。

## 校验与测试构建

从同一个 Release 下载包和 `SHA256SUMS.txt`。把本地文件的 SHA-256 与清单中对应文件名的一行比较。

```bash
sha256sum 文件名       # Linux
shasum -a 256 文件名   # macOS
```

```powershell
Get-FileHash -Algorithm SHA256 文件名
```

PR 和主分支的临时构建在 Actions 的 Artifacts 中下载，需要登录 GitHub。签名方式和构建范围见[发布流程](release.md#ci-与产物)。
