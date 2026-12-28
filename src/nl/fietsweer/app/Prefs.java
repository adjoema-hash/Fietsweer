package nl.fietsweer.app;
import android.content.*;
class Prefs{
 static SharedPreferences p(Context c){return c.getSharedPreferences("fietsweer",Context.MODE_PRIVATE);}
 static int clamp(int x,int lo,int hi){return Math.max(lo,Math.min(hi,x));}
 static WeatherRules rules(Context c){
  SharedPreferences p=p(c);WeatherRules r=new WeatherRules();
  r.allowDrizzle=p.getBoolean("allowDrizzle",false);
  r.wind=p.getBoolean("useWind",true);r.rain=p.getBoolean("useRain",true);r.sun=p.getBoolean("useSun",true);r.temp=p.getBoolean("useTemp",false);
  r.windGood=clamp(p.getInt("windGood",p.getInt("maxWind",3)),0,6);r.windBad=clamp(p.getInt("windBad",6),r.windGood+2,8);
  // Preserve the old per-ride rain preference; the former whole-day threshold is not an hourly threshold.
  r.rainGood=clamp(p.getInt("rainGood",p.getInt("rideRainTenths",1)),0,WeatherRules.MAX_RAIN-2);
  r.rainBad=clamp(p.getInt("rainBad",6),r.rainGood+2,WeatherRules.MAX_RAIN);
  r.sunHalf=clamp(p.getInt("sunHalf",Math.round(p.getFloat("sun",2f)*2)),1,48);
  r.tempLow=clamp(p.getInt("tempLow",10),-35,49);r.tempHigh=clamp(p.getInt("tempHigh",25),r.tempLow,49);
  r.tempBadLow=clamp(p.getInt("tempBadLow",0),-40,r.tempLow);r.tempBadHigh=clamp(p.getInt("tempBadHigh",32),r.tempHigh,60);
  return r;
 }
 static void saveRules(Context c,WeatherRules r){p(c).edit()
  .putBoolean("allowDrizzle",r.allowDrizzle).putBoolean("useWind",r.wind).putBoolean("useRain",r.rain).putBoolean("useSun",r.sun).putBoolean("useTemp",r.temp)
  .putInt("windGood",r.windGood).putInt("windBad",r.windBad).putInt("rainGood",r.rainGood).putInt("rainBad",r.rainBad).putInt("sunHalf",r.sunHalf)
  .putInt("tempLow",r.tempLow).putInt("tempHigh",r.tempHigh).putInt("tempBadLow",r.tempBadLow).putInt("tempBadHigh",r.tempBadHigh)
  .remove("rideHours").apply();}
 static Forecast load(Context c){
  try {SharedPreferences p=p(c);Forecast f=Forecast.parse(new org.json.JSONObject(p.getString("json","")),Double.parseDouble(p.getString("lat","0")),Double.parseDouble(p.getString("lon","0")),p.getString("name","Huidige locatie"));f.updated=p.getLong("updated",0);f.grade(c);return f;}catch(Exception e){return null;}
 }
 static void save(Context c,Forecast f,String json){p(c).edit().putString("json",json).putFloat("clat",(float)f.lat).putFloat("clon",(float)f.lon).putString("lat",Double.toString(f.lat)).putString("lon",Double.toString(f.lon)).putString("name",f.location).putLong("updated",f.updated).putString("error","").apply();}
 static String error(Context c){return p(c).getString("error","");}
 static void error(Context c,String e){p(c).edit().putString("error",e).apply();}
 static boolean fresh(Forecast f){return f!=null&&System.currentTimeMillis()-f.updated<3*3600000L;}
 static String stamp(Forecast f){return java.text.DateFormat.getDateTimeInstance(java.text.DateFormat.SHORT,java.text.DateFormat.SHORT,new java.util.Locale("nl","NL")).format(new java.util.Date(f.updated));}
}
