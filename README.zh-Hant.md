# Ampy

[简体中文](./README.zh.md) | 繁體中文 | [English](./README.md)

Ampy 是一款適用於 Android 7.0+（API 24+）的輕量電池資訊應用程式，主要針對小米 / Redmi / POCO 手機最佳化，其他裝置同樣可用。它是 Runhui Zhou 的 [PlusPlusBattery](https://github.com/dijia1124/PlusPlusBattery) 的分支。

## 功能

- **即時電池讀數**：電量、狀態、功率、溫度、健康、循環次數、電壓和電流，並附有即時功率與溫度圖表。充電時電流為正，放電時為負。
- **電池監視器**：在通知列或懸浮視窗中顯示所選讀數，顯示哪些項目由你決定。
- **循環次數歷史**：每天自動或手動記錄循環次數，並可匯出為 CSV。
- **Logcat 電池資料**（實驗性）：讀取部分 ROM 輸出到 logcat 的電池資料。支援小米、一加 / OPPO / realme、摩托羅拉，以及通用備援解析。開啟 Root 模式後透過 su 讀取。
- **Root 模式**（選用）：顯示核心在 `/sys/class/power_supply` 下提供的所有數值，適用於任何裝置：
  - 根據滿充容量與設計容量計算的真實電池健康度，以及循環次數和電池晶片本身回報的健康度（如有）
  - 易讀的單位（V、mA、mAh、°C、小時），下方保留原始數值
  - 醒目顯示自上次重新整理以來變化的數值
  - 搜尋所有數值，並可將完整資料以文字分享
- **HyperOS 風格介面**，帶懸浮液態玻璃分頁列，淺色和深色皆為中性灰色主題。

## 裝置支援

| 裝置 | 支援情況 |
| --- | --- |
| 小米 / Redmi / POCO | 主要目標。專用 logcat 解析器，監視器通知更穩定。 |
| 一加 / OPPO / realme | 保留 PlusPlusBattery 原有的 logcat 解析。 |
| 其他 Android 裝置 | 標準讀數皆可用；Root 模式和備援解析取決於核心或 ROM 提供的資料。 |

Root 模式和 logcat 能顯示哪些內容，取決於核心和 ROM。

## 下載

從 [GitHub Releases](https://github.com/zenin1504/Ampy/releases) 下載已簽署的 APK。版本名稱中的 `-R` 表示包含 Rust 原生核心。F-Droid 上架申請中。

## 使用建議

1. 安裝 APK 並開啟 Ampy。
2. （選用）在設定中開啟 **Root 模式**，並在提示時授予 root 權限。
3. （選用）為了讓監視器通知穩定運作，請關閉 Ampy 的電池最佳化。HyperOS / MIUI 還需允許 **自動啟動**；ColorOS 需允許 **自動啟動**。

## 建置

需要：JDK 17、Android SDK（platform 37）、NDK 27.2.12479018、Rust（版本見 `rust/rust-toolchain.toml`）以及 [cargo-ndk](https://github.com/bbqsrc/cargo-ndk)。

```sh
./gradlew assembleDebug        # 建置 Rust 程式庫和 APK
./gradlew testDebugUnitTest    # 應用程式單元測試
(cd rust && cargo test --locked)
```

Rust 核心位於 `rust/`（見 `rust/README.md`）。如果原生程式庫載入失敗，Ampy 會改用 Kotlin 實作。

## 致謝

- Runhui Zhou 及貢獻者的 [PlusPlusBattery](https://github.com/dijia1124/PlusPlusBattery)，Ampy 以此專案為基礎。
- [@shminer](https://github.com/shminer) 為原專案提供核心原始碼以及 FCC / SOH 相關見解。
- Google 的 Material Icons，見 `THIRD_PARTY_NOTICES.md`。

## 授權

MIT。見 `LICENSE`。
