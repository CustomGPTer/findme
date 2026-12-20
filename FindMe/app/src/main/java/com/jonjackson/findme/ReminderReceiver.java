// SPDX-License-Identifier: GPL-3.0-only
// FindMe – Copyright (C) 2026 Jonathan Jackson – torusapps.com
// Forks must keep the torusapps.com credit. See NOTICE.
package com.jonjackson.findme;
import android.content.*;import org.json.JSONObject;
public class ReminderReceiver extends BroadcastReceiver {
 public void onReceive(Context c,Intent i){try{JSONObject s=Sessions.active(c);if(s==null||!s.optString("id").equals(i.getStringExtra("session")))return;String a=i.getAction();if(Sessions.STOP.equals(a)||Sessions.EXPIRE.equals(a))Sessions.stop(c);else if(Sessions.STILL.equals(a))Sessions.still(c,s);else if(Sessions.CHECK.equals(a))Sessions.prompt(c,s);}catch(Exception ignored){/* No location or personal information is logged. */}}
}
