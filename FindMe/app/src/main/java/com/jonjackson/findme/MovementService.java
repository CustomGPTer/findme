// SPDX-License-Identifier: GPL-3.0-only
// FindMe – Copyright (C) 2026 Jonathan Jackson – torusapps.com
// Forks must keep the torusapps.com credit. See NOTICE.
package com.jonjackson.findme;
import android.app.*;import android.content.*;import android.content.pm.ServiceInfo;import android.location.*;import android.os.*;import org.json.JSONObject;
public class MovementService extends Service implements LocationListener {
 /** What monitoring is really doing, for the notification and the Home card. */
 public static final int OFF=0,WAITING=1,CHECKING=2,NO_GPS=3;
 public static volatile boolean running=false;
 public static volatile int state=OFF;
 /** Told on the main thread when a start succeeds (true) or fails (false). */
 static volatile java.util.function.Consumer<Boolean> started;
 private LocationManager lm;private final Handler handler=new Handler(Looper.getMainLooper());private final Core.MovementGate gate=new Core.MovementGate();private String id="";private long lastFix=-1,lastSeen=-1;
 private final Runnable tick=new Runnable(){public void run(){try{
  JSONObject s=Sessions.active(MovementService.this);if(s==null||!id.equals(s.optString("id"))){stopSelf();return;}
  if(state!=NO_GPS&&SystemClock.elapsedRealtime()-lastSeen>60_000){gate.reset();show(WAITING);}
  Sessions.reconcile(MovementService.this);
  handler.postDelayed(this,15_000);
 }catch(Exception e){stopSelf();}}};
 public IBinder onBind(Intent i){return null;}
 private static volatile MovementService live;
 @Override protected void attachBaseContext(Context base){super.attachBaseContext(base);Str.init(base);live=this;}
 /** Puts the notification into the language just chosen. */
 static void reword(){MovementService s=live;if(s!=null&&running){Sessions.channels(s);s.getSystemService(NotificationManager.class).notify(Sessions.MONITOR,s.notification(state));}}
 @Override public void onConfigurationChanged(android.content.res.Configuration c){super.onConfigurationChanged(c);reword();}

 private static String words(int st){return st==NO_GPS?Str.t(R.string.paused_location_is_switched_off):st==WAITING?Str.t(R.string.waiting_for_a_gps_signal):Str.t(R.string.gps_checks_stay_on_this_phone);}
 private Notification notification(int st){
  Notification publicN=new Notification.Builder(this,"monitor").setSmallIcon(R.drawable.ic_pin).setContentTitle(Str.t(R.string.findme_is_active)).setContentText(Str.t(R.string.open_findme_to_manage_reminders)).build();
  return new Notification.Builder(this,"monitor").setSmallIcon(R.drawable.ic_pin).setContentTitle(st==NO_GPS?Str.t(R.string.movement_reminder_is_paused):Str.t(R.string.movement_reminder_is_on)).setContentText(words(st)).setOnlyAlertOnce(true).setOngoing(true).setVisibility(Notification.VISIBILITY_PRIVATE).setPublicVersion(publicN).setContentIntent(Sessions.open(this,"home",24)).addAction(new Notification.Action.Builder(null,Str.t(R.string.stop),Sessions.command(this,Sessions.STOP,id,23)).build()).build();
 }
 private void show(int st){if(st==state)return;state=st;getSystemService(NotificationManager.class).notify(Sessions.MONITOR,notification(st));Runnable r=Sessions.changed;if(r!=null)handler.post(r);}
 private void report(boolean ok){java.util.function.Consumer<Boolean> r=started;if(r!=null)handler.post(()->r.accept(ok));}

 public int onStartCommand(Intent i,int flags,int startId){
  boolean was=running;String before=id,asked="";
  try{
   JSONObject s=null;try{s=Sessions.active(this);}catch(Exception ignored){}
   if(s!=null&&s.optBoolean("movement"))asked=id=s.optString("id");
   Sessions.channels(this);
   // Android ends the app if a foreground service doesn't show its notification, so that comes before any check
   startForeground(Sessions.MONITOR,notification(WAITING),ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION);
   if(asked.isEmpty()){stopSelf();return START_NOT_STICKY;}
   lm=getSystemService(LocationManager.class);
   if(!lm.isProviderEnabled(LocationManager.GPS_PROVIDER))throw new IllegalStateException("GPS off");
   lm.removeUpdates(this);gate.reset();lastFix=-1;lastSeen=SystemClock.elapsedRealtime();
   lm.requestLocationUpdates(LocationManager.GPS_PROVIDER,10_000,0,this);
   running=true;state=WAITING;handler.removeCallbacks(tick);handler.post(tick);
   if(s.optBoolean("starting")){Sessions.settled(this,asked);report(true);}
   return START_NOT_STICKY;
  }catch(Exception e){
   JSONObject back=Sessions.failStart(this,asked);report(false);
   // the reminder it was meant to replace was being watched by this same service: carry on with that one
   if(was&&back!=null&&back.optBoolean("movement")&&back.optString("id").equals(before)){id=before;show(state==WAITING?CHECKING:state);return START_NOT_STICKY;}
   if(back!=null&&back.optBoolean("movement"))Sessions.stop(this);
   stopSelf();return START_NOT_STICKY;
  }
 }
 public void onLocationChanged(Location l){try{
  JSONObject s=Sessions.active(this);if(s==null||!id.equals(s.optString("id"))){stopSelf();return;}
  long now=SystemClock.elapsedRealtime();lastSeen=now;show(CHECKING);
  if(s.optBoolean("due")||now<s.optLong("snooze")){gate.reset();return;}
  if(!Core.fresh(SystemClock.elapsedRealtimeNanos(),l.getElapsedRealtimeNanos())||l.getElapsedRealtimeNanos()<=lastFix||l.isFromMockProvider()){gate.reset();return;}
  lastFix=l.getElapsedRealtimeNanos();float[] distance=new float[1];Location.distanceBetween(s.getDouble("lat"),s.getDouble("lon"),l.getLatitude(),l.getLongitude(),distance);
  if(gate.sample(distance[0],l.hasAccuracy()?l.getAccuracy():Float.POSITIVE_INFINITY,(float)s.optDouble("accuracy",999),s.optInt("distance",250),l.getElapsedRealtimeNanos()/1_000_000L)){gate.reset();Sessions.prompt(this,id);}
 }catch(Exception e){Sessions.stop(this);stopSelf();}}
 public void onProviderDisabled(String provider){gate.reset();if(running)show(NO_GPS);}
 public void onProviderEnabled(String provider){gate.reset();if(running){lastSeen=SystemClock.elapsedRealtime();show(WAITING);}}
 public void onStatusChanged(String p,int status,Bundle extras){}
 public void onDestroy(){live=null;running=false;state=OFF;handler.removeCallbacksAndMessages(null);if(lm!=null)lm.removeUpdates(this);Vault.flush();super.onDestroy();}
}
