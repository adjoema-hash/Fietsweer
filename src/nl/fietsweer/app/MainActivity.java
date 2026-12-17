package nl.fietsweer.app;
import android.Manifest;
import android.app.*;
import android.appwidget.AppWidgetManager;
import android.content.*;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.*;
import android.provider.Settings;
import android.net.Uri;
import android.view.*;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
 static final int REQUEST_LOC=40,REQUEST_BG=41; static final int BG=Art.BG, WHITE=Art.WHITE, INK=Art.INK, LIME=Art.LIME;
 LinearLayout content;ScrollView scroll;Forecast forecast;boolean loading=false,started=false;long lastRefresh=0;TextView status;View[] detailRows=new View[7];int lastScroll=0;
 int dp(float d){return (int)(getResources().getDisplayMetrics().density*d+.5f);}
 @Override public void onCreate(Bundle b){
  super.onCreate(b);getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);
  show();WeatherWidget.publishPreview(this);if(!WeatherEngine.foregroundPerm(this)){if(!Prefs.p(this).getBoolean("asked",false)){Prefs.p(this).edit().putBoolean("asked",true).apply();requestLocation();}}
 }
 @Override public void onResume(){super.onResume();WeatherWidget.updateAll(this);if(WeatherEngine.foregroundPerm(this)){if(!loading&&( !started||forecast==null||!Prefs.fresh(forecast)||System.currentTimeMillis()-lastRefresh>120000)){started=true;refresh();}}}
 @Override public void onNewIntent(Intent i){super.onNewIntent(i);if(WeatherEngine.foregroundPerm(this))refresh();}
 void requestLocation(){
  if(WeatherEngine.foregroundPerm(this)){refresh();return;}
  requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION,Manifest.permission.ACCESS_COARSE_LOCATION},REQUEST_LOC);
 }
 @Override public void onRequestPermissionsResult(int r,String[] p,int[] g){super.onRequestPermissionsResult(r,p,g);if(r==REQUEST_LOC){if(WeatherEngine.foregroundPerm(this)){started=true;refresh();}else show();}else if(r==REQUEST_BG)show();}
 void refresh(){
  if(loading)return;if(!WeatherEngine.foregroundPerm(this)){requestLocation();return;}
  loading=true;lastRefresh=System.currentTimeMillis();if(status!=null)status.setText("Weer en locatie ophalen…");WeatherEngine.refresh(this,true,()->{if(isFinishing()||isDestroyed())return;loading=false;show();});
 }
 GradientDrawable bg(int color,float radius){GradientDrawable b=new GradientDrawable();b.setColor(color);b.setCornerRadius(dp(radius));return b;}
 GradientDrawable border(int color,float radius,int strokeColor){GradientDrawable b=bg(color,radius);b.setStroke(dp(2),strokeColor);return b;}
 LinearLayout col(){LinearLayout v=new LinearLayout(this);v.setOrientation(LinearLayout.VERTICAL);return v;}
 LinearLayout row(){LinearLayout v=new LinearLayout(this);v.setOrientation(LinearLayout.HORIZONTAL);v.setGravity(Gravity.CENTER_VERTICAL);return v;}
 TextView t(String s,int size,int color,boolean bold){TextView v=new TextView(this);v.setText(s);v.setTextSize(size);v.setTextColor(color);v.setIncludeFontPadding(false);if(bold)v.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));return v;}
 void spacer(LinearLayout v,int h){View a=new View(this);v.addView(a,new LinearLayout.LayoutParams(1,dp(h)));}
 void margin(View v,int top,int bottom){LinearLayout.LayoutParams lp=(LinearLayout.LayoutParams)v.getLayoutParams();lp.topMargin=dp(top);lp.bottomMargin=dp(bottom);v.setLayoutParams(lp);}
 ImageView action(int resource,String desc,int color,Runnable click){ImageView a=new ImageView(this);a.setImageResource(resource);a.setColorFilter(color);a.setScaleType(ImageView.ScaleType.FIT_CENTER);a.setPadding(dp(10),dp(10),dp(10),dp(10));a.setContentDescription(desc);a.setOnClickListener(v->click.run());a.setFocusable(true);return a;}
 TextView pill(String label,int color,Runnable click){TextView a=t(label,14,INK,true);a.setGravity(Gravity.CENTER);a.setPadding(dp(13),dp(10),dp(13),dp(10));a.setBackground(bg(color,13));a.setOnClickListener(v->click.run());return a;}
 ImageView weatherIcon(Forecast.Day d,int size){ImageView a=new ImageView(this);a.setImageBitmap(Art.iconBitmap(d.icon(),dp(size),d.grade));a.setContentDescription(d.icon().equals("rain")?"Regen":d.icon().equals("sun")?"Zon":d.icon().equals("partly")?"Zon en wolken":d.icon().equals("snow")?"Sneeuw":d.icon().equals("storm")?"Onweer":"Bewolkt");return a;}
 void show(){
  lastScroll=scroll==null?0:scroll.getScrollY();forecast=Prefs.load(this);detailRows=new View[7];
  LinearLayout root=col();root.setBackgroundColor(BG);
  root.setOnApplyWindowInsetsListener((v,insets)->{if(Build.VERSION.SDK_INT>=30){android.graphics.Insets a=insets.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());v.setPadding(a.left,a.top,a.right,a.bottom);}else v.setPadding(insets.getSystemWindowInsetLeft(),insets.getSystemWindowInsetTop(),insets.getSystemWindowInsetRight(),insets.getSystemWindowInsetBottom());return insets;});
  setContentView(root);root.requestApplyInsets();
  scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setVerticalScrollBarEnabled(false);root.addView(scroll,new LinearLayout.LayoutParams(-1,-1));content=col();content.setPadding(dp(16),dp(13),dp(16),dp(24));scroll.addView(content,new ScrollView.LayoutParams(-1,-2));
  LinearLayout header=row();TextView location=t(forecast==null?"Fietsweer":forecast.location,28,WHITE,true);location.setSingleLine(true);location.setEllipsize(android.text.TextUtils.TruncateAt.END);header.addView(location,new LinearLayout.LayoutParams(0,-2,1));
  header.addView(action(R.drawable.ic_refresh,"Weer vernieuwen",LIME,()->refresh()),new LinearLayout.LayoutParams(dp(42),dp(44)));
  ImageView pin=action(R.drawable.ic_pin,"Huidige locatie ophalen",INK,()->{if(WeatherEngine.foregroundPerm(this))refresh();else requestLocation();});pin.setBackground(bg(LIME,23));header.addView(pin,new LinearLayout.LayoutParams(dp(43),dp(43)));
  header.addView(action(R.drawable.ic_settings,"Instellingen",WHITE,()->settings()),new LinearLayout.LayoutParams(dp(37),dp(44)));content.addView(header);
  status=t(loading?"Weer en locatie ophalen…":forecast==null?"Jouw fietsweer voor de komende zeven dagen":(!Prefs.error(this).isEmpty()?Prefs.error(this)+"\n":"")+"Bijgewerkt "+Prefs.stamp(forecast),12,Art.MUTED,false);status.setPadding(0,dp(9),0,dp(7));content.addView(status);
  if(forecast==null){
   spacer(content,30);ImageView bike=new ImageView(this);bike.setImageBitmap(Art.bikeBitmap(dp(100)));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(dp(100),dp(100));p.gravity=Gravity.CENTER;content.addView(bike,p);
   TextView intro=t("Waar fiets je?",24,WHITE,true);intro.setGravity(Gravity.CENTER);content.addView(intro);spacer(content,12);
   TextView sub=t("Gebruik je huidige locatie voor de weersverwachting, ook als je op reis bent.",16,WHITE,false);sub.setGravity(Gravity.CENTER);content.addView(sub);spacer(content,20);
   content.addView(pill(WeatherEngine.foregroundPerm(this)?"Opnieuw proberen":"Locatie toestaan",LIME,()->refresh()),new LinearLayout.LayoutParams(-1,-2));
   if(!WeatherEngine.foregroundPerm(this)){spacer(content,10);content.addView(pill("Open app-instellingen",Art.SKY,()->appSettings()));}
   String err=Prefs.error(this);if(!err.isEmpty()){spacer(content,12);content.addView(t(err,14,WHITE,false));}
  }else{
   int best=forecast.best();week(best);spacer(content,10);legend();spacer(content,12);
   Forecast.Day b=forecast.days.get(best);LinearLayout banner=row();banner.setBackground(b.grade==3?border(Art.TOP,15,Art.GOLD):bg(0xFF415963,15));banner.setPadding(dp(11),dp(10),dp(11),dp(10));ImageView bike=new ImageView(this);bike.setImageBitmap(Art.badgeBitmap(dp(49),dp(30),b.grade==3));banner.addView(bike,new LinearLayout.LayoutParams(dp(49),dp(30)));LinearLayout bannerText=col();int bannerInk=b.grade==3?INK:WHITE;TextView b1=t("Beste fietsdag: "+b.displayName(best),17,bannerInk,true);bannerText.addView(b1);spacer(bannerText,4);bannerText.addView(t(Forecast.LABEL[b.grade]+" · "+b.sunText()+" zon · "+b.rainText(),13,bannerInk,false));if(b.ride!=null){spacer(bannerText,4);bannerText.addView(t(b.ride.title(),13,bannerInk,true));}LinearLayout.LayoutParams bt=new LinearLayout.LayoutParams(0,-2,1);bt.leftMargin=dp(8);banner.addView(bannerText,bt);banner.setOnClickListener(v->jump(best));content.addView(banner);spacer(content,12);
   for(int i=0;i<forecast.days.size();i++){Forecast.Day d=forecast.days.get(i);detail(i,d,best);spacer(content,8);}
   TextView info=t("Windrichting = waar de wind vandaan komt. De pijl wijst met de wind mee. Windkracht = hoogste verwachte windsnelheid bij daglicht. Temperatuur, neerslag en zonuren gelden ook voor daglicht. De strook onder elke dag toont de hele daglichturen: het gekozen droge venster is fel, andere droge uren licht en regen grijs. De tijden zijn verwachtingen, geen garantie.",12,Art.MUTED,false);info.setLineSpacing(dp(2),1);content.addView(info);spacer(content,12);
   TextView source=t("Weergegevens: Open-Meteo",12,Art.MUTED,false);source.setOnClickListener(v->startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://open-meteo.com/"))));content.addView(source);spacer(content,10);
   LinearLayout actions=row();TextView widget=pill("Widget toevoegen",LIME,()->pinWidget());TextView rules=pill("Instellingen",Art.SKY,()->settings());actions.addView(widget,new LinearLayout.LayoutParams(0,-2,1));LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(0,-2,1);rp.leftMargin=dp(7);actions.addView(rules,rp);content.addView(actions);
  }
  scroll.post(()->scroll.scrollTo(0,lastScroll));
 }
 void week(int best){
  LinearLayout week=row();week.setGravity(Gravity.TOP);for(int i=0;i<forecast.days.size();i++){
   final int index=i; Forecast.Day d=forecast.days.get(i);int ink=Art.ink(d.grade);boolean edged=i==best||d.grade==3;
   LinearLayout cell=col();cell.setGravity(Gravity.CENTER_HORIZONTAL);
   ImageView mark=new ImageView(this);mark.setScaleType(ImageView.ScaleType.FIT_CENTER);if(i==best)mark.setImageBitmap(Art.badgeBitmap(dp(46),dp(27),d.grade==3));
   cell.addView(mark,new LinearLayout.LayoutParams(-1,dp(28)));spacer(cell,3);
   LinearLayout tile=col();tile.setGravity(Gravity.CENTER_HORIZONTAL);
   int edge=d.grade==3?Art.GOLD:WHITE;
   GradientDrawable sky=new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,new int[]{Art.upper(d.grade),Forecast.COLOR[d.grade]});sky.setCornerRadius(dp(13));if(edged)sky.setStroke(dp(i==best?2:1),edge);tile.setBackground(sky);tile.setPadding(dp(1.6f),dp(1.6f),dp(1.6f),dp(1.6f));tile.setClipToOutline(true);
   LinearLayout upper=col();upper.setGravity(Gravity.CENTER_HORIZONTAL);upper.setBackgroundColor(0x00000000);upper.setPadding(0,dp(6),0,dp(4));TextView shortName=t(d.shortName(),16,ink,true);upper.addView(shortName);
   upper.addView(weatherIcon(d,30),new LinearLayout.LayoutParams(dp(30),dp(30)));tile.addView(upper,new LinearLayout.LayoutParams(-1,-2));
   LinearLayout lower=col();lower.setGravity(Gravity.CENTER_HORIZONTAL);lower.setPadding(0,dp(6),0,dp(7));lower.setBackgroundColor(0x00000000);LinearLayout wind=row();wind.setGravity(Gravity.CENTER);
   if(d.bft>0){ImageView a=new ImageView(this);a.setImageBitmap(Art.arrowBitmap(d.dir,ink,dp(14)));wind.addView(a,new LinearLayout.LayoutParams(dp(14),dp(14)));}
   wind.addView(t(""+d.bft,17,ink,true));lower.addView(wind);spacer(lower,3);lower.addView(t(Math.round(d.max)+"°",15,ink,false));tile.addView(lower,new LinearLayout.LayoutParams(-1,-2));cell.addView(tile,new LinearLayout.LayoutParams(-1,-2));
   cell.setContentDescription((i==best?"Beste fietsdag, ":"")+d.displayName(i)+", "+Forecast.LABEL[d.grade]+", "+d.bft+" Beaufort "+d.dirName()+", "+d.temp()+", "+d.rainText());cell.setFocusable(true);cell.setOnClickListener(v->jump(index));
   LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1);if(i>0)p.leftMargin=dp(4);week.addView(cell,p);
  }content.addView(week,new LinearLayout.LayoutParams(-1,-2));
 }
 void legend(){LinearLayout r=row();String[] n={"Slecht","Matig","Goed","Top"};for(int i=0;i<4;i++){LinearLayout a=row();a.setGravity(Gravity.CENTER);View dot=new View(this);dot.setBackground(i==3?border(Forecast.COLOR[i],6,Art.GOLD):bg(Forecast.COLOR[i],6));a.addView(dot,new LinearLayout.LayoutParams(dp(11),dp(11)));TextView l=t(n[i],12,WHITE,false);l.setPadding(dp(4),0,0,0);a.addView(l);r.addView(a,new LinearLayout.LayoutParams(0,dp(24),1));}r.setOnClickListener(v->settings());content.addView(r);}
 void detail(int i,Forecast.Day d,int best){
  int ink=Art.ink(d.grade);LinearLayout outer=col();outer.setPadding(dp(10),dp(11),dp(10),dp(11));outer.setBackground(d.grade==3?border(Forecast.COLOR[d.grade],17,Art.GOLD):bg(Forecast.COLOR[d.grade],17));LinearLayout card=row();outer.addView(card,new LinearLayout.LayoutParams(-1,-2));
  LinearLayout iconWrap=col();iconWrap.setGravity(Gravity.CENTER);iconWrap.setBackground(bg(Art.upper(d.grade),25));iconWrap.addView(weatherIcon(d,38),new LinearLayout.LayoutParams(dp(38),dp(38)));card.addView(iconWrap,new LinearLayout.LayoutParams(dp(44),dp(44)));
  LinearLayout text=col();LinearLayout.LayoutParams tp=new LinearLayout.LayoutParams(0,-2,1);tp.leftMargin=dp(10);card.addView(text,tp);
  TextView day=t(d.displayName(i),19,ink,true);text.addView(day);spacer(text,5);
  LinearLayout w=row();if(d.bft>0){ImageView a=new ImageView(this);a.setImageBitmap(Art.arrowBitmap(d.dir,ink,dp(15)));w.addView(a,new LinearLayout.LayoutParams(dp(15),dp(15)));}w.addView(t(d.bft+" Bft "+d.dirName()+" · "+d.rainText(),14,ink,false));text.addView(w);spacer(text,5);text.addView(t(d.sunText()+" zon · vlagen "+Math.round(d.gust)+" km/u",11,ink,false));
  LinearLayout right=col();right.setGravity(Gravity.END);right.addView(t(d.temp(),20,ink,true));spacer(right,4);right.addView(t(d.grade==3?"✦ Topdag":Forecast.LABEL[d.grade],11,ink,true));card.addView(right,new LinearLayout.LayoutParams(-2,-2));
  if(d.ride!=null){
   spacer(outer,9);View sep=new View(this);sep.setBackgroundColor(d.grade==0?0xFF72818B:0x50708090);outer.addView(sep,new LinearLayout.LayoutParams(-1,dp(1)));spacer(outer,8);
   LinearLayout rideRow=row();ImageView rideIcon=new ImageView(this);rideIcon.setImageBitmap(Art.bikeBitmap(dp(31),ink));rideIcon.setContentDescription("Fietsvenster");rideRow.addView(rideIcon,new LinearLayout.LayoutParams(dp(31),dp(31)));
   LinearLayout rideText=col();LinearLayout.LayoutParams rlp=new LinearLayout.LayoutParams(0,-2,1);rlp.leftMargin=dp(8);rideRow.addView(rideText,rlp);
   rideText.addView(t(d.ride.title(),15,ink,true));
   String desc=d.ride.details();if(!desc.isEmpty()){spacer(rideText,3);rideText.addView(t(desc,11,ink,false));}
   if(!d.hours.isEmpty()){
    spacer(rideText,6);LinearLayout strip=row();strip.setContentDescription("Daglichturen; gekozen droog venster: "+d.ride.title());
    for(RideWindow.Hour hour:d.hours){
     boolean past=hour.start.isBefore(d.rideNow),chosen=d.ride.block!=null&&d.ride.block.contains(hour);
     int color=past?0x5571808C:chosen?(d.grade==0||d.grade==3?Art.GOLD:0xFF216B99):hour.dry?(d.grade==3?0xFFB5E4F6:Art.SKY):0xFF718594;
     View seg=new View(this);seg.setBackground(bg(color,2));LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(0,dp(7),1);sp.rightMargin=dp(2);strip.addView(seg,sp);
    }
    rideText.addView(strip,new LinearLayout.LayoutParams(-1,dp(7)));spacer(rideText,3);LinearLayout times=row();
    times.addView(t(d.hours.get(0).start.format(RideWindow.CLOCK),10,ink,false),new LinearLayout.LayoutParams(0,-2,1));times.addView(t(d.hours.get(d.hours.size()-1).end.format(RideWindow.CLOCK),10,ink,false));rideText.addView(times);
   }
   outer.addView(rideRow,new LinearLayout.LayoutParams(-1,-2));
  }
  detailRows[i]=outer;content.addView(outer,new LinearLayout.LayoutParams(-1,-2));
 }
 void jump(int n){if(detailRows[n]==null)return;scroll.smoothScrollTo(0,detailRows[n].getTop()-dp(12));}
 void appSettings(){startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,Uri.parse("package:"+getPackageName())));}
 void bgPermission(){
  if(Build.VERSION.SDK_INT<29||WeatherEngine.backgroundPerm(this)){Toast.makeText(this,"Locatie op de achtergrond is al toegestaan",Toast.LENGTH_SHORT).show();return;}
  if(!WeatherEngine.foregroundPerm(this)){requestLocation();return;}
  if(Build.VERSION.SDK_INT==29)requestPermissions(new String[]{Manifest.permission.ACCESS_BACKGROUND_LOCATION},REQUEST_BG);
  else new AlertDialog.Builder(this).setTitle("Locatie op de achtergrond").setMessage("Kies bij Machtigingen → Locatie → Altijd toestaan. Dan kan ook de widget je locatie bijwerken als de app gesloten is. Zonder deze toestemming gebruikt hij de laatst bekende locatie.").setPositiveButton("App-instellingen",(d,w)->appSettings()).setNegativeButton("Niet nu",null).show();
 }
 void settings(){
  LinearLayout panel=col();panel.setPadding(dp(20),dp(10),dp(20),dp(12));
  panel.addView(t("Berekening bij daglicht",19,WHITE,true));spacer(panel,12);
  panel.addView(t("Maximale windkracht voor goed en top",15,WHITE,true));spacer(panel,8);
  TextView windValue=t("Tot en met "+Prefs.maxWind(this)+" Bft",21,LIME,true);panel.addView(windValue);
  SeekBar wind=new SeekBar(this);wind.setMax(5);wind.setProgress(Prefs.maxWind(this));wind.setContentDescription("Maximale windkracht voor goede en topdagen");panel.addView(wind,new LinearLayout.LayoutParams(-1,dp(42)));
  TextView windRule=t("",13,Art.MUTED,false);panel.addView(windRule);
  Runnable updateRule=()->{int n=wind.getProgress();windValue.setText("Tot en met "+n+" Bft");windRule.setText(n<5?"Windkracht "+(n+1)+"–5 is matig; 6 of hoger is slecht.":"Windkracht 6 of hoger is slecht.");};updateRule.run();
  wind.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar s,int progress,boolean user){updateRule.run();}public void onStartTrackingTouch(SeekBar s){}public void onStopTrackingTouch(SeekBar s){}});
  spacer(panel,16);panel.addView(t("Minimale ritduur",15,WHITE,true));spacer(panel,8);
  TextView rideValue=t(Prefs.rideHours(this)+" uur",21,LIME,true);panel.addView(rideValue);
  SeekBar rideHours=new SeekBar(this);rideHours.setMax(7);rideHours.setProgress(Prefs.rideHours(this)-1);rideHours.setContentDescription("Minimale ritduur in uren");panel.addView(rideHours,new LinearLayout.LayoutParams(-1,dp(42)));
  rideHours.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar s,int progress,boolean user){rideValue.setText((progress+1)+" uur");}public void onStartTrackingTouch(SeekBar s){}public void onStopTrackingTouch(SeekBar s){}});
  panel.addView(t("Zoekt een droog daglichtvenster binnen jouw windgrens. Bij gebrek daaraan zie je de langste droge periode.",13,Art.MUTED,false));
  spacer(panel,16);panel.addView(t("Veel regen (meer dan mm)",15,WHITE,true));
  EditText rain=new EditText(this);rain.setSingleLine(true);rain.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);rain.setText(String.valueOf(Prefs.heavy(this)));panel.addView(rain);
  panel.addView(t("Topdag vanaf zonuren",15,WHITE,true));EditText sun=new EditText(this);sun.setSingleLine(true);sun.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);sun.setText(String.valueOf(Prefs.sun(this)));panel.addView(sun);spacer(panel,12);
  panel.addView(t("Droog en wind binnen jouw grens = goed. Voldoende zon maakt het een topdag. Lichte regen maakt het matig; veel regen of 6+ Bft maakt het slecht.",13,Art.MUTED,false));spacer(panel,16);
  panel.addView(t("Locatie widget: "+(WeatherEngine.backgroundPerm(this)?"automatisch":"laatst bekende locatie"),14,WHITE,false));spacer(panel,8);panel.addView(pill("Achtergrondlocatie instellen",LIME,()->bgPermission()));
  ScrollView s=new ScrollView(this);s.addView(panel);AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Jouw fietsweer").setView(s).setNegativeButton("Annuleren",null).setPositiveButton("Opslaan",null).create();dialog.show();
  dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{try{float r=Float.parseFloat(rain.getText().toString().replace(',','.')),u=Float.parseFloat(sun.getText().toString().replace(',','.'));if(!Float.isFinite(r)||!Float.isFinite(u)||r<.1||r>100||u<.1||u>24)throw new NumberFormatException();Prefs.p(this).edit().putFloat("heavy",r).putFloat("sun",u).putInt("maxWind",wind.getProgress()).putInt("rideHours",rideHours.getProgress()+1).apply();dialog.dismiss();WeatherWidget.updateAll(this);show();}catch(Exception e){Toast.makeText(this,"Kies regen 0,1–100 mm en zon 0,1–24 uur.",Toast.LENGTH_LONG).show();}});
 }
 void pinWidget(){try{WeatherWidget.requestPin(this);}catch(Exception e){Toast.makeText(this,"Houd je startscherm ingedrukt, kies Widgets en zoek Fietsweer.",Toast.LENGTH_LONG).show();}}
}
