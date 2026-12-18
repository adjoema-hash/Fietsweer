package nl.fietsweer.app;

import android.app.*;
import android.appwidget.*;
import android.content.*;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.RemoteViews;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class WeatherWidget extends AppWidgetProvider{
 static final String REFRESH="nl.fietsweer.app.REFRESH",PINNED="nl.fietsweer.app.PINNED";
 static final String TAG="FietsweerWidget";
 static PendingIntent open(Context c){return PendingIntent.getActivity(c,1,new Intent(c,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TOP),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);}
 static PendingIntent refresh(Context c){return PendingIntent.getBroadcast(c,2,new Intent(c,WeatherWidget.class).setAction(REFRESH),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);}
 static PendingIntent pinned(Context c){
  // The host fills in EXTRA_APPWIDGET_ID on this explicit callback.
  int flags=PendingIntent.FLAG_UPDATE_CURRENT;
  if(Build.VERSION.SDK_INT>=31)flags|=PendingIntent.FLAG_MUTABLE;
  return PendingIntent.getBroadcast(c,3,new Intent(c,WeatherWidget.class).setAction(PINNED),flags);
 }
 static ComponentName provider(Context c){return new ComponentName(c,WeatherWidget.class);}
 static Forecast demo(){
  Forecast f=new Forecast();f.location="Voorbeeld";f.updated=System.currentTimeMillis();
  int[] grade={1,0,1,2,3,2,1},wind={3,6,3,2,1,2,3},hi={11,12,10,13,16,14,12};
  double[] rain={1.2,3.8,.4,0,0,0,.7},sun={0,0,1,.4,5,0,1};
  for(int i=0;i<7;i++){Forecast.Day d=new Forecast.Day();d.date=LocalDate.now().plusDays(i).toString();d.grade=grade[i];d.bft=wind[i];d.dir=225-i*25;d.min=hi[i]-4;d.max=hi[i];d.rain=rain[i];d.sun=sun[i];d.rainCode=rain[i]>0;
   LocalDateTime start=LocalDate.parse(d.date).atTime(8,0);d.rideNow=start;
   for(int h=0;h<9;h++){boolean dry=grade[i]>=2||(i==0&&h>=3&&h<7)||(i==2&&h>=4&&h<7)||(i==6&&h>=2&&h<6);d.hours.add(new RideWindow.Hour(start.plusHours(h),start.plusHours(h+1),dry,wind[i],grade[i]==3?.65:0));}
   d.ride=RideWindow.choose(d.hours,start,3);f.days.add(d);}
  return f;
 }
 static RemoteViews base(Context c){
  RemoteViews v=new RemoteViews(c.getPackageName(),R.layout.widget);
  v.setOnClickPendingIntent(R.id.widget_root,open(c));v.setOnClickPendingIntent(R.id.widget_loading,open(c));v.setOnClickPendingIntent(R.id.widget_image,open(c));v.setOnClickPendingIntent(R.id.widget_title,open(c));v.setOnClickPendingIntent(R.id.widget_place,open(c));v.setOnClickPendingIntent(R.id.widget_brand,open(c));v.setOnClickPendingIntent(R.id.widget_location,open(c));v.setOnClickPendingIntent(R.id.widget_refresh,refresh(c));return v;
 }
 static RemoteViews loading(Context c,String title,String message,String status){
  RemoteViews v=base(c);v.setTextViewText(R.id.widget_title,title);v.setViewVisibility(R.id.widget_place,View.GONE);
  v.setViewVisibility(R.id.widget_loading,View.VISIBLE);v.setTextViewText(R.id.widget_loading,message);
  v.setViewVisibility(R.id.widget_image,View.GONE);v.setTextViewText(R.id.widget_status,status);return v;
 }
 static RemoteViews views(Context c,Forecast f,int width,int height,String status){
  if(f==null||f.days.size()!=7)return loading(c,"Fietsweer","Open Fietsweer om het weer op te halen.","Tik om te starten");
  RemoteViews v=base(c);v.setTextViewText(R.id.widget_title,"Fietsweer");v.setTextViewText(R.id.widget_place,f.location);v.setViewVisibility(R.id.widget_place,View.VISIBLE);
  v.setImageViewBitmap(R.id.widget_image,Art.widget(f,width,height));
  v.setViewVisibility(R.id.widget_image,View.VISIBLE);v.setViewVisibility(R.id.widget_loading,View.GONE);
  v.setTextViewText(R.id.widget_status,status);return v;
 }
 static RemoteViews preview(Context c,boolean actual){
  Forecast f=actual?Prefs.load(c):null;
  if(f==null||f.days.size()!=7)return views(c,demo(),320,200,"Voorbeeld · geen actuele voorspelling");
  return views(c,f,320,200,"Voorbeeld · "+Prefs.stamp(f));
 }
 static void publishPreview(Context c){
  if(Build.VERSION.SDK_INT<35)return;
  // A generated preview is sample data and is independent of location permission.
  try{
   if(Prefs.p(c).getInt("previewVersion",0)==16)return;
   AppWidgetManager mgr=AppWidgetManager.getInstance(c);
   if(mgr.setWidgetPreview(provider(c),AppWidgetProviderInfo.WIDGET_CATEGORY_HOME_SCREEN,preview(c,false)))
    Prefs.p(c).edit().putInt("previewVersion",16).apply();
  }catch(Exception e){Log.w(TAG,"Generated preview unavailable; using static fallback.",e);}
 }
 static void requestPin(Context c){
  AppWidgetManager mgr=AppWidgetManager.getInstance(c);
  if(!mgr.isRequestPinAppWidgetSupported())throw new IllegalStateException("Launcher ondersteunt toevoegen vanuit app niet");
  Bundle extras=new Bundle();extras.putParcelable(AppWidgetManager.EXTRA_APPWIDGET_PREVIEW,preview(c,true));
  mgr.requestPinAppWidget(provider(c),extras,pinned(c));
 }
 static void updateAll(Context c){
  AppWidgetManager mgr=AppWidgetManager.getInstance(c);
  for(int id:mgr.getAppWidgetIds(provider(c)))render(c,mgr,id);
 }
 static void render(Context c,AppWidgetManager mgr,int id){
  try{
   Forecast f=Prefs.load(c);Bundle opts=mgr.getAppWidgetOptions(id);
   int width=opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH,320)-20;
   int height=opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT,230)-70;
   if(width<100)width=300;if(height<60)height=160;
   String err=Prefs.error(c);String status=f==null?"Tik om te starten":!err.isEmpty()?err+" · "+Prefs.stamp(f):(Prefs.fresh(f)?"Bijgewerkt ":"Verouderd · ")+Prefs.stamp(f);
   if(f!=null){boolean caution=false;for(Forecast.Day d:f.days)if(!d.caution().isEmpty()){caution=true;break;}if(caution)status="! Let op het weer · "+status;else if(f.noGood())status="Geen ideale dag · "+status;}
   mgr.updateAppWidget(id,views(c,f,width,height,status));
  }catch(Exception e){
   Log.e(TAG,"Widget kon niet worden getekend",e);
   try{mgr.updateAppWidget(id,loading(c,"Fietsweer","Weer kon niet worden getoond.\nTik om opnieuw te proberen.","Vernieuw of open de app"));}catch(Exception ignored){}
  }
 }
 @Override public void onEnabled(Context c){updateAll(c);WeatherJob.schedule(c,true);}
 @Override public void onDisabled(Context c){WeatherJob.stop(c);}
 @Override public void onUpdate(Context c,AppWidgetManager mgr,int[] ids){for(int id:ids)render(c,mgr,id);WeatherJob.schedule(c,false);}
 @Override public void onAppWidgetOptionsChanged(Context c,AppWidgetManager mgr,int id,Bundle options){render(c,mgr,id);}
 @Override public void onReceive(Context c,Intent intent){
  super.onReceive(c,intent);String action=intent.getAction();
  if(Intent.ACTION_MY_PACKAGE_REPLACED.equals(action)){updateAll(c);publishPreview(c);}
  if(PINNED.equals(action)){
   AppWidgetManager mgr=AppWidgetManager.getInstance(c);
   int id=intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,AppWidgetManager.INVALID_APPWIDGET_ID);
   if(id!=AppWidgetManager.INVALID_APPWIDGET_ID)render(c,mgr,id);
   updateAll(c);WeatherJob.schedule(c,false);
  }
  if(REFRESH.equals(action)){updateAll(c);WeatherJob.schedule(c,false);}
 }
}
