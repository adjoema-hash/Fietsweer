package nl.fietsweer.app;
import android.app.job.*;
import android.content.*;
public class WeatherJob extends JobService {
 static final int NOW=9111,PERIODIC=9112;
 static void schedule(Context c,boolean periodic){
  JobScheduler js=(JobScheduler)c.getSystemService(Context.JOB_SCHEDULER_SERVICE);
  JobInfo.Builder b=new JobInfo.Builder(periodic?PERIODIC:NOW,new ComponentName(c,WeatherJob.class)).setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY);
  if(periodic)b.setPeriodic(60*60*1000L);else b.setMinimumLatency(0);
  js.schedule(b.build());
 }
 static void stop(Context c){JobScheduler js=(JobScheduler)c.getSystemService(Context.JOB_SCHEDULER_SERVICE);js.cancel(NOW);js.cancel(PERIODIC);}
 @Override public boolean onStartJob(JobParameters p){WeatherEngine.refresh(this,false,()->jobFinished(p,false));return true;}
 @Override public boolean onStopJob(JobParameters p){return false;}
}
