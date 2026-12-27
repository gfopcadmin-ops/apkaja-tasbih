package com.apkaja.tasbih;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

/**
 * Tasbih Digital Offline - APK Aja (com.apkaja.tasbih)
 * Single-activity counter: no permissions, no network, data stays in SharedPreferences.
 */
public class MainActivity extends Activity {

    private static final int BG = 0xFF0D1A14;
    private static final int CARD = 0xFF16261F;
    private static final int ACCENT = 0xFF3ED598;
    private static final int GOLD = 0xFFE9C46A;
    private static final int TEXT = 0xFFF2F7F4;
    private static final int MUTED = 0xFF8FA79C;

    private static final String[] DZIKIR = {"Subhanallah", "Alhamdulillah", "Allahu Akbar", "Bebas"};
    private static final int[] TARGETS = {33, 99, 300, 1000, 0}; // 0 = tanpa batas

    private SharedPreferences prefs;
    private int count = 0;
    private int rounds = 0;
    private int target = 33;
    private int dzikirIdx = 0;

    private TextView tvCount, tvSub, tvRounds, tvHint;
    private ProgressBar bar;
    private LinearLayout dzikirRow, targetRow;
    private View plusBtn;

    private int dp(float v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private GradientDrawable round(int fill, int stroke, float radiusDp) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.RECTANGLE);
        g.setColor(fill);
        g.setCornerRadius(dp(radiusDp));
        if (stroke != 0) g.setStroke(dp(1.5f), stroke);
        return g;
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        prefs = getSharedPreferences("tasbih", MODE_PRIVATE);
        count = prefs.getInt("count", 0);
        rounds = prefs.getInt("rounds", 0);
        target = prefs.getInt("target", 33);
        dzikirIdx = prefs.getInt("dzikir", 0);
        if (dzikirIdx < 0 || dzikirIdx >= DZIKIR.length) dzikirIdx = 0;

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        int pad = dp(20);
        root.setPadding(pad, dp(28), pad, dp(16));

        TextView title = new TextView(this);
        title.setText("Tasbih Digital");
        title.setTextColor(GOLD);
        title.setTextSize(22);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        root.addView(title);

        TextView sub = new TextView(this);
        sub.setText("Offline \u2022 tanpa iklan \u2022 tanpa izin");
        sub.setTextColor(MUTED);
        sub.setTextSize(12);
        root.addView(sub);

        // ---- dzikir selector ----
        dzikirRow = new LinearLayout(this);
        dzikirRow.setOrientation(LinearLayout.HORIZONTAL);
        dzikirRow.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.topMargin = dp(18);
        root.addView(dzikirRow, rlp);
        buildDzikirChips();

