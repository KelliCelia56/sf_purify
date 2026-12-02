# 菠萝包 5.2.96 冷启动闪退记录

2026 年 12 月 2 日，在 Android 17 真机、用户 0、菠萝包 5.2.96（5296）和旧版书架模块 1.0 上排查。桌面入口是 `com.sf.ui.launcher.SplashSecondActivity`。系统显示 `am start -W` 成功时，应用仍可能在几秒后退出。

| 对照条件 | 结果 |
| --- | --- |
| 原有 Blocker 配置，Frida 调试服务运行 | 11:59 冷启动后退出，主进程收到 SIGSEGV |
| 单独恢复宿主包装层 Provider 的默认状态 | 仍然退出 |
| 32 个显式禁用的组件全部恢复默认，保留 IFW | 仍然退出 |
| 继续移开菠萝包的 IFW 规则，调试服务运行 | 12:13 再次收到 SIGSEGV |
| 只停止调试服务，保持上述条件 | 进入 MainActivity，越过此前的崩溃时间 |
| 恢复原来的 32 项禁用状态和完整 IFW，调试服务停止 | 连续三次冷启动均进入 MainActivity，每轮至少观察 12 秒 |

系统 DropBox 的原生记录显示 `SIGSEGV / SEGV_MAPERR`，读地址为 `0x97c`，回溯仅有两个未解析栈帧。前一天的留存日志另有友盟服务、ACCS 服务绑定被拒以及找不到友盟 Provider 的记录。它们能解释组件功能受限。解除这些限制后仍复现的同地址崩溃，有独立的触发条件。

这台设备本次恢复与停止 `frida-server` 一致。操作保留了调试工具文件和原来的 Blocker 配置。若以后手动或通过其他工具再次启动该调试服务，可能复发。现有证据不足以确定原生库内部的具体函数，也没有进行跨夜观察。

## 复核步骤

1. 查看当前设备、宿主版本和退出记录。保留事故时间及主进程 PID，区分前台崩溃、后台低内存回收和测试时的强行停止。
2. 通过桌面入口冷启动，等待至少 12 秒。确认主进程仍在，并检查前台 Activity。
3. 检查调试工具是否正在使用。需要调试其他应用时，可在结束调试后退出调试服务，再开启菠萝包。设备所有者可自行决定其启动策略。
4. 如果停用调试工具后仍然复发，保存本次新记录，在 LSPosed 中临时移除菠萝包作用域做独立对照。通过 Blocker 的备份比对 PM 和 IFW 状态，保留可回退的变更记录。

```sh
adb shell dumpsys activity exit-info com.sfacg
adb shell pidof frida-server
adb shell am start -S -W -a android.intent.action.MAIN -c android.intent.category.LAUNCHER -n com.sfacg/com.sf.ui.launcher.SplashSecondActivity
# 等待至少 12 秒，再检查两项
adb shell pidof com.sfacg
adb shell dumpsys activity activities
```

MT Manager MCP 核验了已安装 APK 的包名、版本、启动页和广告资源。备份目录里另一个同名 APK 是 5.2.84（5284），与本次实装版本不同。Blocker 导出的 IFW 含 235 条组件过滤项，恢复后生效文件的 SHA-256 与导出文件一致。
