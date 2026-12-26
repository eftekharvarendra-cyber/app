package com.naim.ghontalock;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.text.InputType;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    private Store store;
    private TextView info;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        store = new Store(this);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(48, 120, 48, 48);
        info = new TextView(this);
        info.setTextSize(18);
        box.addView(info);

        EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        input.setHint("প্রতি ঘণ্টায় কত মিনিট (৫–৬০)");
        box.addView(input);

        button(box, "সীমা সেভ করো", () -> {
            try {
                int m = Integer.parseInt(input.getText().toString());
                if (m >= 5 && m <= 60) store.setLimit(m);
            } catch (NumberFormatException ignored) {}
            show("");
        });
        button(box, "অনুমতি চালু করো (Accessibility)",
                () -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        button(box, "জরুরি ১০ মিনিট (দিনে একবার)",
                () -> show(store.startEmergency() ? "১০ মিনিট খোলা" : "আজকেরটা ব্যবহার হয়ে গেছে"));
        setContentView(box);
    }

    private void button(LinearLayout box, String text, Runnable r) {
        Button x = new Button(this);
        x.setText(text);
        x.setOnClickListener(v -> r.run());
        box.addView(x);
    }

    private void show(String extra) {
        String t = "সীমা: ঘণ্টায় " + store.limit() + " মিনিট\nএই ঘণ্টায় ব্যবহার: " + store.used() / 60 + " মিনিট";
        if (store.p.contains("next")) t += "\nকাল থেকে: " + store.p.getInt("next", 0) + " মিনিট";
        info.setText(t + "\n" + extra);
    }

    @Override protected void onResume() { super.onResume(); show(""); }
}
