# 首次開機驗證（2026-11-26）

- 8 個插件皆載入（Paper plugins：ABMBT-UUID-Convert、EssentialsLite、NextEco；Bukkit：FreedomChat、LuckPerms、Vault、ViaBackwards、ViaVersion）。
- EssentialsLite：log 出現 `Hello, world! EssentialsLite enabled.`；console 執行 `hello` 回 `Hello, Rcon!`；EssLite_1 執行 `/hello` 有 log 紀錄（bot 的 read-chat 不顯示無發送者前綴的系統訊息，看不到回覆）。
- NextEco：MySQL 連線成功（設定 DB 前的首次初始化因預設 host 失敗，屬預期）。
- NextEco 轉帳：EssLite_1、EssLite_2 初始各 $1000；EssLite_1 `/pay EssLite_2 100` → 雙方收到成功訊息，餘額 $900 / $1100。通過。
- 已知問題：
  - FreedomChat 1.7.8 只支援 protocol 775（26.1），在 26.2 上會停用自身功能，除非設 `-Dim.evan.freedomchat.bypassprotocolcheck=true`。
  - LuckPerms 5.5.71 在 Java 25 / Folia 26.2：內建 bytebuddy 產生事件類別失敗（`NoClassDefFoundError: ...TypeDescription$Generic$AnnotationReader$ForWildcardUpperBoundType`），每次玩家登入的 `PlayerLoginEvent`、`PlayerJoinEvent` 都拋錯；玩家仍可進服。推測需更新 LuckPerms，未確認。
- 兩個 bot 同時連線時，bot2 第一次卡在 connecting（伺服器無連線紀錄），使用者在 /mcp 重連後正常。
