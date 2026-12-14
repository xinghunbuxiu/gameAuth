package com.xinghunbuxiu.gameauth;
import android.net.Uri;
import android.os.Bundle;

/** Forwards only values actually present in the OAuth redirect. */
final class LoginUtil {
    private LoginUtil() {}
    static Bundle generateOAuthBundle(String redirectUrl) {
        Uri uri = Uri.parse(redirectUrl);
        Bundle bundle = new Bundle();
        bundle.putInt("_wxapi_command_type", 1);
        String code = uri.getQueryParameter("code");
        String state = uri.getQueryParameter("state");
        if (code != null) bundle.putString("_wxapi_sendauth_resp_token", code);
        if (state != null) bundle.putString("_wxapi_sendauth_resp_state", state);
        bundle.putString("_wxapi_sendauth_resp_url", redirectUrl);
        return bundle;
    }
}
