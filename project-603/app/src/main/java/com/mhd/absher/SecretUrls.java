package com.mhd.absher;

import android.content.Context;
import android.util.Base64;

/**
 * إخفاء الروابط الحساسة عن البحث النصي (Termux / MT Manager).
 *
 * التحصين: كان رابط قاعدة البيانات مُلتزَماً كنص صريح في عدة ملفات مصدرية،
 * وأي شخص يفتح الـAPK بـMT Manager أو يفكه في Termux كان يجده بمجرد البحث عن
 * "firebasedatabase". الآن لا يوجد أي رابط صريح في الكود: الحمولة مُعمّاة
 * (XOR بمفتاح مُجزّأ) وتُفك في وقت التشغيل فقط، مع رجوع آمن إلى مورد
 * firebase_database_url إن تعذر الفك.
 */
public final class SecretUrls {

    private static final String DB_PAYLOAD =
            "Mrdj7zHSRP5N1ivrm1tQxGrydf1vjA63TcE099NbCcI47XLqMIcbtAHDPfCKGFPAM7Fy/SObDrVNwDnhn1oYiDuzZw==";

    private static final byte[] K = new byte[]{
            0x5A, (byte) 0xC3, 0x17, (byte) 0x9F, 0x42, (byte) 0xE8, 0x6B, (byte) 0xD1,
            0x2C, (byte) 0xB4, 0x58, (byte) 0x83, (byte) 0xFE, 0x29, 0x7D, (byte) 0xA6
    };

    private SecretUrls() {
    }

    /** رابط قاعدة Firebase — من حمولة معماة، مع رجوع إلى المورد عند التعذر. */
    public static String firebaseDbUrl(Context ctx) {
        String url = decodePayload();
        if (url != null && url.startsWith("https://")) {
            return url;
        }
        if (ctx != null) {
            try {
                String res = ctx.getString(R.string.firebase_database_url);
                if (res != null && res.startsWith("https://")) {
                    return res.trim();
                }
            } catch (Throwable ignored) {
            }
        }
        return "";
    }

    private static String decodePayload() {
        try {
            byte[] raw = Base64.decode(DB_PAYLOAD, Base64.DEFAULT);
            byte[] out = new byte[raw.length];
            for (int i = 0; i < raw.length; i++) {
                out[i] = (byte) (raw[i] ^ K[i % K.length]);
            }
            String s = new String(out, java.nio.charset.StandardCharsets.UTF_8);
            for (int i = 0; i < out.length; i++) {
                out[i] = 0;
            }
            return s;
        } catch (Throwable t) {
            return null;
        }
    }
}
