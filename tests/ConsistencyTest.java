package nl.fietsweer.app;
import java.time.*;
import java.util.*;

public class ConsistencyTest {
 static int n;
 static void check(boolean b,String m){n++;if(!b)throw new AssertionError(m);}
 static final LocalDateTime T=LocalDateTime.of(2026,12,29,9,0);
 static RideWindow.Hour h(int i,double rain,int wind,double sun){
  return new RideWindow.Hour(T.plusHours(i),T.plusHours(i+1),rain,rain==0?0:61,wind,sun,10,14);
 }
 static Forecast.Day day(List<RideWindow.Hour> hs,LocalDateTime now,boolean tolerance){
  Forecast.Day d=new Forecast.Day();d.date=T.toLocalDate().toString();
  for(RideWindow.Hour hour:hs)d.addHour(hour,18,225);
  d.rideNow=now;d.dryness=DryWeather.evaluate(d.hours,now,tolerance,.1);d.grade=d.dryness.grade;return d;
 }
 public static void main(String[] args){
  List<RideWindow.Hour> hours=new ArrayList<>();
  for(int i=0;i<7;i++)hours.add(h(i,0,4,.5));
  Forecast.Day sunny=day(hours,T,false);
  check(sunny.grade==3&&sunny.dryness.flagged(),"dry sunny and breezy top");
  check(sunny.dryness.longest.hours==7&&sunny.dryness.dryRemaining==7,"all dry hours even if wind 4");
  List<RideWindow.Hour> cloudy=new ArrayList<>();
  for(int i=0;i<7;i++)cloudy.add(h(i,0,5,0));
  Forecast.Day good=day(cloudy,T,false);
  check(good.grade==2&&good.dryness.flagged(),"dry windy cloudy good");
  check(good.dryness.title().startsWith("Droog"),"dry label");
  hours.set(5,h(5,.1,3,1));hours.set(6,h(6,.1,3,1));
  Forecast.Day mixed=day(hours,T,false);
  check(mixed.grade==1&&!mixed.dryness.flagged(),"wet and dry is moderate");
  check(mixed.dryness.longest.hours==5&&mixed.dryness.dryRemaining==5,"actual dry hours only");
  check(mixed.dryness.lightRain==null,"optional tolerance off");
  Forecast.Day drizzle=day(hours,T,true);
  check(drizzle.dryness.lightRain.hours==7&&Math.abs(drizzle.dryness.lightRain.rain-.2)<1e-8,"opt-in longer rainy time");
  check(drizzle.dryness.dryRemaining==5&&drizzle.grade==1,"tolerance never changes dry count or grade");
  check(drizzle.dryness.alternative().contains("Met regen"),"wet alternative clearly labelled");
  check(Math.abs(mixed.rain-.2)<1e-8&&Math.abs(mixed.sun-4.5)<1e-8,"shared hour totals");
  check(mixed.min==10&&mixed.max==14,"shared temperature range");
  Forecast.Day expired=day(cloudy,T.plusHours(8),false);
  check(expired.grade==2&&!expired.dryness.flagged()&&expired.dryness.longest==null,"expired good day no flag");
  Forecast f=new Forecast();f.days.add(expired);f.days.add(mixed);f.days.add(good);f.days.add(sunny);
  check(f.flaggedCount()==2,"multiple simultaneous flags");
  check(f.best()==3,"sun tiebreak after equal dry hours and interval");
  f.days.remove(3);f.days.remove(2);
  check(f.best()==1&&!f.noGood(),"mixed dry chance wins over expired dry day");
  f.days.remove(1);check(f.best()==-1&&f.noGood(),"no dry opportunities");
  Forecast.Day partial=day(cloudy,T.plusHours(2).plusMinutes(1),false);
  check(partial.dryness.dryRemaining==4&&partial.dryness.remaining==4,"past and ongoing hours excluded");
  check(partial.dryness.dry==7&&partial.dryness.flagged(),"whole-day color unchanged");
  List<RideWindow.Hour> split=Arrays.asList(h(0,0,1,0),h(1,.2,1,0),h(2,0,1,0),h(3,0,1,0));
  Forecast.Day splitDay=day(split,T,false);
  check(splitDay.dryness.dryRemaining==3&&splitDay.dryness.longest.hours==2,"total dry count and longest separate");
  check(day(Arrays.asList(h(0,.1,1,1),h(1,.2,1,1)),T,false).grade==0,"wet sunny day not top");
  check(day(Arrays.asList(h(0,0,1,0),h(1,.1,1,0),h(2,.1,1,0),h(3,.1,1,0),h(4,.1,1,0)),T,false).grade==0,"less than quarter dry is poor");
  check(day(Arrays.asList(new RideWindow.Hour(T,T.plusHours(1),0,95,2,1)),T,true).dryness.longest==null,"thunder never dry");
  System.out.println(n+" dry-weather consistency assertions passed.");
 }
}
