# gameAuth

Independent Android application for WeChat QR authorization handoff.

This repository contains only the authorization helper app. Game-specific AppID and callback settings are loaded from `config/wechat.json` at runtime; no AppID is compiled into the APK. The extracted project is based on the GPL-3.0-licensed [GameWxQRlogin](https://github.com/xinghunbuxiu/GameWxQRlogin) project; see LICENSE.

The app opens the official WeChat QR authorization page and forwards the returned OAuth URL values to the configured game callback Activity. It does not implement or impersonate the WeChat client.

## Build

Open this repository in Android Studio and build the `app` module. See `docs/BUILD.md` for details.
