package com.xinghunbuxiu.gameauth;

import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

final class RemoteConfig {
    static final String CONFIG_URL = "https://raw.githubusercontent.com/xinghunbuxiu/gameAuth/main/config/wechat.json";

    final String id, name, appId, bundleId, packageName, callbackActivity, scope, helpText;

    private RemoteConfig(JSONObject json) {
        id = required(json, "id");
        name = required(json, "name");
        appId = required(json, "app_id");
        bundleId = required(json, "bundle_id");
        packageName = required(json, "package_name");
        callbackActivity = required(json, "callback_activity");
        scope = optional(json, "scope", "snsapi_base,snsapi_userinfo");
        helpText = optional(json, "help_text", "请先在目标游戏中进入微信登录页面，再使用本工具展示的二维码进行授权。");
        if (!appId.startsWith("wx")) throw new IllegalArgumentException("Invalid WeChat AppID for game: " + id);
    }

    static List<RemoteConfig> loadAll() throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(CONFIG_URL).openConnection();
        c.setRequestMethod("GET");
        c.setConnectTimeout(10000);
        c.setReadTimeout(10000);
        c.setRequestProperty("Accept", "application/json");
        try {
            int status = c.getResponseCode();
            if (status != HttpURLConnection.HTTP_OK) throw new IllegalStateException("Remote config HTTP " + status);
            StringBuilder body = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(c.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) body.append(line);
            }

            JSONObject root = new JSONObject(body.toString());
            if (root.optInt("schema_version", -1) != 1) {
                throw new IllegalArgumentException("Unsupported remote config schema_version");
            }
            JSONArray games = root.getJSONArray("games");
            List<RemoteConfig> result = new ArrayList<>();
            Set<String> ids = new HashSet<>();
            for (int i = 0; i < games.length(); i++) {
                JSONObject item = games.getJSONObject(i);
                if (!item.optBoolean("enabled", true)) continue;
                RemoteConfig config = new RemoteConfig(item);
                if (!ids.add(config.id)) throw new IllegalArgumentException("Duplicate game config id: " + config.id);
                result.add(config);
            }
            if (result.isEmpty()) throw new IllegalArgumentException("No enabled game configurations found");
            return result;
        } finally {
            c.disconnect();
        }
    }

    private static String required(JSONObject j, String key) {
        String value = j.optString(key, "").trim();
        if (value.isEmpty()) throw new IllegalArgumentException("Missing remote config field: " + key);
        return value;
    }

    private static String optional(JSONObject j, String key, String fallback) {
        String value = j.optString(key, "").trim();
        return value.isEmpty() ? fallback : value;
    }
}
