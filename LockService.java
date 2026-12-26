package com.naim.ghontalock;

import android.accessibilityservice.AccessibilityService;
import android.app.KeyguardManager;
import android.media.AudioManager;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.os.SystemClock;
import android.telecom.TelecomManager;
import android.view.accessibility.AccessibilityEvent;
import android.widget.Toast;

public class LockService extends AccessibilityService {
    private static final long GRACE_MS = 10000; // ফোন অ্যাপ খোলার সময়
    private final Handler handler = new Handler(Looper.getMainLooper());
    private String front = "";
    private long unlockedAt = 0;

    private final Runnable tick = new Runnable() {
        @Override public void run() {
            check();
            handler.postDelayed(this, 1000);
        }
    };

    @Override protected void onServiceConnected() {
        handler.removeCallbacks(tick);
        handler.post(tick);
    }

    private void check() {
        boolean on = getSystemService(PowerManager.class).isInteractive();
        boolean locked = getSystemService(KeyguardManager.class).isKeyguardLocked();
        if (!on || locked) { unlockedAt = 0; return; }
        if (unlockedAt == 0) unlockedAt = SystemClock.elapsedRealtime();

        int mode = getSystemService(AudioManager.class).getMode();
        if (mode != AudioManager.MODE_NORMAL) return; // কল চলছে
        String dialer = getSystemService(TelecomManager.class).getDefaultDialerPackage();
        if (front.equals(dialer) || front.equals(getPackageName())) return;

        Store s = new Store(this);
        if (s.emergencyActive()) return;
        int limit = s.limit() * 60;
        if (s.used() < limit) {
            s.addSecond();
            if (s.used() == limit - 120) say("আর ২ মিনিট পর ফোন লক হবে");
        } else if (SystemClock.elapsedRealtime() - unlockedAt > GRACE_MS) {
            say("এই ঘণ্টার সময় শেষ");
            performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN);
        }
    }

    private void say(String t) { Toast.makeText(this, t, Toast.LENGTH_LONG).show(); }

    @Override public void onAccessibilityEvent(AccessibilityEvent e) {
        CharSequence p = e.getPackageName();
        // নোটিফিকেশন বার ও কিবোর্ড বাদ; হোম স্ক্রিনে গেলে front বদলাতে হবে
        if (p == null) return;
        String name = p.toString();
        if (name.equals("com.android.systemui") || name.contains("inputmethod")) return;
        front = name;
    }
    @Override public void onInterrupt() {}
    @Override public void onDestroy() { handler.removeCallbacks(tick); super.onDestroy(); }
}
