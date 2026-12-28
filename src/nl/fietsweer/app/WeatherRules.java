package nl.fietsweer.app;

import java.util.List;

/** Shared, independently switchable hourly criteria for all views. */
final class WeatherRules {
 boolean allowDrizzle=false;
 boolean wind=true,rain=true,sun=true,temp=false;
 int windGood=3,windBad=6,rainGood=1,rainBad=6,sunHalf=4;
 int tempLow=10,tempHigh=25,tempBadLow=0,tempBadHigh=32;
 static final int MAX_RAIN=200;
 static final String NO_GOOD="De komende week zijn er geen droge fietsuren meer. Gelukkig is het in Watopia altijd fietsweer.";
 static final class DayScore {
  final int grade,good,bad,total;
  final double goodSun;
  DayScore(int grade,int good,int bad,int total,double goodSun){this.grade=grade;this.good=good;this.bad=bad;this.total=total;this.goodSun=goodSun;}
  double share(){return total==0?0:(double)good/total;}
 }
 static boolean hazardous(int code){return code==56||code==57||code==66||code==67||code>=71&&code<=77||code==85||code==86||code>=95;}
 int hour(RideWindow.Hour h){
  if(hazardous(h.code)||h.wind>=8||!Double.isFinite(h.precipitation)||h.precipitation<0)return 0;
  int severity=2;
  if(wind)severity=Math.min(severity,h.wind>=windBad?0:h.wind<=windGood?2:1);
  if(rain)severity=Math.min(severity,h.precipitation+1e-8>=rainBad/10.0?0:h.acceptable(rainGood/10.0)?2:1);
  if(temp){
   if(!Double.isFinite(h.minTemp)||!Double.isFinite(h.maxTemp))return 0;
   severity=Math.min(severity,h.minTemp<tempBadLow||h.maxTemp>tempBadHigh?0:h.minTemp>=tempLow&&h.maxTemp<=tempHigh?2:1);
  }
  return severity;
 }
 // The same limits that determine a good hour also explain why it fails.
 String failure(RideWindow.Hour h){
  if(hazardous(h.code))return "ijzel, sneeuw of onweer";
  if(h.wind>=8)return "zeer harde wind";
  if(!Double.isFinite(h.precipitation)||h.precipitation<0)return "ontbrekende neerslaggegevens";
  java.util.ArrayList<String> reasons=new java.util.ArrayList<>();
  if(wind&&h.wind>windGood)reasons.add("wind boven jouw grens");
  if(rain&&!h.acceptable(rainGood/10.0))reasons.add("neerslag boven jouw grens");
  if(temp&&(!Double.isFinite(h.minTemp)||!Double.isFinite(h.maxTemp)||h.minTemp<tempLow||h.maxTemp>tempHigh))reasons.add("temperatuur buiten jouw bereik");
  return String.join(" en ",reasons);
 }
 String noMatchReason(List<RideWindow.Hour> hours,java.time.LocalDateTime now){
  java.util.LinkedHashSet<String> reasons=new java.util.LinkedHashSet<>();
  for(RideWindow.Hour h:hours)if(!h.start.isBefore(now)&&hour(h)!=2)reasons.add(failure(h));
  if(reasons.isEmpty())return "";
  return String.join(" · ",reasons);
 }
 boolean rainFits(RideWindow.Hour h){return !hazardous(h.code)&&(!rain||h.acceptable(rainGood/10.0));}
 DayScore evaluate(List<RideWindow.Hour> hours){
  int good=0,bad=0;double sunshine=0;
  for(RideWindow.Hour h:hours){int grade=hour(h);if(grade==2){good++;sunshine+=h.sun;}else if(grade==0)bad++;}
  int total=hours.size();
  // Strict majority: mixed days, including ties, are moderate.
  int grade=total==0?1:good*2>total?(sun&&sunshine+1e-8>=sunHalf/2.0?3:2):bad*2>total?0:1;
  return new DayScore(grade,good,bad,total,sunshine);
 }
 int compare(DayScore a,DayScore b,double rainA,double rainB,int windA,int windB){
  int c=Integer.compare(a.grade,b.grade);if(c!=0)return c;
  if(sun&&a.grade==3){c=Double.compare(a.goodSun,b.goodSun);if(c!=0)return c;}
  c=Double.compare(a.share(),b.share());if(c!=0)return c;
  if(rain){c=Double.compare(rainB,rainA);if(c!=0)return c;}
  if(wind){c=Integer.compare(windB,windA);if(c!=0)return c;}
  if(sun)return Double.compare(a.goodSun,b.goodSun);
  return 0;
 }
}
