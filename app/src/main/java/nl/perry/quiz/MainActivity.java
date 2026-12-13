package nl.perry.quiz;
import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import org.json.*;
import java.util.*;
import java.io.*;
import java.nio.charset.StandardCharsets;

public class MainActivity extends Activity {
 private Quiz quiz;
 private String title="Oudjaarsquiz";
 private LinearLayout root;
 private final int gold=Color.rgb(240,202,111), white=Color.rgb(247,248,255), muted=Color.rgb(167,178,201), green=Color.rgb(113,223,163);
 @Override public void onCreate(Bundle state){
  super.onCreate(state);
  getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
  immersive();
  try{
   ByteArrayOutputStream data=new ByteArrayOutputStream();
   try(InputStream in=getAssets().open("questions.json")){byte[] buffer=new byte[4096];int n;while((n=in.read(buffer))!=-1)data.write(buffer,0,n);}
   JSONObject json=new JSONObject(new String(data.toByteArray(),StandardCharsets.UTF_8));
   title=json.getString("title");
   List<Quiz.Question> questions=new ArrayList<>();
   JSONArray categories=json.getJSONArray("categories");
   for(int i=0;i<categories.length();i++){JSONObject c=categories.getJSONObject(i);String name=c.getString("name");JSONArray items=c.getJSONArray("questions");for(int j=0;j<items.length();j++){JSONObject q=items.getJSONObject(j);questions.add(new Quiz.Question(name,q.getString("question"),q.getString("answer")));}}
   quiz=new Quiz(questions,new Random());render();
  }catch(Exception e){layout();label("Het vragenbestand kan niet worden geladen.",28,white,true);label("Controleer de JSON en eventuele dubbele vragen.",18,muted,false);}
 }
 @Override public void onWindowFocusChanged(boolean focus){super.onWindowFocusChanged(focus);if(focus)immersive();}
 @Override public void onConfigurationChanged(android.content.res.Configuration config){super.onConfigurationChanged(config);if(quiz!=null)render();}
 private void immersive(){getWindow().getDecorView().setSystemUiVisibility(5894);}
 private int dp(float x){return (int)(x*getResources().getDisplayMetrics().density+0.5f);}
 private void layout(){
  root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setGravity(Gravity.CENTER_HORIZONTAL);
  root.setPadding(dp(24),dp(16),dp(24),dp(16));root.setBackgroundColor(Color.rgb(16,21,37));setContentView(root);
 }
 private TextView text(String value,int size,int color,boolean bold){TextView v=new TextView(this);v.setText(value);v.setTextSize(size);v.setTextColor(color);v.setGravity(Gravity.CENTER);if(bold)v.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return v;}
 private void label(String value,int size,int color,boolean bold){TextView v=text(value,size,color,bold);root.addView(v,new LinearLayout.LayoutParams(-1,-2));}
 private void action(String value,Runnable run){Button b=new Button(this);b.setText(value);b.setAllCaps(false);b.setTextSize(20);b.setTextColor(Color.rgb(16,21,37));GradientDrawable bg=new GradientDrawable();bg.setColor(gold);bg.setCornerRadius(dp(14));b.setBackground(bg);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(58));p.topMargin=dp(12);root.addView(b,p);b.setOnClickListener(v->{run.run();render();});}
 private void render(){
  layout();label(title.toUpperCase(Locale.ROOT),18,gold,true);
  boolean active=quiz.phase()==Quiz.Phase.QUESTIONS||quiz.phase()==Quiz.Phase.REVIEW;
  if(active){
   boolean review=quiz.phase()==Quiz.Phase.REVIEW;
   label("Ronde "+quiz.round()+"  •  "+(review?"Antwoorden":"Vragen")+"  •  "+(quiz.index()+1)+" van 10",16,muted,false);
   ProgressBar progress=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);progress.setMax(10);progress.setProgress(quiz.index()+1);progress.setProgressTintList(android.content.res.ColorStateList.valueOf(gold));root.addView(progress,new LinearLayout.LayoutParams(-1,dp(8)));
   Quiz.Question q=quiz.current();label(q.category(),20,gold,true);
   ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
   LinearLayout center=new LinearLayout(this);center.setOrientation(LinearLayout.VERTICAL);center.setGravity(Gravity.CENTER);scroll.addView(center,new ScrollView.LayoutParams(-1,-2));
   center.addView(text(q.question(),34,white,true),new LinearLayout.LayoutParams(-1,-2));
   if(review&&quiz.revealed()){TextView hint=text("Het juiste antwoord is",17,muted,false);hint.setPadding(0,dp(16),0,0);center.addView(hint);center.addView(text(q.answer(),32,green,true),new LinearLayout.LayoutParams(-1,-2));}
   if(review&&!quiz.revealed())action("Toon antwoord",quiz::reveal);
   else action(quiz.index()==9?(review?"Ronde afronden":"Naar de antwoorden"):"Volgende",quiz::next);
  }else{
   LinearLayout center=new LinearLayout(this);center.setOrientation(LinearLayout.VERTICAL);center.setGravity(Gravity.CENTER);root.addView(center,new LinearLayout.LayoutParams(-1,0,1));
   center.addView(text(quiz.phase()==Quiz.Phase.START?"Welkom bij de quiz!":"Ronde "+quiz.round()+" afgerond!",34,white,true));
   center.addView(text(quiz.remaining()+" ongebruikte vragen beschikbaar",20,muted,false));
   if(quiz.remaining()>=10)action(quiz.phase()==Quiz.Phase.START?"Start de quiz":"Volgende ronde",quiz::start);
   else center.addView(text("Niet genoeg vragen voor een nieuwe ronde. Sluit de app volledig af om opnieuw te beginnen.",22,gold,false));
  }
 }
}
