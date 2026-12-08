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

## EssentialsI18N 1.0.0（2026-12-07）
- EssentialsLite 改用 repo 上的 API `1.0.0-SNAPSHOT` 編譯；伺服器部署 EssentialsI18N 1.0.0（本機 `C:\code\EssentialsI18N` 建置的 `EssentialsI18N-Paper-1.0.0.jar`）。
- 1.0.0 的設定檔格式改了：`database:` → `storage:`（`type: mysql` + `mysql:` 子區段）。舊格式不會自動轉換，只會警告並改用 SQLite，所以升級時要手動改寫設定（密碼仍由腳本從 `.env` 寫入）。
- 1.0.0 權限全部預設 false（含 OP），bot 使用 `/lang` 要給 `essentialsi18n.lang`。
- log：`Using MySQL storage …`、`EssentialsI18N enabled (database mode)`、`Using EssentialsI18N for messages (namespace 'essentialslite').`，沒有錯誤。
- bot（en_us）：`/heal` → `You have been healed.`；`/sell hand 1` → `Sold 1 x Diamond for $100.00.`
- `/lang zh_tw` → `/sell hand 1` → 「已賣出 1 個 Diamond，獲得 $100.00。」
- 主控台 `i18n set essentialslite heal.self zh_tw <gold>血量全滿！` → bot 收到「血量全滿！」；伺服器重開後語言選擇與覆寫都還在（MySQL）；`i18n reset` 後回到「你已被治療。」；`/lang auto` 清除選擇。
- 主控台 `heal` → `Please specify a player when using the console.`；`sudo EssLite_1 c:<red><click:run_command:/op EssLite_1>hi` 的回覆原樣顯示標籤。
- 測完 `lp user EssLite_1 permission clear`，bot 已移除。

## EssentialsI18N 1.0.1＋JSON 語言檔（2026-12-08）
- 從空的 local repo 建置：API `1.0.1-SNAPSHOT` 由 M1 snapshots 下載；jar 內含 `lang/en_us.json`、`lang/zh_tw.json`；private 層級 doclint 0 警告。
- 伺服器部署 EssentialsI18N 1.0.1（`C:\code\EssentialsI18N` 建置的 jar），啟動 0 error；log `Using EssentialsI18N for messages (namespace 'essentialslite').`
- bot（en_us）：`/burn EssLite_1 3` → `Set EssLite_1 on fire for 3 second(s).`；`/heal NoSuchGuy` → `Player not online: NoSuchGuy`；`/sudo EssLite_1 c:…` → `EssLite_1 is protected and cannot be sudo'd.`
- `/lang zh_tw`：`/sell hand 5`（手上 2 個）→「你手上只有 2 個。」；`/sell hand 1` →「已賣出 1 個 Diamond，獲得 $100.00。」（Component 參數正常）；`/heal` →「你已被治療。」
- 主控台 `nuke *` → `Nuked 1 player(s).`
- 暫時移除 EssentialsI18N 重開（內建模式）：log `EssentialsI18N not installed; using built-in Traditional Chinese messages.`；`/burn` →「已讓 EssLite_1 燃燒 2 秒。」；`/sell hand 1` →「已賣出 1 個 Diamond，獲得 $100.00。」
- 之後重新部署 EssentialsI18N 1.0.1；`/lang auto`、`lp user EssLite_1 permission clear`，bot 已移除。
