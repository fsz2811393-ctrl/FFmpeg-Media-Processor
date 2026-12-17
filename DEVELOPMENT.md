# 延續開發

## 基準版本

V1.0 原始碼來源為使用者附加的 LiteFrame-1.0-source.zip，完整匯入提交 54db70546a5d857ed98122c5ccaefcc065e754b4。Android 套件 tw.liteframe.encoder，最低 API 26。原始架構是 WebView + Java + 原生 FFmpegKit 8.1.9 full-gpl（ARM64、x86-64）。依賴版本與 SHA-256 固定於 prepare.sh、deps.sha256。Linux 使用 Java 21、curl、zip/unzip、openssl 及 keytool。執行 bash prepare.sh 可建置並驗證簽章。

## 延續工作的規則

- 每次開始先讀取此文件、README.md、目前分支與最新提交；修改完成後提交至私人儲存庫，更新此文件的進度。
- 保留原生 FFmpeg 功能。簡易 GUI 可產生參數；專業命令列需保留使用者提供的參數與合法檔案路徑，勿將簡易模式的輸入數量或輸出限制直接套到專業模式。
- 實際核對引擎支援項目、記錄測試環境與結果。區分本機編譯、GitHub Actions 建置和 Android 實機測試。
- APK 簽署私鑰、密碼不可提交至 Git。正式簽署需獨立配置固定金鑰及安全備份。原 V1.0 金鑰已遺失。CI 目前使用臨時測試金鑰，產物不保證能覆蓋舊版本；正式更新流程尚待配置。

## V1.1 待辦

1. 獨立的完整 FFmpeg Command Line 模式，與 GUI 切換。
2. 以原生 LogCallback / StatisticsCallback 即時顯示日誌、進度、實際耗時、處理時間、速度及剩餘時間估算；支援複製、匯出和暫停捲動。
3. 解除應用程式自行強制替換所有 -i、輸入數量與選檔數量一致、單一輸出的限制；保留 SAF，提供明確的可選檔案映射及經使用者授權的共用儲存直接路徑。
4. 支援 FFconcat 清單以及相容串流的 concat demuxer / concat protocol / concatf protocol 無重編碼拼接。注意封包邊界與格式相容性。曾核對原生 ARM64/x86-64 二進位註冊表，相關機制已編入；Android 實機功能尚待測試。
5. 指令歷史、可編輯完整指令與可選範本。維持離線、無廣告、繁體中文，保留核心引擎能力。

本次已用原始碼 ZIP 本機重建並通過 APK v2/v3 簽章驗證。GitHub Actions 工作流程已加入，雲端首次執行待查。
