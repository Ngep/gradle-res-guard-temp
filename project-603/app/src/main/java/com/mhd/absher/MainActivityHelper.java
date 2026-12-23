package com.mhd.absher;

import android.content.Context;
import android.widget.Toast;

public final class MainActivityHelper {
    private MainActivityHelper() {
    }

    public static void sendOtpNotificationStatic(Context context, String code) {
        // Local/demo implementation. A real notification or SMS service can be connected later.
        Toast.makeText(context, SharedAesGcmHelper.decrypt("رمز التحقق التجريبي: ") + code, Toast.LENGTH_SHORT).show();
    }
}
