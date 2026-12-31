package com.paolauncher.desktop;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {

    FrameLayout root, desktop, overlays;
    LinearLayout taskbar, taskButtons;
    TextView clock, workspaceText;
    Handler handler = new Handler();
    int workspace = 1;
    int nextWindow = 0;
    boolean menuOpen = false;
    boolean panelOpen = false;

    ArrayList<WindowItem> windows = new ArrayList<>();
    ArrayList<ResolveInfo> apps = new ArrayList<>();

    class WindowItem {
        View view;
        int workspace;
        TextView button;
    }

    Runnable clockTask = new Runnable() {
        @Override public void run() {
            if (clock != null) {
                String t = new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date());
                String d = new SimpleDateFormat("EEE, dd/MM", Locale.getDefault()).format(new Date());
                clock.setText(t + "\n" + d);
            }
            handler.postDelayed(this, 1000);
        }
    };

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);

        getWindow().setStatusBarColor(Color.rgb(9,17,32));
        getWindow().setNavigationBarColor(Color.rgb(9,17,32));

        loadApps();

        root = new FrameLayout(this);
        root.setBackgroundColor(Color.rgb(8,17,35));

        desktop = new FrameLayout(this);
        GradientDrawable wallpaper = new GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            new int[]{
                Color.rgb(8,24,58),
                Color.rgb(15,85,150),
                Color.rgb(30,35,105),
                Color.rgb(5,12,30)
            }
        );
        desktop.setBackground(wallpaper);
        root.addView(desktop, new FrameLayout.LayoutParams(-1,-1));

        createDesktopShortcuts();
        createTopBar();
        createTaskbar();

        overlays = new FrameLayout(this);
        root.addView(overlays, new FrameLayout.LayoutParams(-1,-1));

        setContentView(root);
        handler.post(clockTask);
    }

    void loadApps() {
        Intent intent = new Intent(Intent.ACTION_MAIN);
        intent.addCategory(Intent.CATEGORY_LAUNCHER);
        apps = new ArrayList<>(getPackageManager().queryIntentActivities(intent,0));
        Collections.sort(apps,(a,b) ->
            a.loadLabel(getPackageManager()).toString().compareToIgnoreCase(
                b.loadLabel(getPackageManager()).toString()));
    }

    GradientDrawable shape(int color,int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    int dp(int n) {
        return (int)(n * getResources().getDisplayMetrics().density + 0.5f);
    }

    TextView label(String value,int size,int color) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setGravity(Gravity.CENTER);
        return t;
    }

    TextView actionButton(String value) {
        TextView t = label(value,14,Color.WHITE);
        t.setPadding(dp(12),dp(8),dp(12),dp(8));
        t.setBackground(shape(Color.rgb(40,65,100),12));
        return t;
    }

    void createTopBar() {
        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.setPadding(dp(12),dp(5),dp(12),dp(5));
        top.setBackgroundColor(Color.argb(190,8,18,38));

        TextView brand = label("🍞 PÃO DESKTOP",15,Color.WHITE);
        brand.setTypeface(null,Typeface.BOLD);
        top.addView(brand);

        View space = new View(this);
        top.addView(space,new LinearLayout.LayoutParams(0,1,1));

        TextView quick = actionButton("⚙  Rápido");
        top.addView(quick);
        quick.setOnClickListener(v -> toggleQuickPanel());

        FrameLayout.LayoutParams p = new FrameLayout.LayoutParams(
            -1,dp(48),Gravity.TOP);
        desktop.addView(top,p);
    }

    void createDesktopShortcuts() {
        LinearLayout icons = new LinearLayout(this);
        icons.setOrientation(LinearLayout.VERTICAL);
        icons.setPadding(dp(10),dp(62),dp(8),dp(10));

        addSystemShortcut(icons,"📁","Arquivos", "com.google.android.documentsui");
        addSystemShortcut(icons,"⚙️","Configurações","com.android.settings");
        addSystemShortcut(icons,"🌐","Chrome","com.android.chrome");
        addSystemShortcut(icons,"🎮","Roblox","com.roblox.client");

        FrameLayout.LayoutParams p = new FrameLayout.LayoutParams(
            dp(100),-1,Gravity.TOP | Gravity.LEFT);
        desktop.addView(icons,p);
    }

    void addSystemShortcut(LinearLayout parent,String emoji,String name,String pkg) {
        LinearLayout item = new LinearLayout(this);
        item.setOrientation(LinearLayout.VERTICAL);
        item.setGravity(Gravity.CENTER);
        item.setPadding(dp(4),dp(7),dp(4),dp(7));

        TextView icon = label(emoji,30,Color.WHITE);
        item.addView(icon);

        TextView title = label(name,12,Color.WHITE);
        item.addView(title);

        parent.addView(item,new LinearLayout.LayoutParams(-1,dp(85)));
        item.setOnClickListener(v -> openPackage(pkg));
    }

    void createTaskbar() {
        taskbar = new LinearLayout(this);
        taskbar.setGravity(Gravity.CENTER_VERTICAL);
        taskbar.setPadding(dp(7),dp(5),dp(7),dp(5));
        taskbar.setBackgroundColor(Color.rgb(8,15,29));

        TextView start = label("⊞",29,Color.WHITE);
        start.setBackground(shape(Color.rgb(25,85,155),13));
        taskbar.addView(start,new LinearLayout.LayoutParams(dp(48),dp(45)));
        start.setOnClickListener(v -> toggleStart());

        TextView one = actionButton("1");
        taskbar.addView(one);
        one.setOnClickListener(v -> switchWorkspace(1));

        TextView two = actionButton("2");
        taskbar.addView(two);
        two.setOnClickListener(v -> switchWorkspace(2));

        ScrollView scroll = new ScrollView(this);
        scroll.setHorizontalScrollBarEnabled(false);
        taskButtons = new LinearLayout(this);
        taskButtons.setGravity(Gravity.CENTER_VERTICAL);
        scroll.addView(taskButtons);
        taskbar.addView(scroll,new LinearLayout.LayoutParams(0,dp(48),1));

        clock = label("",11,Color.WHITE);
        taskbar.addView(clock,new LinearLayout.LayoutParams(dp(70),dp(45)));

        FrameLayout.LayoutParams p = new FrameLayout.LayoutParams(
            -1,dp(58),Gravity.BOTTOM);
        root.addView(taskbar,p);
    }

    void toggleStart() {
        if (menuOpen) {
            overlays.removeAllViews();
            menuOpen = false;
        } else {
            showStartMenu();
        }
    }

    void showStartMenu() {
        overlays.removeAllViews();
        menuOpen = true;

        LinearLayout menu = new LinearLayout(this);
        menu.setOrientation(LinearLayout.VERTICAL);
        menu.setPadding(dp(15),dp(15),dp(15),dp(15));
        menu.setBackground(shape(Color.rgb(19,30,52),20));
        menu.setElevation(dp(20));

        TextView title = label("PÃO LAUNCHER",22,Color.WHITE);
        title.setTypeface(null,Typeface.BOLD);
        menu.addView(title);

        TextView subtitle = label("Aplicativos instalados",13,Color.LTGRAY);
        menu.addView(subtitle);

        EditText search = new EditText(this);
        search.setSingleLine(true);
        search.setTextColor(Color.WHITE);
        search.setHintTextColor(Color.LTGRAY);
        search.setHint("Pesquisar aplicativo...");
        search.setBackground(shape(Color.rgb(40,55,78),12));
        menu.addView(search);

        ScrollView listScroll = new ScrollView(this);
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        listScroll.addView(list);
        menu.addView(listScroll,new LinearLayout.LayoutParams(-1,0,1));

        addStartItem(list,"🖥  Meu computador",() -> createWindow("Meu computador"));
        addStartItem(list,"🎨  Personalização",() -> showSettings());
        addStartItem(list,"⚙  Configurações Android",() -> openPackage("com.android.settings"));

        for (ResolveInfo app : apps) addAppItem(list,app);

        search.addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence s,int st,int c,int a) {}
            public void onTextChanged(CharSequence s,int st,int before,int count) {
                String q=s.toString().toLowerCase(Locale.ROOT);
                for(int i=3;i<list.getChildCount();i++) {
                    View v=list.getChildAt(i);
                    Object tag=v.getTag();
                    if(tag instanceof String)
                        v.setVisibility(((String)tag).toLowerCase(Locale.ROOT).contains(q)
                            ? View.VISIBLE:View.GONE);
                }
            }
            public void afterTextChanged(android.text.Editable e) {}
        });

        FrameLayout.LayoutParams p = new FrameLayout.LayoutParams(
            dp(310),dp(440),Gravity.BOTTOM | Gravity.LEFT);
        p.leftMargin=dp(8);
        p.bottomMargin=dp(66);
        overlays.addView(menu,p);
    }

    void addStartItem(LinearLayout list,String name,Runnable action) {
        TextView t=label(name,14,Color.WHITE);
        t.setGravity(Gravity.CENTER_VERTICAL);
        t.setPadding(dp(10),dp(12),dp(10),dp(12));
        list.addView(t);
        t.setOnClickListener(v -> {
            overlays.removeAllViews();
            menuOpen=false;
            action.run();
        });
    }

    void addAppItem(LinearLayout list,ResolveInfo app) {
        String name=app.loadLabel(getPackageManager()).toString();
        LinearLayout row=new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(8),dp(7),dp(8),dp(7));

        ImageView icon=new ImageView(this);
        try { icon.setImageDrawable(app.loadIcon(getPackageManager())); }
        catch(Exception ignored) {}
        row.addView(icon,new LinearLayout.LayoutParams(dp(32),dp(32)));

        TextView title=label(name,14,Color.WHITE);
        title.setGravity(Gravity.CENTER_VERTICAL);
        title.setPadding(dp(12),0,0,0);
        row.addView(title,new LinearLayout.LayoutParams(0,dp(40),1));
        row.setTag(name);
        list.addView(row);
        row.setOnClickListener(v -> {
            overlays.removeAllViews();
            menuOpen=false;
            openResolveInfo(app);
        });
    }

    void openResolveInfo(ResolveInfo app) {
        Intent i=new Intent(Intent.ACTION_MAIN);
        i.addCategory(Intent.CATEGORY_LAUNCHER);
        i.setClassName(app.activityInfo.packageName,app.activityInfo.name);
        try { startActivity(i); }
        catch(Exception e) { toast("Não foi possível abrir o aplicativo."); }
    }

    void openPackage(String pkg) {
        try {
            Intent i=getPackageManager().getLaunchIntentForPackage(pkg);
            if(i!=null) startActivity(i);
            else toast("Aplicativo não encontrado.");
        } catch(Exception e) { toast("Erro ao abrir aplicativo."); }
    }

    void toggleQuickPanel() {
        if(panelOpen) {
            overlays.removeAllViews();
            panelOpen=false;
            return;
        }

        overlays.removeAllViews();
        panelOpen=true;

        LinearLayout panel=new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(15),dp(15),dp(15),dp(15));
        panel.setBackground(shape(Color.rgb(20,32,55),18));
        panel.setElevation(dp(20));

        TextView title=label("PAINEL RÁPIDO",18,Color.WHITE);
        panel.addView(title);

        addStartItem(panel,"⚙ Configurações",() -> {
            panelOpen=false;
            showSettings();
        });
        addStartItem(panel,"🎨 Personalização",() -> {
            panelOpen=false;
            showSettings();
        });
        addStartItem(panel,"🖥 Nova janela",() -> {
            panelOpen=false;
            createWindow("Nova janela");
        });
        addStartItem(panel,"✕ Fechar painel",() -> {
            overlays.removeAllViews();
            panelOpen=false;
        });

        FrameLayout.LayoutParams p=new FrameLayout.LayoutParams(
            dp(250),-2,Gravity.TOP|Gravity.RIGHT);
        p.topMargin=dp(55);
        p.rightMargin=dp(8);
        overlays.addView(panel,p);
    }

    void showSettings() {
        createWindow("Personalização");
        WindowItem item=windows.get(windows.size()-1);
        LinearLayout body=(LinearLayout)((LinearLayout)item.view).getChildAt(1);
        body.removeAllViews();

        addSetting(body,"Azul escuro",new int[]{
            Color.rgb(8,24,58),Color.rgb(15,85,150),Color.rgb(30,35,105)});
        addSetting(body,"Roxo",new int[]{
            Color.rgb(35,10,65),Color.rgb(100,40,150),Color.rgb(15,10,35)});
        addSetting(body,"Verde",new int[]{
            Color.rgb(5,45,35),Color.rgb(15,120,90),Color.rgb(5,20,25)});
    }

    void addSetting(LinearLayout body,String name,int[] colors) {
        TextView t=actionButton("Papel de parede: "+name);
        body.addView(t);
        t.setOnClickListener(v -> {
            GradientDrawable bg=new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,colors);
            desktop.setBackground(bg);
        });
    }

    void createWindow(String name) {
        LinearLayout win=new LinearLayout(this);
        win.setOrientation(LinearLayout.VERTICAL);
        win.setBackground(shape(Color.rgb(25,36,57),16));
        win.setElevation(dp(18));

        LinearLayout bar=new LinearLayout(this);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(dp(8),0,dp(5),0);
        bar.setBackground(shape(Color.rgb(25,75,130),14));

        TextView title=label(name,14,Color.WHITE);
        title.setGravity(Gravity.CENTER_VERTICAL);
        title.setTypeface(null,Typeface.BOLD);
        bar.addView(title,new LinearLayout.LayoutParams(0,dp(43),1));

        TextView min=label("—",20,Color.WHITE);
        bar.addView(min,new LinearLayout.LayoutParams(dp(38),dp(43)));

        TextView close=label("✕",16,Color.WHITE);
        bar.addView(close,new LinearLayout.LayoutParams(dp(38),dp(43)));

        win.addView(bar);

        LinearLayout body=new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(12),dp(12),dp(12),dp(12));

        TextView content=label("Bem-vindo ao PÃO LAUNCHER",16,Color.WHITE);
        body.addView(content);
        win.addView(body,new LinearLayout.LayoutParams(-1,dp(175)));

        int offset=dp(45+(nextWindow%5)*22);
        FrameLayout.LayoutParams p=new FrameLayout.LayoutParams(
            dp(300),-2,Gravity.TOP|Gravity.LEFT);
        p.leftMargin=offset;
        p.topMargin=dp(85)+offset;

        desktop.addView(win,p);

        WindowItem item=new WindowItem();
        item.view=win;
        item.workspace=workspace;
        item.button=actionButton(name.length()>9?name.substring(0,9):name);
        windows.add(item);
        taskButtons.addView(item.button);

        item.button.setOnClickListener(v -> {
            if(win.getVisibility()==View.VISIBLE) win.setVisibility(View.GONE);
            else {
                win.setVisibility(View.VISIBLE);
                win.bringToFront();
            }
        });

        min.setOnClickListener(v -> win.setVisibility(View.GONE));
        close.setOnClickListener(v -> {
            desktop.removeView(win);
            taskButtons.removeView(item.button);
            windows.remove(item);
        });

        win.setOnClickListener(v -> win.bringToFront());

        bar.setOnTouchListener(new View.OnTouchListener() {
            float sx,sy;
            int ox,oy;
            public boolean onTouch(View v,MotionEvent e) {
                FrameLayout.LayoutParams lp=(FrameLayout.LayoutParams)win.getLayoutParams();
                if(e.getAction()==MotionEvent.ACTION_DOWN) {
                    sx=e.getRawX(); sy=e.getRawY();
                    ox=lp.leftMargin; oy=lp.topMargin;
                    win.bringToFront();
                    return true;
                }
                if(e.getAction()==MotionEvent.ACTION_MOVE) {
                    lp.leftMargin=ox+(int)(e.getRawX()-sx);
                    lp.topMargin=oy+(int)(e.getRawY()-sy);
                    win.setLayoutParams(lp);
                    return true;
                }
                return true;
            }
        });

        nextWindow++;
    }

    void switchWorkspace(int target) {
        workspace=target;
        for(WindowItem w:windows)
            w.view.setVisibility(w.workspace==workspace?View.VISIBLE:View.GONE);
        toast("Área de trabalho "+workspace);
    }

    void toast(String message) {
        Toast.makeText(this,message,Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(clockTask);
        super.onDestroy();
    }
}
