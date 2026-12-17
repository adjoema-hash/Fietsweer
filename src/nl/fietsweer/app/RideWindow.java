package nl.fietsweer.app;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

/** Whole-hour, daylight-only dry intervals; independent of Android. */
public final class RideWindow {
 static final DateTimeFormatter CLOCK=DateTimeFormatter.ofPattern("HH:mm",Locale.ROOT);
 static final class Hour {
  final LocalDateTime start,end;
  final boolean dry;
  final int wind;
  final double sun;
  Hour(LocalDateTime start,LocalDateTime end,boolean dry,int wind,double sun){
   this.start=start;this.end=end;this.dry=dry;this.wind=wind;this.sun=sun;
  }
 }
 static final class Block {
  final LocalDateTime start,end;
  final int hours,wind;
  final double sun;
  Block(LocalDateTime start,LocalDateTime end,int hours,int wind,double sun){
   this.start=start;this.end=end;this.hours=hours;this.wind=wind;this.sun=sun;
  }
  String range(){return start.format(CLOCK)+"–"+end.format(CLOCK);}
  boolean contains(Hour h){return !h.start.isBefore(start)&&!h.end.isAfter(end);}
 }
 static final class Choice {
  final Block block;
  final int remaining,minHours,maxWind;
  Choice(Block block,int remaining,int minHours,int maxWind){this.block=block;this.remaining=remaining;this.minHours=minHours;this.maxWind=maxWind;}
  boolean suitable(){return block!=null&&block.hours>=minHours&&block.wind<=maxWind;}
  String title(){
   if(block==null)return remaining==0?"Geen daglichtuur over":"Geen droog uur verwacht";
   return "Droog "+block.range()+" · "+block.hours+" u";
  }
  String details(){
   if(block==null)return "";
   String s=block.wind+" Bft · "+String.format(Locale.forLanguageTag("nl-NL"),"%.1f u zon",block.sun);
   if(block.hours<minHours)s+=" · korter dan "+minHours+" u";
   if(block.wind>maxWind)s+=" · boven windgrens";
   return s;
  }
  String compact(){
   if(block==null)return remaining==0?"Geen daglichtuur over":"Geen droog uur";
   return "Droog "+block.start.getHour()+"–"+block.end.getHour()+" u · "+block.wind+" Bft"+(block.hours<minHours?" · kort":"");
  }
 }
 static boolean dry(double precipitation,int code){
  // Open-Meteo's precipitation/code represent the preceding hour.
  // Exclude drizzle, rain, freezing rain, snowfall, showers and thunderstorms.
  return precipitation==0.0 && !(code>=51&&code<=67||code>=71&&code<=77||code>=80&&code<=86||code>=95);
 }
 static Hour between(LocalDateTime from,LocalDateTime to,boolean lightFrom,boolean lightTo,
                     double precipitation,int code,double windFrom,double windTo,double sunshineSeconds){
  // Both hour boundaries must have daylight. Missing/non-consecutive data cannot become a dry interval.
  if(!lightFrom||!lightTo||!from.toLocalDate().equals(to.toLocalDate())||!from.plusHours(1).equals(to))return null;
  return new Hour(from,to,dry(precipitation,code),Scoring.beaufort(Math.max(windFrom,windTo)),Math.max(0,Math.min(1,sunshineSeconds/3600.0)));
 }
 static boolean better(Block candidate,Block current){
  if(current==null)return true;
  if(candidate.hours!=current.hours)return candidate.hours>current.hours;
  int sun=Double.compare(candidate.sun,current.sun);
  if(sun!=0)return sun>0;
  if(candidate.wind!=current.wind)return candidate.wind<current.wind;
  return candidate.start.isBefore(current.start);
 }
 static Block longest(List<Hour> hours,LocalDateTime now,int windLimit){
  Block best=null,run=null;
  for(Hour h:hours){
   if(h.start.isBefore(now)||!h.dry||h.wind>windLimit){run=null;continue;}
   if(run==null||!run.end.equals(h.start))run=new Block(h.start,h.end,1,h.wind,h.sun);
   else run=new Block(run.start,h.end,run.hours+1,Math.max(run.wind,h.wind),run.sun+h.sun);
   if(better(run,best))best=run;
  }
  return best;
 }
 static Choice choose(List<Hour> hours,LocalDateTime now,int minHours,int maxWind){
  int remaining=0;for(Hour h:hours)if(!h.start.isBefore(now))remaining++;
  Block calm=longest(hours,now,maxWind);
  // First find a full ride meeting both of the user's requirements. If none,
  // still report the longest dry interval rather than hiding a useful window.
  Block selected=calm!=null&&calm.hours>=minHours?calm:longest(hours,now,Integer.MAX_VALUE);
  return new Choice(selected,remaining,minHours,maxWind);
 }
}
