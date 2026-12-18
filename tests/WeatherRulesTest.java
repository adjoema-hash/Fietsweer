package nl.fietsweer.app;
import java.time.*;
import java.util.*;

public class WeatherRulesTest {
 static int n=0;
 static void check(boolean b,String m){n++;if(!b)throw new AssertionError(m);}
 static final LocalDateTime BASE=LocalDateTime.of(2026,6,6,8,0);
 static RideWindow.Hour h(int i,double rain,int wind,double sun,int code,double low,double high){
  return new RideWindow.Hour(BASE.plusHours(i),BASE.plusHours(i+1),rain,code,wind,sun,low,high);
 }
 static RideWindow.Hour h(int i,double rain,int wind,double sun){
  return h(i,rain,wind,sun,rain>0?61:0,12,16);
 }
 static WeatherRules.DayScore score(WeatherRules r,RideWindow.Hour... hrs){return r.evaluate(Arrays.asList(hrs));}
 public static void main(String[] args){
  WeatherRules r=new WeatherRules();
  check(r.hour(h(0,.1,3,1))==2,"inclusive good limits");
  check(r.hour(h(0,.2,3,1))==1,"rain moderate");
  check(r.hour(h(0,.5,3,1))==1,"rain moderate upper");
  check(r.hour(h(0,.6,3,1))==0,"rain bad boundary");
  check(r.hour(h(0,0,4,0))==1,"wind moderate");
  check(r.hour(h(0,0,6,0))==0,"wind bad");
  check(r.hour(h(0,.6,4,0))==0,"worst enabled factor");
  r.windGood=5;r.windBad=7;
  check(r.hour(h(0,0,5,0))==2,"personal wind good");
  check(r.hour(h(0,0,6,0))==1,"personal wind moderate");
  check(r.hour(h(0,0,7,0))==0,"personal wind bad");
  r.wind=false;check(r.hour(h(0,0,7,0))==2,"disabled wind");
  r.rain=false;check(r.hour(h(0,4,7,0))==2,"disabled rain");
  r.sun=false;check(score(r,h(0,4,7,1),h(1,4,7,1)).grade==2,"sun disabled: no special top");
  check(r.hour(h(0,0,8,0))==0,"very strong wind exclusion");
  for(int code:new int[]{56,57,66,67,71,77,85,86,95,96,99})check(r.hour(h(0,0,2,0,code,12,16))==0,"excluded weather "+code);
  r.temp=true;check(r.hour(h(0,0,2,0,0,10,25))==2,"temp good inclusive");
  check(r.hour(h(0,0,2,0,0,9,25))==1,"temp cold moderate");
  check(r.hour(h(0,0,2,0,0,10,26))==1,"temp warm moderate");
  check(r.hour(h(0,0,2,0,0,-1,25))==0,"too cold");
  check(r.hour(h(0,0,2,0,0,10,33))==0,"too hot");
  r.temp=false;check(r.hour(h(0,0,2,0,0,-10,45))==2,"temp optional");
  r=new WeatherRules();
  WeatherRules.DayScore a=score(r,h(0,.7,2,0),h(1,0,2,1),h(2,0,2,1));
  check(a.grade==3&&a.good==2&&a.bad==1,"mixed day mostly good and sunny");
  check(score(r,h(0,0,2,1),h(1,.7,2,0)).grade==1,"tie moderate");
  check(score(r,h(0,.7,2,0),h(1,.7,2,0),h(2,0,2,1)).grade==0,"majority poor");
  check(score(r,h(0,0,2,1),h(1,0,2,.5),h(2,.7,2,1)).grade==2,"only sunshine in good hours counts");
  check(score(r).grade==1,"no complete daylight hours: no top");
  RideWindow.Choice w=RideWindow.choose(Arrays.asList(h(0,0,2,0),h(1,.2,2,0),h(2,0,3,1)),BASE,r);
  check(w.block.hours==1&&w.block.start.equals(BASE.plusHours(2)),"one hour matching, sunshine tie break");
  w=RideWindow.choose(Arrays.asList(h(0,.1,2,1),h(1,.1,2,1)),BASE,r);
  check(w.block.hours==2&&w.title().startsWith("Beste fietstijd: "),"same rain cutoff for good hours and ride");
  w=RideWindow.choose(Arrays.asList(h(0,0,2,1),h(1,0,2,1)),BASE.plusMinutes(5),r);
  check(w.block.hours==1&&w.block.start.equals(BASE.plusHours(1)),"past hour excluded");
  r.rain=false;r.wind=false;r.sun=false;
  w=RideWindow.choose(Arrays.asList(h(0,.7,5,0),h(1,0,1,1)),BASE,r);
  check(w.block.hours==2,"disabled factors don't restrict windows");
  check(r.compare(score(r,h(0,1,5,0)),score(r,h(0,0,1,1)),1,0,5,1)==0,"disabled factors don't break ties");
  r.sun=true;check(r.compare(score(r,h(0,0,3,1),h(1,0,3,1),h(2,0,3,1)),score(r,h(0,0,1,1),h(1,0,1,1),h(2,0,1,0)),0,0,3,1)>0,"sunny top beats calmer top");
  check(WeatherRules.NO_GOOD.contains("Watopia"),"humor");
  System.out.println(n+" personal weather assertions passed.");
 }
}
