# 白果助手（com.hgdj.mod）v4.9 源码参考

本仓库收录 Android 应用 **白果助手**（包名 `com.hgdj.mod`）v4.9 的 Java 源码与资源文件，供个人学习与功能参考。源码版权归原作者所有。

## 版本信息

| 项目 | 值 |
| --- | --- |
| 应用名 | 白果助手 |
| 包名 | `com.hgdj.mod` |
| versionName / versionCode | `4.9` / `409` |
| minSdk / targetSdk / compileSdk | 26 / 34 / 34 |
| 模块框架 | 新版 libxposed API（`io.github.libxposed.api.XposedModule`） |
| 作用域 | 红果免费短剧 `com.phoenix.read` |
| 推荐适配宿主版本 | `7.3.9.32` |

源码中标注的原作者与项目信息（见 `sources/com/hgdj/mod/Config.java`）：

- 作者酷安：`@Yang_Ning` — https://www.coolapk.com/u/708253
- 原项目 GitHub：https://github.com/sufa3317/HG_Mod

## 模块结构

1. **入口**：`com.hgdj.mod.Main` 继承 `io.github.libxposed.api.XposedModule`，在 `onPackageLoaded` 时仅对 `com.phoenix.read` 生效。
2. **动态适配**：`ClassScanner` 通过宿主类与方法特征定位红果各版本中的实现，并缓存适配结果；`HookKit` 封装 libxposed 的 before/after hook。
3. **配置存储**：`ConfigIO` 读写 `key=value` 文件 `hgdj_mod.conf`：
   - 优先：`/sdcard/Android/media/com.phoenix.read/hgdj_mod.conf`
   - 备用：`/data/data/com.phoenix.read/no_backup/hgdj_mod.conf`
4. **功能模块**：`Main` 依次调用各功能类的 `install(classLoader)`，每个模块独立安装。
5. **设置界面**：`SettingsActivity` 提供独立设置页（同时注册为 Xposed 模块设置入口）；`InjectSettings` 向红果「我的 → 设置」页顶部注入「白果助手」入口。

## 功能模块

| 类 | 功能 |
| --- | --- |
| `Main` | 模块入口、配置加载、Hook 安装与成功提示 |
| `Config` / `ConfigIO` | 开关定义、默认值、配置文件读写 |
| `ClassScanner` | 运行时扫描宿主类并缓存适配结果，免责声明弹窗 |
| `HookKit` | libxposed Hook 辅助封装 |
| `CleanScreen` | 双击清屏：双击画面只保留视频，再双击恢复；单击仍是暂停 |
| `HideCustom` | 自定义隐藏控件：按 id / 位置 / 区域 / 同类控件规则识别隐藏 |
| `HidePendant` | 隐藏福袋、商城、金币等挂件 |
| `HideStatusBar` | 仅短剧播放页自动隐藏状态栏，离开恢复；拦截顶缘下滑防止误切上一视频 |
| `RemoveFeedVideoAds` | 去除主页推荐流中的视频广告 |
| `OneStopAd` | 一站式短剧广告处理 |
| `AdGate` | 广告总闸，拦截多类广告入口/配置 |
| `DlNoLimit` | 去除「下载到本地」数量限制（基于本地计数，未修改服务端校验） |
| `UnlockVip` | 本地解除 VIP / 付费判断（服务端校验仍可能受限） |
| `ForceMaxQuality` | 强制指定画质，默认 1080P，无 1080P 时取最高可用画质 |
| `PlaySpeed` | 播放倍速相关（默认倍速 / 长按倍速 / 倍速记忆等） |
| `DensityScale` | 显示缩放（DPI）调整 |
| `QuickEntry` | 长按底栏「我的」弹出白果助手快捷入口 |
| `HotUpdate` | 禁用红果 Reparo 热更新拉取与启用 |
| `DiagProbe` | 诊断探针 |
| `LogMode` | 日志模式与日志清理 |
| `Ui` / `R` | 纯代码构建 UI 的辅助类与资源 ID |
| `InjectSettings` | 将模块设置入口注入红果设置页 |
| `SettingsActivity` | 模块独立设置界面 |

> 以上描述依据源码中的常量、字符串与方法名整理，未做运行时验证；部分功能的实际效果取决于宿主版本，源码本身也注明部分校验仍在服务端。

## 配置项（Config.java）

主要功能开关（默认值取自 `Config.def`）：

- 默认开启：`clean_screen`、`hide_pendant`、`remove_feed_ads`、`unlock_vip`、`quick_entry`、`toast_on_load`、`speed_175`、`speed_mem`、`speed_toast`、`hide_gift`、`hide_shop`、`hide_gold`、`keep_danmaku`、`keep_playbtn`、`keep_speedtip`
- 默认关闭：`hide_statusbar`、`dl_no_limit`、`force_max_quality`、`speed_fix`、`disable_hotfix`、`diag_mode`、`hide_launcher`
- 其他键：`dpi_scale`、`hide_custom`、`quality_level`、`log_mode`、`clean_keep`、`speed_fix_value`、`disclaimer_disabled`、`disclaimer_version`

## 目录结构

```
.
├── README.md
├── sources/
│   └── com/hgdj/mod/          # Java 源文件（28 个）
└── resources/                 # 资源文件
    ├── AndroidManifest.xml
    ├── assets/sponsor.png
    └── res/
```

## 源码说明

- 源码以可读 Java 形式提供，保留原始包名、类名与方法结构；其中包含编译器生成的合成类（如 `$$ExternalSyntheticLambda*`），与原始工程可能存在差异。
- 本仓库用于阅读与功能参考，未验证可直接重新编译打包（依赖 libxposed API 与 Android SDK 等）。
- 源码中未发现签名私钥、GitHub Token 或线上服务密钥；`Config.SPONSOR_CODE` 为空字符串。
- 原文内包含“本模块仅供学习交流与个人技术研究使用”的声明，详见 `ClassScanner.java`。
