# DimTap

[下载 1.1.3 APK](release/DimTap-1.1.3.apk)　·　Android 10 及以上　·　`com.etherealnymph.dimtap.next`

首次轻触桌面图标会打开 Android 的设备管理员授权页。激活后，轻触图标会直接锁屏。

DimTap is a launcher shortcut for screen locking. Long-press the icon for display preferences, without requesting device administrator access.

长按图标，进入「显示设置 → 检查更新」。若当前版本还没有该按钮，先下载安装上方的 APK 覆盖升级。业务数据保存在本机，锁屏操作无需联网。手动检查时读取 [更新清单](release/update.json)，选下载后校验大小、SHA-256、包名、签名及版本号，再交给系统确认。也可以在更新页选本地 APK。首次安装更新可能需要在系统设置中允许此来源安装应用。请勿卸载旧版。更新不上传个人数据。

Updates are optional. Use **Check for updates** in settings to download or select a newer, same-signed APK. Confirm installation in Android to keep existing data.

沿用上一版的应用 ID 和签名，可覆盖升级。无 .next 后缀的早期版本仍为独立应用，数据和授权彼此独立。

<p>
  <img src="preview/day.webp" width="260" alt="日间界面">
  <img src="preview/night.webp" width="260" alt="夜间界面">
</p>

*Android 14 模拟器截图。*

## 使用与撤销

设备管理员仅请求 `force-lock` 锁屏策略，不使用无障碍服务。只在手动更新时联网。请确认激活页中显示的是「DimTap」。如需悬浮球或快捷设置磁贴，可用 [DimScreen](https://github.com/Etherealnymph/DimScreen)。

长按桌面图标，选择「显示设置」即可调整设置页和错误提示的外观。若启动器不显示长按快捷方式，可在 Android 的应用信息页查找应用设置入口。

卸载前，进入系统设置中的「设备管理应用」，停用「DimTap」。不同手机上的菜单名称可能略有不同。

## 1.1.3 的变化（2026-12-26）

增加手动更新、在本机选择 APK 和系统安装确认。检查版本不会自动下载或安装。

## 1.1.2 的变化（2026-12-26）

显示设置列出安装包版本号、该版更新日期和作者主页入口。版本信息来自已安装的应用，日期来自 `res/values/release.xml` 中的发布记录。自定义版本与记录不符时，日期显示为待确认。

## 1.1.1 的变化

常规启动不再读取整套显示偏好。取消授权时直接退出，仅在系统已确认授权但状态尚未同步时重试一次。异常信息保留在应用私有目录，下次启动可以展开查看详情。

## 显示设置

主题可选跟随系统、日间和夜间。字号支持跟随系统、90%、115% 和 130%。默认窗口大小可选自适应或 360、480、720 dp 的内容宽度上限，小屏和分屏会按可用空间缩小。选择会保存在本机。

## 在 Windows 构建

需要 JDK 17、Android SDK Platform 34 和 Build-Tools 34.0.0。可在 Android Studio 打开项目，或使用 PowerShell 脚本。脚本使用 AAPT2、javac、R8、zipalign 和 apksigner，输出 `dist/DimTap-1.1.1.apk`。

```powershell
.\build-apk.ps1 -JdkPath $env:JAVA_HOME -SdkPath $env:ANDROID_HOME
```

签名密钥别名为 `dimtap`。可使用 `APK_KEYSTORE_PATH` 指定密钥库，口令从 `APK_KEYSTORE_PASSWORD` 读取。默认路径是 `%LOCALAPPDATA%\Guanlan\AndroidSigning\DimTap\next.p12`。脚本也能读取同目录中由当前 Windows 用户通过 DPAPI 保护的 `password.dpapi`。请在仓库外保管签名文件，后续更新须沿用同一私钥。


作者 [Etherealnymph](https://etherealnymph.github.io/web-projects/index.html)。在显示设置中轻点作者按钮即可打开主页。
