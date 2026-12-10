# Ampy

简体中文 | [繁體中文](./README.zh-Hant.md) | [English](./README.md)

Ampy 是一款适用于 Android 7.0+（API 24+）的轻量电池信息应用，主要针对小米 / Redmi / POCO 手机优化，其他设备同样可用。它是 Runhui Zhou 的 [PlusPlusBattery](https://github.com/dijia1124/PlusPlusBattery) 的分支。

## 功能

- **实时电池读数**：电量、状态、功率、温度、健康、循环次数、电压和电流，并附有实时功率与温度图表。充电时电流为正，放电时为负。
- **电池监视器**：在通知栏或悬浮窗中显示所选读数，显示哪些项目由你决定。
- **循环次数历史**：每天自动或手动记录循环次数，并可导出为 CSV。
- **Logcat 电池数据**（实验性）：读取部分 ROM 输出到 logcat 的电池数据。支持小米、一加 / OPPO / realme、摩托罗拉，以及通用后备解析。开启 Root 模式后通过 su 读取。
- **Root 模式**（可选）：显示内核在 `/sys/class/power_supply` 下提供的所有数值，适用于任何设备：
  - 根据满充容量与设计容量计算的真实电池健康度，以及循环次数和电池芯片自身报告的健康度（如有）
  - 易读的单位（V、mA、mAh、°C、小时），下方保留原始数值
  - 高亮显示自上次刷新以来变化的数值
  - 搜索所有数值，并可将完整数据以文本分享
- **HyperOS 风格界面**，带悬浮液态玻璃标签栏，浅色和深色均为中性灰色主题。

## 设备支持

| 设备 | 支持情况 |
| --- | --- |
| 小米 / Redmi / POCO | 主要目标。专用 logcat 解析器，监视器通知更稳定。 |
| 一加 / OPPO / realme | 保留 PlusPlusBattery 原有的 logcat 解析。 |
| 其他 Android 设备 | 标准读数均可用；Root 模式和后备解析取决于内核或 ROM 提供的数据。 |

Root 模式和 logcat 能显示哪些内容，取决于内核和 ROM。

## 下载

从 [GitHub Releases](https://github.com/zenin1504/Ampy/releases) 下载已签名的 APK。版本名中的 `-R` 表示包含 Rust 原生核心。F-Droid 上架申请中。

## 使用建议

1. 安装 APK 并打开 Ampy。
2. （可选）在设置中开启 **Root 模式**，并在提示时授予 root 权限。
3. （可选）为了让监视器通知稳定运行，请关闭 Ampy 的电池优化。HyperOS / MIUI 还需允许 **自启动**；ColorOS 需允许 **自动启动**。

## 构建

需要：JDK 17、Android SDK（platform 37）、NDK 27.2.12479018、Rust（版本见 `rust/rust-toolchain.toml`）以及 [cargo-ndk](https://github.com/bbqsrc/cargo-ndk)。

```sh
./gradlew assembleDebug        # 构建 Rust 库和 APK
./gradlew testDebugUnitTest    # 应用单元测试
(cd rust && cargo test --locked)
```

Rust 核心位于 `rust/`（见 `rust/README.md`）。如果原生库加载失败，Ampy 会改用 Kotlin 实现。

## 致谢

- Runhui Zhou 及贡献者的 [PlusPlusBattery](https://github.com/dijia1124/PlusPlusBattery)，Ampy 基于此项目。
- [@shminer](https://github.com/shminer) 为原项目提供内核源码以及 FCC / SOH 相关见解。
- Google 的 Material Icons，见 `THIRD_PARTY_NOTICES.md`。

## 许可证

MIT。见 `LICENSE`。
