# 接入 EssentialsI18N（2026-12-04）

- 使用者要求嘗試接入 `C:\code\EssentialsI18N`（多語系服務插件，提供 `essentialsi18n-api`）。
- 做法（自行決定，已告知使用者）：
  - **選用相依**：`paper-plugin.yml` 宣告 `EssentialsI18N`（`required: false`、`load: BEFORE`、`join-classpath: true`）。沒裝時退回內建繁體中文，EssentialsLite 仍可單獨使用。
  - API 類別只在 `I18nTextSource` 使用；`Messages` 先檢查插件是否存在才建立它，避免沒裝時載入 API 類別。
  - namespace `essentialslite`；主控台用 I18N 的預設語言。
  - 內建模式的格式化方式與 EssentialsI18N 相同（字串 unparsed、Component 原樣），兩種模式行為一致。
  - sellHand 的退款錯誤改成訊息 key（`sell.error-*`）；經濟插件回傳的錯誤文字則原樣顯示。
- API 原本要先在 EssentialsI18N 專案 `mvn -pl api -am install`；2026-12-07 改用使用者提供的 Reposilite repo `https://m1-repo.sparxilium.com/snapshots`（使用者貼的 URL 是 `/<repository>` 佔位，實測只有 `snapshots` 有此 artifact），版本 `1.0.0-SNAPSHOT`，不再需要本機 install。
- 測試伺服器上的 EssentialsI18N 用 `.env` 的 MySQL；2026-12-07 升到 1.0.0（設定改為 `storage:` 格式，見 `verification/i18n-integration.md`），2026-12-08 升到 1.0.1。

## 改用 JSON 語言檔（2026-12-08）
- 使用者：API 改用 `1.0.1-SNAPSHOT`，「語言使用JSON方式」，參考 EssentialsI18N 的 JSON 範例（`testplugin/.../json/`）。
- 原本文本寫在 `DefaultTexts.java` 的兩份 Map、參數是位置 `{0}`；改成 `src/main/resources/lang/en_us.json`、`zh_tw.json`，參數改為具名 `{player}`、`{count}`、`{amount}`…（跟範例的 JSON 寫法一致），`DefaultTexts` 刪除。
- 有 EssentialsI18N：`namespace("essentialslite").registerResources(I18nTextSource.class, "lang")`。
- 沒有 EssentialsI18N：`BuiltinTextSource` 用 Paper 內建的 Gson 讀同一組 JSON（巢狀 key 以 `.` 接、陣列以換行接，同 EssentialsI18N），繁中為主、英文補缺。
- 呼叫端用自己的 `MessageArg`（`Messages.arg(...)`），不直接用 API 的 `Arg`，因為 EssentialsI18N 是選用相依。
- sudo 的單人／全體兩種訊息：指令用 `{command}`、發言用 `{message}`。
- pom 的 resources filtering 排除 `lang/**`（EssentialsI18N 文件的提醒）。
