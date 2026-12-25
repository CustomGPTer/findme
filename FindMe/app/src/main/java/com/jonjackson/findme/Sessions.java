// SPDX-License-Identifier: GPL-3.0-only
// FindMe – Copyright (C) 2026 Jonathan Jackson – torusapps.com
// Forks must keep the torusapps.com credit. See NOTICE.
package com.jonjackson.findme;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.os.*;
import org.json.JSONObject;

public final class Sessions {
 public static final String CHECK="com.jonjackson.findme.CHECK",EXPIRE="com.jonjackson.findme.EXPIRE",STOP="com.jonjackson.findme.STOP",STILL="com.jonjackson.findme.STILL";
 public static final int PROMPT=102,MONITOR=101;
 private static PendingIntent alarm(Context c,String action,String id) {Intent i=new Intent(c,ReminderReceiver.class).setAction(action).putExtra("session",id);return PendingIntent.getBroadcast(c,action.equals(EXPIRE)?12:11,i,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);}
 public static PendingIntent open(Context c,String action,int code) {return PendingIntent.getActivity(c,code,new Intent(c,MainActivity.class).setAction(action).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);}
 public static PendingIntent command(Context c,String action,String id,int code) {return PendingIntent.getBroadcast(c,code,new Intent(c,ReminderReceiver.class).setAction(action).putExtra("session",id),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);}
 public static void channels(Context c){NotificationManager n=c.getSystemService(NotificationManager.class);NotificationChannel a=new NotificationChannel("reminders",Str.t(R.string.location_check_reminders),NotificationManager.IMPORTANCE_DEFAULT);a.setDescription(Str.t(R.string.asks_whether_your_shared_location_has));a.enableVibration(true);a.setLockscreenVisibility(Notification.VISIBILITY_PRIVATE);n.createNotificationChannel(a);NotificationChannel b=new NotificationChannel("monitor",Str.t(R.string.movement_monitoring),NotificationManager.IMPORTANCE_LOW);b.setLockscreenVisibility(Notification.VISIBILITY_PRIVATE);n.createNotificationChannel(b);}
 public static boolean notifications(Context c){return (Build.VERSION.SDK_INT<33||c.checkSelfPermission("android.permission.POST_NOTIFICATIONS")==PackageManager.PERMISSION_GRANTED)&&c.getSystemService(NotificationManager.class).areNotificationsEnabled()&&c.getSystemService(NotificationManager.class).getNotificationChannel("reminders").getImportance()!=NotificationManager.IMPORTANCE_NONE;}
 private static final long HOUR=3600_000L;
 /** Told on the main thread whenever a session starts, changes or ends. */
 static volatile Runnable changed;
 private static void tell(){Runnable r=changed;if(r!=null)new Handler(Looper.getMainLooper()).post(r);}

 /** True once a prepared or half-written location is over an hour old, by either clock. */
 public static boolean expired(JSONObject p){long now=SystemClock.elapsedRealtimeNanos(),fix=p.optLong("fixNanos");return fix<=0||now<fix||now-fix>HOUR*1_000_000L||System.currentTimeMillis()-p.optLong("time")>HOUR;}
 public static JSONObject prepared(Context c){JSONObject p=Vault.object(c,"pending");if(p!=null&&expired(p)){Vault.put(c,"pending",null);return null;}return p;}
 private static boolean over(JSONObject s){long now=SystemClock.elapsedRealtime();return now>=s.optLong("end")||now<s.optLong("start");}
 public static JSONObject active(Context c){JSONObject s=Vault.object(c,"session");if(s!=null&&over(s)){stop(c);return null;}return s;}
 private static boolean same(JSONObject s,String id){return s!=null&&!s.optString("id").isEmpty()&&s.optString("id").equals(id);}

