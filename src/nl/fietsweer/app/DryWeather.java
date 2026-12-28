package nl.fietsweer.app;

import java.time.LocalDateTime;
import java.util.List;

/** Actual dryness, not a personal weather score. Only complete daylight hours count. */
final class DryWeather {
 static final class Result {
  final int grade,total,dry,remaining,dryRemaining;
  final double remainingSun;
  final RideWindow.Block longest,lightRain;
  Result(int grade,int total,int dry,int remaining,int dryRemaining,double remainingSun,RideWindow.Block longest,RideWindow.Block lightRain){
   this.grade=grade;this.total=total;this.dry=dry;this.remaining=remaining;this.dryRemaining=dryRemaining;
   this.remainingSun=remainingSun;this.longest=longest;this.lightRain=lightRain;
  }
  boolean flagged(){return grade>=2&&dryRemaining>0;}
  String title(){return longest==null?(remaining==0?"Geen daglichtuur over":"Geen droog uur verwacht"):"Droog "+longest.range()+" · "+longest.hours+" u";}
  String count(){return (remaining<total?"Nog ":"")+dryRemaining+" van "+remaining+" u droog";}
  String compact(){return longest==null?(remaining==0?"Geen daglichtuur over":"Geen droog uur"):"Droog "+longest.start.getHour()+"–"+longest.end.getHour()+" u · "+dryRemaining+" u droog";}
  String alternative(){return lightRain==null?"":"Met regen: "+lightRain.range()+" · "+lightRain.hours+" u · max "+String.format(java.util.Locale.forLanguageTag("nl-NL"),"%.1f mm/u",lightRain.maxRain);}
 }
 static Result evaluate(List<RideWindow.Hour> hours,LocalDateTime now,boolean allowDrizzle,double rainLimit){
  int dry=0,remaining=0,dryRemaining=0;double sun=0,remainingSun=0;
  for(RideWindow.Hour h:hours){
   if(h.dry){dry++;sun+=h.sun;}
   if(!h.start.isBefore(now)){remaining++;if(h.dry){dryRemaining++;remainingSun+=h.sun;}}
  }
  int total=hours.size();
  int grade=total==0?1:dry==total?(sun>0?3:2):dry*4<total?0:1;
  RideWindow.Block longest=RideWindow.longest(hours,now,Integer.MAX_VALUE,0);
  RideWindow.Block lightRain=allowDrizzle&&rainLimit>0?RideWindow.longest(hours,now,Integer.MAX_VALUE,rainLimit):null;
  if(lightRain!=null&&(lightRain.strictlyDry||longest!=null&&lightRain.hours<=longest.hours))lightRain=null;
  return new Result(grade,total,dry,remaining,dryRemaining,remainingSun,longest,lightRain);
 }
 static int compare(Result a,Result b){
  int c=Integer.compare(a.dryRemaining,b.dryRemaining);if(c!=0)return c;
  c=Integer.compare(a.longest==null?0:a.longest.hours,b.longest==null?0:b.longest.hours);if(c!=0)return c;
  return Double.compare(a.remainingSun,b.remainingSun);
 }
}
