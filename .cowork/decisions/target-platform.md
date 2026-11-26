# 目標平台（2026-11-26）

- 使用者指定開發目標為 Folia，不用 Paper core（一度說 Paper，後改為 Folia）。版本 26.2。
- `dev.folia:folia-api` 在 repo.papermc.io 只有 26.3 版，沒有 26.2 → 改用 `paper-api:26.2.build.135-stable` + `folia-supported: true`（NextEco 也是此做法）。
- 本機沒有 Gradle，有 Maven 3.10.0 → 用 Maven。
- package：`com.sparxilium.essentialslite`，插件名 `EssentialsLite`（暫定，使用者未指定）。
