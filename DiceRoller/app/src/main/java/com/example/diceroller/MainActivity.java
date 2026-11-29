package com.example.diceroller;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Vibrator;
import android.os.VibratorManager;
import android.view.Gravity;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.Random;

public class MainActivity extends Activity {

    static final long ROLL_MS = 4000L;
    static final long TICK_MS = 90L;

    Random random = new Random();
    Handler handler = new Handler(Looper.getMainLooper());
    int count = 1;
    int[] values = {1};
    boolean rolling = false;
    long rollEndAt = 0;

    LinearLayout diceRow;
    TextView totalText, countLabel, statusText;
    Button rollButton;

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);
        buildUI();
        renderAll();
    }

    void buildUI() {
        LinearLayout base = new LinearLayout(this);
        base.setOrientation(LinearLayout.VERTICAL);
        base.setGravity(Gravity.CENTER_HORIZONTAL);
        base.setPadding(24, dp(30), 24, dp(26));
        GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{Color.rgb(21, 128, 61), Color.rgb(11, 84, 41), Color.rgb(5, 48, 23)});
        base.setBackground(bg);
        setContentView(base);

        TextView title = new TextView(this);
        title.setText("DICE ROLLER");
        title.setTextColor(Color.WHITE);
        title.setTextSize(30);
        title.setTypeface(null, Typeface.BOLD);
        title.setLetterSpacing(0.08f);
        title.setGravity(Gravity.CENTER);
        base.addView(title);

        TextView sub = new TextView(this);
        sub.setText("Press ROLL and wait for your luck");
        sub.setTextColor(Color.rgb(190, 232, 200));
        sub.setTextSize(14);
        sub.setGravity(Gravity.CENTER);
        sub.setPadding(0, dp(4), 0, 0);
        base.addView(sub);

        LinearLayout middle = new LinearLayout(this);
        middle.setOrientation(LinearLayout.VERTICAL);
        middle.setGravity(Gravity.CENTER);
        base.addView(middle, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        diceRow = new LinearLayout(this);
        diceRow.setGravity(Gravity.CENTER);
        diceRow.setOrientation(LinearLayout.HORIZONTAL);
        middle.addView(diceRow, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        totalText = new TextView(this);
        totalText.setTextColor(Color.WHITE);
        totalText.setTextSize(26);
        totalText.setTypeface(null, Typeface.BOLD);
        totalText.setGravity(Gravity.CENTER);
        totalText.setPadding(0, dp(24), 0, dp(4));
        middle.addView(totalText, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        statusText = new TextView(this);
        statusText.setTextColor(Color.rgb(190, 232, 200));
        statusText.setTextSize(14);
        statusText.setGravity(Gravity.CENTER);
        middle.addView(statusText, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        TextView choose = new TextView(this);
        choose.setText("NUMBER OF DICE");
        choose.setTextColor(Color.rgb(190, 232, 200));
        choose.setTextSize(12);
        choose.setTypeface(null, Typeface.BOLD);
        choose.setLetterSpacing(0.12f);
        choose.setGravity(Gravity.CENTER);
        base.addView(choose);

        LinearLayout controls = new LinearLayout(this);
        controls.setGravity(Gravity.CENTER);
        Button minus = roundButton("−");
        Button plus = roundButton("+");
        minus.setTextSize(22);
        plus.setTextSize(22);
        controls.addView(minus);
        countLabel = new TextView(this);
        countLabel.setTextColor(Color.WHITE);
        countLabel.setTextSize(20);
        countLabel.setTypeface(null, Typeface.BOLD);
        countLabel.setGravity(Gravity.CENTER);
        controls.addView(countLabel, new LinearLayout.LayoutParams(dp(70), LinearLayout.LayoutParams.WRAP_CONTENT));
        controls.addView(plus);
        base.addView(controls, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        rollButton = new Button(this);
        rollButton.setText("ROLL  DICE");
        rollButton.setAllCaps(false);
        rollButton.setTextSize(20);
        rollButton.setTypeface(null, Typeface.BOLD);
        rollButton.setTextColor(Color.rgb(7, 48, 24));
        GradientDrawable rb = new GradientDrawable();
        rb.setColor(Color.rgb(255, 199, 44));
        rb.setCornerRadius(dp(30));
        rollButton.setBackground(rb);
        rollButton.setBackgroundTintList(null);
        rollButton.setPadding(dp(18), dp(14), dp(18), dp(14));
        LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        rp.setMargins(dp(6), dp(18), dp(6), dp(6));
        base.addView(rollButton, rp);
        rollButton.setOnClickListener(v -> startRoll());

        minus.setOnClickListener(v -> {
            if (!rolling && count > 1) {
                count--;
                refill();
            }
        });
        plus.setOnClickListener(v -> {
            if (!rolling && count < 6) {
                count++;
                refill();
            }
        });
    }

    Button roundButton(String s) {
        Button b = new Button(this);
        b.setText(s);
        b.setTextColor(Color.WHITE);
        b.setAllCaps(false);
        GradientDrawable d = new GradientDrawable();
        d.setColor(Color.rgb(9, 62, 31));
        d.setCornerRadius(dp(26));
        b.setBackground(d);
        b.setBackgroundTintList(null);
        b.setPadding(dp(14), dp(6), dp(14), dp(6));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(dp(8), 0, dp(8), 0);
        b.setLayoutParams(lp);
        return b;
    }

    void refill() {
        values = new int[count];
        for (int i = 0; i < count; i++) values[i] = random.nextInt(6) + 1;
        renderAll();
    }

    void renderAll() {
        renderDice();
        countLabel.setText(String.valueOf(count));
        int sum = 0;
        for (int n : values) sum += n;
        totalText.setText("TOTAL  " + sum);
        statusText.setText(rolling ? "Rolling..."
                : count + (count == 1 ? " die selected" : " dice selected"));
    }

    void renderDice() {
        diceRow.removeAllViews();
        for (int n : values) {
            TextView die = new TextView(this);
            die.setText(face(n));
            die.setTextSize(count > 3 ? 44 : 56);
            die.setGravity(Gravity.CENTER);
            die.setTextColor(Color.rgb(7, 48, 24));
            GradientDrawable tile = new GradientDrawable();
            tile.setColor(Color.rgb(247, 250, 248));
            tile.setCornerRadius(dp(20));
            tile.setStroke(dp(2), Color.rgb(8, 70, 36));
            die.setBackground(tile);
            die.setElevation(dp(6));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(140), 1f);
            lp.setMargins(dp(5), dp(5), dp(5), dp(5));
            diceRow.addView(die, lp);
        }
    }

    void startRoll() {
        if (rolling) return;
        rolling = true;
        rollEndAt = System.currentTimeMillis() + ROLL_MS;
        rollButton.setEnabled(false);
        rollButton.setText("ROLLING...");
        rollButton.setAlpha(0.7f);
        statusText.setText("Rolling...");
        tick();
    }

    void tick() {
        for (int i = 0; i < count; i++) values[i] = random.nextInt(6) + 1;
        renderDice();
        for (int j = 0; j < diceRow.getChildCount(); j++) {
            View v = diceRow.getChildAt(j);
            v.setRotation(random.nextInt(24) - 12);
        }
        if (System.currentTimeMillis() < rollEndAt) {
            handler.postDelayed(this::tick, TICK_MS);
        } else {
            finishRoll();
        }
    }

    void finishRoll() {
        for (int i = 0; i < count; i++) values[i] = random.nextInt(6) + 1;
        renderDice();
        for (int j = 0; j < diceRow.getChildCount(); j++) {
            View v = diceRow.getChildAt(j);
            v.setRotation(0);
            v.setScaleX(0.4f);
            v.setScaleY(0.4f);
            v.animate().scaleX(1f).scaleY(1f).setDuration(260)
                    .setInterpolator(new DecelerateInterpolator()).start();
        }
        int sum = 0;
        for (int n : values) sum += n;
        totalText.setText("TOTAL  " + sum);
        statusText.setText("Your number: " + (count == 1 ? String.valueOf(sum) : join(values)));
        rolling = false;
        rollButton.setEnabled(true);
        rollButton.setText("ROLL  DICE");
        rollButton.setAlpha(1f);
        beep();
        vibrate();
    }

    String join(int[] a) {
        StringBuilder s = new StringBuilder();
        for (int i = 0; i < a.length; i++) {
            if (i > 0) s.append("  ");
            s.append(a[i]);
        }
        return s.toString();
    }

    String face(int n) {
        String[] f = {"", "⚀", "⚁", "⚂", "⚃", "⚄", "⚅"};
        return f[n];
    }

    void beep() {
        try {
            ToneGenerator t = new ToneGenerator(AudioManager.STREAM_MUSIC, 70);
            t.startTone(ToneGenerator.TONE_PROP_BEEP, 150);
        } catch (Exception ignored) { }
    }

    void vibrate() {
        try {
            if (Build.VERSION.SDK_INT >= 31) {
                VibratorManager vm = (VibratorManager) getSystemService(Context.VIBRATOR_MANAGER_SERVICE);
                vm.getDefaultVibrator().vibrate(200);
            } else {
                Vibrator v = (Vibrator) getSystemService(VIBRATOR_SERVICE);
                if (v != null) v.vibrate(200);
            }
        } catch (Exception ignored) { }
    }

    int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