        // ---- big count card ----
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        card.setBackground(round(CARD, 0, 28));
        card.setPadding(dp(16), dp(22), dp(16), dp(22));
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.topMargin = dp(16);
        root.addView(card, clp);
        card.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { plus(); }
        });

        TextView tvLabel = new TextView(this);
        tvLabel.setText(DZIKIR[dzikirIdx]);
        tvLabel.setTextColor(MUTED);
        tvLabel.setTextSize(16);
        card.addView(tvLabel);
        this.tvLabel = tvLabel;

        tvCount = new TextView(this);
        tvCount.setTextColor(TEXT);
        tvCount.setTextSize(96);
        tvCount.setGravity(Gravity.CENTER);
        tvCount.setTypeface(Typeface.DEFAULT_BOLD);
        tvCount.setIncludeFontPadding(false);
        card.addView(tvCount);

        tvSub = new TextView(this);
        tvSub.setTextColor(GOLD);
        tvSub.setTextSize(18);
        card.addView(tvSub);

        bar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        bar.setProgressTintList(ColorStateList.valueOf(ACCENT));
        bar.setMax(100);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(8));
        blp.topMargin = dp(12);
        card.addView(bar, blp);

        tvRounds = new TextView(this);
        tvRounds.setTextColor(MUTED);
        tvRounds.setTextSize(13);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp.topMargin = dp(8);
        card.addView(tvRounds, tlp);

        // ---- target chips ----
        targetRow = new LinearLayout(this);
        targetRow.setOrientation(LinearLayout.HORIZONTAL);
        targetRow.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams trlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        trlp.topMargin = dp(14);
        root.addView(targetRow, trlp);
        buildTargetChips();

        // ---- controls ----
        LinearLayout ctl = new LinearLayout(this);
        ctl.setOrientation(LinearLayout.HORIZONTAL);
        ctl.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams ctlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ctlp.topMargin = dp(18);
        root.addView(ctl, ctlp);

        TextView minus = new TextView(this);
        minus.setText("\u2212");
        minus.setTextColor(TEXT);
        minus.setTextSize(30);
        minus.setGravity(Gravity.CENTER);
        minus.setBackground(round(CARD, 0x553ED598, 50));
        ctl.addView(minus, new LinearLayout.LayoutParams(dp(64), dp(64)));
        minus.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { minus(); }
        });

        View spacer1 = new View(this);
        ctl.addView(spacer1, new LinearLayout.LayoutParams(dp(18), dp(1)));

        TextView reset = new TextView(this);
        reset.setText("Reset");
        reset.setTextColor(TEXT);
        reset.setTextSize(16);
        reset.setGravity(Gravity.CENTER);
        reset.setBackground(round(CARD, 0x33FFFFFF, 16));
        ctl.addView(reset, new LinearLayout.LayoutParams(dp(100), dp(52)));
        reset.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { askReset(); }
        });

        View spacer2 = new View(this);
        ctl.addView(spacer2, new LinearLayout.LayoutParams(dp(18), dp(1)));

        TextView plus = new TextView(this);
        plus.setText("+");
        plus.setTextColor(0xFF06231A);
        plus.setTextSize(40);
        plus.setTypeface(Typeface.DEFAULT_BOLD);
        plus.setGravity(Gravity.CENTER);
        plus.setBackground(round(ACCENT, 0, 44));
        ctl.addView(plus, new LinearLayout.LayoutParams(dp(88), dp(88)));
        plusBtn = plus;
        plus.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { plus(); }
        });

        // ---- hint ----
        tvHint = new TextView(this);
        tvHint.setText("Ketuk + atau angka untuk berdzikir. Hitungan tersimpan otomatis di perangkat ini.");
        tvHint.setTextColor(MUTED);
        tvHint.setTextSize(12);
        tvHint.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hlp.topMargin = dp(14);
        root.addView(tvHint, hlp);

        // ---- footer ----
        View filler = new View(this);
        root.addView(filler, new LinearLayout.LayoutParams(1, 0, 1f));
        TextView footer = new TextView(this);
        footer.setText("APK Aja \u2022 apkaja.com");
        footer.setTextColor(0xFF567066);
        footer.setTextSize(11);
        root.addView(footer);

        setContentView(root);
        refresh();
    }

    private TextView tvLabel;

    private TextView chip(String text, boolean selected) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextSize(13);
        t.setGravity(Gravity.CENTER);
        t.setPadding(dp(12), dp(7), dp(12), dp(7));
        t.setTextColor(selected ? 0xFF06231A : TEXT);
        t.setTypeface(selected ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
        t.setBackground(round(selected ? ACCENT : CARD, selected ? 0 : 0x33FFFFFF, 18));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.leftMargin = dp(3);
        lp.rightMargin = dp(3);
        t.setLayoutParams(lp);
        return t;
    }

    private void buildDzikirChips() {
        dzikirRow.removeAllViews();
        for (int i = 0; i < DZIKIR.length; i++) {
            final int idx = i;
            TextView t = chip(DZIKIR[i], i == dzikirIdx);
            t.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { selectDzikir(idx); }
            });
            dzikirRow.addView(t);
        }
    }

    private void buildTargetChips() {
        targetRow.removeAllViews();
        for (int i = 0; i < TARGETS.length; i++) {
            final int t = TARGETS[i];
            TextView tv = chip(t == 0 ? "\u221e" : String.valueOf(t), t == target);
            tv.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { setTarget(t); }
            });
            targetRow.addView(tv);
        }
    }

    private void selectDzikir(int idx) {
        dzikirIdx = idx;
        tvLabel.setText(DZIKIR[idx]);
        buildDzikirChips();
        if (idx == 0 || idx == 1 || idx == 2) {
            if (target != 33) setTarget(33);
        }
        save();
    }

    private void setTarget(int t) {
        if (target == t) return;
        target = t;
        if (target > 0 && count > target) {
            count = 0;
            rounds = 0;
        }
        buildTargetChips();
        refresh();
        save();
    }

    private void plus() {
        if (plusBtn != null) plusBtn.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
        boolean finished = false;
        if (target > 0 && count >= target) {
            rounds++;
            count = 0;
            finished = true;
        }
        count++;
        if (target > 0 && count == target) {
            plusBtn.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
            String msg = rounds > 0 ? "Putaran " + (rounds + 1) + " selesai (" + target + "x)" : target + "x selesai";
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
        } else if (finished) {
            Toast.makeText(this, "Putaran " + rounds + " selesai \u2014 lanjut putaran " + (rounds + 1), Toast.LENGTH_SHORT).show();
        }
        refresh();
        save();
    }

    private void minus() {
        if (count > 0) {
            count--;
        } else if (rounds > 0) {
            rounds--;
            count = target > 0 ? target - 1 : 0;
        }
        refresh();
        save();
    }

    private void askReset() {
        new AlertDialog.Builder(this)
                .setTitle("Reset hitungan?")
                .setMessage("Hitungan dan jumlah putaran akan dikembalikan ke 0.")
                .setPositiveButton("Reset", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int w) {
                        count = 0;
                        rounds = 0;
                        refresh();
                        save();
                    }
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private void refresh() {
        tvCount.setText(String.valueOf(count));
        if (target > 0) {
            tvSub.setText(count + " / " + target);
            bar.setVisibility(View.VISIBLE);
            bar.setMax(target);
            bar.setProgress(Math.min(count, target));
            tvRounds.setText("Putaran selesai: " + rounds);
            boolean done = count == target;
            tvCount.setTextColor(done ? ACCENT : TEXT);
        } else {
            tvSub.setText("tanpa batas");
            bar.setVisibility(View.INVISIBLE);
            tvRounds.setText("Tanpa batas \u2014 hitung sebanyak yang diinginkan");
            tvCount.setTextColor(TEXT);
        }
    }

    private void save() {
        prefs.edit().putInt("count", count).putInt("rounds", rounds)
                .putInt("target", target).putInt("dzikir", dzikirIdx).apply();
    }
}