package com.tapecalculator.app;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Typeface;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.math.BigDecimal;
import java.math.MathContext;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.Locale;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONObject;

public class MainActivity extends Activity {
    private final int navy = Color.rgb(20,33,61), blue = Color.rgb(36,87,197), pale = Color.rgb(242,245,250), ink = Color.rgb(28,36,52);
    private LinearLayout root, tape;
    private TextView display, totalView, tapeTitle;
    private final ArrayList<Entry> entries = new ArrayList<>();
    private String current = "0", pending = null;
    private BigDecimal accumulator = null;
    private boolean startNew = true;
    private int editingIndex = -1;
    private SharedPreferences prefs;

    static class Entry {
        String left, op, right; BigDecimal result;
        Entry(String l, String o, String r, BigDecimal v) { left=l; op=o; right=r; result=v; }
    }

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        // Keep Android status/navigation bars outside the app content area.
        getWindow().setStatusBarColor(navy);
        getWindow().setNavigationBarColor(navy);
        getWindow().getDecorView().setSystemUiVisibility(0);
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING);
        prefs=getSharedPreferences("tape_data",MODE_PRIVATE);
        loadEntries(); buildUi(); renderTape(); updateDisplay();
    }

    private void saveEntries(){
        JSONArray a=new JSONArray();
        try { for(Entry e:entries){ JSONObject o=new JSONObject(); o.put("left",e.left); o.put("op",e.op); o.put("right",e.right); o.put("result",e.result.toPlainString()); a.put(o); } prefs.edit().putString("entries",a.toString()).apply(); }
        catch(Exception ignored) { }
    }
    private void loadEntries(){
        try { JSONArray a=new JSONArray(prefs.getString("entries","[]")); for(int i=0;i<a.length();i++){ JSONObject o=a.getJSONObject(i); entries.add(new Entry(o.getString("left"),o.getString("op"),o.getString("right"),new BigDecimal(o.getString("result")))); } }
        catch(Exception e){ entries.clear(); prefs.edit().remove("entries").apply(); }
    }

    private void buildUi() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(14),dp(8),dp(14),dp(8));
        root.setBackgroundColor(pale);
        setContentView(root);

        TextView title = new TextView(this);
        title.setText("Tape Calculator"); title.setTextColor(navy);
        title.setTextSize(22); title.setTypeface(null,Typeface.BOLD);
        title.setGravity(Gravity.CENTER_VERTICAL);
        root.addView(title,new LinearLayout.LayoutParams(-1,dp(38)));

        LinearLayout resultCard = new LinearLayout(this);
        resultCard.setOrientation(LinearLayout.VERTICAL);
        resultCard.setPadding(dp(14),dp(6),dp(14),dp(6));
        resultCard.setBackground(bg(Color.WHITE,16));
        TextView small = new TextView(this); small.setText("نمایشگر");
        small.setTextColor(0xff758096); small.setTextSize(11); resultCard.addView(small);
        display = new TextView(this); display.setTextColor(ink); display.setTextSize(27);
        display.setTypeface(Typeface.MONOSPACE,Typeface.BOLD);
        display.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);
        resultCard.addView(display,new LinearLayout.LayoutParams(-1,dp(44)));
        root.addView(resultCard,new LinearLayout.LayoutParams(-1,dp(68)));

        LinearLayout tapeHeader = new LinearLayout(this);
        tapeHeader.setGravity(Gravity.CENTER_VERTICAL); tapeHeader.setPadding(0,dp(5),0,dp(3));
        tapeTitle = new TextView(this); tapeTitle.setText("نوار محاسبات");
        tapeTitle.setTextColor(navy); tapeTitle.setTextSize(15); tapeTitle.setTypeface(null,Typeface.BOLD);
        tapeHeader.addView(tapeTitle,new LinearLayout.LayoutParams(0,dp(32),1));
        Button clear = smallButton("پاک کردن نوار",0xffe7eaf0,ink);
        clear.setOnClickListener(v->{ entries.clear(); saveEntries(); editingIndex=-1; accumulator=null; pending=null; current="0"; startNew=true; renderTape(); updateDisplay(); });
        tapeHeader.addView(clear); root.addView(tapeHeader);

        ScrollView scroll = new ScrollView(this); scroll.setFillViewport(false);
        tape = new LinearLayout(this); tape.setOrientation(LinearLayout.VERTICAL);
        tape.setPadding(dp(9),dp(6),dp(9),dp(6)); tape.setBackground(bg(Color.WHITE,14));
        scroll.addView(tape);
        root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));

        totalView = new TextView(this); totalView.setTextColor(blue); totalView.setTextSize(15);
        totalView.setTypeface(null,Typeface.BOLD); totalView.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);
        totalView.setPadding(dp(12),0,dp(12),0); totalView.setBackground(bg(0xffe8efff,12));
        LinearLayout.LayoutParams totalParams=new LinearLayout.LayoutParams(-1,dp(38));
        totalParams.setMargins(0,dp(5),0,dp(3)); root.addView(totalView,totalParams);

        String[][] keys={{"7","8","9","÷"},{"4","5","6","×"},{"1","2","3","−"},{"±","0",".","+"},{"⌫","C","G","="}};
        for(String[] row:keys){
            LinearLayout line=new LinearLayout(this); line.setOrientation(LinearLayout.HORIZONTAL);
            for(String k:row){ Button btn=keyButton(k); LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(43),1);
                p.setMargins(dp(3),dp(2),dp(3),dp(2)); line.addView(btn,p); }
            root.addView(line,new LinearLayout.LayoutParams(-1,dp(47)));
        }
    }

    private Button keyButton(String s){ boolean accent = "+−×÷=G".contains(s); Button b=smallButton(s, accent?blue:Color.WHITE, accent?Color.WHITE:ink); b.setTextSize(s.length()>1?15:21); b.setTypeface(null,Typeface.BOLD); b.setOnClickListener(v->press(s)); return b; }
    private Button smallButton(String s,int color,int text){ Button b=new Button(this); b.setText(s); b.setAllCaps(false); b.setTextColor(text); b.setTextSize(12); b.setPadding(dp(8),0,dp(8),0); b.setBackground(bg(color,10)); return b; }
    private GradientDrawable bg(int c,int r){ GradientDrawable d=new GradientDrawable(); d.setColor(c); d.setCornerRadius(dp(r)); return d; }
    private int dp(int n){ return (int)(n*getResources().getDisplayMetrics().density+0.5f); }

    private void press(String k){
        if(k.matches("[0-9]")){ if(startNew || current.equals("0")) current=k; else if(current.length()<18) current+=k; startNew=false; }
        else if(k.equals(".")){ if(startNew){current="0.";startNew=false;} else if(!current.contains(".")) current+="."; }
        else if(k.equals("C")){ current="0"; pending=null; accumulator=null; startNew=true; }
        else if(k.equals("⌫")){ if(!startNew && current.length()>1) current=current.substring(0,current.length()-1); else current="0"; }
        else if(k.equals("±")){ if(!current.equals("0")) current=current.startsWith("-")?current.substring(1):"-"+current; }
        else if(k.equals("G")){ showGrandTotal(); }
        else if("+−×÷".contains(k)){ setOperator(k); }
        else if(k.equals("=")){ equals(); }
        updateDisplay();
    }
    private void setOperator(String op){
        try { if(pending!=null && !startNew) evaluatePending(); else if(accumulator==null) accumulator=new BigDecimal(current); pending=op; startNew=true; }
        catch(Exception e){ error("عملیات نامعتبر است"); }
    }
    private void equals(){
        try { if(pending!=null){ evaluatePending(); pending=null; } else if(accumulator==null) accumulator=new BigDecimal(current); startNew=true; }
        catch(Exception e){ error("تقسیم بر صفر یا عملیات نامعتبر"); }
    }
    private void evaluatePending(){
        BigDecimal a=accumulator==null?new BigDecimal(current):accumulator, b=new BigDecimal(current), r;
        switch(pending){ case "+": r=a.add(b); break; case "−": r=a.subtract(b); break; case "×": r=a.multiply(b); break; case "÷": r=a.divide(b,MathContext.DECIMAL128); break; default:r=b; }
        Entry fresh=new Entry(plain(a),pending,plain(b),r);
        if(editingIndex>=0 && editingIndex<entries.size()){ entries.set(editingIndex,fresh); editingIndex=-1; } else entries.add(fresh);
        saveEntries(); accumulator=r; current=plain(r); startNew=true; renderTape();
    }
    private void showGrandTotal(){
        BigDecimal sum=BigDecimal.ZERO;
        for(Entry e:entries) if(!"G".equals(e.op)) sum=sum.add(e.result);
        int gIndex=-1;
        for(int i=0;i<entries.size();i++) if("G".equals(entries.get(i).op)){ gIndex=i; break; }
        Entry grand=new Entry("", "G", "", sum);
        if(gIndex>=0) entries.set(gIndex,grand); else entries.add(grand);
        saveEntries(); current=plain(sum); accumulator=sum; pending=null; startNew=true;
        renderTape(); updateDisplay();
    }
    private void updateDisplay(){ display.setText((pending==null?"":pending+"   ")+fmtSafe(current)); }
    private String fmtSafe(String s){ try{return fmt(new BigDecimal(s));}catch(Exception e){return s;} }
    private String plain(BigDecimal n){ return n.stripTrailingZeros().toPlainString(); }
    private String fmt(BigDecimal n){ DecimalFormat f=new DecimalFormat("#,##0.##########",DecimalFormatSymbols.getInstance(Locale.US)); f.setGroupingUsed(true); return f.format(n); }
    private void error(String m){ Toast.makeText(this,m,Toast.LENGTH_SHORT).show(); }
    private void renderTape(){
        tape.removeAllViews();
        if(entries.isEmpty()){
            TextView empty=new TextView(this); empty.setText("هنوز عملیاتی ثبت نشده است");
            empty.setTextColor(0xff8992a3); empty.setGravity(Gravity.CENTER);
            empty.setPadding(0,dp(18),0,dp(18)); tape.addView(empty);
        }
        for(int i=0;i<entries.size();i++){
            final int index=i; Entry e=entries.get(i);
            LinearLayout row=new LinearLayout(this); row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(4),dp(5),dp(4),dp(5));
            LinearLayout words=new LinearLayout(this); words.setOrientation(LinearLayout.VERTICAL);
            TextView expr=new TextView(this);
            if("G".equals(e.op)){ expr.setText("G  جمع کل"); }
            else { expr.setText(e.left+"  "+e.op+"  "+e.right); }
            expr.setTextColor(ink); expr.setTextSize(14);
            TextView result=new TextView(this); result.setText("=  "+fmt(e.result));
            result.setTextColor(blue); result.setTextSize(15); result.setTypeface(null,Typeface.BOLD);
            words.addView(expr); words.addView(result);
            row.addView(words,new LinearLayout.LayoutParams(0,-2,1));
            Button del=smallButton("حذف",0xffffeeee,0xffb3261e);
            del.setOnClickListener(v->{ entries.remove(index); if(editingIndex==index) editingIndex=-1; else if(editingIndex>index) editingIndex--; saveEntries(); renderTape(); });
            row.addView(del);
            if(!"G".equals(e.op)) row.setOnClickListener(v->{
                editingIndex=index; current=e.right; accumulator=new BigDecimal(e.left); pending=e.op; startNew=false; updateDisplay();
                Toast.makeText(this,"عملیات برای اصلاح بارگذاری شد؛ عدد را تغییر دهید و مساوی را بزنید.",Toast.LENGTH_LONG).show();
            });
            tape.addView(row);
            View divider=new View(this); divider.setBackgroundColor(0xffedf0f5);
            tape.addView(divider,new LinearLayout.LayoutParams(-1,dp(1)));
        }
        BigDecimal sum=BigDecimal.ZERO;
        for(Entry e:entries) if(!"G".equals(e.op)) sum=sum.add(e.result);
        totalView.setText("جمع کل G  =  "+fmt(sum));
    }

}
