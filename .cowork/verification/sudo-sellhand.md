# sudo／sellHand 驗證（2026-11-28，Folia 26.2-7，TestDummy bot）

> 下方 sudo 測試用的 `/hello` 是當時的範例模組（2026-12-04 已移除）；當時訊息還是寫死繁中。

## sudo
| 情境 | 結果 |
|------|------|
| 沒有 `essentialslite.sudo` | `Unknown or incomplete command` |
| `/sudo EssLite_2 hello` | 執行者收到「已讓 EssLite_2 執行：/hello」，EssLite_2 收到 `Hello, EssLite_2!` |
| `/sudo EssLite_2 c:大家好` | 聊天出現 `<EssLite_2> 大家好` |
| `/sudo NoSuchPlayer hello` | 「找不到在線玩家：NoSuchPlayer」 |
| `/sudo * hello`，沒有 `sudo.all` | `Incorrect argument for command`（`*` 分支被 requires 擋下） |
| `/sudo * hello`，有 `sudo.all` | 「已讓 1 位玩家 執行：/hello」（跳過自己），EssLite_2 收到 Hello |
| EssLite_2 有 `sudo.exempt` | 單人：「EssLite_2 受到保護，不能被 sudo。」；`*`：「已讓 0 位玩家…（略過 1 位受保護的玩家）」 |
| console `sudo EssLite_1 hello` | 「已讓 EssLite_1 執行：/hello」 |

修正過的問題：`*` 不是 Brigadier `word()` 允許的字元，改成獨立的 literal 分支。

## sellHand
| 情境 | 結果 |
|------|------|
| 手上沒東西 | 「你手上沒有物品。」 |
| 石頭（不在 worth.yml） | 「這個物品不能出售。」 |
| 附魔的鑽石 | 「附魔過的物品不能出售。」 |
| 有耐久損耗的鑽石（`max_damage`+`damage`） | 「有耐久損耗的物品不能出售。」 |
| 有 lore 的鑽石 | 「這個物品帶有特殊資料，不能出售。」 |
| 有自訂名稱的鑽石 | 通過檢查（之後因沒有經濟系統停止） |
| 10 個鑽石 `/sell hand 20` | 「你手上只有 10 個。」 |
| 沒有經濟系統時 `/sell hand 2` | 「目前沒有可用的經濟系統，無法出售。」，物品沒有被扣（7 個仍在） |

### 成功賣出（2026-11-28，換上支援 VaultUnlocked 的新版 NextEco 後）
`vault-info` 顯示 Economy Legacy/Modern 都是 `NextEco [NextEco]`。起始餘額 $825.00。

| 情境 | 結果 | 餘額 |
|------|------|------|
| 5 個鑽石 `/sell hand 2` | 「已賣出 2 個 Diamond，獲得 $200.00。」 | $1025.00 |
| 剩 3 個 `/sell hand` | 「已賣出 3 個 Diamond，獲得 $300.00。」 | — |
| 自訂名稱「測試鐵錠」×4 `/sell hand` | 「已賣出 4 個 Iron Ingot，獲得 $40.00。」（照原價 10） | $1365.00 |

賣完背包為空，log 沒有錯誤。新版 NextEco 權限全部預設 false，bot 查餘額要先給 `nexteco.balance`（測完已收回）。
