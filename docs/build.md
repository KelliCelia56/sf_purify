# 编译与签名

使用 JDK 21、Gradle Wrapper 9.9.2、Android Gradle Plugin 9.5.3 和 Android SDK Platform 37.2。设置页使用 Miuix 0.9.5-rc02、Kotlin Compose 编译器 2.4.21；Xposed API 82 仅用于编译，运行时由 LSPosed 提供。

```sh
sdkmanager "platforms;android-37.2" "build-tools;37.0.0"
./gradlew :app:assembleRelease
```

Windows 可执行 `gradlew.bat :app:assembleRelease`。设置 `ANDROID_HOME` 或由 Android Studio 创建本机的 `local.properties`。生成的未签名 APK 位于 `app/build/outputs/apk/release/app-release-unsigned.apk`。GitHub Actions 对推送和拉取请求执行同一构建，并上传未签名产物。

## 生成可安装包

用 Android SDK Build Tools 的 `apksigner` 签名。密钥放在工作区外；命令运行时按提示输入密码。

```sh
apksigner sign --ks /path/to/module.keystore --out SF-Purify-2.1.0.apk app/build/outputs/apk/release/app-release-unsigned.apk
apksigner verify --verbose --print-certs SF-Purify-2.1.0.apk
adb install -r SF-Purify-2.1.0.apk
```

模块的 application ID 为 `io.github.kellicelia56.sfpurify`。后续覆盖安装这个包时继续使用同一签名证书。旧版 `com.edeit.sfrec` 作为独立应用管理，迁移时先在 LSPosed 停用旧模块。设备上的旧工程压缩包包含签名材料，发布源码请使用仓库导出。

## 代码入口

| 文件 | 职责 |
| --- | --- |
| `XposedInit.java` | 在宿主主进程初始化，检查适配版本，注册设置命令和生命周期回调 |
| `SplashSkip.java` | 在 5296 的冷启动广告入口交还宿主导航，其他适配的开屏页识别跳过控件 |
| `Bookshelf.java` | 从宿主书架库读取可展示的书目，构建轮播，维护单条推荐缓存 |
| `ShelfRecommendations.java` | 处理特殊推荐响应中的 `data.pocketCoverPush` 和每日抽样 |
| `ConfigActivity.kt`、`SettingsProvider.java` | Miuix 设置页、设置持久化、跨进程读取和执行结果回传 |

组件通信限制在本机。宿主侧命令接收器要求模块签名权限，设置 Provider 按调用 UID 校验包名，模块 APK 无网络权限。
