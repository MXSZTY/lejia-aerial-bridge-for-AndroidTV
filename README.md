# 乐嘉 Aerial 主页桥接

Android TV 上的 HOME 键跳转桥接组件：被厂商 `PhoneWindowManager` 显式拉起后，把 Aerial 带到前台并立即退出，不留任何界面。

![Platform](https://img.shields.io/badge/Android-5.0%2B%20(API%2021)-3DDC84?logo=android&logoColor=white)
![Target](https://img.shields.io/badge/Target-Android%209%20(API%2028)-1E90FF)
![Version](https://img.shields.io/badge/version-bridge--1.1-orange)
![License](https://img.shields.io/badge/license-AGPL--3.0-blue)
![Gradle](https://img.shields.io/badge/AGP%209.1.1%20%2F%20Gradle%209.3.1-02303A?logo=gradle&logoColor=white)
![Java](https://img.shields.io/badge/Java-17-red)

- 应用名称：MXSZTY守护程序
- 包名：`com.mylejia.launcher`
- 版本：bridge-1.1（versionCode 2）
- 最低系统：Android 5.0（API 21） · 目标系统：Android 9（API 28）
- 依赖：仅使用 Android 框架 API，未引入 AndroidX

## 工作原理

部分定制电视固件在按下遥控器 HOME 键时并不发送 `ACTION_MAIN` / `CATEGORY_HOME` 广播，而是**显式启动一个固定组件名**。本应用就是这个被硬编码的组件，用于把 HOME 键导向实际的主界面应用。

1. 固件 `PhoneWindowManager` 在 HOME 键按下时启动 `com.mylejia.launcher.activity.DesktopActivity`。
2. `DesktopActivity` 在 `onCreate` 中查询目标应用的启动 Intent（`app.orchard.tv`），查不到时退回显式 `setClassName("app.orchard.tv", "app.orchard.tv.MainActivity")`。
3. 追加 `NEW_TASK | CLEAR_TOP | SINGLE_TOP` 标志后 `startActivity`，随即 `finish()` 退出自身。
4. 启动失败时静默吞掉异常并 `finish()`，保证 HOME 键不会停留在空白页。

## 组件配置

| 项 | 值 | 说明 |
|---|---|---|
| Activity | `com.mylejia.launcher.activity.DesktopActivity` | 无布局、无 UI |
| `launchMode` | `singleTask` | 连续按 HOME 不堆叠实例 |
| `noHistory` / `excludeFromRecents` | `true` / `true` | 不进历史栈、不出现在最近任务 |
| `exported` | `true` | 必须导出，供固件跨应用显式启动 |
| `theme` | `Theme.Translucent.NoTitleBar` | 全透明，切换瞬间无闪烁 |

本应用没有 `LAUNCHER` 入口，桌面不会出现图标，只能被系统组件显式拉起。

## 适配修改

目标应用写死在 `DesktopActivity` 的两个常量中，换用其他主界面应用时改这里即可：

```java
private static final String AERIAL_PACKAGE = "app.orchard.tv";
private static final String AERIAL_ACTIVITY = "app.orchard.tv.MainActivity";
```

若固件硬编码的组件名不是 `com.mylejia.launcher.activity.DesktopActivity`，需同步修改 [`app/src/main/AndroidManifest.xml`](app/src/main/AndroidManifest.xml) 与 [`app/build.gradle.kts`](app/build.gradle.kts) 的 `namespace` / `applicationId`。

## 环境要求与构建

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

## 安装与验证

1. 安装 APK：`adb install -r app-debug.apk`。
2. 按遥控器 HOME 键：应立即进入目标应用，不出现空白页或闪屏。
3. 若仍是原来的桌面，说明固件硬编码的组件名与本项目不一致，需按上文调整包名/类名。
4. 确认目标应用已安装；未安装时本应用会静默退出（仍停留在原界面）。

## 项目结构

```text
app/src/main/java/com/mylejia/launcher/activity/
└── DesktopActivity.java   # HOME 键桥接与目标应用拉起
app/src/main/
└── AndroidManifest.xml    # 导出组件与透明主题声明
```

## 兼容性与已知限制

- `targetSdk 28` 是针对 Android 9 电视盒子的刻意选择，非疏漏；本项目不上架 Google Play。
- 仅作为 HOME 键跳转桥接，无界面、无设置项、不申请任何运行时权限。
- 目标应用固定为 `app.orchard.tv`，需按实际固件修改后重新编译。
- 依赖固件以显式组件名启动本应用，标准 `CATEGORY_HOME` 启动方式不会生效。

## 免责声明

本项目仅用于在自有设备上调整 HOME 键行为，不提供任何应用分发服务，也不对第三方应用的行为负责。请在自有设备上使用，并遵守相关服务条款与当地法律法规。

## 许可证

本项目基于 [GNU Affero General Public License v3.0](LICENSE)（AGPL-3.0）发布。

- 可以自由使用、修改与再分发；再分发或通过网络向用户提供服务时，需同样以 AGPL-3.0 公开完整源码，并保留原始版权与许可声明。
- 如需闭源分发或商业授权，请先联系作者。

Copyright © 2026 MXSZTY
