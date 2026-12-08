# 模組化設計（2026-11-26 起）

## 架構
- 使用者需求：類似 Essentials，但所有功能預設停用；在 config 啟用的模組才載入、才註冊指令。
- `Module` 介面（`id`、`enable`、`registerCommands`、`disable`）；`ModuleManager` 在 `onEnable` 讀 `modules.<id>.enabled`（預設 false），只啟用設為 true 的模組，`LifecycleEvents.COMMANDS` 只替它們註冊 Brigadier 指令。
- 改設定要重啟伺服器才生效（Folia 不支援 plugin reload），沒有做執行中切換。
- 單一模組啟用失敗只記 log，不影響其他模組；config 裡有不認識的模組名稱會發出警告。
- 每個指令都用 `.requires(hasPermission)` 檢查權限，權限宣告在 `paper-plugin.yml`（`essentialslite.<功能>`）。權限變更立即生效，玩家不用重新登入（2026-11-27 驗證）。
- 模組專屬設定檔放 `module/<模組>/`（使用者指定，例如 `module/sellHand/worth.yml`），模組啟用時才產生。
- 訊息一律走 `Messages`（EssentialsI18N 或內建繁中，見 `decisions/i18n-integration.md`）。

## 現有模組
- **sudo**：支援 `*`（使用者要求），需 `essentialslite.sudo.all`；跳過執行者與有 `sudo.exempt` 的玩家。
- **sellHand**（使用者指定）：只做 `/sell hand`；經濟一律走 VaultUnlocked API；自訂名稱可賣、照原價；附魔與耐久損耗不可賣。lore、內容物等其他特殊資料也不可賣（防刷錢，預設做法）。
- **lightning、nuke、burn、ice、heal、feed**（2026-12-01 使用者要求）：行為參考 EssentialsX。nuke 的 TNT 不破壞方塊、展示框、畫（使用者要求），但會傷害生物。
- hello 範例模組已於 2026-12-04 移除（使用者要求；也避免與 EssentialsI18N 的 `/hello` 撞名）。

## 待使用者確認的預設做法（2026-12-01）
- 這六個模組的權限全部預設 OP（其他模組中只有 sellHand 的 `sell.hand` 預設所有人）；對別人使用要 `.others`（burn、nuke 本來就是對別人，沒有 `.others`）。
- `/nuke` 必須指定 `<玩家>` 或 `*`（EssentialsX 不帶參數就是全部玩家）。
- `/heal` 只移除負面效果，保留正面效果（EssentialsX 會全部移除）。
- `/ice` 與 EssentialsX 相同：凍結值設到最大，幾秒後自然消退。
