# Hello 模組驗證（Folia 26.2-7）

| 日期 | 情境 | 結果 |
|------|------|------|
| 2026-11-26 | 預設 config（`hello.enabled: false`） | log：`No modules enabled...`；console `hello` → `Unknown or incomplete command` |
| 2026-11-26 | 改成 `enabled: true` 並重啟 | log：`Enabled modules: hello`；console `hello` → `Hello, Rcon!` |
| 2026-11-27 | 玩家 EssLite_1 執行 `/hello`（TestDummy bot） | 收到 `Hello, EssLite_1!` |
| 2026-11-27 | `lp user EssLite_1 permission set essentialslite.hello false` 後執行 | 收到 `Unknown or incomplete command`；同時 EssLite_2 仍可使用 |
| 2026-11-27 | `permission unset` 還原後執行 | 收到 `Hello, EssLite_1!`（不用重新登入） |
