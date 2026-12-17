package nl.fietsweer.app;
import android.content.*;
class Prefs{
 static SharedPreferences p(Context c){return c.getSharedPreferences("fietsweer",Context.MODE_PRIVATE);}
 static double heavy(Context c){return p(c).getFloat("heavy",2f);}
 static double sun(Context c){return p(c).getFloat("sun",2f);}
 static int maxWind(Context c){return Math.max(0,Math.min(5,p(c).getInt("maxWind",3)));}
 static int rideHours(Context c){return Math.max(1,Math.min(8,p(c).getInt("rideHours",3)));}
 static Forecast load(Context c){
  try {SharedPreferences p=p(c);Forecast f=Forecast.parse(new org.json.JSONObject(p.getString("json","")),Double.parseDouble(p.getString("lat","0")),Double.parseDouble(p.getString("lon","0")),p.getString("name","Huidige locatie"));f.updated=p.getLong("updated",0);f.grade(c);return f;}catch(Exception e){return null;}
 }
 static void save(Context c,Forecast f,String json){p(c).edit().putString("json",json).putFloat("clat",(float)f.lat).putFloat("clon",(float)f.lon).putString("lat",Double.toString(f.lat)).putString("lon",Double.toString(f.lon)).putString("name",f.location).putLong("updated",f.updated).putString("error","").apply();}
 static String error(Context c){return p(c).getString("error","");}
 static void error(Context c,String e){p(c).edit().putString("error",e).apply();}
 static boolean fresh(Forecast f){return f!=null&&System.currentTimeMillis()-f.updated<3*3600000L;}
 static String stamp(Forecast f){return java.text.DateFormat.getDateTimeInstance(java.text.DateFormat.SHORT,java.text.DateFormat.SHORT,new java.util.Locale("nl","NL")).format(new java.util.Date(f.updated));}
}
