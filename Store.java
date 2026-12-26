package com.naim.ghontalock;

import android.content.Context;
import android.content.SharedPreferences;

/** প্রতি ঘণ্টার ব্যবহার ও সীমা */
class Store {
    final SharedPreferences p;
    Store(Context c) { p = c.getSharedPreferences("lock", Context.MODE_PRIVATE); }

    static long hour() { return System.currentTimeMillis() / 3600000L; }
    static long day() {
        long now = System.currentTimeMillis();
        return (now + java.util.TimeZone.getDefault().getOffset(now)) / 86400000L;
    }

    int limit() {
        if (p.contains("next") && day() >= p.getLong("nextDay", 0)) {
            p.edit().putInt("limit", p.getInt("next", 30)).remove("next").apply();
        }
        return p.getInt("limit", 30);
    }
    /** কমালে সাথে সাথে, বাড়ালে পরের দিন থেকে */
    void setLimit(int m) {
        if (m <= limit()) p.edit().putInt("limit", m).remove("next").apply();
        else p.edit().putInt("next", m).putLong("nextDay", day() + 1).apply();
    }
    int used() { return p.getLong("hour", 0) == hour() ? p.getInt("used", 0) : 0; }
    void addSecond() { int u = used(); p.edit().putLong("hour", hour()).putInt("used", u + 1).apply(); }

    boolean emergencyActive() { return System.currentTimeMillis() < p.getLong("emUntil", 0); }
    boolean startEmergency() {
        if (p.getLong("emDay", 0) == day()) return false;
        p.edit().putLong("emDay", day()).putLong("emUntil", System.currentTimeMillis() + 600000L).apply();
        return true;
    }
}
