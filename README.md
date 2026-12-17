# 輕幀 Android 1.0
套件 tw.liteframe.encoder。支援 Android 8.0 以上的 arm64-v8a 或 x86_64 裝置，建議使用新版 Android System WebView。此版本為測試版。
## 手機使用
選取本機素材，依序調整 #0、#1 等輸入，再選範例或貼單一輸出 FFmpeg 指令。指令中的 -i 依序取代為所選素材。請只使用信任的指令。完成後按「另存結果」選擇儲存位置。新結果將替換舊暫存，請即時另存。預設每秒一幀的設定適合講解和簡報，無法保證小於 20 MB。可允許通知以查看進度。前景服務仍可能受到手機省電機制影響。
## 建置
在已接受 Android SDK 授權的 Linux x86_64 電腦上，安裝 Java 21、keytool、curl、zip、unzip、openssl 及一般 GNU 工具。解壓後執行 bash prepare.sh，需網路下載相依套件。build.sh 會在本機建立自己的簽署金鑰及密碼檔，請妥善備份並保密。自行簽署的套件不能直接覆蓋另一把金鑰簽署的安裝。release.sha256 僅供核對本次交付的 APK。
## 程式結構
app/assets/index.html 包含操作介面和指令生成器。Main.java 實作 WebView 橋接及 Android 文件選擇器。Job.java 使用 FFmpegKit、FFprobe 和 Android 前景服務。無網路權限。處理期間會暫存輸出，另存時需要額外空間。日誌最多約 300 萬字元。沒有佇列或跨程序重啟恢復機制。
## 授權和依賴
本應用程式原始碼以 GPL-3.0 發布，詳見 app/assets/gpl.txt，按現狀提供，無擔保。
內建未修改的 dev.ffmpegkit-maintained:ffmpeg-kit-full-gpl:8.1.9，套件資料見 app/assets/ffmpegkit.pom，Java 來源見 latest-sources.jar。FFmpegKit、FFmpeg 及原生相依程式的來源和建置腳本可查閱 https://github.com/ffmpegkit-maintained/ffmpeg 。Smart Exception 0.2.1 來源 https://github.com/tanersener/smart-exception 。第三方元件依其原授權散布。
