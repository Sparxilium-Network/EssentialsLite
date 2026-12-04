# .cowork 索引

| 檔案 | 摘要 | 關鍵字 |
|------|------|--------|
| `decisions/target-platform.md` | 目標 Folia 26.2，用 paper-api 26.2 + folia-supported；Maven 建置 | folia, paper-api, maven, java25 |
| `decisions/test-server.md` | essentialslite 測試 instance 設定、部署插件、SQL 一律用 .env MySQL | abmpt, instance, online-mode, secure-profile, mysql, plugins |
| `decisions/module-system.md` | 模組化：預設全停用，config 啟用才載入與註冊指令；改設定需重啟 | module, config, enabled, commands, permission |
| `decisions/i18n-integration.md` | 接入 EssentialsI18N：選用相依、內建繁中退回、hello 模組移除 | i18n, essentialsi18n, messages, locale, hello |
| `verification/i18n-integration.md` | 內建訊息與 EssentialsI18N 語言切換、覆寫、標籤注入測試 | i18n, lang, locale, minimessage |
| `verification/module-hello.md` | Hello 模組停用／啟用的測試結果（hello 模組已於 2026-12-04 移除） | module, hello, config, console |
| `verification/sudo-sellhand.md` | sudo（含 *、exempt）與 sellHand 各情境測試，含透過 NextEco（VaultUnlocked）成功賣出與入帳 | sudo, sell, worth, vault, economy |
| `verification/fun-heal-modules.md` | lightning、nuke（不破壞方塊）、burn、ice、heal、feed 測試；Folia 主控台驗證限制 | lightning, nuke, tnt, burn, ice, heal, feed, effect |
| `verification/initial-boot.md` | 測試伺服器驗證：HelloWorld、NextEco 轉帳、FreedomChat、LuckPerms MySQL | boot, log, pay, freedomchat, luckperms, mysql |
