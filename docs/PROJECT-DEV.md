# 開發說明

> 最後修改：2026-11-28 ｜ 基於 commit：`8be7863`

## 目標平台
- 伺服器：Folia 26.2（測試 core：`folia-26.2-7`）。
- Folia API 沒有 26.2 版本，因此相依 `io.papermc.paper:paper-api:26.2.build.135-stable`（`provided`），並在 `paper-plugin.yml` 宣告 `folia-supported: true`。
- 寫程式時必須遵守 Folia 的 region 執行緒模型：不可使用 `BukkitScheduler`，改用 `GlobalRegionScheduler`、`RegionScheduler`、`EntityScheduler` 或 `AsyncScheduler`。
- Java 25（`maven.compiler.release=25`）。

## 專案結構
- `pom.xml`：Maven 建置；`src/main/resources` 開啟 resource filtering，`${project.version}` 會帶入版本號。
- `src/main/resources/paper-plugin.yml`：Paper plugin 描述檔。
- `src/main/resources/config.yml`：預設設定，所有模組 `enabled: false`。
- `src/main/java/com/sparxilium/essentialslite/EssentialsLite.java`：主類別；建立 `ModuleManager`，並在 `LifecycleEvents.COMMANDS` 交給它註冊指令。
- `module/Module.java`：模組介面（`id`、`enable`、`registerCommands`、`disable`）。
- `module/ModuleManager.java`：讀 `modules.<id>.enabled`，只啟用設為 true 的模組，只替它們註冊指令。
- `module/<id>/`：各模組，例如 `module/hello/HelloModule.java`、`module/sudo/SudoModule.java`、`module/sellhand/`。
- 模組自己的設定檔放在 jar 的 `src/main/resources/module/<模組>/`，模組啟用時才複製到資料夾（例如 `module/sellHand/worth.yml`）。
- 啟動時會把新版本加入的模組 key 補進使用者的 config.yml（`copyDefaults`），新模組一樣預設停用。

## 相依
- VaultUnlockedAPI `2.20`（`provided`，repo `https://repo.codemc.io/repository/creatorfromhell/`）。`paper-plugin.yml` 以選用相依宣告 `Vault`。
- 只有 sellHand 用到；Vault 相關類別只放在 `VaultPayout`，沒裝 VaultUnlocked 時不會被載入。

## Folia 執行緒
- sudo：目標玩家的指令／發言排到目標的 `EntityScheduler`。
- sellHand：在玩家的 `EntityScheduler` 扣物品 → `AsyncScheduler` 存錢 → 回玩家的 `EntityScheduler` 回報或退回物品。

## 新增模組
1. 在 `module/<id>/` 建立實作 `Module` 的類別，`id()` 回傳 config 用的名稱。
2. 在 `EssentialsLite#onEnable` 的模組清單加上它。
3. 在 `config.yml` 的 `modules:` 加上 `<id>: enabled: false`（預設一律停用）。
4. 指令用 `.requires(src -> src.getSender().hasPermission(...))` 檢查權限，權限名稱 `essentialslite.<功能>`。
5. 在 `paper-plugin.yml` 宣告權限，並加進 `essentialslite.*` 的 `children`。
6. 更新 README 的模組表。

改 config 要重啟伺服器才生效（Folia 不支援 plugin reload）。

## 測試環境
- 測試伺服器由 ABMPT MCP 管理，instance 名稱 `essentialslite`。
- 一起部署的插件：ViaVersion、ViaBackwards（讓測試 bot 的舊版客戶端連線）、LuckPerms、VaultUnlocked、FreedomChat、NextEco。
- 插件只要支援 SQL，一律使用 MySQL（帳號在本機 `reference-only/.env`，不進版控），各插件以 table prefix 區分。
- 測試 bot 使用 ABMPT-TestDummy MCP（`.mcp.json` 的 `testdummy`），用 `bot-create` 建立 `EssLite_1`、`EssLite_2`；只支援離線登入，因此測試伺服器設定 `online-mode=false`。可讀到系統訊息，指令回覆與權限都能直接驗證。
