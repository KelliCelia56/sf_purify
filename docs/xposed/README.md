# Xposed 模块仓库提交材料

这套材料对应已签名的菠萝净化 APK，application ID 为 `io.github.kellicelia56.sfpurify`，版本为 `2.1.0`（versionCode `3`）。通过 Issue 申请新建模块仓库及维护权限。[官方收录说明](https://github.com/Xposed-Modules-Repo/submission#submission)

## 包名验证

新包使用账号 `KelliCelia56` 的个人命名空间 `io.github.kellicelia56`。用该账号登录提交，机器人会核对包名前缀，无需配置 DNS。[机器人包名验证逻辑](https://github.com/Xposed-Modules-Repo/submission/blob/master/src/bot.ts)

## 申请收录

用 `KelliCelia56` 登录，在官网选择「Submission」，填入完整包名和下方正文。跳转到 GitHub 后核对标题并提交 Issue。[官方提交入口](https://modules.lsposed.org/submission/)

**Issue 标题**

```text
[submission] io.github.kellicelia56.sfpurify
```

**Issue 正文**

```text
菠萝净化（SF Purify）是用于菠萝包轻小说的 LSPosed 模块，支持跳过开屏广告，并用用户书架中的书替换顶部的「编辑推荐」。

- 模块包名：io.github.kellicelia56.sfpurify
- 作用域：菠萝包轻小说（com.sfacg）
- 适配宿主：5.2.96（5296）
- 首次收录版本：2.1.0（versionCode 3）
- 许可证：MIT
```

## 配置模块仓库

1. 通过机器人回复或 GitHub 通知接受维护者邀请，目标仓库为 `Xposed-Modules-Repo/io.github.kellicelia56.sfpurify`。
2. 在目标仓库的 GitHub 网页中编辑 About，把 Description 设置为「菠萝净化」，Website 填可公开访问的反馈地址。目前源码仓库是私有的。若之后开放源码仓库并启用 Issues，可用其 Issues 页作为反馈地址。
3. 将 [SUMMARY](repository/SUMMARY)、[README.md](repository/README.md) 和 [images/settings.png](repository/images/settings.png) 放到目标仓库的默认分支，保持相对路径。可同时放入项目的 [LICENSE](../../LICENSE)。按官方要求，目标仓库只需发布材料。
4. 在目标仓库创建 Release，填写下表中的标题和标签，粘贴 [2.1.0 更新日志](release-2.1.0.md)，上传签名 APK。校验文件可随 APK 一起上传。
5. 发布后确认 Release 附件可下载，并检查模块是否出现在模块仓库页面及 LSPosed 的仓库列表。

| Release 字段 | 值 |
| --- | --- |
| 标题 | `2.1.0` |
| 标签 | `3-2.1.0` |
| APK | `SF-Purify-2.1.0.apk` |

APK 和 SHA-256 校验文件都在提交 ZIP 的 `release/` 目录。标签 `3-2.1.0` 取自 APK 的 versionCode 和 versionName。[模块仓库发布规则](https://github.com/Xposed-Modules-Repo/submission#repository-structure)
