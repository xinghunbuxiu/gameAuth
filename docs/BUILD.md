# Build and configuration

Open the repository root in Android Studio, sync Gradle, then build the app module.

- Application ID: com.xinghunbuxiu.gameauth
- Minimum Android version: Android 6.0 (API 23)
- Compile SDK: 33

The app downloads config/wechat.json from this repository's main branch at:
https://raw.githubusercontent.com/xinghunbuxiu/gameAuth/main/config/wechat.json

The JSON contains the public WeChat AppID, bundle ID, target game package and callback Activity. Change that file to update the authorization target without rebuilding the APK.

Only public client configuration belongs here. Never commit an AppSecret, access token, refresh token, or other server credential to this public repository.

## Authorization flow

1. Load and validate the remote configuration.
2. Open the official WeChat QR authorization page in Android WebView.
3. Capture the displayed QR image for sharing.
4. Intercept the OAuth redirect and forward the actual code, state and redirect URL to the configured game callback Activity.

This app does not implement a WeChat client or fabricate an authorization result. The target game's callback behavior still requires validation against the real game and its supported SDK integration.
