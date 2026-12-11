# 菠萝净化 · SF Purify

菠萝包轻小说的 LSPosed 模块。跳过已适配的开屏广告，把书架顶部的「编辑推荐」换成自己的收藏。

[下载签名 APK](https://github.com/KelliCelia56/sf_purify/releases/latest) · [构建说明](docs/build.md) · [MIT 许可证](LICENSE)

## 兼容性

| 项目 | 要求 |
| --- | --- |
| 菠萝包轻小说 | **5.2.96（5296）**，包名 `com.sfacg` |
| Android | 模块最低 Android 7.0（API 24），已在 Android 17 真机验证 |
| 运行环境 | LSPosed 已激活 |
| 模块包名 | `io.github.kellicelia56.sfpurify` |

宿主版本变化后，模块会暂停开屏净化和推荐替换，直至该版本完成适配。

## 安装

1. 安装 2.1.0 或更新版本的签名 APK。[GitHub Releases](https://github.com/KelliCelia56/sf_purify/releases)
2. 从旧包 `com.edeit.sfrec` 迁移时，先在 LSPosed 停用旧模块，再启用新包，将作用域设为「菠萝包轻小说」。
3. 完全关闭菠萝包，再从桌面启动。打开「菠萝净化」，在「模块状态」中确认连接。

Android 会将新包作为独立应用安装。首次连上菠萝包时，新模块会读取宿主保存的上次生效设置。确认新模块可用后，可按需卸载旧模块。

## 使用

| 设置 | 效果 |
| --- | --- |
| 自动跳过开屏广告 | 跳过已适配的冷启动广告请求，并在其他适配的开屏页自动操作可用的「跳过」按钮。 |
| 替换编辑推荐 | 每天从本机书架里抽取一组带封面的书。轮播可选 1–10 本，书目较少时按实际数量展示。 |
| 换一批书 | 重新抽取一组，回到书架下拉刷新即可查看。 |
| 重新读取书架 | 收藏有变化时同步书目并更新推荐。 |

书池为空时保留宿主推荐。宿主下次启动会读取离线修改的设置。关闭推荐替换后，刷新书架即可恢复官方内容。

## 界面截图

<img src="docs/xposed/repository/images/settings.png" width="320" alt="菠萝净化设置页，展示开屏广告、书架推荐和模块连接状态">

## 故障排查

显示「等待菠萝包连接」时，在 LSPosed 核对作用域，启动菠萝包后返回模块设置页。启动后数秒闪退时，可对照设备的进程退出记录和原生崩溃日志。[真机排查记录](docs/startup.md)

## 开发

设置页采用 Miuix 0.9.5-rc02。组件用法和页面规范参考 [Miuix Skills](https://github.com/limczhh/miuix-skill)。

项目使用 Gradle Wrapper 构建，GitHub Actions 会生成未签名 Release APK。[构建与签名](docs/build.md) · [Xposed 模块仓库提交流程](docs/xposed/README.md)

## 许可证

本项目采用 MIT 许可证。第三方依赖沿用各自的许可条款。[LICENSE](LICENSE)
