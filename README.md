# 乐家桌面 → Aerial 桌面桥接

当系统拉起「乐家桌面」时，自动跳转到 Aerial 桌面。系统里它仍然是乐家桌面（`com.mylejia.launcher`），实际打开的却是 Aerial —— 用户按 HOME 键即直达 Aerial，无需改动固件。

![Platform](https://img.shields.io/badge/Android-5.0%2B%20(API%2021)-3DDC84?logo=android&logoColor=white)
![Target](https://img.shields.io/badge/Target-Android%209%20(API%2028)-1E90FF)
![Version](https://img.shields.io/badge/version-bridge--1.1-orange)
![License](https://img.shields.io/badge/license-AGPL--3.0-blue)
![Gradle](https://img.shields.io/badge/AGP%209.1.1%20%2F%20Gradle%209.3.1-02303A?logo=gradle&logoColor=white)
![Java](https://img.shields.io/badge/Java-17-red)

| 项 | 值 |
|---|---|
| 应用名称 | MXSZTY守护程序 |
| 包名 | `com.mylejia.launcher`（与乐家桌面一致） |
| 版本 | bridge-1.1（versionCode 2） |
| 系统要求 | Android 5.0（API 21）～ 目标 Android 9（API 28） |
| 依赖 | 仅 Android 框架 API，未引入 AndroidX |
| 界面 | 无。全透明，不出现图标、不进最近任务 |

## 应用背景

这台电视的固件把 HOME 键 / 默认桌面绑定在乐家桌面（`com.mylejia.launcher`）上，而实际想要的主界面是 Aerial（`app.orchard.tv`）。固件没有提供切换默认桌面的入口，直接替换系统桌面又需要改固件或 root。

本应用的思路是**顶替**：使用与乐家桌面完全相同的包名和启动组件名，让系统每次"启动乐家桌面"时启动到的其实是本应用，再由它在毫秒级内把 Aerial 带到前台。对系统而言它一直是乐家桌面，对用户而言按 HOME 就直接进了 Aerial。

## 一次桌面启动的完整链路

1. 用户按下遥控器 HOME 键（或开机、返回桌面等场景），系统需要显示默认桌面。
2. 固件启动组件 `com.mylejia.launcher/com.mylejia.launcher.activity.DesktopActivity` —— 这正是乐家桌面的组件名。
3. 本应用在该组件（[DesktopActivity](app/src/main/java/com/mylejia/launcher/activity/DesktopActivity.java)）的 `onCreate` 里查询 Aerial 的启动 Intent；查不到时退回显式 `setClassName("app.orchard.tv", "app.orchard.tv.MainActivity")`。
4. 追加 `NEW_TASK | CLEAR_TOP | SINGLE_TOP` 标志后 `startActivity`，随后立即 `finish()` 退出自身。
5. 用户看到的是 Aerial 桌面。本应用全程透明、`noHistory`，切换无闪烁、无空白页；若 Aerial 未安装或启动失败，异常被吞掉后同样立即 `finish()`，不会把用户留在黑屏。

## 组件配置

| 项 | 值 | 说明 |
|---|---|---|
| Activity | `com.mylejia.launcher.activity.DesktopActivity` | 无布局、无 UI |
| `launchMode` | `singleTask` | 连续按 HOME 不堆叠实例 |
| `noHistory` / `excludeFromRecents` | `true` / `true` | 不留在历史栈、不出现在最近任务 |
| `exported` | `true` | 必须导出，供系统跨应用启动 |
| `theme` | `Theme.Translucent.NoTitleBar` | 全透明，切换瞬间无闪烁 |
| 权限 | 无 | 不申请任何权限 |

本应用**没有 `LAUNCHER` 入口**，所以桌面不会出现图标，只能被系统按组件名拉起。

## 安装

```bash
adb install -r app-debug.apk
```

如果设备上原本内置了真正的乐家桌面，同包名不同签名会导致安装失败（`INSTALL_FAILED_UPDATE_INCOMPATIBLE`），先移除旧包再装：

```bash
adb uninstall com.mylejia.launcher
# 卸载不掉系统预装时，只为当前用户移除：
adb shell pm uninstall --user 0 com.mylejia.launcher
```

安装完成后按一次 HOME 键即可验证。

## 验证是否生效

本应用没有入口图标，验证方式是**模拟系统拉起它**：

```bash
# 等同于固件拉起乐家桌面的动作
adb shell am start -W -n com.mylejia.launcher/com.mylejia.launcher.activity.DesktopActivity

# 期望栈顶是 Aerial，而不是本应用
adb shell dumpsys activity activities | findstr mResumedActivity

# 期望无输出：本应用已 finish，不残留
adb shell dumpsys activity activities | findstr DesktopActivity
```

真机验收则直接按遥控器 HOME 键，同时抓日志看是谁拉起的组件：

```bash
adb logcat -s ActivityTaskManager:I
```

若日志里没有 `com.mylejia.launcher`，说明固件的组件名与本项目不一致，见下节。

## 适配修改

**换目标应用**：改 [DesktopActivity](app/src/main/java/com/mylejia/launcher/activity/DesktopActivity.java#L14-L15) 里的两个常量即可，重新编译安装：

```java
private static final String AERIAL_PACKAGE = "app.orchard.tv";
private static final String AERIAL_ACTIVITY = "app.orchard.tv.MainActivity";
```

**换被顶替的桌面**：若固件硬编码的并不是 `com.mylejia.launcher.activity.DesktopActivity`，需要同步修改 [`app/build.gradle.kts`](app/build.gradle.kts) 的 `namespace`、`applicationId`，[`AndroidManifest.xml`](app/src/main/AndroidManifest.xml) 的 `android:name`，以及源码里的 `package` 声明。

## 构建

- JDK 17+
- Android SDK：compileSdk 37
- 工程：AGP 9.1.1 + Gradle 9.3.1

```bash
./gradlew assembleDebug        # 或在 Android Studio 中 Build > Build APK(s)
```

产物：

```text
app/build/outputs/apk/debug/app-debug.apk
```

`minSdk`、`targetSdk`、`versionCode`、`versionName` 均在 [`app/build.gradle.kts`](app/build.gradle.kts) 中配置。

> 在 Android Studio 里直接 Run 会提示 "Default Activity not found"，因为本项目没有 launcher 入口。把运行配置的 Launch Options 改成 `Specified Activity` 并填入 `com.mylejia.launcher.activity.DesktopActivity` 即可。

## 项目结构

```text
app/src/main/
├── AndroidManifest.xml                          # 导出的透明组件，无权限、无图标入口
├── java/com/mylejia/launcher/activity/
│   └── DesktopActivity.java                     # 接管系统启动，转跳 Aerial 桌面
└── res/drawable/
    └── ic_app.xml                               # 应用图标（仅设置里可见，桌面不显示）
```

## 常见问题

| 现象 | 原因与处理 |
|---|---|
| 按 HOME 仍然进乐家桌面 | 固件绑定的组件名与本项目不同，按「适配修改」改包名/类名 |
| 按 HOME 后黑屏或停在原界面 | Aerial 未安装或包名/Activity 名写错，启动失败后被静默吞掉 |
| 设置里每个应用都能看到图标，桌面上没有 | 符合预期：没有 `LAUNCHER` 入口，只能被系统拉起 |
| 安装报 `INSTALL_FAILED_UPDATE_INCOMPATIBLE` | 设备内置的同包名应用签名不同，先 `adb uninstall` 或 `pm uninstall --user 0` |
| 连续按 HOME 会不会叠 Activity | 不会，`singleTask` + `noHistory` + 自身立即 `finish()` |

## 兼容性与已知限制

- `targetSdk 28` 是针对该 Android 9 电视盒子的刻意选择，非疏漏；本项目不上架 Google Play。
- 目标应用固定为 `app.orchard.tv`，换设备需按「适配修改」重新编译。
- 依赖系统以**显式组件名**启动本应用；若固件走标准 `CATEGORY_HOME` 解析，则需另有默认桌面设置，本应用不参与该流程。
- 顶替系统桌面应用属于对设备既有行为的改写，请仅在自有设备上使用。

## 免责声明

本项目仅用于在自有设备上调整桌面启动行为，不提供任何应用分发服务，也不对第三方应用的行为负责。请遵守相关服务条款与当地法律法规。

## 许可证

本项目基于 [GNU Affero General Public License v3.0](LICENSE)（AGPL-3.0）发布。

- 可以自由使用、修改与再分发；再分发或通过网络向用户提供服务时，需同样以 AGPL-3.0 公开完整源码，并保留原始版权与许可声明。
- 如需闭源分发或商业授权，请先联系作者。

Copyright © 2026 MXSZTY
