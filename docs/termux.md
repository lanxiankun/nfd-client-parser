# Android Termux 版

[返回首页](../README.md) · [安装包与签名](installation.md) · [Android 内置解析版](../android/runtime/README.md)

Termux 版在 Termux 的 OpenJDK 上运行解析与下载守护进程，适用于有现成 Termux 环境的用户以及 32 位设备。ARM64、x86_64 设备也可选择自带运行时的内置解析版。

## 首次安装

1. 安装 Termux，优先使用 [F-Droid](https://f-droid.org/packages/com.termux/) 或 [Termux GitHub Releases](https://github.com/termux/termux-app/releases/latest)。渠道不同可能需要先卸载再切换，请先备份 Termux 数据。
2. 安装并打开 NFD 的 Termux 版，在「设置」点「生成安装命令 → 复制并打开 Termux」。要让 App 一键控制守护进程，可先打开「允许 App 一键启动/停止」。
3. 把命令粘贴到 Termux 执行。脚本按需安装 OpenJDK 和 aria2，并在请求存储权限后启动守护进程。回到 NFD 点「重新检测」，显示「已连接」后即可解析。

安装时保持 NFD 的安装服务运行。脚本和守护进程包通过回环地址临时提供，约 15 分钟后或下载完成后关闭。OpenJDK 与 aria2 仍从 Termux 的软件源下载。

「使用国内镜像下载 OpenJDK」会给安装命令添加 `--mirror china`，由 Termux 的中国大陆镜像组选择软件源。Termux APK 的国内入口见 [TUNA F-Droid 镜像说明](https://mirrors.tuna.tsinghua.edu.cn/help/fdroid/)。

需要安装 F-Droid 渠道的 Termux 0.118.3 时，可使用以下镜像。同一渠道后续版本请以 F-Droid 页面为准。 [清华 TUNA](https://mirrors.tuna.tsinghua.edu.cn/fdroid/repo/com.termux_1002.apk) · [南京大学](https://mirrors.nju.edu.cn/fdroid/repo/com.termux_1002.apk) · [CERNET 联合镜像](https://mirrors.cernet.edu.cn/fdroid/repo/com.termux_1002.apk)

## 存储与后台运行

- 授权共享存储后，默认保存到内部存储的 `Download/nfd`；否则使用 Termux 私有目录 `~/.nfd/downloads`。
- 在 NFD「设置 → 下载位置」选择文件夹或手动填路径。守护进程会检查能否写入。自定义目录通常需要先运行 `termux-setup-storage`；受系统保护的应用目录或外置存储可能仍不可写。
- 手机重启或 Termux 进程被结束后，可在 App 一键启动，或在 Termux 执行 `nfd-termux start`。App 一键控制依赖 `--allow-app-control` 和 Termux 的运行命令授权。
- 任务记录用于恢复下载及直链续期，保存在本机。配置为 `~/.nfd/daemon.properties`，网盘凭据为 `~/.nfd/auths.json`。

## 命令参考

| 命令 | 用途 |
| --- | --- |
| `nfd-termux start` / `stop` / `restart` | 启动、停止或重启守护进程 |
| `nfd-termux status` / `version` | 查看状态或版本 |
| `nfd-termux logs [行数]` | 查看守护进程日志，文件位于 `~/.nfd/daemon.log` |
| `nfd-termux token [新令牌]` | 查看或修改 App 连接令牌 |
| `nfd-termux self-test [--online]` | 检查运行时；加 `--online` 也测试实际公开分享 |
| `nfd-termux uninstall` | 卸载守护进程，保留任务记录、配置和下载文件 |

默认监听 `127.0.0.1:17890`。除健康检查的最小信息外，API 需要 `X-NFD-Token`。若主动开放到局域网，请仅在可信网络中使用并妥善保存令牌。

## 手动安装守护进程

从 [GitHub Releases](https://github.com/qaiu/nfd-client-parser/releases/latest) 下载对应版本的守护进程包，在 Termux 中将 `VERSION` 改为文件中的实际版本号后运行。

```bash
VERSION=0.3.6
tar -xzf "nfd-termux-daemon-$VERSION.tar.gz"
bash nfd-termux/bin/install.sh --bundle "nfd-termux-daemon-$VERSION.tar.gz"
nfd-termux token
```

在 NFD「设置」的高级连接配置里填入令牌。国内镜像可在安装脚本参数末尾添加 `--mirror china`。
