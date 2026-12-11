# OM Kamera · 简体中文说明

> 本仓库是 [rony-x2/OM-Kamera](https://github.com/rony-x2/OM-Kamera) **0.18.4 的简体中文本地化分支**。
> 相机端界面已全部中文化；上游的德文代码路径、诊断文本和英文翻译保持不变，便于与上游合并。

OM Kamera 是适配 **索尼 PlayMemories Camera Apps 机型**（2012–2016 年，共 28 款，从 NEX-5R 到 a6500 / RX100 V）的开源拍摄软件。
它**不刷机**，作为一个普通 App 运行在索尼原厂固件之上（基于 [OpenMemories](https://github.com/ma1co/OpenMemories-Framework) 框架），
把整块拍摄界面接过来：实时取景、菜单、Fn 菜单、连拍/间隔/延时序列。

上游说明（英文）：[README.md](README.md)

![界面示意（上游截图）](docs/screenshots/00-overview.jpg)

## 本分支改了什么

| 内容 | 文件 |
|---|---|
| 界面语言新增「中文」，与「同相机语言 / Deutsch / English」并列，三语切换 | `app/src/main/java/com/github/ronyx2/omkamera/L.java` |
| 中文翻译表，755 条（上游 `en.tsv` 的 720 条全覆盖，另加 35 条组合词条） | `app/src/main/assets/lang/zh.tsv` |
| 中文字体：Noto Sans SC 子集，含汉字、数字、拉丁字母与标点（相机系统字体没有 CJK 字形） | `app/src/main/assets/font/zh.ttf` |
| 中文模式下改用内置字体绘制，粗体用伪粗体模拟 | `app/src/main/java/com/github/ronyx2/omkamera/OverlayView.java` |
| 第三方许可补充 Noto Sans SC（SIL OFL 1.1） | `app/src/main/assets/third_party_licenses.txt` |

**尚未中文化**的部分（中文模式下按英文显示，图片没全部替换QAQ，只展示了大部分）：

* 浏览器遥控页 `assets/remote_en.html`、调试页 `assets/debug_en.html`
* MCP 工具描述 `assets/mcp_tools_en.json`（工具名与参数仍是德文键名，与上游一致）
* 日志文件、`/api/i18n` 等诊断输出

## 功能

**拍摄**

* 实时取景叠加：曝光条、直方图、网格（三分/黄金分割/方形/对角线）、水平仪、斑马纹、峰值对焦、抖动/高光溢出/电量/存储卡告警
* 当前焦距实时显示，APS-C 机身及 a7 系列的 APS-C 模式下附 35 mm 等效值（索尼原厂界面不显示）
* Fn 菜单最多 18 个自定义格位、多标签菜单 + 我的菜单、按键功能自定义
* 自动 ISO 可设最低快门（按焦距或固定值）
* 超过 30″ 的长曝：自定义时长列表（如 40″、90″、5′），用 BULB 由 App 计时；BULB 定时器
* 电子水平仪（相机向 App 提供传感器数据时可用，a7 系列支持，a6000 不支持）

**较新机身才有的附加项**（相机上报后才显示，例如 a7II）

* 未压缩 RAW（14 bit）
* 手动镜头：名称、焦距、光圈写入每张照片的 EXIF，SteadyShot 按焦距设置，状态栏显示并被自动 ISO 使用
* 扩展 ISO 50–80

**序列（拍摄流程）**

* 间隔拍摄、延时摄影（LRT）：启动延迟、按时刻启动、每日时间窗口 + 星期
* BULB 延时、「圣杯」曝光渐变（日出/日落）、间隔渐变
* 每段序列可生成 MJPEG AVI 预览视频和日志（`OMKAMERA/ZRnnnn.LOG`）
* 曝光包围+、对焦包围（相机允许对焦控制时）

**机内 RAW 处理**

* 合成最近 N 张 RAW：平均（降噪）、叠加、最大值（星轨/光绘）、景深合成
* 导出 DNG、16 bit TIFF、PNG；HEIC/AVIF（实验性）
* 原生 ARW 解码器（多线程 C，ARM）

**连接**

* 浏览器遥控（实时取景、设置、快门），带访问码
* 面向 AI 助手的 MCP 接口（令牌保护），桥接程序在 `tools/mcp-bridge`
* 新照片上传到 NAS / Windows 共享（SMB 2.0–3.1.1，含签名与加密，纯 Java 实现）或 FTP 服务器
* 更新提示：遥控页检查 GitHub 新版本，`tools/omk-update.ps1` 通过 USB 安装
* NTP 校时（a6000 无法由 App 设置系统时间，App 内部保存偏移）
* 只读系统诊断（root 权限，固定查询，不接受任意命令）

**系统集成**

* 直接启动：索尼菜单里的「应用程序」可直接打开 OM Kamera（可选）；关闭 App 后 20 秒内再进「应用程序」则回到正常应用列表

## 支持的相机

索尼在 28 款机型上提供过 PlayMemories Camera Apps（2012 年 NEX-5R 至 2016 年 a6500 / RX100 V），官方商店已于 2025-08-31 关闭。
OM Kamera 不依赖商店，直接通过 USB 安装。所有机型共享同一平台，会按传感器尺寸和相机上报的能力自适应。

| 状态 | 机型 |
|---|---|
| 已测试 | ILCE-6000（a6000）固件 3.21 · **ILCE-7M2（a7II）固件 4.01（本分支的中文界面已在此机型上安装使用）** |
| 可换镜头，理论上可用 | ILCE-5000、ILCE-5100、ILCE-6300、ILCE-6500、ILCE-7、ILCE-7R、ILCE-7RM2、ILCE-7S、ILCE-7SM2、NEX-5R、NEX-5T、NEX-6 |
| 一体机，理论上可用 | DSC-RX100M3、RX100M4、RX100M5、RX10M2、RX10M3、RX1RM2、HX60(V)、HX80、HX90(V)、HX400(V)、WX500 |

其他机型欢迎反馈：请附机型、固件版本和可用/不可用的功能。

## 安装

1. 用 USB 连接相机（Windows 下用系统自带的 MTP 驱动即可，无需装第三方驱动）。
2. 用 [Sony-PMCA-RE](https://github.com/ma1co/Sony-PMCA-RE) 安装 APK：

```bash
pip install -r requirements.txt        # 首次使用
pmca-console install -f OM-Kamera-0.18.4-zh.apk
```

3. 相机菜单 → 应用程序 → **OM Kamera**。

> **不要**用本仓库的 `tools/omk-update.ps1` 或遥控页的「更新」提示升级：它们指向上游官方 release，
> 会把中文版覆盖成上游版本。中文版请用本分支自己打包的 APK 覆盖安装。

## 构建

需要：

* JDK 17
* Android SDK **platform 35**、**build-tools 35.0.0**（`local.properties` 里 `sdk.dir` 指向 SDK）
* Gradle 8.14.3（自带 wrapper，`./gradlew`）

```bash
./gradlew assembleDebug
# 产物：app/build/outputs/apk/debug/app-debug.apk
```

索尼相机 API 桩（`com.sony.scalar.*`）与 OpenMemories 封装已随仓库提供，在 `app/libs`。
原生库已预编译在 `app/src/main/jniLibs/armeabi`；需要重建时在 `native/` 下执行 `ndk-build`（NDK r14b，
第三方编码器见 `native/THIRD_PARTY.md`）。

## 翻译与字体维护

* 翻译表格式：`德文原文<TAB>中文`，行首行尾空格有意义，空格/制表符/换行分别写作 `\s`、`\t`、`\n`；
  以 `re:` 开头的行是带数字的正则规则；`#` 开头为注释。
* 运行时查找顺序：整句 → 正则规则 → 词组组合替换；未命中的文本可在 App 的 `/api/i18n` 页面查看。
* 字体是 Noto Sans SC 的子集，**只包含 `zh.tsv` 与 Java 源码里实际用到的字符**。
  新增译文若用到表外汉字，文字会显示为方框，需要用 [fontTools](https://github.com/fonttools/fonttools) 重新生成：

```bash
# 1) 取原字体（SIL OFL 1.1）
#    https://github.com/google/fonts/tree/main/ofl/notosanssc  → NotoSansSC[wght].ttf
# 2) 取 400 字重静态实例
python -m fontTools.varLib.instancer NotoSansSC[wght].ttf wght=400 -o NotoSansSC-Regular.ttf
# 3) 收集字符：zh.tsv 全部字符 + Java 字符串 + 可打印 ASCII，写入 chars.txt，然后子集化
python -m fontTools.subset NotoSansSC-Regular.ttf --text-file=chars.txt \
  --output-file=app/src/main/assets/font/zh.ttf --layout-features='*' --name-IDs='*' \
  --notdef-outline --recalc-bounds --drop-tables+=DSIG
```

> 注意：相机运行 Android 2.3.7 / 4.1.2，自定义 `Typeface` **没有系统字体回退**，
> 所以内置字体必须自带数字和拉丁字母，否则中文模式下曝光值、ISO、电量等会显示为空白。

## 已知问题

* 中文模式下的网页遥控页、调试页、MCP 工具描述仍是英文（见上）。
* 版本号仍是 `0.18.4`（`versionCode 86`），与上游一致，无法从版本号区分中文本地化分支。
* 中文字体只有一个字重，粗体是伪粗体；正文观感与相机原始字体略有差异。
* 中文模式下的字体替换是全量的：拉丁字母和数字也使用内置字体。

## 许可

MIT，见 [LICENSE](LICENSE)。第三方组件保留各自许可：OpenMemories、Kvazaar、libaom（AOM 专利许可）、
Noto Sans SC（SIL OFL 1.1），完整文本见 `app/src/main/assets/third_party_licenses.txt`。
