package com.paolauncher.desktop;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(Color.rgb(25, 35, 55));
        getWindow().setNavigationBarColor(Color.rgb(25, 35, 55));

        LinearLayout desktop = new LinearLayout(this);
        desktop.setOrientation(LinearLayout.VERTICAL);
        desktop.setGravity(Gravity.CENTER);
        desktop.setBackgroundColor(Color.rgb(35, 55, 85));

        TextView title = new TextView(this);
        title.setText("PÃO LAUNCHER");
        title.setTextColor(Color.WHITE);
        title.setTextSize(30);
        title.setGravity(Gravity.CENTER);

        TextView subtitle = new TextView(this);
        subtitle.setText("Seu desktop Android");
        subtitle.setTextColor(Color.LTGRAY);
        subtitle.setTextSize(16);
        subtitle.setGravity(Gravity.CENTER);

        desktop.addView(title);
        desktop.addView(subtitle);

        setContentView(desktop);
    }
}
