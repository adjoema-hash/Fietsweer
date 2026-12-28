package nl.fietsweer.app;
import java.time.*;
import java.util.*;
public class RideWindowTest {
 static int n=0;
 static void check(boolean b,String m){n++;if(!b)throw new AssertionError(m);}
 static final LocalDateTime BASE=LocalDateTime.of(2026,6,6,8,0);
 static RideWindow.Hour hour(int i,boolean dry,int wind,double sun){return new RideWindow.Hour(BASE.plusHours(i),BASE.plusHours(i+1),dry,wind,sun);}
 static RideWindow.Choice choose(int wind,RideWindow.Hour... hours){return RideWindow.choose(Arrays.asList(hours),BASE,wind);}
 public static void main(String[] args){
  check(RideWindow.dry(0,0),"zero rain");check(!RideWindow.dry(.1,0),"rain amount");check(!RideWindow.dry(0,51),"drizzle code");check(!RideWindow.dry(0,73),"snow");check(!RideWindow.dry(0,95),"storm");
  check(RideWindow.between(BASE,BASE.plusHours(1),false,true,0,0,3,3,0)==null,"not full daylight");
  check(RideWindow.between(BASE,BASE.plusHours(2),true,true,0,0,3,3,0)==null,"gap");
  RideWindow.Hour h=RideWindow.between(BASE,BASE.plusHours(1),true,true,0,0,5,20,1800);
  check(h.wind==4&&h.sun==.5&&h.dry,"use end precipitation, both boundary winds");
  check(!RideWindow.between(BASE,BASE.plusHours(1),true,true,.2,61,3,3,0).dry,"rain in preceding hour blocks interval");
  RideWindow.Choice c=choose(3,hour(0,false,2,0),hour(1,false,2,0),hour(2,true,2,.5),hour(3,true,3,.6),hour(4,true,2,.8),hour(5,true,2,0));
  check(c.block.range().equals("10:00–14:00")&&c.block.hours==4,"consecutive dry hours");
  check(c.suitable()&&c.block.wind==3,"fits preferences");
  c=choose(3,hour(0,true,5,0),hour(1,true,2,0),hour(2,true,2,0),hour(3,true,2,0),hour(4,true,5,0));
  check(c.block.range().equals("09:00–12:00")&&c.suitable(),"prefer wind-qualified ride");
  c=choose(3,hour(0,true,5,0),hour(1,true,4,0),hour(2,true,4,0),hour(3,true,4,0),hour(4,true,5,0));
  check(c.block.hours==5&&!c.suitable()&&c.block.wind==5&&c.details().contains("boven windgrens"),"fallback only when no calm hour exists");
  c=choose(3,hour(0,true,2,0),hour(1,true,2,0),hour(2,false,2,0),hour(3,true,2,0));
  check(c.block.hours==2&&c.suitable()&&!c.details().contains("korter"),"no fixed minimum ride length");
  c=choose(3,hour(0,true,1,0),hour(1,true,1,0),hour(2,false,1,0),hour(3,true,3,1),hour(4,true,3,1));
  check(c.block.start.equals(BASE.plusHours(3)),"equal duration: sun wins");
  c=choose(3,hour(0,true,3,.5),hour(1,true,3,.5),hour(2,false,1,0),hour(3,true,2,.5),hour(4,true,2,.5));
  check(c.block.start.equals(BASE.plusHours(3)),"equal sun: calm wins");
  c=choose(3,hour(0,true,2,0),hour(2,true,2,0));
  check(c.block.hours==1&&c.block.start.equals(BASE),"gaps not joined");
  c=RideWindow.choose(Arrays.asList(hour(0,true,2,0),hour(1,true,2,0),hour(2,true,2,0)),BASE.plusMinutes(25),3);
  check(c.block.start.equals(BASE.plusHours(1))&&c.block.hours==2,"exclude already started hour");
  c=RideWindow.choose(Arrays.asList(hour(0,true,2,0)),BASE.plusHours(1),3);
  check(c.block==null&&c.remaining==0,"no daylight left");
  c=choose(3,hour(0,false,2,0),hour(1,false,2,0));
  check(c.block==null&&c.remaining==2,"wet day");
  c=choose(3,hour(0,true,2,0));
  check(c.block.hours==1&&c.suitable(),"one hour ride");
  check(RideWindow.accepts(.1,51,.1),"drizzle within selected threshold");
  check(!RideWindow.accepts(.2,61,.1),"above selected threshold");
  check(RideWindow.accepts(.2,61,.2),"inclusive threshold");
  check(!RideWindow.accepts(0,51,0),"strict mode rejects rain code");
  check(!RideWindow.accepts(.1,56,1),"freezing drizzle excluded");
  check(!RideWindow.accepts(.1,67,1),"freezing rain excluded");
  check(!RideWindow.accepts(.1,73,1),"snow excluded");
  check(!RideWindow.accepts(.1,95,1),"thunderstorms excluded");
  check(!RideWindow.accepts(Double.NaN,0,.1),"invalid rain excluded");
  RideWindow.Hour a=new RideWindow.Hour(BASE,BASE.plusHours(1),.1,51,2,1);
  RideWindow.Hour b=new RideWindow.Hour(BASE.plusHours(1),BASE.plusHours(2),.1,61,2,1);
  c=RideWindow.choose(Arrays.asList(a,b),BASE,3,.1);
  check(c.block.hours==2&&Math.abs(c.block.rain-.2)<1e-8,"hourly limit and cumulative rain");
  check(c.title().startsWith("Beste fietstijd: ")&&c.details().contains("0,2 mm"),"don't label light rain as dry");
  check(RideWindow.choose(Arrays.asList(a,b),BASE,3,0).block==null,"strict mode recalculates existing hours");
  c=RideWindow.choose(Arrays.asList(hour(0,true,2,0),hour(1,true,2,0)),BASE,3,.1);
  check(c.title().startsWith("Beste fietstijd")&&c.details().contains("droog"),"consistent title, clearly dry details");
  c=RideWindow.choose(Arrays.asList(new RideWindow.Hour(BASE,BASE.plusHours(1),.1,51,2,1),hour(1,false,2,0),hour(2,true,2,0)),BASE,3,.1);
  check(c.block.start.equals(BASE.plusHours(2)),"prefer drier equal-length interval");
  c=choose(3,hour(0,true,5,0),hour(1,true,2,0),hour(2,true,5,0),hour(3,true,5,0));
  check(c.block.hours==1&&c.suitable()&&c.block.start.equals(BASE.plusHours(1)),"prefer even one matching hour above longer windy period");
  System.out.println(n+" ride-window assertions passed.");
 }
}
