package com.zaki.assistant;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    private TextView state;
    private static final int REQ_AUDIO = 10;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(0xFF0B1220);
        getWindow().setNavigationBarColor(0xFF0B1220);

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setGravity(Gravity.CENTER_HORIZONTAL);
        page.setPadding(26, 48, 26, 30);
        page.setBackgroundColor(0xFF0B1220);

        TextView logo = new TextView(this);
        logo.setText("ZAKI");
        logo.setTextColor(0xFF66D9EF);
        logo.setTextSize(42);
        logo.setGravity(Gravity.CENTER);
        page.addView(logo, new LinearLayout.LayoutParams(-1, -2));

        TextView sub = new TextView(this);
        sub.setText("PERSONAL VOICE ASSISTANT  •  PRO");
        sub.setTextColor(0xFFB8C7D9);
        sub.setTextSize(12);
        sub.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams subp = new LinearLayout.LayoutParams(-1, -2);
        subp.bottomMargin = 34;
        page.addView(sub, subp);

        state = new TextView(this);
        state.setText("برای شروع، اجازه میکروفون را بده و «فعال‌کردن زکی» را بزن.");
        state.setTextColor(0xFFFFFFFF);
        state.setTextSize(17);
        state.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams statp = new LinearLayout.LayoutParams(-1, -2);
        statp.bottomMargin = 24;
        page.addView(state, statp);

        Button start = button("فعال‌کردن زکی");
        start.setOnClickListener(v -> startZaki());
        page.addView(start, full());

        Button stop = button("توقف گوش‌دادن");
        stop.setOnClickListener(v -> {
            stopService(new Intent(this, WakeService.class));
            state.setText("زکی متوقف شد.");
        });
        LinearLayout.LayoutParams p = full(); p.topMargin = 12;
        page.addView(stop, p);

        Button brightness = button("اجازه تنظیم روشنایی");
        brightness.setOnClickListener(v -> {
            if (Build.VERSION.SDK_INT >= 23 && !Settings.System.canWrite(this)) {
                Intent i = new Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS,
                        Uri.parse("package:" + getPackageName()));
                startActivity(i);
            } else state.setText("اجازه روشنایی قبلاً داده شده است.");
        });
        p = full(); p.topMargin = 12;
        page.addView(brightness, p);

        TextView note = new TextView(this);
        note.setText("فرمان‌های فعلی: سلام، چراغ‌قوه، دوربین، گالری، صدا، روشنایی، تماس با شماره، توقف.");
        note.setTextColor(0xFF9FB3C8);
        note.setTextSize(13);
        note.setGravity(Gravity.CENTER);
        p = full(); p.topMargin = 28;
        page.addView(note, p);

        setContentView(page);
    }

    private void startZaki() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, REQ_AUDIO);
            return;
        }
        Intent service = new Intent(this, WakeService.class);
        if (Build.VERSION.SDK_INT >= 26) startForegroundService(service);
        else startService(service);
        state.setText("زکی فعال شد. برای بیدارکردنش بگو: زکی");
    }

    @Override public void onRequestPermissionsResult(int r, String[] p, int[] g) {
        super.onRequestPermissionsResult(r, p, g);
        if (r == REQ_AUDIO && g.length > 0 && g[0] == PackageManager.PERMISSION_GRANTED) startZaki();
        else state.setText("برای کار صوتی، اجازه میکروفون لازم است.");
    }

    private Button button(String s) {
        Button b = new Button(this); b.setText(s); return b;
    }
    private LinearLayout.LayoutParams full() {
        return new LinearLayout.LayoutParams(-1, -2);
    }
}
