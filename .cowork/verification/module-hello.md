# Hello 模組驗證（2026-11-26，Folia 26.2-7）

| 情境 | 結果 |
|------|------|
| 預設 config（`hello.enabled: false`） | log：`No modules enabled...`；console `hello` → `Unknown or incomplete command` |
| 改成 `enabled: true` 並重啟 | log：`Enabled modules: hello`；console `hello` → `Hello, Rcon!` |
| 玩家（bot）執行 `/hello` | 未測：重啟後 bot 卡在 connecting，需使用者手動 Reconnect |
