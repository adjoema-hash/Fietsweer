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
 LinearLayout content;ScrollView scroll;Forecast forecast;boolean loading=false,started=false,wizardOpen=false,firstSettings=false;long lastRefresh=0;TextView status;View[] detailRows=new View[7];int lastScroll=0;
 int dp(float d){return (int)(getResources().getDisplayMetrics().density*d+.5f);}
 @Override public void onCreate(Bundle b){
  super.onCreate(b);getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);
  show();WeatherWidget.publishPreview(this);
  SharedPreferences prefs=Prefs.p(this);
  if(!prefs.getBoolean("onboardingDone",false)){
   // Existing installations keep their settings and can open the help from the menu.
   boolean existing=prefs.contains("asked")||prefs.contains("json")||prefs.contains("maxWind")||prefs.contains("heavy")||prefs.contains("sun")||prefs.contains("rideHours");
   if(!existing){startWizard(true);return;}
   prefs.edit().putBoolean("onboardingDone",true).apply();
  }
  askLocationOnce();
 }
 @Override public void onResume(){super.onResume();WeatherWidget.updateAll(this);if(wizardOpen)return;if(WeatherEngine.foregroundPerm(this)){if(!loading&&( !started||forecast==null||!Prefs.fresh(forecast)||System.currentTimeMillis()-lastRefresh>120000)){started=true;refresh();}}}
 @Override public void onNewIntent(Intent i){super.onNewIntent(i);if(WeatherEngine.foregroundPerm(this))refresh();}
 void askLocationOnce(){
  if(!WeatherEngine.foregroundPerm(this)&&!Prefs.p(this).getBoolean("asked",false)){
   Prefs.p(this).edit().putBoolean("asked",true).apply();requestLocation();
  }
 }
 void requestLocation(){
  if(WeatherEngine.foregroundPerm(this)){refresh();return;}
  requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION,Manifest.permission.ACCESS_COARSE_LOCATION},REQUEST_LOC);
 }
 @Override public void onRequestPermissionsResult(int r,String[] p,int[] g){super.onRequestPermissionsResult(r,p,g);if(r==REQUEST_LOC){if(WeatherEngine.foregroundPerm(this)){started=true;refresh();}else show();}else if(r==REQUEST_BG&&!wizardOpen)show();}
 void refresh(){
  if(loading)return;if(!WeatherEngine.foregroundPerm(this)){requestLocation();return;}
  loading=true;lastRefresh=System.currentTimeMillis();if(status!=null)status.setText("Weer en locatie ophalen…");WeatherEngine.refresh(this,true,()->{if(isFinishing()||isDestroyed())return;loading=false;if(!wizardOpen)show();});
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
 ImageView weatherIcon(Forecast.Day d,int size){ImageView a=new ImageView(this);a.setImageBitmap(Art.iconBitmap(d.icon(),dp(size),d.grade));a.setContentDescription(d.icon().equals("rain")?"Regen":d.icon().equals("sun")?"Zon":d.icon().equals("partly")?"Zon en wolken":d.icon().equals("sunrain")?"Zon en regen":d.icon().equals("snow")?"Sneeuw":d.icon().equals("storm")?"Onweer":"Bewolkt");return a;}
 void show(){
  lastScroll=scroll==null?0:scroll.getScrollY();forecast=Prefs.load(this);detailRows=new View[7];
  LinearLayout root=col();root.setBackgroundColor(BG);
  root.setOnApplyWindowInsetsListener((v,insets)->{if(Build.VERSION.SDK_INT>=30){android.graphics.Insets a=insets.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());v.setPadding(a.left,a.top,a.right,a.bottom);}else v.setPadding(insets.getSystemWindowInsetLeft(),insets.getSystemWindowInsetTop(),insets.getSystemWindowInsetRight(),insets.getSystemWindowInsetBottom());return insets;});
  setContentView(root);root.requestApplyInsets();
  scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setVerticalScrollBarEnabled(false);root.addView(scroll,new LinearLayout.LayoutParams(-1,-1));content=col();content.setPadding(dp(16),dp(13),dp(16),dp(24));scroll.addView(content,new ScrollView.LayoutParams(-1,-2));
  LinearLayout header=row();
  ImageView brand=new ImageView(this);brand.setImageResource(R.drawable.ic_brand);brand.setScaleType(ImageView.ScaleType.FIT_CENTER);brand.setContentDescription("Fietsweer logo");
  header.addView(brand,new LinearLayout.LayoutParams(dp(54),dp(54)));
  LinearLayout heading=col();heading.setGravity(Gravity.CENTER_VERTICAL);LinearLayout.LayoutParams hp=new LinearLayout.LayoutParams(0,-2,1);hp.leftMargin=dp(10);header.addView(heading,hp);
  TextView title=t("Fietsweer",25,WHITE,true);title.setSingleLine(true);title.setEllipsize(android.text.TextUtils.TruncateAt.END);heading.addView(title);
  if(forecast!=null){spacer(heading,4);LinearLayout place=row();ImageView smallPin=new ImageView(this);smallPin.setImageResource(R.drawable.ic_pin);smallPin.setColorFilter(LIME);place.addView(smallPin,new LinearLayout.LayoutParams(dp(14),dp(14)));TextView location=t(forecast.location,15,LIME,false);location.setSingleLine(true);location.setEllipsize(android.text.TextUtils.TruncateAt.END);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);lp.leftMargin=dp(4);place.addView(location,lp);heading.addView(place,new LinearLayout.LayoutParams(-1,-2));}
  header.addView(action(R.drawable.ic_refresh,"Weer en locatie vernieuwen",LIME,()->refresh()),new LinearLayout.LayoutParams(dp(42),dp(44)));
  ImageView menu=action(R.drawable.ic_menu,"Menu",WHITE,()->{});menu.setOnClickListener(v->showMenu(v));header.addView(menu,new LinearLayout.LayoutParams(dp(44),dp(44)));content.addView(header);
  status=t(loading?"Weer en locatie ophalen…":forecast==null?"Jouw fietsweer voor de komende zeven dagen":(!Prefs.error(this).isEmpty()?Prefs.error(this)+"\n":"")+"Bijgewerkt "+Prefs.stamp(forecast),12,Art.MUTED,false);status.setPadding(0,dp(9),0,dp(7));content.addView(status);
  if(forecast==null){
   spacer(content,30);ImageView bike=new ImageView(this);bike.setImageBitmap(Art.bikeBitmap(dp(100)));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(dp(100),dp(100));p.gravity=Gravity.CENTER;content.addView(bike,p);
   TextView intro=t("Waar fiets je?",24,WHITE,true);intro.setGravity(Gravity.CENTER);content.addView(intro);spacer(content,12);
   TextView sub=t("Gebruik je huidige locatie voor de weersverwachting, ook als je op reis bent.",16,WHITE,false);sub.setGravity(Gravity.CENTER);content.addView(sub);spacer(content,20);
   content.addView(pill(WeatherEngine.foregroundPerm(this)?"Opnieuw proberen":"Locatie toestaan",LIME,()->refresh()),new LinearLayout.LayoutParams(-1,-2));
   if(!WeatherEngine.foregroundPerm(this)){spacer(content,10);content.addView(pill("Open app-instellingen",Art.SKY,()->appSettings()));}
   String err=Prefs.error(this);if(!err.isEmpty()){spacer(content,12);content.addView(t(err,14,WHITE,false));}
  }else{
   int best=forecast.best();week(best);spacer(content,12);
   Forecast.Day b=forecast.days.get(best);LinearLayout banner=row();banner.setBackground(b.grade==3?border(Art.TOP,15,Art.GOLD):bg(0xFF415963,15));banner.setPadding(dp(11),dp(10),dp(11),dp(10));ImageView flag=new ImageView(this);flag.setImageBitmap(Art.flagBitmap(dp(40),dp(38),b.grade==3?INK:Art.GOLD));flag.setContentDescription("Beste fietsdag");banner.addView(flag,new LinearLayout.LayoutParams(dp(40),dp(38)));LinearLayout bannerText=col();int bannerInk=b.grade==3?INK:WHITE;TextView b1=t((forecast.noGood()?"Beste optie: ":"Beste fietsdag: ")+b.displayName(best),17,bannerInk,true);bannerText.addView(b1);spacer(bannerText,4);bannerText.addView(t(Forecast.LABEL[b.grade]+" · "+b.sunText()+" zon · "+b.rainText(),13,bannerInk,false));if(b.ride!=null){spacer(bannerText,4);bannerText.addView(t(b.ride.title(),13,bannerInk,true));}LinearLayout.LayoutParams bt=new LinearLayout.LayoutParams(0,-2,1);bt.leftMargin=dp(8);banner.addView(bannerText,bt);banner.setOnClickListener(v->jump(best));content.addView(banner);spacer(content,12);
   if(forecast.noGood()){TextView note=t(WeatherRules.NO_GOOD,14,WHITE,false);note.setPadding(dp(13),dp(13),dp(13),dp(13));note.setBackground(bg(0xFF415963,13));content.addView(note,new LinearLayout.LayoutParams(-1,-2));spacer(content,12);}
   for(int i=0;i<forecast.days.size();i++){Forecast.Day d=forecast.days.get(i);detail(i,d,best);spacer(content,8);}

  }
  scroll.post(()->scroll.scrollTo(0,lastScroll));
 }
 void week(int best){
  LinearLayout week=row();week.setGravity(Gravity.TOP);for(int i=0;i<forecast.days.size();i++){
   final int index=i; Forecast.Day d=forecast.days.get(i);int ink=Art.ink(d.grade);boolean edged=i==best||d.grade==3;
   LinearLayout cell=col();cell.setGravity(Gravity.CENTER_HORIZONTAL);
   ImageView mark=new ImageView(this);mark.setScaleType(ImageView.ScaleType.FIT_CENTER);if(i==best)mark.setImageBitmap(Art.flagBitmap(dp(39),dp(29),Art.GOLD));
   cell.addView(mark,new LinearLayout.LayoutParams(-1,dp(30)));spacer(cell,2);
   LinearLayout tile=col();tile.setGravity(Gravity.CENTER_HORIZONTAL);
   int edge=d.grade==3?Art.GOLD:WHITE;
   GradientDrawable sky=new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,new int[]{Art.upper(d.grade),Forecast.COLOR[d.grade]});sky.setCornerRadius(dp(13));if(edged)sky.setStroke(dp(i==best?2:1),edge);tile.setBackground(sky);tile.setPadding(dp(1.6f),dp(1.6f),dp(1.6f),dp(1.6f));tile.setClipToOutline(true);
   LinearLayout upper=col();upper.setGravity(Gravity.CENTER_HORIZONTAL);upper.setBackgroundColor(0x00000000);upper.setPadding(0,dp(6),0,dp(4));TextView shortName=t(d.shortName()+(!d.caution().isEmpty()?" !":""),15,ink,true);upper.addView(shortName);
   upper.addView(weatherIcon(d,30),new LinearLayout.LayoutParams(dp(30),dp(30)));tile.addView(upper,new LinearLayout.LayoutParams(-1,-2));
   LinearLayout lower=col();lower.setGravity(Gravity.CENTER_HORIZONTAL);lower.setPadding(0,dp(6),0,dp(7));lower.setBackgroundColor(0x00000000);LinearLayout wind=row();wind.setGravity(Gravity.CENTER);
   if(d.bft>0){ImageView a=new ImageView(this);a.setImageBitmap(Art.arrowBitmap(d.dir,ink,dp(14)));wind.addView(a,new LinearLayout.LayoutParams(dp(14),dp(14)));}
   wind.addView(t(""+d.bft,17,ink,true));lower.addView(wind);spacer(lower,3);lower.addView(t(Math.round(d.max)+"°",15,ink,false));tile.addView(lower,new LinearLayout.LayoutParams(-1,-2));cell.addView(tile,new LinearLayout.LayoutParams(-1,-2));
   cell.setContentDescription((i==best?"Beste fietsdag, ":"")+d.displayName(i)+", "+Forecast.LABEL[d.grade]+", "+d.bft+" Beaufort "+d.dirName()+", "+d.temp()+", "+d.rainText());cell.setFocusable(true);cell.setOnClickListener(v->jump(index));
   LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1);if(i>0)p.leftMargin=dp(4);week.addView(cell,p);
  }content.addView(week,new LinearLayout.LayoutParams(-1,-2));
 }

 void detail(int i,Forecast.Day d,int best){
  int ink=Art.ink(d.grade);LinearLayout outer=col();outer.setPadding(dp(10),dp(11),dp(10),dp(11));outer.setBackground(d.grade==3?border(Forecast.COLOR[d.grade],17,Art.GOLD):bg(Forecast.COLOR[d.grade],17));LinearLayout card=row();outer.addView(card,new LinearLayout.LayoutParams(-1,-2));
  LinearLayout iconWrap=col();iconWrap.setGravity(Gravity.CENTER);iconWrap.setBackground(bg(Art.upper(d.grade),25));iconWrap.addView(weatherIcon(d,38),new LinearLayout.LayoutParams(dp(38),dp(38)));card.addView(iconWrap,new LinearLayout.LayoutParams(dp(44),dp(44)));
  LinearLayout text=col();LinearLayout.LayoutParams tp=new LinearLayout.LayoutParams(0,-2,1);tp.leftMargin=dp(10);card.addView(text,tp);
  TextView day=t(d.displayName(i),19,ink,true);text.addView(day);spacer(text,5);
  LinearLayout w=row();if(d.bft>0){ImageView a=new ImageView(this);a.setImageBitmap(Art.arrowBitmap(d.dir,ink,dp(15)));w.addView(a,new LinearLayout.LayoutParams(dp(15),dp(15)));}w.addView(t(d.bft+" Bft "+d.dirName()+" · "+d.rainText(),14,ink,false));text.addView(w);spacer(text,5);text.addView(t(d.sunText()+" zon · vlagen "+Math.round(d.gust)+" km/u",11,ink,false));
  LinearLayout right=col();right.setGravity(Gravity.END);right.addView(t(d.temp(),20,ink,true));spacer(right,4);right.addView(t(d.grade==3?"✦ Topdag":Forecast.LABEL[d.grade],11,ink,true));card.addView(right,new LinearLayout.LayoutParams(-2,-2));
  if(!d.caution().isEmpty()){spacer(outer,8);TextView warning=t("⚠ "+d.caution(),12,ink,true);outer.addView(warning);}
  if(d.ride!=null){
   spacer(outer,9);View sep=new View(this);sep.setBackgroundColor(d.grade==0?0xFF72818B:0x50708090);outer.addView(sep,new LinearLayout.LayoutParams(-1,dp(1)));spacer(outer,8);
   LinearLayout rideRow=row();ImageView rideIcon=new ImageView(this);rideIcon.setImageBitmap(Art.bikeBitmap(dp(31),ink));rideIcon.setContentDescription("Beste fietstijd");rideRow.addView(rideIcon,new LinearLayout.LayoutParams(dp(31),dp(31)));
   LinearLayout rideText=col();LinearLayout.LayoutParams rlp=new LinearLayout.LayoutParams(0,-2,1);rlp.leftMargin=dp(8);rideRow.addView(rideText,rlp);
   rideText.addView(t(d.ride.title(),15,ink,true));
   String desc=d.ride.details();if(!desc.isEmpty()){spacer(rideText,3);rideText.addView(t(desc,11,ink,false));}
   if(!d.hours.isEmpty()){
    spacer(rideText,6);LinearLayout strip=row();strip.setContentDescription((forecast.rules.rain?"Daglichturen: blauw betekent binnen jouw regengrens, grijs daarbuiten. ":"Daglichturen: blauw betekent droog, grijs neerslag. ")+d.ride.title());
    for(RideWindow.Hour hour:d.hours){
     // One meaning per colour throughout the entire daylight timeline.
     int color=(forecast.rules.rain?forecast.rules.rainFits(hour):hour.dry)?(d.grade==0?0xFF66BEEB:0xFF216B99):0xFF718594;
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
 void showMenu(View anchor){
  PopupMenu menu=new PopupMenu(this,anchor,Gravity.END);
  menu.getMenu().add(0,1,1,"Instellingen");
  menu.getMenu().add(0,2,3,"Widget toevoegen");
  menu.getMenu().add(0,3,4,"Uitleg & gegevensbron");
  menu.getMenu().add(0,4,5,"Huidige locatie vernieuwen");
  menu.getMenu().add(0,6,6,"Locatie-instellingen");
  menu.getMenu().add(0,5,2,"Instelhulp");
  menu.setOnMenuItemClickListener(item->{switch(item.getItemId()){
   case 1:settings();return true;
   case 2:pinWidget();return true;
   case 3:showHelp();return true;
   case 4:refresh();return true;
   case 5:startWizard(false);return true;
   case 6:locationSettings();return true;
   default:return false;
  }});
  menu.show();
 }
 void helpSection(LinearLayout panel,String heading,String body){
  panel.addView(t(heading,15,WHITE,true));spacer(panel,5);
  TextView info=t(body,14,Art.MUTED,false);info.setLineSpacing(dp(2),1);panel.addView(info);spacer(panel,17);
 }
 void helpGrade(LinearLayout panel,int grade,String title,String desc){
  LinearLayout r=row();r.setGravity(Gravity.TOP);View dot=new View(this);dot.setBackground(grade==3?border(Forecast.COLOR[grade],7,Art.GOLD):bg(Forecast.COLOR[grade],7));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(dp(14),dp(14));lp.topMargin=dp(3);lp.rightMargin=dp(9);r.addView(dot,lp);
  LinearLayout text=col();text.addView(t(title,14,WHITE,true));spacer(text,2);text.addView(t(desc,13,Art.MUTED,false));r.addView(text,new LinearLayout.LayoutParams(0,-2,1));panel.addView(r);spacer(panel,10);
 }
 void showHelp(){
  LinearLayout panel=col();panel.setPadding(dp(20),dp(8),dp(20),dp(12));
  helpSection(panel,"Daglicht","Temperatuur, neerslag, zonuren en windkracht worden berekend voor de uren bij daglicht. Het vlaggetje markeert de beste dag.");
  panel.addView(t("Jouw dagkleuren",15,WHITE,true));spacer(panel,8);
  WeatherRules rules=Prefs.rules(this);
  helpGrade(panel,0,"Slecht","Meer dan de helft van de hele daglichturen is slecht volgens jouw normen.");
  helpGrade(panel,1,"Matig","Wisselend weer, of voornamelijk matige uren.");
  helpGrade(panel,2,"Goed","Meer dan de helft van de daglichturen past bij jouw goede fietsweer.");
  helpGrade(panel,3,"Top",rules.sun?"Een goede dag met minimaal "+sunText(rules.sunHalf)+" zon tijdens de goede uren.":"Zon telt niet mee; er worden geen topdagen onderscheiden.");spacer(panel,7);
  helpSection(panel,"Wind","De windrichting geeft aan waar de wind vandaan komt. De pijl wijst met de wind mee. De getoonde windkracht is de hoogste gewone verwachte windkracht; windvlagen staan apart.");
  helpSection(panel,"Uurbalkjes",rules.rain?"Blauw: binnen jouw ingestelde regengrens ("+rainText(rules.rainGood)+"). Grijs: meer neerslag of een uitgesloten neerslagtype.":"Blauw: droog. Grijs: neerslag. Regen telt niet mee voor jouw beoordeling.");
  helpSection(panel,"Beste fietstijd","De langste aaneengesloten periode met goed fietsweer bij daglicht. Jij bepaalt hoe lang je fietst. Verstreken uren tellen niet mee. Bij gemengd weer kan ook een matige of slechte dag een geschikte fietstijd hebben. IJzel, sneeuw, onweercodes en 8+ Bft worden uitgesloten. Waarschuwingen blijven zichtbaar, ook wanneer een weersfactor is uitgeschakeld. Controleer de verwachting voor vertrek.");
  helpSection(panel,"Weergegevens","Open-Meteo levert de weersverwachtingen (CC BY 4.0). De app beoordeelt het fietsweer op basis van jouw instellingen.");
  TextView source=t("Open-Meteo.com ↗",15,LIME,true);source.setPadding(0,dp(9),0,dp(9));source.setOnClickListener(v->{try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://open-meteo.com/")));}catch(ActivityNotFoundException e){Toast.makeText(this,"Open open-meteo.com in je browser.",Toast.LENGTH_SHORT).show();}});panel.addView(source);
  ScrollView s=new ScrollView(this);s.addView(panel);new AlertDialog.Builder(this).setTitle("Over Fietsweer").setView(s).setPositiveButton("Sluiten",null).show();
 }
 // The same full-screen settings design is used in the initial setup and later edits.
 WeatherRules draft;
 LinearLayout rulesPanel;
 TextView draftNote;
 int rulesScrollY;
 ScrollView rulesScroll;
 static String rainText(int n){return String.format(Forecast.NL,"%.1f mm/u",n/10.0);}
 static String sunText(int n){return n%2==0?(n/2)+" u":String.format(Forecast.NL,"%.1f u",n/2.0);}
 void locationSettings(){
  new AlertDialog.Builder(this).setTitle("Locatie-instellingen")
   .setMessage(WeatherEngine.backgroundPerm(this)?"De widget mag je locatie automatisch volgen.":"De widget gebruikt je laatst bekende locatie als Fietsweer gesloten is.")
   .setPositiveButton("Achtergrondlocatie",(d,w)->bgPermission())
   .setNeutralButton("App-instellingen",(d,w)->appSettings()).setNegativeButton("Sluiten",null).show();
 }
 void startWizard(boolean first){openRules(first,true);}
 void settings(){openRules(false,false);}
 void openRules(boolean first,boolean guided){
  if(wizardOpen)return;
  wizardOpen=true;firstSettings=first;draft=Prefs.rules(this);rulesScrollY=0;
  LinearLayout root=col();root.setBackgroundColor(BG);
  root.setOnApplyWindowInsetsListener((v,insets)->{if(Build.VERSION.SDK_INT>=30){android.graphics.Insets a=insets.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());v.setPadding(a.left,a.top,a.right,a.bottom);}else v.setPadding(insets.getSystemWindowInsetLeft(),insets.getSystemWindowInsetTop(),insets.getSystemWindowInsetRight(),insets.getSystemWindowInsetBottom());return insets;});
  setContentView(root);root.requestApplyInsets();
  rulesScroll=new ScrollView(this);rulesScroll.setFillViewport(true);rulesScroll.setVerticalScrollBarEnabled(false);
  root.addView(rulesScroll,new LinearLayout.LayoutParams(-1,0,1));
  LinearLayout body=col();body.setPadding(dp(16),dp(12),dp(16),dp(12));rulesScroll.addView(body,new ScrollView.LayoutParams(-1,-2));
  LinearLayout heading=row();TextView back=t("‹",34,WHITE,true);back.setGravity(Gravity.CENTER);back.setContentDescription(first?"Later instellen":"Terug");back.setOnClickListener(v->finishRules(false));heading.addView(back,new LinearLayout.LayoutParams(dp(40),dp(48)));
  LinearLayout words=col();words.addView(t("Jouw fietsweer",24,WHITE,true));spacer(words,4);words.addView(t("Wat telt voor jou?",15,Art.MUTED,false));heading.addView(words,new LinearLayout.LayoutParams(0,-2,1));
  ImageView brand=new ImageView(this);brand.setImageResource(R.drawable.ic_brand);brand.setScaleType(ImageView.ScaleType.FIT_CENTER);heading.addView(brand,new LinearLayout.LayoutParams(dp(52),dp(52)));body.addView(heading);spacer(body,16);
  if(guided){body.addView(t("Kies welke weersfactoren jij belangrijk vindt. Stel daarna je grenzen in. Je kunt alles later weer wijzigen.",14,Art.MUTED,false));spacer(body,14);}
  rulesPanel=col();body.addView(rulesPanel);
  draftNote=t(WeatherRules.NO_GOOD,13,WHITE,false);draftNote.setPadding(dp(12),dp(10),dp(12),dp(10));draftNote.setBackground(bg(0xFF415963,13));body.addView(draftNote);spacer(body,8);
  if(first){body.addView(t("Hierna vraagt Fietsweer toestemming om je locatie te gebruiken.",13,Art.MUTED,false));}
  LinearLayout footer=col();footer.setPadding(dp(16),dp(8),dp(16),dp(10));root.addView(footer);
  footer.addView(pill("Opslaan",LIME,()->finishRules(true)),new LinearLayout.LayoutParams(-1,dp(48)));
  TextView cancel=t(first?"Later":"Annuleren",13,Art.MUTED,true);cancel.setGravity(Gravity.CENTER);cancel.setOnClickListener(v->finishRules(false));footer.addView(cancel,new LinearLayout.LayoutParams(-1,dp(40)));
  renderRules();
 }
 void finishRules(boolean save){
  boolean first=firstSettings;
  if(save)Prefs.saveRules(this,draft);
  if(first)Prefs.p(this).edit().putBoolean("onboardingDone",true).apply();
  wizardOpen=false;firstSettings=false;draft=null;rulesPanel=null;draftNote=null;rulesScroll=null;
  WeatherWidget.updateAll(this);show();
  if(first){if(WeatherEngine.foregroundPerm(this))refresh();else askLocationOnce();}
 }
 @Override public void onBackPressed(){if(wizardOpen){finishRules(false);return;}super.onBackPressed();}
 void ruleUpdate(Runnable change){rulesScrollY=rulesScroll.getScrollY();change.run();renderRules();rulesScroll.post(()->{if(rulesScroll!=null)rulesScroll.scrollTo(0,rulesScrollY);});}
 LinearLayout ruleCard(String label,String sub,String icon,boolean enabled,java.util.function.Consumer<Boolean> toggle){
  LinearLayout card=col();card.setPadding(dp(8),dp(8),dp(8),dp(8));card.setBackground(bg(0xFF385361,15));rulesPanel.addView(card,new LinearLayout.LayoutParams(-1,-2));
  LinearLayout head=row();head.setPadding(dp(5),dp(2),dp(3),dp(2));
  ImageView iv=new ImageView(this);iv.setImageBitmap(Art.preferenceIcon(icon,dp(31)));iv.setContentDescription(label);head.addView(iv,new LinearLayout.LayoutParams(dp(31),dp(31)));
  LinearLayout name=col();name.setPadding(dp(8),0,0,0);name.addView(t(label,19,WHITE,true));if(!enabled||sub!=null){spacer(name,3);name.addView(t(!enabled?"Telt niet mee":sub,12,Art.MUTED,false));}head.addView(name,new LinearLayout.LayoutParams(0,-2,1));
  Switch sw=new Switch(this);sw.setChecked(enabled);sw.setContentDescription(label+" meewegen");
  sw.setThumbTintList(android.content.res.ColorStateList.valueOf(WHITE));sw.setTrackTintList(new android.content.res.ColorStateList(new int[][]{new int[]{android.R.attr.state_checked},new int[]{}},new int[]{Art.TOP,0xFF8095A1}));head.addView(sw,new LinearLayout.LayoutParams(-2,dp(48)));card.addView(head);
  sw.setOnCheckedChangeListener((v,checked)->ruleUpdate(()->toggle.accept(checked)));
  if(enabled)spacer(card,7);spacer(rulesPanel,10);return card;
 }
 TextView miniButton(String label,int color,String description,boolean enabled,Runnable click){
  TextView b=t(label,19,color,true);b.setGravity(Gravity.CENTER);b.setBackground(bg(color==WHITE?0xFF657D89:0xFFE0F0F6,9));b.setContentDescription(description);b.setEnabled(enabled);b.setAlpha(enabled?1f:.42f);b.setOnClickListener(v->ruleUpdate(click));return b;
 }
 void rangeRow(LinearLayout card,int grade,String label,String value,boolean down,boolean up,Runnable minus,Runnable plus){
  LinearLayout r=row();int ink=Art.ink(grade);r.setBackground(bg(Forecast.COLOR[grade],9));r.setPadding(dp(10),dp(3),dp(5),dp(3));
  r.addView(t(label,14,ink,true),new LinearLayout.LayoutParams(0,-2,1));
  if(minus!=null){r.addView(miniButton("−",ink,label+" "+value+" verlagen",down,minus),new LinearLayout.LayoutParams(dp(44),dp(44)));}
  TextView val=t(value,14,ink,true);val.setGravity(Gravity.CENTER);val.setPadding(dp(4),dp(4),dp(4),dp(4));val.setMinHeight(dp(44));r.addView(val,new LinearLayout.LayoutParams(0,-2,2));
  if(plus!=null){r.addView(miniButton("+",ink,label+" "+value+" verhogen",up,plus),new LinearLayout.LayoutParams(dp(44),dp(44)));}
  card.addView(r,new LinearLayout.LayoutParams(-1,-2));spacer(card,3);
 }
 void renderRules(){
  WeatherRules r=draft;rulesPanel.removeAllViews();
  LinearLayout wind=ruleCard("Wind",null,"wind",r.wind,b->r.wind=b);
  if(r.wind){
   rangeRow(wind,2,"Goed","0–"+r.windGood+" Bft",r.windGood>0,r.windGood<6,()->r.windGood--,()->{r.windGood++;r.windBad=Math.max(r.windBad,r.windGood+2);});
   rangeRow(wind,1,"Matig",r.windGood+1<r.windBad?(r.windGood+1)+"–"+(r.windBad-1)+" Bft":"Geen",false,false,null,null);
   rangeRow(wind,0,"Slecht",r.windBad+"–12 Bft",r.windBad>2,r.windBad<8,()->{r.windBad--;r.windGood=Math.min(r.windGood,r.windBad-2);},()->r.windBad++);
  }
  LinearLayout rain=ruleCard("Regen","Neerslag per uur","rain",r.rain,b->r.rain=b);
  if(r.rain){
   rangeRow(rain,2,"Goed","t/m "+rainText(r.rainGood),r.rainGood>0,r.rainGood<WeatherRules.MAX_RAIN-2,()->r.rainGood--,()->{r.rainGood++;r.rainBad=Math.max(r.rainBad,r.rainGood+2);});
   rangeRow(rain,1,"Matig",r.rainGood+1<r.rainBad?String.format(Forecast.NL,"%.1f–%.1f mm/u",(r.rainGood+1)/10.0,(r.rainBad-1)/10.0):"Geen",false,false,null,null);
   rangeRow(rain,0,"Slecht","vanaf "+rainText(r.rainBad),r.rainBad>2,r.rainBad<WeatherRules.MAX_RAIN,()->{r.rainBad--;r.rainGood=Math.min(r.rainGood,r.rainBad-2);},()->r.rainBad++);
  }
  LinearLayout sun=ruleCard("Zon",null,"sun",r.sun,b->r.sun=b);
  if(r.sun)rangeRow(sun,3,"Topdag vanaf",sunText(r.sunHalf)+" zon",r.sunHalf>1,r.sunHalf<48,()->r.sunHalf--,()->r.sunHalf++);
  LinearLayout temp=ruleCard("Temperatuur",null,"temp",r.temp,b->r.temp=b);
  if(r.temp){
   rangeRow(temp,2,"Goed vanaf",r.tempLow+" °C",r.tempLow>r.tempBadLow,r.tempLow<r.tempHigh,()->r.tempLow--,()->r.tempLow++);
   rangeRow(temp,2,"Goed t/m",r.tempHigh+" °C",r.tempHigh>r.tempLow,r.tempHigh<r.tempBadHigh,()->r.tempHigh--,()->r.tempHigh++);
   String cold=r.tempBadLow<r.tempLow?r.tempBadLow+"–"+(r.tempLow-1)+"°":"";
   String warm=r.tempHigh<r.tempBadHigh?(r.tempHigh+1)+"–"+r.tempBadHigh+"°":"";
   rangeRow(temp,1,"Matig",cold.isEmpty()&&warm.isEmpty()?"Geen":cold+(cold.isEmpty()||warm.isEmpty()?"":" / ")+warm,false,false,null,null);
   rangeRow(temp,0,"Slecht onder",r.tempBadLow+" °C",r.tempBadLow>-40,r.tempBadLow<r.tempLow,()->r.tempBadLow--,()->r.tempBadLow++);
   rangeRow(temp,0,"Slecht boven",r.tempBadHigh+" °C",r.tempBadHigh>r.tempHigh,r.tempBadHigh<60,()->r.tempBadHigh--,()->r.tempBadHigh++);
  }
  boolean any=false;if(forecast!=null){for(Forecast.Day d:forecast.days)if(r.evaluate(d.hours).grade>=2){any=true;break;}}
  draftNote.setVisibility(forecast!=null&&!any?View.VISIBLE:View.GONE);
 }
 void pinWidget(){try{WeatherWidget.requestPin(this);}catch(Exception e){Toast.makeText(this,"Houd je startscherm ingedrukt, kies Widgets en zoek Fietsweer.",Toast.LENGTH_LONG).show();}}
}
