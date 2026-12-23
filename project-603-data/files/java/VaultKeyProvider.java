package com.mhd.absher;

import android.content.Context;

public final class VaultKeyProvider {

    // استبدل هذه الأرقام برموز ASCII/Hex لكلمة السر التي ولّدت بها EncryptedStrings.java
    private static final int[] KEY_CODES = new int[]{
            // مثال: ضع رموز المفتاح هنا، مثال لـ "test": 116, 101, 115, 116
    };

    private VaultKeyProvider() {
    }

    public static char[] getPassChars(Context ctx) {
        if (KEY_CODES.length == 0) {
            return new char[0];
        }
        char[] out = new char[KEY_CODES.length];
        for (int i = 0; i < KEY_CODES.length; i++) {
            out[i] = (char) KEY_CODES[i];
        }
        return out;
    }
}
