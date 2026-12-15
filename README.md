# PocketGlance（Pocket 监视器）

独立 Android 工程：连接 DJI Osmo Pocket（无线 SoftAP / 有线入口）、监视画面、浏览机身和存储卡媒体。  
从 OpenPocketCine 的 `Apps/PocketGlance` 迁出。

<p align="center">
  <img src="branding/icon.png" alt="PocketGlance" width="120" />
</p>

## 界面预览（小米平板实机）

以下截图采自本仓库当前安装包（PocketGlance 1.2.6 · Xiaomi Pad）。

### 首页 · 手动连接

点「无线连接」或「有线连接」后才开始连接；打开应用不会自动连。

![首页](docs/screenshots/01-home.png)

### 正在扫描 Pocket

点击无线后进入扫描／配对流程，可随时取消。

![正在扫描](docs/screenshots/05-connecting.png)

### 实时监视

连上 Pocket 后横屏监视：顶部参数条、对焦点与底部「首页／设置／相册」。轻点画面可收起／展开 HUD。

![实时监视](docs/screenshots/06-live.png)

### 设置

竖屏显示偏好、默认连接方式（仅影响首页点连接时的偏好，不冷启动自动连）。

![设置](docs/screenshots/02-settings.png)

### 诊断与关于

日志导出／同步，以及版本号与「检查更新」。

![诊断与关于](docs/screenshots/03-settings-about.png)

### 应用内诊断日志

启动与连接过程会写入日志，便于排查。

![诊断日志](docs/screenshots/04-logs.png)

## 兼容性说明（重要）

**本仓库仅在 DJI Osmo Pocket 4P 上完成实机验证。**

| 机型 | 状态 |
| --- | --- |
| **Osmo Pocket 4P** | 已验证：无线监视、相册浏览／删除等；有线 UVC 预览已实现但依赖平板 OEM 外接 Camera HAL |
| Osmo Pocket 4 / 3 / 其他 | **未验证**；不保证可用 |

有线走 UVC 网络摄像头路径：Pocket 4P 切「网络摄像头」后经 Camera2 外接摄像头直出预览。详细功能与缺口见 [`docs/`](./docs/README.md)。

## 系统文档（给 AI / 开发者）

完整架构、模块、功能、状态、构建与陷阱说明统一在：

**[`docs/`](./docs/README.md)**

请先读 `docs/README.md` 的阅读顺序；改行为时同步更新对应文档。

## 仓布局

```text
pocket4p/
  OpenCine/          # 共享协议与解码（本工程用 includeBuild 引用，不拷贝）
  OpenPocketCine/    # 完整监视器产品（可选；用于重建 Swift JNI）
  PocketGlance/      # ← 本仓库
```

## 依赖边界

| 需要 | 怎么来 |
| --- | --- |
| 应用 UI / 连接壳 | 本仓库 `app/` |
| DJI SoftAP、解码、权限门 | OpenCine 任务工作树（Gradle `includeBuild`） |
| `libOpenPocketCineAndroid.so` | 已放在 `app/src/main/jniLibs/arm64-v8a/`；重建见 `docs/05-build-and-native.md` |

**没有**整份拷贝 OpenPocketCine 或 OpenCine 源码树。

## 构建

```bash
cd /Users/liam/project/pocket4p/PocketGlance
./gradlew :app:assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

当前版本需要含拍照状态和解码修复的 `../OpenCine-tasks/pocketglance-photo` 工作树，或通过 `-Popencine.root=/path/to/OpenCine` 指向包含同等改动的检出。`local.properties` 须指向 Android SDK。

## 版本

- **1.2.6**：取消冷启动自动连；设置文案精简；HUD 不挡对焦；暖重连闪烁修复；自定义 LUT 持久化。
- **1.2.5**：无线重连／保活／删除误报；监视方向与高刷；更新检查体验。
- **1.2.4**：修复相册全屏翻页 IndexOutOfBounds 闪退。
- 更早版本见 [GitHub Releases](https://github.com/YPYT1/PocketGlance/releases)。

## 图标

源文件：`branding/icon.png`（与桌面 launcher 资源同源）。
