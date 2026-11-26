# 開發說明

> 最後修改：2026-11-26 ｜ 基於 commit：`a3139cb`

## 目標平台
- 伺服器：Folia 26.2（測試 core：`folia-26.2-7`）。
- Folia API 沒有 26.2 版本，因此相依 `io.papermc.paper:paper-api:26.2.build.135-stable`（`provided`），並在 `paper-plugin.yml` 宣告 `folia-supported: true`。
- 寫程式時必須遵守 Folia 的 region 執行緒模型：不可使用 `BukkitScheduler`，改用 `GlobalRegionScheduler`、`RegionScheduler`、`EntityScheduler` 或 `AsyncScheduler`。
- Java 25（`maven.compiler.release=25`）。

## 專案結構
- `pom.xml`：Maven 建置；`src/main/resources` 開啟 resource filtering，`${project.version}` 會帶入版本號。
- `src/main/resources/paper-plugin.yml`：Paper plugin 描述檔。
- `src/main/java/com/sparxilium/essentialslite/EssentialsLite.java`：主類別；指令透過 `LifecycleEvents.COMMANDS` 以 Brigadier 註冊。

## 測試環境
- 測試伺服器由 ABMPT MCP 管理，instance 名稱 `essentialslite`。
- 一起部署的插件：ViaVersion、ViaBackwards（讓 1.21.11 測試 bot 連線）、LuckPerms、VaultUnlocked、FreedomChat、NextEco。
- 插件只要支援 SQL，一律使用 MySQL（帳號在本機 `reference-only/.env`，不進版控），各插件以 table prefix 區分。
- 測試 bot 使用 `yuniko-software/minecraft-mcp-server`，帳號 `EssLite_1`、`EssLite_2`；只支援離線登入，因此測試伺服器設定 `online-mode=false`。
