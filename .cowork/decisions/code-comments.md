# 中英雙語註解與 Javadoc（2026-12-08）

- 使用者要求：整個插件的註解都做中英雙語，加上 Javadoc `@param`，Javadoc 也盡量雙語。
- 格式（自行決定）：Javadoc 英文 → `<p>` → 繁中；`@param`／`@return` 寫「英文 / 中文」；行內註解英文一行、中文一行；YAML 資源檔同樣英文一行、中文一行。
- 範圍：所有 Java 類別、建構子、方法（含 private）、欄位與 YAML 資源檔。為了讓 Javadoc 完整，模組與主類別加上明確的無參數建構子（行為不變）。
- 驗證：`mvn javadoc:javadoc -Dshow=private -Ddoclint=all` 零警告；`mvn package` 通過。只改註解與空建構子，未重新部署到測試伺服器。
- 規則寫在 `docs/PROJECT-DEV.md` 的「註解與 Javadoc」。
