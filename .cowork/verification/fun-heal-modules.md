# lightning／nuke／burn／ice／heal／feed 驗證（2026-12-01，Folia 26.2-7，TestDummy bot EssLite_1）

| 情境 | 結果 |
|------|------|
| 沒有權限 `/heal` | `Unknown or incomplete command` |
| 有 `heal` 沒有 `heal.others`：`/heal EssLite_1` | `Incorrect argument for command`（被 requires 擋下） |
| `/feed`（飽食度 6） | 「你已被餵飽。」→ 20 |
| `/heal`（血量 5.5、中毒、加速） | 「你已被治療。」→ 血量 20；`execute if entity @a[nbt={active_effects:[{id:"minecraft:poison"}]}]` 失敗、speed 仍通過 |
| 燃燒中 `/heal` | Fire 回到 -20（已滅火） |
| `/ice` | 「你被冰凍了！」 |
| 主控台 `heal`（不帶玩家） | 「主控台請指定玩家。」 |
| 主控台 `ice NoSuchPlayer` | 「找不到在線玩家：NoSuchPlayer」 |
| 主控台 `feed EssLite_1` | bot 收到「你已被餵飽。」 |
| `/burn EssLite_1 30` | 「已讓 EssLite_1 燃燒 30 秒。」，Fire 不再是 -20 |
| 往下看 `/lightning` | 閃電打在腳下，血量 20 → 15 |
| 沒有 `lightning.others` 的 `/lightning EssLite_1` | `Incorrect argument for command` |
| 有 `lightning.others` 的 `/lightning EssLite_1` | 「已用閃電擊中 EssLite_1。」，血量 20 → 12 |
| 沒有權限 `/nuke EssLite_1` | `Unknown or incomplete command` |
| `/nuke EssLite_1`（21×21 石頭地板、TNT 方塊、木板、展示框） | 「已對…投下核彈。」「核彈來襲！」，bot 被炸死；之後地板 `fill … replace air` 填 0 格、TNT 方塊沒被引爆、木板與展示框都在、TNT 實體全部炸完 |
| 對照：原版 `summon tnt` | 炸掉 9 格地板（證明只影響插件的 TNT） |
| 主控台 `nuke *` | 「已對 1 位玩家投下核彈。」，bot 收到「核彈來襲！」 |

注意：Folia 主控台不能跑 `clone`、`execute if block`；`effect clear` 經 RCON 一律回報 Removed，不能拿來驗證。改為暫時給 bot `minecraft.command.*` 權限自己檢查，測完 `lp user EssLite_1 permission clear`。
