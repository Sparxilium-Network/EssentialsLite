# EssentialsLite

> 最後修改：2026-11-28 ｜ 基於 commit：`8be7863`

Folia 26.2 用的輕量 Essentials 插件（開發中）。

## 建置

需要 JDK 25 與 Maven：

```
mvn package
```

產出檔案：`target/EssentialsLite-<version>.jar`，放進伺服器的 `plugins/` 即可。

## 模組

所有功能都是模組，**預設全部停用**。在 `plugins/EssentialsLite/config.yml` 把模組的 `enabled` 改成 `true`，重新啟動伺服器後，該模組才會載入並註冊指令。

```yaml
modules:
  hello:
    enabled: true
```

| 模組 | 指令 | 權限 | 預設權限 | 說明 |
|------|------|------|---------|------|
| `hello` | `/hello` | `essentialslite.hello` | 所有人 | 回覆 Hello 訊息（範例模組） |
| `sudo` | `/sudo <玩家> <指令>`、`/sudo <玩家> c:<訊息>` | `essentialslite.sudo` | OP | 讓玩家以自己的權限執行指令或發言 |
| `sudo` | `/sudo * <指令或 c:訊息>` | `essentialslite.sudo.all` | OP | 對所有在線玩家執行（跳過自己與受保護的玩家） |
| `sudo` | — | `essentialslite.sudo.exempt` | OP | 有此權限的玩家不能被 sudo |
| `sellHand` | `/sell hand [數量]` | `essentialslite.sell.hand` | 所有人 | 賣出主手物品，價格見 `module/sellHand/worth.yml` |

`essentialslite.*` 包含全部權限，預設給 OP。

### sellHand
- 需要 [VaultUnlocked](https://github.com/TheNewEconomy/VaultUnlockedAPI) 與一個有註冊到 VaultUnlocked 的經濟插件；沒有 VaultUnlocked 時模組不會啟用。
- 價格寫在 `plugins/EssentialsLite/module/sellHand/worth.yml`（模組第一次啟用時產生），單位是 1 個物品的價格；沒有列出的物品不能賣。
- 附魔、有耐久損耗，或帶有自訂名稱以外特殊資料（lore、內容物等）的物品不能賣。有自訂名稱的物品照原物品價格計算。
- 沒指定數量時賣掉整疊；數量超過手上數量時不賣。存錢失敗會把物品退回。

開發說明見 [docs/PROJECT-DEV.md](docs/PROJECT-DEV.md)。
