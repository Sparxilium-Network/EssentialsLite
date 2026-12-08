# 測試伺服器（2026-11-26）

- ABMPT instance `essentialslite`：core `folia-26_2-7`、記憶體 4G（使用者指定）、Java 25、game port 65000（2026-12-02 ABMPT 重新設定後重建；原本是 65001）。建立時帶 `default_plugins: []`，插件全部用 `reference-only/` 的版本。
- 26.3 core 會讓 bot 被 `invalid_player_movement` 踢出，所以用 26.2。
- 部署插件：ViaVersion、ViaBackwards、LuckPerms 5.5.71、VaultUnlocked、FreedomChat 1.7.9、NextEco（2026-11-28 換成支援 VaultUnlocked 的版本，權限全部預設 false）+ EssentialsI18N（2026-12-04 起，MySQL；2026-12-07 升到 1.0.0，設定改為 `storage.type: mysql`；2026-12-08 升到 1.0.1，設定不變）+ EssentialsLite。不裝 WorldEdit（使用者決定）。ABMBT-UUID-Convert 已移除（會造成登入錯誤）。
- `server.properties`：`online-mode=false`（bot 只能離線登入）、`enforce-secure-profile=false`（使用者要求關閉聊天簽名驗證）。
- 資料庫規則（使用者要求）：插件只要支援 SQL 就一律用 MySQL，帳號用本地 `reference-only/.env`；各插件以 table prefix 區分（`nexteco_`、`luckperms_`），共用同一資料庫。
- 密碼以腳本從 `.env` 讀取後直接呼叫 ABMPT MCP 寫入，不經對話。
