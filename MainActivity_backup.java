package com.paolauncher.desktop;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {

    private FrameLayout desktop;
    private LinearLayout startMenu;
    private TextView clock;
    private final Handler handler = new Handler();

    private final Runnable clockUpdater = new Runnable() {
        @Override
        public void run() {
            if (clock != null) {
                String time = new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date());
                String date = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());
                clock.setText(time + "\n" + date);
            }
            handler.postDelayed(this, 1000);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(Color.rgb(12, 30, 60));
        getWindow().setNavigationBarColor(Color.rgb(12, 30, 60));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.rgb(15, 35, 65));

        desktop = new FrameLayout(this);

        GradientDrawable wallpaper = new GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            new int[] {
                Color.rgb(20, 65, 125),
                Color.rgb(35, 105, 165),
                Color.rgb(10, 25, 65)
            }
        );
        desktop.setBackground(wallpaper);

        LinearLayout shortcuts = new LinearLayout(this);
        shortcuts.setOrientation(LinearLayout.VERTICAL);
        shortcuts.setPadding(dp(12), dp(15), dp(12), dp(12));

        addShortcut(shortcuts, "🌐", "Chrome", "com.android.chrome");
        addShortcut(shortcuts, "🎮", "Roblox", "com.roblox.client");
        addShortcut(shortcuts, "📁", "Arquivos", "com.google.android.documentsui");
        addShortcut(shortcuts, "⚙️", "Configurações", "com.android.settings");

        desktop.addView(shortcuts);

        startMenu = new LinearLayout(this);
        startMenu.setOrientation(LinearLayout.VERTICAL);
        startMenu.setPadding(dp(16), dp(16), dp(16), dp(16));
        startMenu.setBackground(roundRect(Color.rgb(24, 35, 55), 22));
        startMenu.setElevation(dp(15));
        startMenu.setVisibility(View.GONE);

        TextView menuTitle = text("PÃO LAUNCHER", 21, Color.WHITE);
        menuTitle.setTypeface(null, Typeface.BOLD);
        startMenu.addView(menuTitle);

        TextView menuSubtitle = text("Seus aplicativos", 13, Color.LTGRAY);
        startMenu.addView(menuSubtitle);

        addMenuApp("🌐  Google Chrome", "com.android.chrome");
        addMenuApp("🎮  Roblox", "com.roblox.client");
        addMenuApp("📁  Arquivos", "com.google.android.documentsui");
        addMenuApp("⚙️  Configurações", "com.android.settings");

        FrameLayout.LayoutParams menuParams = new FrameLayout.LayoutParams(
            dp(260), FrameLayout.LayoutParams.WRAP_CONTENT,
            Gravity.BOTTOM | Gravity.START
        );
        menuParams.setMargins(dp(10), 0, 0, dp(10));
        desktop.addView(startMenu, menuParams);

        LinearLayout taskbar = new LinearLayout(this);
        taskbar.setOrientation(LinearLayout.HORIZONTAL);
        taskbar.setGravity(Gravity.CENTER_VERTICAL);
        taskbar.setPadding(dp(10), dp(6), dp(10), dp(6));
        taskbar.setBackgroundColor(Color.rgb(12, 22, 42));

        TextView startButton = text("⊞", 32, Color.WHITE);
        startButton.setGravity(Gravity.CENTER);
        startButton.setBackground(roundRect(Color.rgb(35, 85, 150), 14));
        taskbar.addView(startButton, new LinearLayout.LayoutParams(dp(52), dp(43)));

        startButton.setOnClickListener(v -> {
            startMenu.setVisibility(
                startMenu.getVisibility() == View.VISIBLE ? View.GONE : View.VISIBLE
            );
        });

        TextView taskbarName = text("  PÃO", 16, Color.WHITE);
        taskbarName.setTypeface(null, Typeface.BOLD);
        taskbar.addView(taskbarName);

        View spacer = new View(this);
        taskbar.addView(spacer, new LinearLayout.LayoutParams(0, 1, 1));

        clock = text("", 12, Color.WHITE);
        clock.setGravity(Gravity.CENTER);
        taskbar.addView(clock);

        root.addView(desktop, new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1
        ));

        root.addView(taskbar, new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(58)
        ));

        setContentView(root);
        handler.post(clockUpdater);
    }

    private void addShortcut(LinearLayout parent, String emoji, String name, String packageName) {
        LinearLayout item = new LinearLayout(this);
        item.setOrientation(LinearLayout.VERTICAL);
        item.setGravity(Gravity.CENTER);
        item.setPadding(0, dp(5), 0, dp(9));

        TextView icon = text(emoji, 30, Color.WHITE);
        icon.setGravity(Gravity.CENTER);
        item.addView(icon);

        TextView label = text(name, 12, Color.WHITE);
        label.setGravity(Gravity.CENTER);
        item.addView(label);

        item.setOnClickListener(v -> openApp(packageName));
        parent.addView(item, new LinearLayout.LayoutParams(dp(90), dp(85)));
    }

    private void addMenuApp(String label, String packageName) {
        TextView app = text(label, 16, Color.WHITE);
        app.setPadding(dp(8), dp(12), dp(8), dp(12));
        startMenu.addView(app);
        app.setOnClickListener(v -> {
            startMenu.setVisibility(View.GONE);
            openApp(packageName);
        });
    }

    private void openApp(String packageName) {
        try {
            android.content.Intent intent =
                getPackageManager().getLaunchIntentForPackage(packageName);

            if (intent != null) {
                startActivity(intent);
            } else {
                Toast.makeText(this, "Aplicativo não encontrado ou não instalado.", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Não foi possível abrir o aplicativo.", Toast.LENGTH_SHORT).show();
        }
    }

    private TextView text(String value, int size, int color) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        return view;
    }

    private GradientDrawable roundRect(int color, int radius) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(dp(radius));
        return shape;
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(clockUpdater);
        super.onDestroy();
    }
}
