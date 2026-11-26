# 測試伺服器驗證（2026-11-26）

- 插件皆正常載入：EssentialsLite、NextEco（Paper plugins）；FreedomChat、LuckPerms、Vault、ViaBackwards、ViaVersion（Bukkit）。
- EssentialsLite：log 出現 `Hello, world! EssentialsLite enabled.`；console 執行 `hello` 回 `Hello, Rcon!`；EssLite_1 執行 `/hello` 有 log 紀錄（bot 的 read-chat 不顯示無發送者前綴的系統訊息，看不到回覆）。
- NextEco：MySQL 連線成功（設定 DB 前的首次初始化因預設 host 失敗，屬預期）。
- NextEco 轉帳：EssLite_1、EssLite_2 初始各 $1000；EssLite_1 `/pay EssLite_2 100` → 雙方收到成功訊息，餘額 $900 / $1100。通過。
- FreedomChat：1.7.8 只支援 protocol 775（26.1），已換 1.7.9（api-version 26.2），不再有 protocol 警告。
- ABMBT-UUID-Convert 會造成玩家登入時的錯誤（使用者確認是該插件的問題），已移除；移除後 EssLite_1 登入無錯誤，UUID 不變。
- LuckPerms 改用 MySQL（.env 帳號）：log `Loading storage provider... [MYSQL]`、`luckperms-hikari - Start completed`、messaging service `[SQL]`。
- bot2 在伺服器重開後常卡在 connecting（伺服器無連線紀錄），需使用者在 /mcp 重連。
