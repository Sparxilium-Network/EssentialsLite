# 模組化設計（2026-11-26）

- 使用者需求：類似 Essentials，但所有功能預設停用；在 config 啟用的模組才載入、才註冊指令。
- 做法：
  - `Module` 介面（`id`、`enable`、`registerCommands`、`disable`）。
  - `ModuleManager` 在 `onEnable` 讀 `modules.<id>.enabled`（預設 false），只啟用設為 true 的模組。
  - `LifecycleEvents.COMMANDS` 只替已啟用的模組註冊 Brigadier 指令。
- 改設定要重啟伺服器才生效（Folia 不支援 plugin reload）。目前沒有做執行中切換模組。
- 單一模組啟用失敗只記 log，不影響其他模組。config 裡有不認識的模組名稱會發出警告。
- 每個模組的指令都用 `.requires(hasPermission)` 檢查權限；權限宣告在 `paper-plugin.yml`（`essentialslite.<功能>`，`essentialslite.*` 給 OP）。
- 驗證結果見 `verification/module-hello.md`。
