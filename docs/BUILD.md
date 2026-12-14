# Build and configuration

Open the repository root in Android Studio, sync Gradle, then build the app module.

- Application ID: com.xinghunbuxiu.gameauth
- Minimum Android version: Android 6.0 (API 23)
- Compile SDK: 33

The app downloads the multi-game list from:

https://raw.githubusercontent.com/xinghunbuxiu/gameAuth/main/config/wechat.json

## Remote configuration

The root object contains `schema_version` and a `games` array. Each enabled entry is an independently selectable game. Every game must have a stable unique `id`.

- `enabled: true`: show this game in the chooser.
- `enabled: false`: hide this game without deleting its settings.
- `name`: display name in the app.
- `app_id` and `bundle_id`: values used to build the official WeChat QR authorization URL.
- `package_name` and `callback_activity`: target game's callback component.
- `scope`: requested WeChat OAuth scope.
- `help_text`: user guidance associated with this game.

Add or update an entry in the remote JSON to change the game list. No APK rebuild is required. The app validates the schema version, required fields, duplicate IDs and presence of at least one enabled game.

Only public client configuration belongs here. Never commit an AppSecret, access token, refresh token, or other server credential to this public repository.

## Authorization flow

1. Download and validate the remote game list.
2. Let the user choose the target game.
3. Open the official WeChat QR authorization page using that game's AppID and bundle ID.
4. Capture the displayed QR image for sharing.
5. Intercept the OAuth redirect and forward the actual code, state and redirect URL to the selected game's callback Activity.

This app does not implement a WeChat client or fabricate an authorization result. The target game's callback behavior still requires validation against the real game and its supported SDK integration.
