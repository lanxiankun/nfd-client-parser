# 架构与源码构建

[返回首页](../README.md) · [发布流程](release.md) · [安装与升级](installation.md)

## 模块分工

```mermaid
flowchart LR
    Desktop["桌面 JavaFX"] --> Shared["shared/ 解析会话"]
    Android["Android Compose"] --> Local["内置版 · 本机守护进程"]
    Android --> Termux["Termux 版 · 回环 HTTP"]
    Local --> Shared
    Termux --> Shared
    Shared --> Parser["cn.qaiu:parser"]
    Desktop --> Core["core/ 下载任务"]
    Local --> Core
    Termux --> Core
```

- [shared/](../shared/) 负责分享识别、目录分页、直链解析和解析运行时自检。
- [core/](../core/) 提供下载队列、HTTP Range 分段、暂停续传、任务持久化和过期直链刷新。Android 守护进程可按条件使用独立的 aria2c 下载，其余任务使用 Java 下载路径。
- [desktop/](../desktop/) 是 Maven + JavaFX 桌面端，通过 jpackage 生成带 Java 运行时的包。
- [android/](../android/) 包含 Compose 界面和 Gradle 构建；`:daemon` 模块编译 [termux/](../termux/) 与共享解析代码。

## 构建桌面端

需要 JDK 17+ 和 Maven 3.8+。打包需使用自带 `jpackage` 的 JDK，CI 使用 Temurin 21。

```bash
cd desktop
mvn test
mvn javafx:run
./scripts/package.sh
```

产物写入 `desktop/target/dist/`。Windows 在 Git Bash 执行。MSI 需要 WiX 3，Linux DEB 需要 `dpkg-deb` 和 `fakeroot`。`mvn package` 还会生成 `desktop/target/nfd-desktop/`，可用系统 Java 17+ 运行其中的启动脚本。

## 构建 Android 端

Termux 版需要 JDK 17+ 和 Android SDK 35。设置 `ANDROID_HOME`，或者在 `android/local.properties` 中写入 `sdk.dir`。

```bash
cd android
./gradlew :core:test :daemon:test :app:testDebugUnitTest
./gradlew :app:assembleRelease :daemon:daemonDist
```

APK 在 `android/app/build/outputs/apk/release/`，守护进程压缩包在 `android/daemon/build/dist/`。内置版还需在 Linux 上为指定架构构建 JRE 和 aria2c。 [内置运行时构建与验证](../android/runtime/README.md#构建)

解析器版本分别配置在 [desktop/pom.xml](../desktop/pom.xml) 的 `parser.version` 和 [Android 版本目录](../android/gradle/libs.versions.toml) 的 `parser`。升级解析器时同步更新两处，CI 会检查版本一致并运行测试。

## 应用图标

桌面端窗口与安装包图标（`.ico`、`.icns`、`.png`）、侧边栏 Logo 和 Android 启动图标都由 [docs/assets/nfd-client-logo.png](assets/nfd-client-logo.png) 中的小紫云图形生成。更换原图后运行一次并提交生成的文件：

```bash
python3 desktop/scripts/generate-icons.py   # 需要 Pillow
```

目录列表的文件类型由 `core` 模块的 `FileKind` 按扩展名判断，桌面端和 Android 端共用；两端图标使用同一组路径与颜色（`FileIcons.java`、`FileTypeIcon.kt`）。

## 验证

| 目标 | 主要验证 |
| --- | --- |
| 桌面 | 下载、解析单测，打包前后运行 `--self-test` |
| Android 内置版 | ARM64 和 x86_64 构建、体积、ELF 对齐及签名检查；x86_64 模拟器验证应用启动、打包内的解析器、aria2c 和 JVM 崩溃恢复 |
| Android Termux 版 | APK 和守护进程打包；Termux 容器验证 OpenJDK、安装脚本、解析自检与 API |
| 真实分享链接 | 在线验证依赖公开样本与网络条件，覆盖范围见[解析回归](../android/runtime/README.md#解析回归) |

Termux 存储与 `RUN_COMMAND` 授权、网页登录等交互仍需在实际设备验证。 [CI 与产物](release.md#ci-与产物)