 /**
  * Starts a reminder from the prepared location [draft]. The prepared location and any reminder already running are
  * kept until the new one has really been scheduled (or, for movement, until its service is up): if that fails,
  * both are put back and this throws, or [failStart] is called by the service.
  */
 public static void start(Context c,JSONObject draft,int minutes,int duration,int distance,boolean movement) throws Exception {
  long now=SystemClock.elapsedRealtime();JSONObject old=active(c);
  JSONObject s=new JSONObject(draft.toString());s.put("id",java.util.UUID.randomUUID().toString());s.put("start",now);s.put("end",now+duration*60_000L);s.put("interval",minutes*60_000L);s.put("distance",distance);s.put("movement",movement);s.put("due",false);s.put("told",false);s.put("snooze",now);s.put("starting",movement);
  Vault.edit(c,o->{o.put("mode",movement?1:0);o.put("interval",minutes);o.put("duration",duration);o.put("distance",distance);o.put("session",s);if(old==null)o.remove("previous");else o.put("previous",old);});
  try{
   cancelAlarms(c);
   expireAt(c,s);
   if(movement)c.startForegroundService(new Intent(c,MovementService.class).setAction("start"));
   else{schedule(c,s,now+minutes*60_000L);if(old!=null&&old.optBoolean("movement"))c.stopService(new Intent(c,MovementService.class));settled(c,s.getString("id"));}
  }catch(Exception e){failStart(c,s.getString("id"));throw e;}
  tell();
 }
 /** The new session is up: the prepared location and the one it replaced can go. */
 static void settled(Context c,String id){
  if(!same(Vault.object(c,"session"),id))return;
  Vault.edit(c,o->{o.getJSONObject("session").put("starting",false);o.remove("previous");o.remove("pending");});
  c.getSystemService(NotificationManager.class).cancel(PROMPT);tell();
 }
 /** The new session couldn't start: put back whatever was there before. Returns the restored session, if any. */
 static JSONObject failStart(Context c,String id){
  JSONObject back=null;
  try{
   if(!same(Vault.object(c,"session"),id))return active(c);
   JSONObject old=Vault.object(c,"previous");back=old!=null&&!over(old)?old:null;final JSONObject keep=back;
   cancelAlarms(c);
   Vault.edit(c,o->{o.remove("previous");if(keep==null)o.remove("session");else o.put("session",keep);});
   if(back!=null){expireAt(c,back);if(!back.optBoolean("movement")&&!back.optBoolean("due"))schedule(c,back,Math.max(SystemClock.elapsedRealtime()+1000,Math.max(back.optLong("snooze"),back.optLong("start")+back.optLong("interval"))));}
  }catch(Exception ignored){}
  tell();return back;
 }
 private static void expireAt(Context c,JSONObject s){c.getSystemService(AlarmManager.class).setAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP,s.optLong("end"),alarm(c,EXPIRE,s.optString("id")));}
 public static void schedule(Context c,JSONObject s,long at){if(at>=s.optLong("end"))return;c.getSystemService(AlarmManager.class).setAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP,at,alarm(c,CHECK,s.optString("id")));}

 /** Marks the check as due and shows the notification. If Android won't show it, "told" stays false and it is tried again later. */
 public static void prompt(Context c,String id){
  JSONObject s=active(c);if(!same(s,id)||(s.optBoolean("due")&&s.optBoolean("told")))return;
  boolean told=false;try{told=notify(c,s);}catch(Exception ignored){}
  final boolean shown=told;
  Vault.edit(c,o->{JSONObject x=o.optJSONObject("session");if(same(x,id))x.put("due",true).put("told",shown);});
  if(!shown&&!s.optBoolean("movement"))schedule(c,s,SystemClock.elapsedRealtime()+s.optLong("interval"));
  tell();
 }
 /** Shows a check that came due while notifications were blocked, once they are allowed again. */
 public static void reconcile(Context c){JSONObject s=active(c);if(s!=null&&s.optBoolean("due")&&!s.optBoolean("told")&&notifications(c))prompt(c,s.optString("id"));}
 private static boolean notify(Context c,JSONObject s){
  channels(c);if(!notifications(c))return false;
  String who=s.optString("recipient").trim();String detail=who.isEmpty()?Str.t(R.string.share_an_updated_location_if_youve):Str.f(R.string.share_an_update_with_if_youve, who);Notification publicN=new Notification.Builder(c,"reminders").setSmallIcon(R.drawable.ic_pin).setContentTitle(Str.t(R.string.findme_reminder)).setContentText(Str.t(R.string.open_findme_to_review)).build();Notification n=new Notification.Builder(c,"reminders").setSmallIcon(R.drawable.ic_pin).setContentTitle(Str.t(R.string.have_you_changed_location)).setContentText(detail).setStyle(new Notification.BigTextStyle().bigText(detail)).setContentIntent(open(c,"reminder",20)).setAutoCancel(true).setVisibility(Notification.VISIBILITY_PRIVATE).setPublicVersion(publicN).addAction(new Notification.Action.Builder(null,Str.t(R.string.share_update),open(c,"update",21)).build()).addAction(new Notification.Action.Builder(null,Str.t(R.string.still_here),command(c,STILL,s.optString("id"),22)).build()).addAction(new Notification.Action.Builder(null,Str.t(R.string.stop),command(c,STOP,s.optString("id"),23)).build()).build();c.getSystemService(NotificationManager.class).notify(PROMPT,n);return true;
 }
 /** Answers a due check. Works only for the session running now, so an old button can't bring back one that has ended. */
 public static boolean still(Context c,String id){
  JSONObject s=active(c);if(!same(s,id)||!s.optBoolean("due"))return false;
  long until=SystemClock.elapsedRealtime()+s.optLong("interval");
  Vault.edit(c,o->{JSONObject x=o.optJSONObject("session");if(same(x,id))x.put("due",false).put("told",false).put("snooze",until);});
  c.getSystemService(NotificationManager.class).cancel(PROMPT);if(!s.optBoolean("movement"))schedule(c,s,until);
  tell();return true;
 }
 private static void cancelAlarms(Context c){AlarmManager a=c.getSystemService(AlarmManager.class);a.cancel(alarm(c,CHECK,""));a.cancel(alarm(c,EXPIRE,""));}
 /** Ends the session. Alarms, the service and notifications are cleared even if private storage can't be reached. */
 public static boolean stop(Context c){
  boolean ok=true;
  try{cancelAlarms(c);}catch(Exception e){ok=false;}
  try{c.stopService(new Intent(c,MovementService.class));}catch(Exception e){ok=false;}
  try{NotificationManager n=c.getSystemService(NotificationManager.class);n.cancel(PROMPT);n.cancel(MONITOR);}catch(Exception e){ok=false;}
  try{Vault.edit(c,o->{o.remove("session");o.remove("previous");});}catch(Exception e){ok=false;}
  tell();return ok;
 }
}
