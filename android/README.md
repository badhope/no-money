# 没钱 No Money — Android 壳（离线内置版）

零第三方依赖的原生 Android WebView 壳，把仓库根目录 `dist/` 离线打进 APK 的 `assets/www/`。安装后断网也能看第一课、闪卡、3D 办事桌、52 城入口与清单（清单/已懂状态存在 WebView localStorage，只在本机）。

## 特点

- **离线可用**：不依赖 GitHub Pages 或任何远端；WebView 通过 `shouldInterceptRequest` 把 `https://no-money.local/` 映射到 APK 内资源。
- **History 路由回退**：没有扩展名的路径回退到 `index.html`，`/graduate`、`/path?role=intern` 等页面刷新不丢。
- **启动地址必须是根路径 `https://no-money.local/`**：不能直接加载 `/index.html`，否则 Vue Router 会把它当作不存在的前端路由，打开就显示 404「页面不存在」。
- **安全边界**：`allowFileAccess=false`、`usesCleartextTraffic=false`、不注入任何 JS Bridge；外链（官方入口、tel:、mailto:）交给系统浏览器/拨号打开；APK 内不注册 Service Worker。
- **原生启动页与图标**：纸色状态栏/导航栏、自适应图标（红底「没」字印）。
- **返回键**：WebView 内可回退时走页面历史，否则退出。
- **与 Web 版同源资源**：打包前先在仓库根目录 `npm run build`，APK 内就是最新 `dist/`（当前 v0.1.27）。

## 构建

需要 Android SDK（build-tools 35.0.0 + platforms/android-35）与 JDK 11+。

```bash
# 1) 根目录构建 Web 产物
npm run build

# 2) 生成签名密钥（仅一次，放本机私有区，绝不进公开仓）
keytool -genkeypair -keystore ~/.private/nomoney-android-release.keystore -alias nomoney \
  -keyalg RSA -keysize 2048 -validity 10000 -storetype PKCS12 \
  -storepass "$NOMONEY_KS_PASS" -keypass "$NOMONEY_KS_PASS" \
  -dname "CN=No Money, OU=No Money, O=badhope, L=Chaozhou, S=Guangdong, C=CN"

# 3) 打包并签名
NOMONEY_KS=~/.private/nomoney-android-release.keystore \
NOMONEY_KS_PASS=$(cat ~/.private/nomoney-android-release.pass) \
./android/build_apk.sh releases/0.1.27/NoMoney_0.1.27.1_android.apk
```

`android/gen_icons.py` 从 `public/icons/512x512.png` 生成各密度图标与自适应前景，可复现。

## 当前边界（诚实说明）

- APK 内「导出清单/打印/分享」依赖浏览器下载或系统分享：WebView 里导出会提示改用手机浏览器，官方外链会用系统浏览器打开。
- 本环境没有 Android 模拟器/真机，已做的是构建、签名校验、包结构/清单/资源完整性检查；真机安装与操作手感请装到手机后再看。
- 包名 `com.nomoney.app`，minSdk 26（Android 8.0），targetSdk 34，版本 `0.1.27.1`（versionCode 1028，修复启动地址；可直接覆盖 versionCode 1027 的旧版）。
