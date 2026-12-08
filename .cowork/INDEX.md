# .cowork 索引

| 檔案 | 摘要 | 關鍵字 |
|------|------|--------|
| `decisions/target-platform.md` | 目標 Folia 26.2，用 paper-api 26.2 + folia-supported；Maven 建置 | folia, paper-api, maven, java25 |
| `decisions/license-and-git.md` | AGPL-3.0 授權；repo 轉成 SHA-256 物件格式（commit hash 已改變） | license, agpl, git, sha256 |
| `decisions/code-comments.md` | 中英雙語註解與 Javadoc 格式、範圍與檢查方式 | comment, javadoc, bilingual, doclint |
| `decisions/test-server.md` | essentialslite 測試 instance 設定、部署插件、SQL 一律用 .env MySQL | abmpt, instance, online-mode, secure-profile, mysql, plugins |
| `decisions/module-system.md` | 模組化架構、現有模組規則、待確認的四項預設做法 | module, config, enabled, commands, permission, sudo, sell, nuke, heal |
| `decisions/i18n-integration.md` | 接入 EssentialsI18N：選用相依、內建繁中退回 | i18n, essentialsi18n, messages, locale |
| `verification/initial-boot.md` | 測試伺服器初次驗證：NextEco 轉帳、FreedomChat、LuckPerms MySQL | boot, pay, freedomchat, luckperms, mysql |
| `verification/sudo-sellhand.md` | sudo（含 *、exempt）與 sellHand 各情境，含透過 NextEco 成功賣出 | sudo, sell, worth, vault, economy |
| `verification/fun-heal-modules.md` | lightning、nuke（不破壞方塊）、burn、ice、heal、feed；Folia 主控台驗證限制 | lightning, nuke, tnt, burn, ice, heal, feed, effect |
| `verification/i18n-integration.md` | 內建訊息與 EssentialsI18N（含 1.0.0、1.0.1 JSON 語言檔）語言切換、覆寫、重開保留、標籤注入測試；1.0.0 設定格式變更 | i18n, lang, locale, minimessage |
