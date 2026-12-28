package nl.fietsweer.app;
import android.content.*;
import org.json.*;
import java.util.*;
import java.time.*;
import java.time.format.*;
public class Forecast {
 static final Locale NL=Locale.forLanguageTag("nl-NL");
 static final String[] LABEL={"Slechte dag","Matige dag","Goede dag","Topdag"};
 static final int[] COLOR={0xFF404B56,0xFFAEC0CD,0xFFC5E4F2,0xFF329BDF};
 static final String[] DIR={"N","NO","O","ZO","Z","ZW","W","NW"};
 static class Day {
   String date; double min=100,max=-100,rain=0,sun=0,wind=0,gust=0,dx=0,dy=0; int bft,dir,code,grade; int count; boolean rainCode=false,snow=false,storm=false; double cloudSum;
   final List<RideWindow.Hour> hours=new ArrayList<>(); LocalDateTime rideNow; DryWeather.Result dryness; boolean ice;
   void addHour(RideWindow.Hour hour,double speed,double direction){
    hours.add(hour);
    min=Math.min(min,hour.minTemp);max=Math.max(max,hour.maxTemp);
    rain+=hour.precipitation;sun+=hour.sun;wind=Math.max(wind,speed);
    dx+=Math.sin(Math.toRadians(direction))*speed;dy+=Math.cos(Math.toRadians(direction))*speed;
    rainCode|=hour.code>=51&&hour.code<=67||hour.code>=80&&hour.code<=82;
   }
   String caution(){ArrayList<String> a=new ArrayList<>();if(storm)a.add("onweer");if(ice)a.add("ijzel");if(snow)a.add("sneeuw");if(bft>=8||gust>=75)a.add("harde wind of windstoten");return String.join(" · ",a);}
   String name() { LocalDate d=LocalDate.parse(date); return d.getDayOfWeek().getDisplayName(TextStyle.FULL,NL); }
   String shortName(){return name().substring(0,2);}
   String dirName(){return bft==0?"—":DIR[((int)Math.round(dir/45.0))%8];}
   String rainText(){return String.format(NL,"%.1f mm",rain);}
   String sunText(){return sun>0&&sun<.05?"<0,1 u":String.format(NL,"%.1f u",sun);}
   String temp(){if(!Double.isFinite(min)||!Double.isFinite(max))return "—";long a=Math.round(min),b=Math.round(max);return a==b?a+"°":a+"–"+b+"°";}
   String displayName(int i){LocalDate d=LocalDate.parse(date),now=rideNow==null?LocalDate.now():rideNow.toLocalDate();return d.equals(now)?"Vandaag":d.equals(now.plusDays(1))?"Morgen":name().substring(0,1).toUpperCase(NL)+name().substring(1);}
   String icon(){return storm?"storm":snow?"snow":rain>=0.1||rainCode?(sun>=2?"sunrain":"rain"):sun>=3?"sun":sun>0?"partly":"cloud";}
 }
 String location="Huidige locatie"; ZoneId timezone=ZoneId.systemDefault(); long updated; double lat,lon; List<Day> days=new ArrayList<>();
 WeatherRules rules;
 int best() {
  int best=-1;
  for(int i=0;i<days.size();i++){
   Day a=days.get(i);if(a.dryness==null||a.dryness.dryRemaining==0)continue;
   if(best<0||DryWeather.compare(a.dryness,days.get(best).dryness)>0)best=i;
  }
  return best;
 }
 int flaggedCount(){int n=0;for(Day d:days)if(d.dryness!=null&&d.dryness.flagged())n++;return n;}
 boolean noGood(){return !days.isEmpty()&&best()<0;}
 void grade(Context c){rules=Prefs.rules(c);LocalDateTime now=LocalDateTime.now(timezone);for(Day d:days){d.bft=Scoring.beaufort(d.wind);d.rideNow=now;d.dryness=DryWeather.evaluate(d.hours,now,rules.allowDrizzle,rules.rainGood/10.0);d.grade=d.dryness.grade;}}
 static double num(JSONArray a,int i) throws JSONException {double d=a.getDouble(i); if(!Double.isFinite(d))throw new JSONException("Ongeldige weerswaarde");return d;}
 static Forecast parse(JSONObject root,double lat,double lon,String title) throws JSONException {
   JSONObject h=root.getJSONObject("hourly");JSONArray times=h.getJSONArray("time"),temp=h.getJSONArray("temperature_2m"),rain=h.getJSONArray("precipitation"),wind=h.getJSONArray("wind_speed_10m"),dir=h.getJSONArray("wind_direction_10m"),sun=h.getJSONArray("sunshine_duration"),isDay=h.getJSONArray("is_day"),codes=h.getJSONArray("weather_code"),gust=h.getJSONArray("wind_gusts_10m");
   Forecast f=new Forecast(); f.lat=lat;f.lon=lon;f.location=title;f.updated=System.currentTimeMillis();
   try{f.timezone=ZoneId.of(root.optString("timezone",""));}catch(Exception ignored){}
   LinkedHashMap<String,Day> map=new LinkedHashMap<>();
   for(int i=0;i<times.length();i++){
    String date=times.getString(i).substring(0,10);Day d=map.get(date);
    if(d==null){d=new Day();d.date=date;map.put(date,d);}
    if(isDay.getInt(i)!=1)continue;
    double t=num(temp,i),w=num(wind,i);int code=codes.getInt(i);
    // Keep warnings for all daylight readings, even outside the full-hour strip.
    d.gust=Math.max(d.gust,num(gust,i));d.snow|=code>=71&&code<=77||code>=85&&code<=86;d.storm|=code>=95;d.ice|=code==56||code==57||code==66||code==67;
    d.count++;
    if(i==0||isDay.getInt(i-1)!=1)continue;
    LocalDateTime from=LocalDateTime.parse(times.getString(i-1)),to=LocalDateTime.parse(times.getString(i));
    RideWindow.Hour hour=RideWindow.between(from,to,true,true,num(rain,i),code,num(wind,i-1),w,num(sun,i));
    if(hour==null)continue;
    double t1=num(temp,i-1),w1=num(wind,i-1);
    d.addHour(new RideWindow.Hour(hour.start,hour.end,hour.precipitation,hour.code,hour.wind,hour.sun,Math.min(t1,t),Math.max(t1,t)),Math.max(w,w1),num(dir,i));


   }
   for(Day d:map.values()){if(d.count==0)throw new JSONException("Geen daglichtgegevens");if(d.hours.isEmpty()){d.min=Double.NaN;d.max=Double.NaN;}d.dir=(int)Math.round((Math.toDegrees(Math.atan2(d.dx,d.dy))+360)%360)%360; f.days.add(d);}
   if(f.days.size()!=7)throw new JSONException("Geen volledige week");
   return f;
 }
}
