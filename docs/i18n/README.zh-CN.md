# NockTune — 离线射箭 FOC、挠度调校、1:1 瞄准尺带与靶面落点记录仪

**NockTune** (`com.northfield.nocktune`) 是一款定制的离线优先 Android 射箭弹道与调校工作台，基于 Kotlin、Jetpack Compose、Material 3、Room、DataStore、Jetpack Glance、Android `PrintManager`、Google Play Billing v8 与 Firebase AI Logic (`gemini-2.5-flash`) 构建。

## 核心能力
- **箭矢 FOC 与动态挠度实验室**：精确计算 `%FOC = 100 * ((BalancePoint - L/2) / L)`、箭矢总格令质量、`KE = mv^2 / 450240`、动量、动态挠度匹配（`偏硬` / `最佳` / `偏软`），并配备交互式 Compose `Canvas` 箭矢平衡梁。
- **交互式靶面缩放落点绘图仪**：支持在 WA 10 环靶、NFAA 5 点靶和 3 环维加斯靶上点击标记与准星微调计分，提供实时卡尺箭群半径环、CEP 50%、最大散布和虚拟瞄准器微调格数计算。
- **比例锁定 1:1 瞄准尺带工作室**：双锚点二次弹道插值（`20 yd` 与 `60 yd` 锚点推算至 `100 yd`，或公制 `18 m`–`90 m`），配合带 50 mm / 2.00 in 实物验证标尺的 **72-DPI `PrintManager` PDF 生成器**。
- **AI 穿纸调弓与猎箭头教练 (Pro)**：采用免存储权限的 Android 照片选择器与 Firebase AI Logic (`gemini-2.5-flash`)，并内置确定性离线后备规则引擎，提供箭台、箭尾点与轮倾角调校指导。
- **原生 Android 增强特性**：户外强光高对比度快捷设置磁贴、Jetpack Glance 主屏幕弓具卡片微件以及应用快捷方式。

## 隐私与离线优先保障
- 核心弹道计算、靶面落点记录和本地 Room/CSV/JSON 存储 100% 离线工作，无需强制注册且零广告。
- 详情请参阅 [PRIVACY_POLICY.zh-CN.md](PRIVACY_POLICY.zh-CN.md) 与 [PRIVACY_POLICY.md](../../PRIVACY_POLICY.md)。

## 从源码构建
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew assembleDebug
```
