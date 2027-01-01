package com.zaki.pro;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {

    int blue = Color.rgb(0, 210, 255);
    int white = Color.WHITE;

    GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);
        return d;
    }

    TextView text(String value, int size) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextColor(white);
        t.setTextSize(size);
        t.setGravity(Gravity.CENTER);
        return t;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(24, 45, 24, 24);
        root.setBackground(new GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            new int[]{Color.rgb(4, 12, 35), Color.rgb(0, 35, 65)}
        ));

        TextView logo = text("Z", 76);
        logo.setTextColor(blue);
        logo.setTypeface(null, Typeface.BOLD);
        root.addView(logo);

        TextView title = text("ZAKI PRO", 30);
        title.setTypeface(null, Typeface.BOLD);
        root.addView(title);

        root.addView(text("PERSONAL VOICE ASSISTANT", 12));

        TextView assistant = text("🤖", 105);
        assistant.setPadding(0, 35, 0, 25);
        root.addView(assistant);

        TextView greeting = text("Hello! I am ZAKI", 22);
        root.addView(greeting);

        TextView subtitle = text("Your intelligent voice assistant", 15);
        root.addView(subtitle);

        TextView mic = text("🎙", 45);
        mic.setBackground(shape(Color.rgb(0, 105, 160), 100));
        LinearLayout.LayoutParams micParams =
            new LinearLayout.LayoutParams(150, 150);
        micParams.setMargins(0, 35, 0, 20);
        root.addView(mic, micParams);

        TextView status = text("TAP TO SPEAK", 14);
        status.setTextColor(blue);
        root.addView(status);

        TextView footer = text("DARI  •  ENGLISH  •  HYBRID AI", 12);
        footer.setPadding(0, 45, 0, 0);
        root.addView(footer);

        setContentView(root);
    }
}
