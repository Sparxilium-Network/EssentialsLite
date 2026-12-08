# 開發說明

> 最後修改：2026-12-08 ｜ 基於 commit：`05c9123`

## 目標平台
- 伺服器：Folia 26.2（測試 core：`folia-26.2-7`）。
- Folia API 沒有 26.2 版本，因此相依 `io.papermc.paper:paper-api:26.2.build.135-stable`（`provided`），並在 `paper-plugin.yml` 宣告 `folia-supported: true`。
- 寫程式時必須遵守 Folia 的 region 執行緒模型：不可使用 `BukkitScheduler`，改用 `GlobalRegionScheduler`、`RegionScheduler`、`EntityScheduler` 或 `AsyncScheduler`。
- Java 25（`maven.compiler.release=25`）。

## 授權與版控
- 授權：GNU AGPL-3.0（`LICENSE`，`pom.xml` 標示 `AGPL-3.0-or-later`）。
- Git 使用 SHA-256 物件格式（`git rev-parse --show-object-format` 應為 `sha256`）。remote：`https://github.com/Sparxilium-Network/EssentialsLite.git`（SHA-256 repo）。

## 專案結構
- `pom.xml`：Maven 建置；`src/main/resources` 開啟 resource filtering，`${project.version}` 會帶入版本號。
- `src/main/resources/paper-plugin.yml`：Paper plugin 描述檔。
- `src/main/resources/config.yml`：預設設定，所有模組 `enabled: false`。
- `src/main/java/com/sparxilium/essentialslite/EssentialsLite.java`：主類別；建立 `ModuleManager`，並在 `LifecycleEvents.COMMANDS` 交給它註冊指令。
- `module/Module.java`：模組介面（`id`、`enable`、`registerCommands`、`disable`）。
- `module/ModuleManager.java`：讀 `modules.<id>.enabled`，只啟用設為 true 的模組，只替它們註冊指令。
- `i18n/Messages.java`：所有玩家訊息的入口（`Messages.send(收件者, key, 參數...)`）。有 EssentialsI18N 時走 `I18nTextSource`（依玩家語言），否則走 `BuiltinTextSource`（繁體中文）。
- `src/main/resources/lang/en_us.json`、`zh_tw.json`：所有訊息文本（MiniMessage，參數是具名的 `{player}`…）。有 EssentialsI18N 時以 `registerResources` 註冊；沒有時 `BuiltinTextSource` 直接讀同一組檔案。
- `i18n/MessageArg.java`：具名參數（`Messages.arg("player", 名稱)`），本插件自己的型別，沒裝 EssentialsI18N 也能用；`I18nTextSource` 轉成 API 的 `Arg`。
- `module/PlayerArgs.java`：玩家名稱參數的補全與查詢（找不到時回報）。
- `module/PlayerActionModule.java`：`/<指令> [玩家]` 類模組的基底（heal、feed、ice），自動處理 `.others` 權限、主控台、離線與死亡。
- `module/<id>/`：各模組，例如 `module/sudo/SudoModule.java`、`module/sellhand/`。
- 模組自己的設定檔放在 jar 的 `src/main/resources/module/<模組>/`，模組啟用時才複製到資料夾（例如 `module/sellHand/worth.yml`）。
- 啟動時會把新版本加入的模組 key 補進使用者的 config.yml（`copyDefaults`），新模組一樣預設停用。

## 註解與 Javadoc
- 所有註解都寫中英雙語：英文在前、繁體中文在後。
- Javadoc：英文說明 → `<p>` → 中文說明；`@param`、`@return` 寫成「英文 / 中文」。單行的欄位說明可寫成 `/** English. / 中文。 */`。
- 行內註解：英文一行 `// ...`，下一行中文 `// ...`。
- 每個類別、建構子、方法（含 private）與欄位都要有 Javadoc；`@Override` 的方法沿用介面的說明。
- YAML 資源檔（config.yml、paper-plugin.yml、worth.yml）的註解同樣英文一行、中文一行。
- 檢查：`mvn javadoc:javadoc -Dshow=private -Ddoclint=all` 應該沒有任何警告。
- server log 與指令的 description 維持英文。

