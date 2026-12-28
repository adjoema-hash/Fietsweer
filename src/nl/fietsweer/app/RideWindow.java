package nl.fietsweer.app;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

/** Whole-hour daylight riding intervals with personalised precipitation tolerance. */
public final class RideWindow {
 static final DateTimeFormatter CLOCK=DateTimeFormatter.ofPattern("HH:mm",Locale.ROOT);
 static final class Hour {
  final LocalDateTime start,end;
  final boolean dry;
  final double precipitation;
  final int code;
  final int wind;
  final double sun,minTemp,maxTemp;
  Hour(LocalDateTime start,LocalDateTime end,boolean dry,int wind,double sun){
   this(start,end,dry?0:2,dry?0:61,wind,sun);
  }
  Hour(LocalDateTime start,LocalDateTime end,double precipitation,int code,int wind,double sun){
   this(start,end,precipitation,code,wind,sun,Double.NaN,Double.NaN);
  }
  Hour(LocalDateTime start,LocalDateTime end,double precipitation,int code,int wind,double sun,double minTemp,double maxTemp){
   this.minTemp=minTemp;this.maxTemp=maxTemp;this.start=start;this.end=end;this.precipitation=precipitation;this.code=code;this.dry=dry(precipitation,code);this.wind=wind;this.sun=sun;
  }
  boolean acceptable(double limit){return accepts(precipitation,code,limit);
  }
 }
 static final class Block {
  final LocalDateTime start,end;
  final int hours,wind;
  final double sun,rain,maxRain;
  final boolean strictlyDry;
  Block(LocalDateTime start,LocalDateTime end,int hours,int wind,double sun,double rain,double maxRain,boolean strictlyDry){
   this.start=start;this.end=end;this.hours=hours;this.wind=wind;this.sun=sun;this.rain=rain;this.maxRain=maxRain;this.strictlyDry=strictlyDry;
  }
  String range(){return start.format(CLOCK)+"–"+end.format(CLOCK);}
  boolean contains(Hour h){return !h.start.isBefore(start)&&!h.end.isAfter(end);}
 }
 static final class Choice {
  final Block block;
  final int remaining,maxWind;
  final double rainLimit;
  final WeatherRules rules; final boolean personalSuitable;
  Choice(Block block,int remaining,int maxWind,double rainLimit){this(block,remaining,maxWind,rainLimit,null,block!=null&&block.wind<=maxWind);}
  Choice(Block block,int remaining,int maxWind,double rainLimit,WeatherRules rules,boolean personalSuitable){this.block=block;this.remaining=remaining;this.maxWind=maxWind;this.rainLimit=rainLimit;this.rules=rules;this.personalSuitable=personalSuitable;}
  boolean suitable(){return personalSuitable;}
  String title(){
   if(block==null)return remaining==0?"Geen daglichtuur over":rules!=null?"Geen passend fietsuur verwacht":rainLimit==0?"Geen droog uur verwacht":"Geen passend fietsuur verwacht";
   return "Beste fietstijd: "+block.range()+" · "+block.hours+" u";
  }
  String details(){
   if(block==null)return "";
   String s=block.wind+" Bft · "+String.format(Locale.forLanguageTag("nl-NL"),"%.1f u zon",block.sun);
   if(block.strictlyDry)s+=" · droog";
   else s+=" · "+String.format(Locale.forLanguageTag("nl-NL"),"%.1f mm totaal · max %.1f mm/u",block.rain,block.maxRain);
   if(rules!=null&&!personalSuitable)s+=" · buiten jouw voorkeur";
   else if(block.wind>maxWind)s+=" · boven windgrens";
   return s;
  }
  static int timelineState(Hour h,LocalDateTime now,WeatherRules r){return h.start.isBefore(now)?-1:r.hour(h)==2?1:0;}
  String compact(){
   if(block==null)return remaining==0?"Geen daglichtuur over":rules!=null?"Geen passend fietsuur":rainLimit==0?"Geen droog uur":"Geen passend fietsuur";
   return "Beste tijd "+block.start.getHour()+"–"+block.end.getHour()+" u · "+block.wind+" Bft"+(!suitable()?" !":"");
  }
 }
 static boolean dry(double precipitation,int code){
  // Open-Meteo's precipitation/code represent the preceding hour.
  // Exclude drizzle, rain, freezing rain, snowfall, showers and thunderstorms.
  return precipitation==0.0 && !(code>=51&&code<=67||code>=71&&code<=77||code>=80&&code<=86||code>=95);
 }
 static boolean accepts(double precipitation,int code,double maxRain){
  // Freezing precipitation, snow and thunderstorms are always excluded.
  if(!Double.isFinite(precipitation)||precipitation<0||!Double.isFinite(maxRain)||maxRain<0)return false;
  if(WeatherRules.hazardous(code))return false;
  if(maxRain==0)return dry(precipitation,code);
  return precipitation<=maxRain+1e-8;
 }
 static Hour between(LocalDateTime from,LocalDateTime to,boolean lightFrom,boolean lightTo,
                     double precipitation,int code,double windFrom,double windTo,double sunshineSeconds){
  // Both hour boundaries must have daylight. Missing/non-consecutive data cannot become a dry interval.
  if(!lightFrom||!lightTo||!from.toLocalDate().equals(to.toLocalDate())||!from.plusHours(1).equals(to))return null;
  return new Hour(from,to,precipitation,code,Scoring.beaufort(Math.max(windFrom,windTo)),Math.max(0,Math.min(1,sunshineSeconds/3600.0)));
 }
 static boolean better(Block candidate,Block current){
  if(current==null)return true;
  if(candidate.hours!=current.hours)return candidate.hours>current.hours;
  int rain=Double.compare(candidate.rain,current.rain);
  if(rain!=0)return rain<0;
  if(candidate.strictlyDry!=current.strictlyDry)return candidate.strictlyDry;
  int sun=Double.compare(candidate.sun,current.sun);
  if(sun!=0)return sun>0;
  if(candidate.wind!=current.wind)return candidate.wind<current.wind;
  return candidate.start.isBefore(current.start);
 }
 static Block longest(List<Hour> hours,LocalDateTime now,int windLimit,double rainLimit){
  Block best=null,run=null;
  for(Hour h:hours){
   if(h.start.isBefore(now)||!h.acceptable(rainLimit)||h.wind>windLimit){run=null;continue;}
   if(run==null||!run.end.equals(h.start))run=new Block(h.start,h.end,1,h.wind,h.sun,h.precipitation,h.precipitation,h.dry);
   else run=new Block(run.start,h.end,run.hours+1,Math.max(run.wind,h.wind),run.sun+h.sun,run.rain+h.precipitation,Math.max(run.maxRain,h.precipitation),run.strictlyDry&&h.dry);
   if(better(run,best))best=run;
  }
  return best;
 }
 static Choice choose(List<Hour> hours,LocalDateTime now,int maxWind){return choose(hours,now,maxWind,0);}
 static Choice choose(List<Hour> hours,LocalDateTime now,int maxWind,double rainLimit){
  int remaining=0;for(Hour h:hours)if(!h.start.isBefore(now))remaining++;
  Block calm=longest(hours,now,maxWind,rainLimit);
  // Find the longest interval meeting both weather preferences. If none,
  // still report the longest rain-tolerance-qualified interval.
  Block selected=calm!=null?calm:longest(hours,now,Integer.MAX_VALUE,rainLimit);
  return new Choice(selected,remaining,maxWind,rainLimit);
 }
 static boolean personalBetter(Block a,Block b,WeatherRules r){
  if(b==null)return true;
  if(a.hours!=b.hours)return a.hours>b.hours;
  if(r.sun){int sun=Double.compare(a.sun,b.sun);if(sun!=0)return sun>0;}
  if(r.rain){int rain=Double.compare(a.rain,b.rain);if(rain!=0)return rain<0;if(a.strictlyDry!=b.strictlyDry)return a.strictlyDry;}
  if(r.wind&&a.wind!=b.wind)return a.wind<b.wind;
  return a.start.isBefore(b.start);
 }
 static Choice choose(List<Hour> hours,LocalDateTime now,WeatherRules r){
  int remaining=0;Block best=null,run=null;
  for(Hour h:hours){
   if(h.start.isBefore(now))continue;
   remaining++;
   if(r.hour(h)!=2){run=null;continue;}
   if(run==null||!run.end.equals(h.start))run=new Block(h.start,h.end,1,h.wind,h.sun,h.precipitation,h.precipitation,h.dry);
   else run=new Block(run.start,h.end,run.hours+1,Math.max(run.wind,h.wind),run.sun+h.sun,run.rain+h.precipitation,Math.max(run.maxRain,h.precipitation),run.strictlyDry&&h.dry);
   if(personalBetter(run,best,r))best=run;
  }
  // With the shared hourly rules, only genuinely matching periods are labelled as a bicycle window.
  return new Choice(best,remaining,r.wind?r.windGood:Integer.MAX_VALUE,r.rain?r.rainGood/10.0:Double.POSITIVE_INFINITY,r,best!=null);
 }

}
