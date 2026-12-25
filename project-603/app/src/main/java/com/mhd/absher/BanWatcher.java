package com.mhd.absher;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

/** مراقب حظر لحظي للشاشات المحمية. يسجّل الحظر محلياً ويغلق الشاشة فوراً. */
public final class BanWatcher {

    // التحصين (المرحلة الثالثة): الرابط يُفك من حمولة معماة (SecretUrls) — لا نص صريح
    private static final String DB_URL = SecretUrls.firebaseDbUrl(null);

    private DatabaseReference mRef;
    private ValueEventListener mListener;

    public void start(final Activity activity) {
        stop();
        // التحصين: secret_id يُقرأ من المخزن المشفر نفسه الذي يكتب فيه GuestServicesActivity
        final String id = SecurePrefs.get(activity, "guest_prefs")
                .getString("secret_id", "");
        if (id.length() == 0 || FirebaseAuth.getInstance().getCurrentUser() == null) return;

        final Context app = activity.getApplicationContext();
        mRef = FirebaseDatabase.getInstance(DB_URL)
                .getReference("userData").child(id).child("isBanned");
        mListener = new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                Object v = snapshot.getValue();
                if (Boolean.TRUE.equals(v) || "true".equals(String.valueOf(v))) {
                    BanGuard.markBanned(app, id);
                    stop();
                    if (!activity.isFinishing()) {
                        activity.startActivity(new Intent(activity, BlockedActivity.class)
                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
                        activity.finish();
                    }
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
            }
        };
        mRef.addValueEventListener(mListener);
    }

    public void stop() {
        if (mRef != null && mListener != null) {
            try {
                mRef.removeEventListener(mListener);
            } catch (Exception ignored) {
            }
        }
        mRef = null;
        mListener = null;
    }
}