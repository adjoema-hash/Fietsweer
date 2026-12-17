package nl.fietsweer.app;
import android.Manifest;
import android.content.*;
import android.content.pm.PackageManager;
import android.location.*;
import android.os.*;
import java.util.*;
import java.util.concurrent.*;
import java.net.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import org.json.*;
class WeatherEngine {
 static final ExecutorService worker=Executors.newSingleThreadExecutor();
 static final ExecutorService aux=Executors.newCachedThreadPool();
 static boolean foregroundPerm(Context c){return c.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION)==PackageManager.PERMISSION_GRANTED||c.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)==PackageManager.PERMISSION_GRANTED;}
 static boolean backgroundPerm(Context c){return foregroundPerm(c)&&(Build.VERSION.SDK_INT<29||c.checkSelfPermission(Manifest.permission.ACCESS_BACKGROUND_LOCATION)==PackageManager.PERMISSION_GRANTED);}
 static void refresh(Context c,boolean foreground,Runnable done){Context app=c.getApplicationContext();worker.execute(()->{
  try {
   Forecast old=Prefs.load(app);
   Location loc=(foreground?foregroundPerm(app):backgroundPerm(app))?locate(app):null;
   double lat,lon;
   if(loc!=null){lat=Math.round(loc.getLatitude()*100.0)/100.0;lon=Math.round(loc.getLongitude()*100.0)/100.0;}
   else if(old!=null){lat=old.lat;lon=old.lon;}
   else throw new IOException("Open Fietsweer en geef locatietoegang.");
   String name=old!=null&&distance(lat,lon,old.lat,old.lon)<3?old.location:"Huidige locatie";
   if(loc!=null&&(name.equals("Huidige locatie")||old==null||distance(lat,lon,old.lat,old.lon)>=3)){
    String resolved=place(app,lat,lon);if(resolved!=null&&!resolved.isEmpty())name=resolved;
   }
   String endpoint="https://api.open-meteo.com/v1/forecast?latitude="+lat+"&longitude="+lon+"&hourly=temperature_2m,precipitation,weather_code,wind_speed_10m,wind_direction_10m,wind_gusts_10m,sunshine_duration,is_day&forecast_days=7&timezone=auto&wind_speed_unit=kmh";
   HttpURLConnection conn=(HttpURLConnection)new URL(endpoint).openConnection();
   conn.setConnectTimeout(12000);conn.setReadTimeout(12000);conn.setRequestProperty("Accept","application/json");
   String data;
   try{if(conn.getResponseCode()!=200)throw new IOException("Weerservice tijdelijk niet beschikbaar");
    try(InputStream in=conn.getInputStream(); ByteArrayOutputStream out=new ByteArrayOutputStream()){byte[] b=new byte[4096];int n;while((n=in.read(b))!=-1)out.write(b,0,n);data=new String(out.toByteArray(),StandardCharsets.UTF_8);}
   }finally{conn.disconnect();}
   Forecast f=Forecast.parse(new JSONObject(data),lat,lon,name); f.grade(app); Prefs.save(app,f,data);
   if(loc==null||System.currentTimeMillis()-loc.getTime()>15*60000L)Prefs.error(app,"Weer op laatst bekende locatie");
  }catch(Exception e){android.util.Log.w("Fietsweer","Vernieuwen mislukt",e);Prefs.error(app,e.getMessage()!=null&&e.getMessage().startsWith("Open Fietsweer")?e.getMessage():"Vernieuwen mislukt • probeer opnieuw");}
  finally{WeatherWidget.updateAll(app);if(done!=null)new Handler(Looper.getMainLooper()).post(done);}
 });}
 static double distance(double lat,double lon,double lat2,double lon2){float[] d=new float[1];Location.distanceBetween(lat,lon,lat2,lon2,d);return d[0]/1000;}
 static Location locate(Context c){
  try{
   LocationManager lm=(LocationManager)c.getSystemService(Context.LOCATION_SERVICE);List<String> providers=lm.getProviders(true);Location last=null;
   for(String p:providers){try{Location l=lm.getLastKnownLocation(p);if(l!=null&&(last==null||l.getTime()>last.getTime()))last=l;}catch(Exception ignored){}}
   if(last!=null&&System.currentTimeMillis()-last.getTime()<5*60000L)return last;
   if(providers.isEmpty())return last;
   CountDownLatch latch=new CountDownLatch(1);final Location[] result={null};List<CancellationSignal> cancels=new ArrayList<>();List<LocationListener> listeners=new ArrayList<>();
   for(String p:providers){
    if("passive".equals(p))continue;
    try{
     if(Build.VERSION.SDK_INT>=30){CancellationSignal cs=new CancellationSignal();cancels.add(cs);lm.getCurrentLocation(p,cs,Runnable::run,l->{if(l!=null){result[0]=l;latch.countDown();}});}
     else {LocationListener listener=new LocationListener(){public void onLocationChanged(Location l){result[0]=l;latch.countDown();}public void onProviderEnabled(String p){}public void onProviderDisabled(String p){}public void onStatusChanged(String p,int s,Bundle b){}};listeners.add(listener);lm.requestSingleUpdate(p,listener,Looper.getMainLooper());}
    }catch(Exception ignored){}
   }
   latch.await(8,TimeUnit.SECONDS);for(CancellationSignal cs:cancels)cs.cancel();for(LocationListener l:listeners)lm.removeUpdates(l);
   return result[0]!=null?result[0]:last;
  }catch(Exception e){return null;}
 }
 static String place(Context c,double lat,double lon){
  if(!Geocoder.isPresent())return null;
  try{
   Future<String> future=aux.submit(()->{try{
    Geocoder g=new Geocoder(c,Locale.getDefault());List<Address> a=g.getFromLocation(lat,lon,1);
    if(a==null||a.isEmpty())return null;Address x=a.get(0);
    if(x.getLocality()!=null)return x.getLocality();if(x.getSubAdminArea()!=null)return x.getSubAdminArea();return x.getAdminArea();
   }catch(Exception e){return null;}});
   try{return future.get(3,TimeUnit.SECONDS);}catch(Exception e){future.cancel(true);return null;}
  }catch(Exception e){return null;}
 }
}
