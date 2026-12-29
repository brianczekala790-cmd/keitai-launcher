package pl.keitai.launcher;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Bundle;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
    private LinearLayout home;
    private ListView list;
    private final List<ResolveInfo> apps = new ArrayList<>();

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        FrameLayout root = new FrameLayout(this);
        home = new LinearLayout(this);
        home.setOrientation(LinearLayout.VERTICAL);
        home.setGravity(Gravity.CENTER);
        home.addView(clock("HH:mm", "h:mm a", 56));
        home.addView(clock("EEEE, d MMMM", "EEEE, d MMMM", 16));
        TextView hint = new TextView(this);
        hint.setText("OK = aplikacje");
        hint.setGravity(Gravity.CENTER);
        home.addView(hint);
        home.setOnClickListener(v -> showMenu(true));
        list = new ListView(this);
        list.setOnItemClickListener((p, v, pos, id) -> {
            String pkg = apps.get(pos).activityInfo.packageName;
            String cls = apps.get(pos).activityInfo.name;
            startActivity(new Intent(Intent.ACTION_MAIN)
                    .setClassName(pkg, cls)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        });
        root.addView(home);
        root.addView(list);
        setContentView(root);
        showMenu(false);
    }

    private TextClock clock(String f24, String f12, int size) {
        TextClock c = new TextClock(this);
        c.setFormat24Hour(f24);
        c.setFormat12Hour(f12);
        c.setTextSize(size);
        c.setGravity(Gravity.CENTER);
        return c;
    }

    // Lista odświeża się przy każdym powrocie, więc nowe aplikacje pojawiają się same.
    @Override
    protected void onResume() {
        super.onResume();
        PackageManager pm = getPackageManager();
        Intent q = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
        apps.clear();
        apps.addAll(pm.queryIntentActivities(q, 0));
        Collections.sort(apps, new ResolveInfo.DisplayNameComparator(pm));
        List<String> names = new ArrayList<>();
        for (ResolveInfo a : apps) names.add(a.loadLabel(pm).toString());
        list.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, names));
    }

    private void showMenu(boolean menu) {
        list.setVisibility(menu ? View.VISIBLE : View.GONE);
        home.setVisibility(menu ? View.GONE : View.VISIBLE);
        if (menu) list.requestFocus();
    }

    @Override
    public boolean onKeyDown(int code, KeyEvent e) {
        if (home.getVisibility() == View.VISIBLE && code != KeyEvent.KEYCODE_BACK) {
            if (code == KeyEvent.KEYCODE_DPAD_CENTER || code == KeyEvent.KEYCODE_ENTER) {
                showMenu(true);
                return true;
            }
            // Pomaga ustalić kody klawiszy telefonu.
            Toast.makeText(this, "Kod klawisza: " + code, Toast.LENGTH_SHORT).show();
        }
        return super.onKeyDown(code, e);
    }

    @Override
    public void onBackPressed() {
        showMenu(false);
    }
}
