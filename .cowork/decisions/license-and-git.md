# 授權與版控格式（2026-12-06）

- 使用者指定授權：GNU AGPL-3.0。根目錄 `LICENSE` 為 AGPL v3 全文（與 NextEco 相同的官方文本），`pom.xml` 標示 `AGPL-3.0-or-later`。
- 使用者指定 Git 物件格式 SHA-256。原本的 repo 是 SHA-1、只有本機 commit、沒有 remote，因此用 `git fast-export --all | git fast-import` 匯入新的 `--object-format=sha256` repo；12 個 commit 的作者、時間、訊息與每個檔案內容都比對過相同，只有 commit hash 改變（例如 `f9fadf7` → `e58c2de`）。
- 2026-12-06 remote 設為 `https://github.com/Sparxilium-Network/EssentialsLite.git`（SHA-256 repo，fetch 正常）。遠端原本只有 Initial commit（內容與本地相同的 LICENSE），以 `--allow-unrelated-histories` 合併，沒有實際衝突。
