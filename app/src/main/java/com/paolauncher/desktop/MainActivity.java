package com.paolauncher.desktop;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {

    FrameLayout desktop;
    LinearLayout taskbar;
    int workspace = 1;
    TextView workspaceLabel;
    int blue = Color.rgb(25, 90, 160);

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);

        getWindow().setStatusBarColor(Color.rgb(10,25,50));
        getWindow().setNavigationBarColor(Color.rgb(10,25,50));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);

        desktop = new FrameLayout(this);

        GradientDrawable wallpaper = new GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            new int[]{
                Color.rgb(15,45,90),
                Color.rgb(30,110,180),
                Color.rgb(5,15,40)
            }
        );
        desktop.setBackground(wallpaper);

        root.addView(desktop,
            new LinearLayout.LayoutParams(-1,0,1));

        taskbar = new LinearLayout(this);
        taskbar.setGravity(Gravity.CENTER_VERTICAL);
        taskbar.setPadding(8,5,8,5);
        taskbar.setBackgroundColor(Color.rgb(10,20,40));

        TextView start = button("⊞",32);
        taskbar.addView(start,new LinearLayout.LayoutParams(48,45));

        start.setOnClickListener(v -> showStartMenu());

        workspaceLabel = button("Área 1",13);
        taskbar.addView(workspaceLabel);

        workspaceLabel.setOnClickListener(v -> switchWorkspace());

        TextView add = button("+ Janela",13);
        taskbar.addView(add);
        add.setOnClickListener(v -> createWindow("Nova janela"));

        root.addView(taskbar,
            new LinearLayout.LayoutParams(-1,58));

        setContentView(root);

        createWindow("Bem-vindo ao PÃO LAUNCHER");
    }

    TextView button(String value,int size) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(Color.WHITE);
        t.setGravity(Gravity.CENTER);
        return t;
    }

    void createWindow(String name) {
        LinearLayout window = new LinearLayout(this);
        window.setOrientation(LinearLayout.VERTICAL);
        window.setBackground(round(Color.rgb(35,45,65),15));
        window.setElevation(15);

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(8,4,8,4);
        header.setBackground(round(blue,12));

        TextView title = button(name,14);
        title.setGravity(Gravity.CENTER_VERTICAL);
        header.addView(title,
            new LinearLayout.LayoutParams(0,42,1));

        TextView minimize = button("—",20);
        header.addView(minimize,new LinearLayout.LayoutParams(38,42));

        TextView close = button("✕",17);
        header.addView(close,new LinearLayout.LayoutParams(38,42));

        window.addView(header);

        TextView content = button(
            "PÃO LAUNCHER\n\nSua janela está funcionando!\n\nÁrea de trabalho "+workspace,
            17
        );
        content.setPadding(15,25,15,25);
        window.addView(content,
            new LinearLayout.LayoutParams(-1,150));

        FrameLayout.LayoutParams params =
            new FrameLayout.LayoutParams(280,-2);

        params.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        params.topMargin = 60 + desktop.getChildCount()*25;

        desktop.addView(window,params);

        close.setOnClickListener(v -> desktop.removeView(window));

        minimize.setOnClickListener(v -> window.setVisibility(View.GONE));

        window.setOnClickListener(v -> window.bringToFront());

        header.setOnTouchListener(new View.OnTouchListener() {
            float startX,startY;
            int originalX,originalY;

            public boolean onTouch(View v,MotionEvent event) {
                FrameLayout.LayoutParams p =
                    (FrameLayout.LayoutParams)window.getLayoutParams();

                if(event.getAction()==MotionEvent.ACTION_DOWN) {
                    startX=event.getRawX();
                    startY=event.getRawY();
                    originalX=p.leftMargin;
                    originalY=p.topMargin;
                    window.bringToFront();
                    return true;
                }

                if(event.getAction()==MotionEvent.ACTION_MOVE) {
                    p.gravity=Gravity.TOP|Gravity.LEFT;
                    p.leftMargin=originalX+(int)(event.getRawX()-startX);
                    p.topMargin=originalY+(int)(event.getRawY()-startY);
                    window.setLayoutParams(p);
                    return true;
                }
                return true;
            }
        });
    }

    void showStartMenu() {
        LinearLayout menu = new LinearLayout(this);
        menu.setOrientation(LinearLayout.VERTICAL);
        menu.setPadding(15,15,15,15);
        menu.setBackground(round(Color.rgb(20,30,50),15));

        TextView title = button("PÃO LAUNCHER",20);
        menu.addView(title);

        addMenu(menu,"Nova janela",() -> createWindow("Aplicativo"));

        addMenu(menu,"Google Chrome",() -> openApp("com.android.chrome"));

        addMenu(menu,"Roblox",() -> openApp("com.roblox.client"));

        addMenu(menu,"Configurações",() -> openApp("com.android.settings"));

        FrameLayout.LayoutParams p =
            new FrameLayout.LayoutParams(240,-2,
                Gravity.BOTTOM|Gravity.LEFT);
        p.bottomMargin=10;
        p.leftMargin=10;

        desktop.addView(menu,p);
    }

    void addMenu(LinearLayout menu,String name,Runnable action) {
        TextView item=button(name,16);
        item.setPadding(10,15,10,15);
        menu.addView(item);
        item.setOnClickListener(v -> {
            desktop.removeView(menu);
            action.run();
        });
    }

    void switchWorkspace() {
        workspace = workspace==1 ? 2 : 1;
        workspaceLabel.setText("Área "+workspace);
        desktop.removeAllViews();

        Toast.makeText(this,
            "Área de trabalho "+workspace,
            Toast.LENGTH_SHORT).show();

        createWindow("Área de trabalho "+workspace);
    }

    void openApp(String pkg) {
        try {
            android.content.Intent i =
                getPackageManager().getLaunchIntentForPackage(pkg);

            if(i!=null) startActivity(i);
            else Toast.makeText(this,
                "Aplicativo não encontrado",
                Toast.LENGTH_SHORT).show();
        } catch(Exception e) {
            Toast.makeText(this,"Erro ao abrir aplicativo",
                Toast.LENGTH_SHORT).show();
        }
    }

    GradientDrawable round(int color,int radius) {
        GradientDrawable d=new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);
        return d;
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
    }
}
