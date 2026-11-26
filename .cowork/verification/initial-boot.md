# 首次開機驗證（2026-11-26）

- 8 個插件皆載入（Paper plugins：ABMBT-UUID-Convert、EssentialsLite、NextEco；Bukkit：FreedomChat、LuckPerms、Vault、ViaBackwards、ViaVersion）。
- EssentialsLite：log 出現 `Hello, world! EssentialsLite enabled.`；console 執行 `hello` 回 `Hello, Rcon!`；EssLite_1 執行 `/hello` 有 log 紀錄（bot 的 read-chat 不顯示無發送者前綴的系統訊息，看不到回覆）。
- NextEco：MySQL 連線成功（設定 DB 前的首次初始化因預設 host 失敗，屬預期）。
- NextEco 轉帳：EssLite_1、EssLite_2 初始各 $1000；EssLite_1 `/pay EssLite_2 100` → 雙方收到成功訊息，餘額 $900 / $1100。通過。
- 已知問題：
  - FreedomChat：1.7.8 只支援 protocol 775（26.1）；已換成 1.7.9（api-version 26.2），啟用時不再出現 protocol 警告（2026-11-26）。
  - LuckPerms 5.5.71 在 Java 25 / Folia 26.2：內建 bytebuddy 產生事件類別失敗（`NoClassDefFoundError: ...TypeDescription$Generic$AnnotationReader$ForWildcardUpperBoundType`），每次玩家登入的 `PlayerLoginEvent`、`PlayerJoinEvent` 都拋錯；玩家仍可進服。推測需更新 LuckPerms，未確認。
- 兩個 bot 同時連線時，bot2 第一次卡在 connecting（伺服器無連線紀錄），使用者在 /mcp 重連後正常。

## 移除 ABMBT-UUID-Convert 後（2026-11-26 13:25）
- 使用者要求移除 ABMBT-UUID-Convert（jar 有備份在 ABMPT）。重開後 EssLite_1 登入，LuckPerms 沒有任何 WARN/ERROR，只有 Folia 的 `HorriblePlayerLoginEventHack` 提示（INFO）。
- EssLite_1 的 UUID 與移除前相同（`29b8f39a-…`，離線 UUID）。
- 不能就此斷定 ABMBT 是原因：13:21 那次開機（ABMBT 還在）開機階段也沒錯，只是當時沒有玩家登入。要確認需重新裝回 ABMBT 並讓 bot 登入一次對照。
- bot2 在伺服器重開後又卡在 connecting（伺服器無連線紀錄），需使用者在 /mcp 重連。
