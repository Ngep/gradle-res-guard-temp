package com.mhd.absher;

import android.content.Context;
import android.widget.Toast;

public final class MainActivityHelper {
    private MainActivityHelper() {
    }

    public static void sendOtpNotificationStatic(Context context, String code) {
        // Local/demo implementation. A real notification or SMS service can be connected later.
        Toast.makeText(context, SharedAesGcmHelper.decrypt("6imWg3+RUmOfBQtB:+0atzdspp5sJ580SdN+aq0lisY6boAXwL5he8SlpxM6MYxKLSQta6gX1Q8RU07HXqjualNJy") + code, Toast.LENGTH_SHORT).show();
    }
}
