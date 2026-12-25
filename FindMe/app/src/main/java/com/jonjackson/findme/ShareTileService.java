// SPDX-License-Identifier: GPL-3.0-only
// FindMe – Copyright (C) 2026 Jonathan Jackson – torusapps.com
// Forks must keep the torusapps.com credit. See NOTICE.
package com.jonjackson.findme;
import android.service.quicksettings.*;import android.content.*;import android.os.Build;import android.app.PendingIntent;
public class ShareTileService extends TileService {
 @Override protected void attachBaseContext(Context base){super.attachBaseContext(base);Str.init(base);}
 public void onStartListening(){super.onStartListening();Tile t=getQsTile();if(t!=null){t.setState(Tile.STATE_INACTIVE);t.setLabel("FindMe");t.setSubtitle(Str.t(R.string.share_a_location));t.updateTile();}}
 public void onClick(){super.onClick();Intent i=new Intent(this,MainActivity.class).setAction("quick_share").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TOP);unlockAndRun(()->{if(Build.VERSION.SDK_INT>=34)startActivityAndCollapse(PendingIntent.getActivity(this,40,i,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE));else startActivityAndCollapse(i);});}
}
