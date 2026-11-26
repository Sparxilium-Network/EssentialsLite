# EssentialsLite

> 最後修改：2026-11-26 ｜ 基於 commit：`aeea7a3`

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

`essentialslite.*` 包含全部權限，預設給 OP。

開發說明見 [docs/PROJECT-DEV.md](docs/PROJECT-DEV.md)。
