# 发布流程

[返回首页](../README.md) · [架构与源码构建](development.md) · [用户安装说明](installation.md)

## 版本号

将根目录 [VERSION](../VERSION) 和 [desktop/pom.xml](../desktop/pom.xml) 的 `<revision>` 同步改为 `X.Y.Z`。标签版本需要与 `VERSION` 匹配。

Android 的 `versionName` 来自项目版本。拆分包的 `versionCode` 计算为 `(主版本 × 10000 + 次版本 × 100 + 修订号) × 10 + ABI 序号`。ABI 序号依次为 universal 0、armeabi-v7a 1、arm64-v8a 2、x86 3、x86_64 4。

## Android 签名

| 用途 | 变量 |
| --- | --- |
| 本机 Gradle | `NFD_KEYSTORE_FILE`、`NFD_KEYSTORE_PASSWORD`、`NFD_KEY_ALIAS`、`NFD_KEY_PASSWORD`，可选 `NFD_KEYSTORE_TYPE`（PKCS12 或 JKS） |
| GitHub Actions Secrets | `NFD_KEYSTORE_BASE64`（密钥库文件的 Base64）、`NFD_KEYSTORE_PASSWORD`、`NFD_KEY_ALIAS`、`NFD_KEY_PASSWORD` |

标签构建默认要求发布密钥。CI 校验 APK 签名，发布任务也会拒绝混用正式签名和调试签名的资产。无法使用仓库 Secrets 的普通 CI 构建可用调试签名。从调试版升级到正式签名包的操作见[安装与升级](installation.md#android-签名与覆盖安装)。

## CI 与产物

| 入口 | 产物 |
| --- | --- |
| [build](../.github/workflows/build.yml) 的 PR 或主分支构建 | Termux 版 `android-apks`、`termux-daemon` 和各平台的 `desktop-*` |
| [Embedded Android runtime](../.github/workflows/embedded-android.yml) 的相关 PR 或手动构建 | `embedded-android-arm64-v8a`、`embedded-android-x86_64`、`embedded-android-source` |
| 匹配版本的标签构建 | 合并上述发布产物，生成 `SHA256SUMS.txt`，上传 GitHub Release |

仅改动 `docs/`、`doc/` 或 Markdown、MDX、reStructuredText、AsciiDoc 文档时，PR 和主分支 push 会跳过应用构建。同一次提交含有应触发构建的文件时照常运行。标签发布和手动构建始终可用。

桌面构建默认随包保留中英文 Java 区域格式。需要完整的多语言区域格式时，用 `desktop/scripts/package.sh --full-locales` 打包。

先推送 `vX.Y.Z-rc.1` 验证构建并检查预发布草稿。验证通过后推送 `vX.Y.Z`，CI 通过后发布正式版本。可在 [GitHub Releases](https://github.com/qaiu/nfd-client-parser/releases) 核对附件和校验文件。

需要重跑一个现有标签时，可在 build 的 **Run workflow** 填写 `release_tag`。工作流会比对标签和当前分支的应用源文件。如果该 Release 已存在，发布步骤会覆盖同名附件。
