# EssentialsLite

> 最後修改：2026-12-06 ｜ 基於 commit：`e58c2de`

Folia 26.2 用的輕量 Essentials 插件（開發中）。

## 建置

需要 JDK 25 與 Maven。EssentialsI18N API 不在公開的 Maven repo，第一次建置前要先在 EssentialsI18N 專案安裝到本機：

```
cd <EssentialsI18N 專案>
mvn -pl api -am install
cd <EssentialsLite 專案>
mvn package
```

產出檔案：`target/EssentialsLite-<version>.jar`，放進伺服器的 `plugins/` 即可。

## 模組

所有功能都是模組，**預設全部停用**。在 `plugins/EssentialsLite/config.yml` 把模組的 `enabled` 改成 `true`，重新啟動伺服器後，該模組才會載入並註冊指令。

```yaml
modules:
  heal:
    enabled: true
```

| 模組 | 指令 | 權限 | 預設權限 | 說明 |
|------|------|------|---------|------|
| `sudo` | `/sudo <玩家> <指令>`、`/sudo <玩家> c:<訊息>` | `essentialslite.sudo` | OP | 讓玩家以自己的權限執行指令或發言 |
| `sudo` | `/sudo * <指令或 c:訊息>` | `essentialslite.sudo.all` | OP | 對所有在線玩家執行（跳過自己與受保護的玩家） |
| `sudo` | — | `essentialslite.sudo.exempt` | OP | 有此權限的玩家不能被 sudo |
| `sellHand` | `/sell hand [數量]` | `essentialslite.sell.hand` | 所有人 | 賣出主手物品，價格見 `module/sellHand/worth.yml` |
| `lightning` | `/lightning` | `essentialslite.lightning` | OP | 在看著的方塊（100 格內）落下閃電 |
| `lightning` | `/lightning <玩家>` | `essentialslite.lightning.others` | OP | 用閃電擊中玩家 |
| `nuke` | `/nuke <玩家>`、`/nuke *` | `essentialslite.nuke` | OP | 在玩家上方投下 5×5 的 TNT；這些 TNT **不會破壞方塊**（也不會打掉展示框、畫），但會傷害生物 |
| `burn` | `/burn <玩家> <秒數>` | `essentialslite.burn` | OP | 讓玩家燃燒（1～3600 秒） |
| `ice` | `/ice [玩家]` | `essentialslite.ice`、`essentialslite.ice.others` | OP | 讓玩家結凍（像卡在細雪裡，幾秒後自然解除） |
| `heal` | `/heal [玩家]` | `essentialslite.heal`、`essentialslite.heal.others` | OP | 補滿血量與飽食度、滅火、解除結凍、移除負面效果（保留正面效果） |
| `feed` | `/feed [玩家]` | `essentialslite.feed`、`essentialslite.feed.others` | OP | 補滿飽食度 |

`essentialslite.*` 包含全部權限，預設給 OP。指令後面的 `[玩家]` 是對別人使用，需要對應的 `.others` 權限；主控台使用時必須指定玩家。

## 多語系（EssentialsI18N，選用）

- 有安裝 EssentialsI18N 時，所有訊息依玩家的語言顯示（玩家用 `/lang` 自選 → 客戶端語言 → 伺服器預設語言）；主控台用伺服器預設語言。
- 內建英文（`en_us`）與繁體中文（`zh_tw`），namespace 是 `essentialslite`。管理員可用 `/i18n set essentialslite <key> <語言> <文本>` 覆寫、`/i18n reset ...` 還原。
- 沒有安裝時照常運作，所有人都看到內建的繁體中文訊息。
- 訊息 key 與預設文本見 `src/main/java/com/sparxilium/essentialslite/i18n/DefaultTexts.java`。

### sellHand
- 需要 [VaultUnlocked](https://github.com/TheNewEconomy/VaultUnlockedAPI) 與一個有註冊到 VaultUnlocked 的經濟插件；沒有 VaultUnlocked 時模組不會啟用。
- 價格寫在 `plugins/EssentialsLite/module/sellHand/worth.yml`（模組第一次啟用時產生），單位是 1 個物品的價格；沒有列出的物品不能賣。
- 附魔、有耐久損耗，或帶有自訂名稱以外特殊資料（lore、內容物等）的物品不能賣。有自訂名稱的物品照原物品價格計算。
- 沒指定數量時賣掉整疊；數量超過手上數量時不賣。存錢失敗會把物品退回。

開發說明見 [docs/PROJECT-DEV.md](docs/PROJECT-DEV.md)。

## 授權

以 [GNU AGPL-3.0](LICENSE) 授權（AGPL-3.0-or-later）。
