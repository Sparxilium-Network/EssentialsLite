# 測試伺服器（2026-11-26）

- ABMPT instance `essentialslite`：core `folia-26_2-7`、記憶體 4G（使用者指定）、Java 25、game port 65001。
- 26.3 core 會讓 bot 被 `invalid_player_movement` 踢出，所以用 26.2。
- 部署插件：使用者提供的 `reference-only/` 中除 WorldEdit 外全部（ViaVersion、ViaBackwards、LuckPerms 5.5.71、VaultUnlocked、FreedomChat 1.7.9、NextEco、ABMBT-UUID-Convert）+ EssentialsLite。ABMBT-UUID-Convert 已於 2026-11-26 依使用者要求移除。
- LuckPerms 目前 storage-method 為預設 h2（本機檔案），尚未接 MySQL。
- `server.properties`：`online-mode=false`（bot 只能離線登入）、`enforce-secure-profile=false`（使用者要求關閉聊天簽名驗證）。
- NextEco 改用本地 `.env` 的 MySQL；密碼以腳本從 `.env` 讀取後直接送 ABMPT，不經對話。table-prefix 維持 `nexteco_`。
