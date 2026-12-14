# gameAuth

Independent Android application for WeChat QR authorization handoff.

This repository contains only the authorization helper app. Game-specific WeChat AppIDs and callback settings are loaded at runtime from the remote multi-game list at `config/wechat.json`; no game AppID is compiled into the APK.

The app displays the enabled games from the remote configuration and lets the user choose the target game before opening the official WeChat QR authorization page. Adding, editing or disabling a game entry does not require rebuilding the APK.

The extracted project is based on the GPL-3.0-licensed [GameWxQRlogin](https://github.com/xinghunbuxiu/GameWxQRlogin) project; see LICENSE.

The app forwards the returned OAuth URL values to the selected game's configured callback Activity. It does not implement or impersonate the WeChat client.

## Build

Open this repository in Android Studio and build the `app` module. See `docs/BUILD.md` for build and remote configuration details.
