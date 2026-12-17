# LiteFrame 開發規則（AGENTS.md）

## 專案定位
- 專案：LiteFrame Android 離線媒體處理器，套件名稱 `tw.liteframe.encoder`。
- V1.0 基準：WebView + Java + FFmpegKit 8.1.9 full-gpl；最低 Android API 26。
- 維持離線、無廣告、繁體中文介面；不得無故刪減 FFmpeg 核心能力。

## 每次開發前
1. 從 GitHub 讀取最新 `AGENTS.md`、`DEVELOPMENT.md`、`README.md`、建置配置、目前分支及提交。
2. 以實際儲存庫內容為準；若資料缺漏或與使用者要求衝突，明確指出，不自行假設。
3. 一次只討論及實作一個經使用者同意的功能；完成程式修改、可行測試、GitHub 保存、APK 建置及使用者實機驗收後，再進入下一項。

## 功能及測試原則
- 進階模式必須保留一般 FFmpeg 參數語意、合法的多輸入／多輸出及使用者授權檔案存取；不得強制套用簡易 GUI 的輸入／輸出數量限制。
- 區分 FFmpeg 參數與 shell 指令語法；遵守 Android SAF 與儲存權限。
- 區分靜態檢查、本機建置、GitHub Actions 建置、Android 模擬器測試及實機測試。未執行的測試不得宣稱通過。
- 不為了流程而預先增加大型測試框架或額外基礎設施。

## 版本及安全
- 每次功能變更提交原始碼、必要建置配置及 `DEVELOPMENT.md` 進度／測試結果；保留 Git 歷史以利回溯。
- APK 正式簽署金鑰與密碼不得提交 Git；必須安全離線備份。現有 CI 使用臨時測試金鑰，不能假設可直接更新舊版 APK。
- 不擅自更換簽署金鑰、改動已驗收功能、公開私人儲存庫或觸發非必要部署。
