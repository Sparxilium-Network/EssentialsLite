# 首次開機驗證（2026-11-26）

- 8 個插件皆載入（Paper plugins：ABMBT-UUID-Convert、EssentialsLite、NextEco；Bukkit：FreedomChat、LuckPerms、Vault、ViaBackwards、ViaVersion）。
- EssentialsLite：log 出現 `Hello, world! EssentialsLite enabled.`；console 執行 `hello` 回 `Hello, Rcon!`。
- NextEco：MySQL 連線成功（設定 DB 前的首次初始化因預設 host 失敗，屬預期）。
- 已知警告：
  - FreedomChat 1.7.8 只支援 protocol 775（26.1），在 26.2 上會停用自身功能，除非設 `-Dim.evan.freedomchat.bypassprotocolcheck=true`。
  - LuckPerms worker 在 Java 25 產生事件類別時拋 `ExceptionInInitializerError`（bytebuddy），插件仍啟用；影響待觀察。
- 玩家間 `/pay` 尚未測試（等 bot 設定生效）。