## 相依
- VaultUnlockedAPI `2.20`（`provided`，repo `https://repo.codemc.io/repository/creatorfromhell/`）。`paper-plugin.yml` 以選用相依宣告 `Vault`。
- 只有 sellHand 用到；Vault 相關類別只放在 `VaultPayout`，沒裝 VaultUnlocked 時不會被載入。
- EssentialsI18N API `1.0.1-SNAPSHOT`（`provided`，選用相依，repo `https://m1-repo.sparxilium.com/snapshots`）。API 類別只放在 `I18nTextSource`，沒裝 EssentialsI18N 時不會被載入。

## 訊息
- 不要在程式裡寫死玩家看得到的文字，一律用 `Messages.send(收件者, key, arg("名稱", 值)...)`／`Messages.get(...)`（`import static ...Messages.arg`），並在 `lang/en_us.json` 與 `lang/zh_tw.json` 都加上 key。
- 字串參數會當純文字代入（不解析 MiniMessage 標籤），可以直接放玩家輸入；`Component` 參數原樣插入（例如物品名稱 `Component.translatable(...)`）。
- `PlayerActionModule` 子類固定使用 `<指令>.self`、`<指令>.done`、`<指令>.dead` 三個 key。
- server log 維持英文，不走 `Messages`。
- 參數一律具名，名稱規則 `[a-z][a-z0-9_]{0,31}`；文本裡沒有對應參數的 `{name}` 原樣顯示。
- 語言檔是嚴格 JSON（不能寫註解、尾逗號），依模組用空行分段；兩個檔案的 key 必須一致。
- `pom.xml` 對 resources 開了 filtering，但 `lang/**` 已排除，文本中的 `${...}` 不會被替換。

## Folia 執行緒
- sudo：目標玩家的指令／發言排到目標的 `EntityScheduler`。
- sellHand：在玩家的 `EntityScheduler` 扣物品 → `AsyncScheduler` 存錢 → 回玩家的 `EntityScheduler` 回報或退回物品。
- heal／feed／ice／burn／lightning <玩家>：在目標玩家的 `EntityScheduler` 上修改狀態。
- lightning（看著的方塊）與 nuke：落點可能在別的 region，用 `RegionScheduler` 依落點位置執行。
- nuke 的 TNT 帶 PDC 標記 `essentialslite:nuke`；`EntityExplodeEvent` 清空 `blockList()`，`HangingBreakByEntityEvent` 取消，所以不破壞方塊、展示框與畫。

## 新增模組
1. 在 `module/<id>/` 建立實作 `Module` 的類別，`id()` 回傳 config 用的名稱；註解與 Javadoc 依上面的雙語規則。
2. 在 `EssentialsLite#onEnable` 的模組清單加上它。玩家訊息加到 `lang/en_us.json` 與 `lang/zh_tw.json`。
3. 在 `config.yml` 的 `modules:` 加上 `<id>: enabled: false`（預設一律停用）。
4. 指令用 `.requires(src -> src.getSender().hasPermission(...))` 檢查權限，權限名稱 `essentialslite.<功能>`。
5. 在 `paper-plugin.yml` 宣告權限，並加進 `essentialslite.*` 的 `children`；config.yml 的模組說明寫中英雙語。
6. 更新 README 的模組表。

改 config 要重啟伺服器才生效（Folia 不支援 plugin reload）。

## 測試環境
- 測試伺服器由 ABMPT MCP 管理，instance 名稱 `essentialslite`。
- 一起部署的插件：ViaVersion、ViaBackwards（讓測試 bot 的舊版客戶端連線）、LuckPerms、VaultUnlocked、FreedomChat、NextEco、EssentialsI18N 1.0.1（`storage.type: mysql`，同一個 MySQL，table prefix `essentialsi18n_`；1.0.x 的權限全部預設 false，bot 用 `/lang` 要給 `essentialsi18n.lang`）。
- 插件只要支援 SQL，一律使用 MySQL（帳號在本機 `reference-only/.env`，不進版控），各插件以 table prefix 區分。
- 測試 bot 使用 ABMPT-TestDummy MCP（`.mcp.json` 的 `testdummy`），用 `bot-create` 建立 `EssLite_1`、`EssLite_2`；只支援離線登入，因此測試伺服器設定 `online-mode=false`。可讀到系統訊息，指令回覆與權限都能直接驗證。
- Folia 的主控台不能跑 `clone`、`execute if block` 等跨 region 指令，而且 `effect clear` 不論成功與否都回報 Removed。要檢查世界或玩家狀態時，暫時給 bot 對應的 `minecraft.command.*` 權限，讓 bot 自己執行（例如 `execute if entity @a[nbt=...]`、`fill ... replace air` 看填了幾格）。
