// SPDX-License-Identifier: GPL-3.0-only
// FindMe – Copyright (C) 2026 Jonathan Jackson – torusapps.com
// Forks must keep the torusapps.com credit. See NOTICE.
package com.jonjackson.findme;
import android.content.*;import org.json.JSONObject;
public class ReminderReceiver extends BroadcastReceiver {
 public void onReceive(Context c,Intent i){
  Str.init(c);
  try{
   JSONObject s=Sessions.active(c);String id=i.getStringExtra("session"),a=i.getAction();
   if(s!=null&&s.optString("id").equals(id)){if(Sessions.STOP.equals(a)||Sessions.EXPIRE.equals(a))Sessions.stop(c);else if(Sessions.STILL.equals(a))Sessions.still(c,id);else if(Sessions.CHECK.equals(a))Sessions.prompt(c,id);}
   Vault.flush();
  }catch(Exception e){/* No location or personal information is logged. */if(Sessions.STOP.equals(i.getAction()))Sessions.stop(c);}
 }
}
