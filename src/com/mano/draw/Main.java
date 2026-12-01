package com.mano.draw;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.security.SecureRandom;
import java.util.*;

public class Main extends Activity {
    static final int BG = Color.parseColor("#150A10"), CARD = Color.parseColor("#2A1420"), ACC = Color.parseColor("#FBBF24"),
            TXT = Color.parseColor("#FFF6E6"), SUB = Color.parseColor("#BFA38C"), GRN = Color.parseColor("#4ADE80"), DEEP = Color.parseColor("#5A1A3A");
    SharedPreferences sp; EditText names, teamsN; LinearLayout resBox; TextView big; Handler h = new Handler(); SecureRandom rnd = new SecureRandom();

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }
    GradientDrawable bg(int c, int r) { GradientDrawable g = new GradientDrawable(); g.setColor(c); g.setCornerRadius(dp(r)); return g; }
    TextView tv(String s, int size, int color, boolean bold) { TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); if (bold) t.setTypeface(Typeface.DEFAULT_BOLD); return t; }
    LinearLayout.LayoutParams lp(int top) { LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(top); return p; }
    List<String> list() { List<String> l = new ArrayList<>(); for (String s : names.getText().toString().split("[\\n,،]")) { s = s.trim(); if (!s.isEmpty()) l.add(s); } sp.edit().putString("n", names.getText().toString()).apply(); return l; }
    TextView btn(String s) { TextView t = tv(s, 15, Color.BLACK, true); t.setGravity(Gravity.CENTER); t.setPadding(dp(8), dp(14), dp(8), dp(14)); t.setBackground(bg(ACC, 14)); return t; }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b); sp = getSharedPreferences("d", 0);
        ScrollView sv = new ScrollView(this); sv.setBackgroundColor(BG); sv.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(16), dp(40), dp(16), dp(40)); sv.addView(c);
        c.addView(tv("🎲 قرعة", 30, ACC, true));
        c.addView(tv("اختار واحد، قسّم فرق، أو رتّب دور عشوائي", 14, SUB, false));
        names = new EditText(this); names.setHint("اكتب الأسماء، كل اسم في سطر (أو بينهم فاصلة)"); names.setMinLines(5); names.setGravity(Gravity.TOP | Gravity.RIGHT); names.setTextColor(TXT); names.setHintTextColor(SUB); names.setBackground(bg(CARD, 14)); names.setPadding(dp(12), dp(12), dp(12), dp(12)); names.setText(sp.getString("n", ""));
        c.addView(names, lp(12));
        LinearLayout r = new LinearLayout(this); TextView one = btn("🎯 اختار واحد"), ord = btn("🔀 رتّب عشوائي");
        for (TextView t : new TextView[]{one, ord}) { LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, 1); p.setMarginEnd(dp(8)); r.addView(t, p); } c.addView(r, lp(10));
        LinearLayout r2 = new LinearLayout(this); r2.setGravity(Gravity.CENTER_VERTICAL); teamsN = new EditText(this); teamsN.setHint("عدد الفرق"); teamsN.setInputType(InputType.TYPE_CLASS_NUMBER); teamsN.setText("2"); teamsN.setTextColor(TXT); teamsN.setHintTextColor(SUB); teamsN.setSingleLine(true);
        TextView tm = btn("👥 قسّم فرق"); r2.addView(teamsN, new LinearLayout.LayoutParams(0, -2, 1)); LinearLayout.LayoutParams p2 = new LinearLayout.LayoutParams(0, -2, 2); p2.setMarginStart(dp(8)); r2.addView(tm, p2); c.addView(r2, lp(10));
        resBox = new LinearLayout(this); resBox.setOrientation(LinearLayout.VERTICAL); c.addView(resBox, lp(14));
        c.addView(tv("الاختيار باستخدام مولد أرقام عشوائي آمن، كل اسم له نفس الفرصة. الأسماء بتتحفظ على جهازك. التوزيع على الفرق متساوي قدر الإمكان.", 12, SUB, false), lp(14));
        one.setOnClickListener(v -> pick()); ord.setOnClickListener(v -> order()); tm.setOnClickListener(v -> teams());
        setContentView(sv);
    }

    void pick() {
        final List<String> l = list(); resBox.removeAllViews(); if (l.size() < 2) { Toast.makeText(this, "اكتب اسمين على الأقل", Toast.LENGTH_SHORT).show(); return; }
        LinearLayout s = new LinearLayout(this); s.setOrientation(LinearLayout.VERTICAL); s.setGravity(Gravity.CENTER); s.setPadding(dp(16), dp(26), dp(16), dp(26)); s.setBackground(bg(DEEP, 24));
        s.addView(tv("🎯 الفائز", 13, SUB, false)); big = tv("...", 34, TXT, true); big.setGravity(Gravity.CENTER); s.addView(big, lp(4)); resBox.addView(s);
        final String win = l.get(rnd.nextInt(l.size())); final int[] n = {0};
        Runnable r = new Runnable() { public void run() { if (n[0] < 14) { big.setText(l.get(rnd.nextInt(l.size()))); n[0]++; h.postDelayed(this, 60 + n[0] * 12); } else { big.setText(win); big.setTextColor(ACC); } } }; big.setTextColor(TXT); h.post(r);
    }

    void order() {
        List<String> l = list(); resBox.removeAllViews(); if (l.size() < 2) { Toast.makeText(this, "اكتب اسمين على الأقل", Toast.LENGTH_SHORT).show(); return; }
        Collections.shuffle(l, rnd);
        for (int i = 0; i < l.size(); i++) { TextView t = tv((i + 1) + ".  " + l.get(i), 17, i == 0 ? ACC : TXT, true); t.setPadding(dp(14), dp(11), dp(14), dp(11)); t.setBackground(bg(i == 0 ? DEEP : CARD, 12)); resBox.addView(t, lp(6)); }
    }

    void teams() {
        List<String> l = list(); resBox.removeAllViews(); int k; try { k = Integer.parseInt(teamsN.getText().toString().trim()); } catch (Exception e) { k = 0; }
        if (l.size() < 2 || k < 2 || k > l.size()) { Toast.makeText(this, "اكتب أسماء أكتر من عدد الفرق (٢ على الأقل)", Toast.LENGTH_LONG).show(); return; }
        Collections.shuffle(l, rnd); List<List<String>> ts = new ArrayList<>(); for (int i = 0; i < k; i++) ts.add(new ArrayList<String>()); for (int i = 0; i < l.size(); i++) ts.get(i % k).add(l.get(i));
        for (int i = 0; i < k; i++) { LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(14), dp(12), dp(14), dp(12)); c.setBackground(bg(CARD, 14)); c.addView(tv("الفريق " + (i + 1) + "  (" + ts.get(i).size() + ")", 16, ACC, true));
            StringBuilder sb = new StringBuilder(); for (String s : ts.get(i)) sb.append("• ").append(s).append("\n"); c.addView(tv(sb.toString().trim(), 15, TXT, false), lp(4)); resBox.addView(c, lp(8)); }
    }
}
