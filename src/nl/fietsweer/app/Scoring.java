package nl.fietsweer.app;
public final class Scoring {
 public static int beaufort(double kmh) {
   int[] limits={2,6,12,20,29,39,50,62,75,89,103,118};
   int rounded=(int)Math.round(kmh); int b=0;
   while(b<limits.length && rounded>=limits[b]) b++;
   return b;
 }
 public static int grade(double precipitation,int wind,double sun,double heavyRain,double minSun,int maxWind) {
   if(precipitation>heavyRain || wind>5) return 0;
   if(precipitation>=0.1 || wind>Math.max(0,Math.min(5,maxWind))) return 1;
   return sun>=minSun?3:2;
 }
 public static int compare(int g1,double rain1,int wind1,double sun1,int g2,double rain2,int wind2,double sun2) {
   if(g1!=g2) return Integer.compare(g1,g2);
   // Once both days satisfy the rider’s top-day thresholds, prioritise sunshine.
   if(g1==3){int sunny=Double.compare(sun1,sun2);if(sunny!=0)return sunny;int calmer=Integer.compare(wind2,wind1);if(calmer!=0)return calmer;return Double.compare(rain2,rain1);}
   int c=Double.compare(rain2,rain1); if(c!=0) return c;
   c=Integer.compare(wind2,wind1); if(c!=0) return c;
   return Double.compare(sun1,sun2);
 }
}
