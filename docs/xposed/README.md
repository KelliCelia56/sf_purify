# Xposed 模块仓库提交材料

这套材料对应已签名的菠萝净化 APK，application ID 为 `com.edeit.sfrec`，版本为 `2.0.0`（versionCode `2`）。采用新建模块仓库的提交流程，按官方说明通过 Issue 申请维护权限。[官方收录说明](https://github.com/Xposed-Modules-Repo/submission#submission)

## 包名验证

沿用 `com.edeit.sfrec` 时，提交账号需通过 `edeit.com` 根域的 DNS 验证。若你控制该域名，请配置以下 TXT 记录后再提交。

| DNS 字段 | 值 |
| --- | --- |
| 类型 | `TXT` |
| 名称 | `@`（`edeit.com` 根域） |
| 内容 | `lsposed-modules-repo-verification=KelliCelia56` |

截至 2026 年 12 月 11 日，Google 和 Cloudflare 的公共 DNS 均未返回该验证记录。提交机器人在验证失败时会关闭 Issue。[机器人验证逻辑](https://github.com/Xposed-Modules-Repo/submission/blob/master/src/bot.ts) · [Issue 处理逻辑](https://github.com/Xposed-Modules-Repo/submission/blob/master/src/index.ts)

若无法控制该域名，可采用 GitHub 命名空间 `io.github.kellicelia56.sfpurify`。这条路径需要重新构建并签名，新 application ID 会被 Android 识别为另一款应用，旧包的安装、设置及 LSPosed 作用域需要分别处理。现有 APK 对应根域验证这条路径。

## 申请收录

验证通过后，用 `KelliCelia56` 登录并创建 Issue。正文可直接使用下列文字。[官方提交入口](https://modules.lsposed.org/submission/)

**Issue 标题**

```text
[submission] com.edeit.sfrec
```

**Issue 正文**

```text
菠萝净化（SF Purify）是用于菠萝包轻小说的 LSPosed 模块，支持跳过开屏广告，并用用户书架中的书替换顶部的「编辑推荐」。

- 模块包名：com.edeit.sfrec
- 作用域：菠萝包轻小说（com.sfacg）
- 适配宿主：5.2.96（5296）
- 首次收录版本：2.0.0（versionCode 2）
- 许可证：MIT
```

## 配置模块仓库

1. 通过机器人回复或 GitHub 通知接受维护者邀请，目标仓库为 `Xposed-Modules-Repo/com.edeit.sfrec`。
2. 在目标仓库的 GitHub 网页中编辑 About，把 Description 设置为「菠萝净化」，Website 填可公开访问的反馈地址。目前源码仓库是私有的。若之后开放源码仓库并启用 Issues，可用其 Issues 页作为反馈地址。
3. 将 [SUMMARY](repository/SUMMARY)、[README.md](repository/README.md) 和 [images/settings.png](repository/images/settings.png) 放到目标仓库的默认分支，保持相对路径。可同时放入项目的 [LICENSE](../../LICENSE)。按官方要求，目标仓库只需发布材料。
4. 在目标仓库创建 Release，填写下表中的标题和标签，粘贴 [2.0.0 更新日志](release-2.0.0.md)，上传签名 APK。校验文件可随 APK 一起上传。
5. 发布后确认 Release 附件可下载，并检查模块是否出现在模块仓库页面及 LSPosed 的仓库列表。

| Release 字段 | 值 |
| --- | --- |
| 标题 | `2.0.0` |
| 标签 | `2-2.0.0` |
| APK | `SF-Purify-2.0.0.apk` |
| SHA-256 | `a33f951e71051a59d40063009dd38f500f97529f66749f5bb7c7b6e0f14329d8` |

APK 可从 [源码仓库的 v2.0.0 Release](https://github.com/KelliCelia56/sf_purify/releases/tag/v2.0.0) 取用，当前需要仓库访问权限。模块仓库中的 `2-2.0.0` 标签取自 APK 的 versionCode 和 versionName。[模块仓库发布规则](https://github.com/Xposed-Modules-Repo/submission#repository-structure)
