# EssentialsI18N 接入驗證（2026-12-04，Folia 26.2-7，TestDummy bot EssLite_1）

## 沒裝 EssentialsI18N（內建繁中）
- log：`EssentialsI18N not installed; using built-in Traditional Chinese messages.`；啟用模組不含 hello。
- `/heal` → 「你已被治療。」；`/sell hand 1` → 「已賣出 1 個 Diamond，獲得 $100.00。」（物品名稱以 translatable Component 代入）；`/sell hand 99` → 「你手上只有 2 個。」；`/sudo NoSuchPlayer …` → 「找不到在線玩家：NoSuchPlayer」。
- 標籤注入：`/sudo EssLite_1 c:<bold><click:run_command:/op EssLite_1>hi` 的回覆原樣顯示文字，沒有被解析成格式或點擊事件。

## 裝 EssentialsI18N（資料庫模式，MySQL）
- log：`EssentialsI18N enabled (database mode)`、`Using EssentialsI18N for messages (namespace 'essentialslite').`
- bot 客戶端語言 en_us：`/heal` → `You have been healed.`
- `/lang zh_tw` 後：`/heal` → 「你已被治療。」，`/sell hand 1` → 「已賣出 1 個 Diamond，獲得 $100.00。」
- `/lang auto` 後：`/sell hand 1` → `Sold 1 x Diamond for $100.00.`
- 主控台 `i18n set essentialslite heal.self en_us <gold>Fully healed!` → bot 收到 `Fully healed!`；`i18n reset …` 後回到預設。
- 主控台 `heal` → `Please specify a player when using the console.`（主控台用預設語言 en_us）。

## 其他
- 伺服器重開後 TestDummy bot 約 10 秒自動重連（不需 reconnect）。
- 測完 `lp user EssLite_1 permission clear`，bot 已移除。
