package com.example.diceroller;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.os.Vibrator;
import android.os.VibratorManager;
import android.os.Build;
import android.content.Context;
import android.media.AudioManager;
import android.media.ToneGenerator;
import java.util.Random;
import java.util.ArrayList;

public class MainActivity extends Activity {
    Random random = new Random(); int count=1; int[] values={1}; LinearLayout diceRow, historyRow; TextView totalText,countText,historyText;
    int navy=Color.rgb(10,15,30), blue=Color.rgb(77,130,255), white=Color.WHITE; boolean soundOn=true, vibrationOn=true; ArrayList<String> history=new ArrayList<>();
    @Override public void onCreate(Bundle b){super.onCreate(b); buildUI(); render();}
    void buildUI(){
        ScrollView scroll=new ScrollView(this); scroll.setFillViewport(true);
        LinearLayout base=new LinearLayout(this); base.setOrientation(LinearLayout.VERTICAL); base.setGravity(Gravity.CENTER_HORIZONTAL); base.setPadding(22,28,22,28);
        GradientDrawable bg=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{Color.rgb(15,24,48),Color.rgb(8,11,23)}); base.setBackground(bg); scroll.addView(base);
        TextView brand=new TextView(this);brand.setText("✦  LUCKY LAB");brand.setTextColor(Color.rgb(140,175,255));brand.setTextSize(13);brand.setLetterSpacing(0.15f);brand.setGravity(Gravity.CENTER);base.addView(brand);
        TextView title=new TextView(this);title.setText("Dice Roller");title.setTextSize(32);title.setTextColor(white);title.setTypeface(null,1);title.setGravity(Gravity.CENTER);title.setPadding(0,8,0,0);base.addView(title);
        TextView sub=new TextView(this);sub.setText("Roll it. Feel the luck.");sub.setTextColor(Color.rgb(165,177,200));sub.setTextSize(15);sub.setGravity(Gravity.CENTER);sub.setPadding(0,4,0,26);base.addView(sub);
        diceRow=new LinearLayout(this);diceRow.setGravity(Gravity.CENTER);diceRow.setOrientation(LinearLayout.HORIZONTAL);base.addView(diceRow);
        totalText=new TextView(this);totalText.setTextColor(white);totalText.setTextSize(28);totalText.setTypeface(null,1);totalText.setGravity(Gravity.CENTER);totalText.setPadding(0,25,0,3);base.addView(totalText);
        countText=new TextView(this);countText.setTextColor(Color.rgb(165,177,200));countText.setTextSize(14);countText.setGravity(Gravity.CENTER);countText.setPadding(0,3,0,15);base.addView(countText);
        TextView choose=new TextView(this);choose.setText("NUMBER OF DICE");choose.setTextColor(Color.rgb(140,175,255));choose.setTextSize(12);choose.setTypeface(null,1);choose.setGravity(Gravity.CENTER);choose.setPadding(0,15,0,8);base.addView(choose);
        LinearLayout controls=new LinearLayout(this);controls.setGravity(Gravity.CENTER);Button minus=button("−"),plus=button("+");minus.setTextSize(24);plus.setTextSize(24);controls.addView(minus);TextView countLabel=new TextView(this);countLabel.setText("  "+count+"  ");countLabel.setTextColor(white);countLabel.setTextSize(20);countLabel.setGravity(Gravity.CENTER);controls.addView(countLabel);controls.addView(plus);base.addView(controls);
        minus.setOnClickListener(v->{if(count>1){count--;values=new int[count];countLabel.setText("  "+count+"  ");render();}});plus.setOnClickListener(v->{if(count<6){count++;values=new int[count];countLabel.setText("  "+count+"  ");render();}});
        Button roll=button("⚄   ROLL DICE");roll.setTextSize(18);roll.setTypeface(null,1);roll.setPadding(18,16,18,16);LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(-1,-2);rp.setMargins(0,24,0,14);base.addView(roll,rp);roll.setOnClickListener(v->rollDice());
        LinearLayout toggles=new LinearLayout(this);toggles.setGravity(Gravity.CENTER);Switch snd=new Switch(this);snd.setText("Sound");snd.setTextColor(white);snd.setChecked(soundOn);Switch vib=new Switch(this);vib.setText("Vibration");vib.setTextColor(white);vib.setChecked(vibrationOn);toggles.addView(snd);toggles.addView(vib);base.addView(toggles);snd.setOnCheckedChangeListener((b,c)->soundOn=c);vib.setOnCheckedChangeListener((b,c)->vibrationOn=c);
        TextView histHead=new TextView(this);histHead.setText("RECENT ROLLS");histHead.setTextColor(Color.rgb(140,175,255));histHead.setTypeface(null,1);histHead.setTextSize(12);histHead.setPadding(0,28,0,10);base.addView(histHead);historyText=new TextView(this);historyText.setTextColor(Color.rgb(180,190,210));historyText.setTextSize(14);historyText.setGravity(Gravity.CENTER);historyText.setPadding(0,0,0,8);base.addView(historyText);
        TextView footer=new TextView(this);footer.setText("Good luck ✨");footer.setTextColor(Color.rgb(100,120,160));footer.setGravity(Gravity.CENTER);footer.setPadding(0,15,0,0);base.addView(footer);setContentView(scroll);
    }
    Button button(String s){Button b=new Button(this);b.setText(s);b.setTextColor(white);b.setAllCaps(false);GradientDrawable d=new GradientDrawable();d.setColor(blue);d.setCornerRadius(28);b.setBackground(d);b.setBackgroundTintList(null);return b;}
    void rollDice(){for(int j=0;j<diceRow.getChildCount();j++){View v=diceRow.getChildAt(j);v.animate().rotation(720).scaleX(.7f).scaleY(.7f).setDuration(260).withEndAction(()->{v.animate().rotation(0).scaleX(1).scaleY(1).setDuration(180);}).start();}diceRow.postDelayed(()->{for(int i=0;i<count;i++)values[i]=random.nextInt(6)+1;render();sound();vibrate();},220);}
    void sound(){if(soundOn){try{ToneGenerator t=new ToneGenerator(AudioManager.STREAM_MUSIC,65);t.startTone(ToneGenerator.TONE_PROP_BEEP,120);}catch(Exception ignored){}}}
    void vibrate(){if(vibrationOn){try{if(Build.VERSION.SDK_INT>=31){VibratorManager vm=(VibratorManager)getSystemService(Context.VIBRATOR_MANAGER_SERVICE);vm.getDefaultVibrator().vibrate(90);}else{Vibrator v=(Vibrator)getSystemService(VIBRATOR_SERVICE);if(v!=null)v.vibrate(90);}}catch(Exception ignored){}}}
    void render(){diceRow.removeAllViews();int sum=0;for(int n:values){sum+=n;TextView die=new TextView(this);die.setText(face(n));die.setTextSize(count>3?42:54);die.setGravity(Gravity.CENTER);die.setTextColor(navy);GradientDrawable tile=new GradientDrawable();tile.setColor(Color.rgb(245,247,255));tile.setCornerRadius(22);tile.setStroke(2,Color.rgb(190,205,255));die.setBackground(tile);die.setElevation(8);die.setPadding(4,4,4,4);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,140,1);lp.setMargins(4,5,4,5);diceRow.addView(die,lp);}totalText.setText("TOTAL  "+sum);countText.setText(count+" "+(count==1?"die":"dice")+" selected");if(sum>0){String line="Total "+sum+"  •  "+join(values);if(!history.isEmpty()&&!history.get(0).equals(line))history.add(0,line);else if(history.isEmpty())history.add(line);while(history.size()>5)history.remove(history.size()-1);}StringBuilder historyDisplay=new StringBuilder();for(String item:history){if(historyDisplay.length()>0)historyDisplay.append("\n");historyDisplay.append(item);}historyText.setText(history.isEmpty()?"Roll the dice to begin":historyDisplay.toString());}
    String join(int[] a){StringBuilder s=new StringBuilder();for(int i=0;i<a.length;i++){if(i>0)s.append("  ");s.append(a[i]);}return s.toString();}
    String face(int n){String[] f={"","⚀","⚁","⚂","⚃","⚄","⚅"};return f[n];}
}
