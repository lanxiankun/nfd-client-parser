# 网盘支持与登录

[返回首页](../README.md) · [使用与排障](usage.md)

客户端使用与 netdisk-fast-download 相同的 [`cn.qaiu:parser`](https://central.sonatype.com/artifact/cn.qaiu/parser) 解析器。类型标识来自 parser 的 `PanDomainTemplate`。实际结果取决于分享有效期、账号权限和服务商策略。

## 分享类型

| 分类 | 网盘与类型标识 |
| --- | --- |
| 常用网盘 | 蓝奏云 `lz`、蓝奏云优享 `iz`、小飞机 `fj`、123 网盘 `ye`、夸克 `qk`、UC `uc`、城通 `ct` / `ctd` |
| 云盘与文件分享 | 移动云空间 `ec`、亿方云 `fc`、文叔叔 `ws`、联想乐云 `le`、永硕 E 盘 `ys`、飞书云盘 `fs`、WPS 云文档 `pwps`、奶牛快传 `cow`、Cloudreve `ce` |
| QQ 文件分享 | 邮箱云盘 `qqw`、邮箱中转站 `qq`、QQ 闪传 `qqsc` |
| 国际网盘 | OneDrive `pod`、Google Drive `pgd`、iCloud `pic`、Dropbox `pdb` |
| 音乐分享 | 网易云音乐 `mnes` / `mne`、QQ 音乐 `mqqs` / `mqq`、酷狗 `mkgs` / `mkgs2` / `mkg`、酷我 `mkws`。这些旧实现仍在 parser 中，上游已停止维护。 |

可道云（`kd`）和咪咕音乐（`mmgs`）是占位实现。115 网盘（`p115`）和微雨云（`pvyy`）已被上游标记为失效或不再推荐。百度、迅雷、天翼、移动云盘和联通云盘的相关能力属于上游专业版。 [上游项目](https://github.com/qaiu/netdisk-fast-download)

## 登录与凭据

在「设置 → 网盘账号」配置。桌面端和 Android 连接本机引擎时，夸克、UC 和 123 网盘可点「网页登录」，在官网完成验证后点「保存登录」。也可以手动填写。

| 网盘 | 手动填写 |
| --- | --- |
| 夸克、UC | Cookie |
| 123 网盘 | Token（可带 `Bearer`）或账号与密码 |
| 蓝奏云优享、小飞机 | 账号与密码 |
| 城通 | `refresh_token`，可选 access token |

凭据保存在本机用户数据目录或 Android 私有目录的 `auths.json`，由系统文件权限保护。界面只显示填写状态。留空保存会保留已有的秘密字段；如需删除，使用「清除」。
