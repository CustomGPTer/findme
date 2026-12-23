// SPDX-License-Identifier: GPL-3.0-only
// FindMe – Copyright (C) 2026 Jonathan Jackson – torusapps.com
// Forks must keep the torusapps.com credit. See NOTICE.
package com.jonjackson.findme;

import android.Manifest;
import android.app.AlarmManager;
import android.app.AlertDialog;
import android.app.Application;
import android.app.NotificationManager;
import android.content.Intent;
import android.location.Location;
import android.location.LocationManager;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.test.core.app.ApplicationProvider;
import org.json.JSONObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.android.controller.ServiceController;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.shadows.ShadowAlertDialog;
import org.robolectric.shadows.ShadowLooper;
import java.util.concurrent.TimeUnit;
import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

/** One check for each fault fixed in 1.0.4. */
@RunWith(RobolectricTestRunner.class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = 36, qualifiers = "w393dp-h852dp-xxhdpi", instrumentedPackages = {"com.jonjackson.findme"}, shadows = {ShotsTest.ShadowVault.class})
public class FixesTest extends ShotsTest {
    Application app; ActivityController<MainActivity> c; LocationManager lm;
    @Override @Test public void screens() { }

    @Before public void begin() {
        SystemClock.setCurrentTimeMillis(1795545120000L);
        app = ApplicationProvider.getApplicationContext();
        shadowOf(app).grantPermissions(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION, "android.permission.POST_NOTIFICATIONS");
        lm = app.getSystemService(LocationManager.class); shadowOf(lm).setProviderEnabled(LocationManager.GPS_PROVIDER, true);
        ShadowVault.set("{\"onboarded\":true,\"name\":\"Jon\",\"theme\":\"dark\",\"reduced\":true}");
        MovementService.running = false; MovementService.state = 0;
    }
    @After public void end() { if (c != null) try { c.pause().stop().destroy(); } catch (Exception ignored) { } }

    void launch() { c = Robolectric.buildActivity(MainActivity.class).setup(); a = c.get(); idle(); }
    void lock() { Vault.put(app, "lock", true); }
    String page() throws Exception { return (String) field("page"); }
    static boolean has(View v, String text) {
        if (v.getVisibility() != View.VISIBLE) return false;
        if (v instanceof TextView && ((TextView) v).getText().toString().contains(text)) return true;
        if (v instanceof ViewGroup) for (int i = 0; i < ((ViewGroup) v).getChildCount(); i++) if (has(((ViewGroup) v).getChildAt(i), text)) return true;
        return false;
    }
    static View find(View v, String text) {
        if (v instanceof TextView && v.isClickable() && ((TextView) v).getText().toString().equals(text)) return v;
        if (v instanceof ViewGroup) for (int i = 0; i < ((ViewGroup) v).getChildCount(); i++) { View f = find(((ViewGroup) v).getChildAt(i), text); if (f != null) return f; }
        return null;
    }
    static int tappable(View v) { int n = v.isClickable() && !(v instanceof android.widget.ScrollView) ? 1 : 0; if (v instanceof ViewGroup) for (int i = 0; i < ((ViewGroup) v).getChildCount(); i++) n += tappable(((ViewGroup) v).getChildAt(i)); return n; }
    boolean shows(String t) { return has(a.getWindow().getDecorView(), t); }
    void tap(String t) { View v = find(a.getWindow().getDecorView(), t); assertNotNull("no button " + t, v); v.performClick(); idle(); }
    void type(String f, String t) throws Exception { ((EditText) field(f)).setText(t); }
    AlertDialog box() { return (AlertDialog) ShadowAlertDialog.getLatestDialog(); }
    Location at(double lat, float acc, long ageMs) { Location l = fix(); l.setLatitude(lat); l.setAccuracy(acc); l.setElapsedRealtimeNanos(SystemClock.elapsedRealtimeNanos() - ageMs * 1_000_000L); return l; }
    void pass(long seconds) { ShadowLooper.idleMainLooper(seconds, TimeUnit.SECONDS); Vault.flush(); ShadowLooper.idleMainLooper(); }
    void prepare(String note) throws Exception { call("newShare"); type("noteInput", note); type("recipientInput", "Sarah"); a.onLocationChanged(at(53.48, 12, 0)); idle(); call("buildPreview"); call("send", field("editDraft"), "sms"); }
    JSONObject timed() throws Exception { JSONObject d = Sessions.prepared(app); Sessions.start(app, d, 15, 60, 250, false); idle(); return Sessions.active(app); }

    // M01, M15
    @Test public void theLockScreenOffersOnlyUnlockAndClose() throws Exception {
        lock(); launch(); assertEquals("locked", page());
        assertNull(field("nav")); assertEquals(2, tappable((View) field("shell")));
        for (String m : new String[]{"home", "settings", "privacy", "help", "confirmSent"}) { call(m); assertEquals(m, "locked", page()); }
        call("showShare", false); assertEquals("locked", page());
        call("unlocked"); assertEquals("home", page());
    }
    @Test public void leavingAlwaysLocksAndWorkIsStillThere() throws Exception {
        lock(); launch(); call("unlocked"); call("newShare"); type("noteInput", "By the clock");
        shadowOf(app).denyPermissions(Manifest.permission.ACCESS_FINE_LOCATION); call("requestGps");
        c.pause().stop(); assertFalse((Boolean) field("authenticated"));
        c.restart().start().resume(); idle(); assertEquals("locked", page());
        a.onRequestPermissionsResult(5, new String[0], new int[0]); assertEquals("locked", page());
        call("unlocked"); assertEquals("share", page()); assertEquals("By the clock", ((EditText) field("noteInput")).getText().toString());
    }

    // M02
    @Test public void refreshWaitsForANewPosition() throws Exception {
        launch(); call("newShare"); a.onLocationChanged(at(51.0, 5, 0)); assertNotNull(field("fix"));
        pass(90); shadowOf(lm).simulateLocation(at(51.0, 5, 80_000)); call("requestGps");
        assertNull("the old point is not reused by itself", field("fix")); assertTrue((Boolean) field("locating"));
        a.onLocationChanged(at(51.0, 5, 60_000)); assertNull(field("fix"));
        a.onLocationChanged(at(53.0, 8, 0)); assertEquals(53.0, ((Location) field("fix")).getLatitude(), 1e-9); assertFalse((Boolean) field("locating"));
    }
    @Test public void anEarlierPositionIsAChoice() throws Exception {
        launch(); call("newShare"); a.onLocationChanged(at(51.0, 5, 0)); pass(20); call("requestGps");
        assertTrue(shows("Use the earlier location (±5 m")); pass(61); assertNull(field("fix")); assertFalse((Boolean) field("locating"));
        ((View) field("cachedButton")).performClick(); idle(); assertTrue(shows("Earlier location · ±5 m"));
    }

    // M03
    @Test public void discardedDetailsDoNotComeBack() throws Exception {
        launch(); prepare("SECRETNOTE"); call("showShare", false); assertEquals("SECRETNOTE", ((EditText) field("noteInput")).getText().toString());
        call("home"); tap("Discard prepared message"); call("showShare", false);
        assertEquals("", ((EditText) field("noteInput")).getText().toString()); assertEquals("", ((EditText) field("recipientInput")).getText().toString());
        call("home"); prepare("SECRETNOTE"); call("confirmSent"); tap("I sent it · no reminder"); tap("Share my location  ↗");
        assertEquals("", ((EditText) field("noteInput")).getText().toString());
    }

    // M04
    @Test public void anOldButtonCannotReviveASession() throws Exception {
        launch(); prepare("x"); JSONObject s = timed(); String id = s.optString("id"); Sessions.prompt(app, id); idle();
        Sessions.stop(app); idle(); assertFalse(Sessions.still(app, id)); assertNull(Sessions.active(app));
        assertTrue(shadowOf(app.getSystemService(AlarmManager.class)).getScheduledAlarms().isEmpty());
        prepare("y"); JSONObject b = timed(); assertFalse(Sessions.still(app, id)); assertEquals(b.optString("id"), Sessions.active(app).optString("id"));
    }

    // M05
    @Test public void theTextMessageIsWhatWasPreviewed() throws Exception {
        launch(); call("newShare"); a.onLocationChanged(at(53.48, 150, 0)); call("previewDraft");
        assertTrue(shows("GPS accuracy: about 150 m")); call("send", field("editDraft"), "sms");
        Intent i = shadowOf(a).getNextStartedActivity(); assertTrue(i.getStringExtra("sms_body").contains("GPS accuracy: about 150 m"));
    }

    // M06, M08
    @Test public void theHomeCardKeepsUp() throws Exception {
        launch(); prepare("x"); JSONObject s = timed(); call("home"); assertTrue(shows("60 min remaining"));
        View top = (View) field("body"); pass(130); assertTrue(shows("58 min remaining")); assertSame("the page was not rebuilt", top, field("body"));
        Sessions.prompt(app, s.optString("id")); idle(); assertTrue(shows("Have you changed location?")); assertTrue(shows("Still here"));
        Sessions.stop(app); idle(); assertFalse(shows("Stop reminders"));
    }
    @Test public void aBlockedReminderIsNotLost() throws Exception {
        launch(); prepare("x"); String id = timed().optString("id"); call("home");
        NotificationManager n = app.getSystemService(NotificationManager.class); shadowOf(n).setNotificationsEnabled(false);
        Sessions.prompt(app, id); idle(); assertTrue(Sessions.active(app).optBoolean("due")); assertFalse(Sessions.active(app).optBoolean("told"));
        assertTrue(shows("Turn on notifications")); assertEquals(0, shadowOf(n).size());
        shadowOf(n).setNotificationsEnabled(true); c.pause().resume(); idle(); assertEquals(1, shadowOf(n).size()); assertTrue(Sessions.active(app).optBoolean("told"));
        Sessions.prompt(app, id); idle(); assertEquals(1, shadowOf(n).size());
        assertTrue(Sessions.still(app, id)); assertFalse(Sessions.active(app).optBoolean("due"));
    }

    // M07, M09, M10
    @Test public void movementSaysWhenItIsPaused() throws Exception {
        launch(); prepare("x"); Sessions.start(app, Sessions.prepared(app), 15, 60, 250, true); assertNotNull("kept until the service is up", Sessions.prepared(app));
        ServiceController<MovementService> sc = Robolectric.buildService(MovementService.class).create().startCommand(0, 1); idle(); idle();
        assertTrue(MovementService.running); assertNull(Sessions.prepared(app)); assertFalse(Sessions.active(app).optBoolean("starting"));
        call("home"); assertTrue(shows("Waiting for a GPS signal"));
        sc.get().onLocationChanged(at(53.48, 10, 0)); idle(); assertEquals(MovementService.CHECKING, MovementService.state);
        sc.get().onProviderDisabled("gps"); idle(); assertTrue(shows("Your reminder is paused")); assertTrue(shows("Switch on Location"));
        sc.get().onProviderEnabled("gps"); idle(); assertTrue(shows("Your reminder is active")); sc.destroy();
    }
    @Test public void aFailedStartKeepsTheOldReminderAndTheMessage() throws Exception {
        launch(); prepare("first"); String old = timed().optString("id"); prepare("second");
        Sessions.start(app, Sessions.prepared(app), 5, 60, 250, true); shadowOf(lm).setProviderEnabled(LocationManager.GPS_PROVIDER, false);
        ServiceController<MovementService> sc = Robolectric.buildService(MovementService.class).create().startCommand(0, 1); idle(); idle();
        assertEquals(old, Sessions.active(app).optString("id")); assertEquals("second", Sessions.prepared(app).optString("note")); assertFalse(MovementService.running);
        assertEquals("expiry and the next check are back", 2, shadowOf(app.getSystemService(AlarmManager.class)).getScheduledAlarms().size()); sc.destroy();
    }
    @Test public void whatHappensToARunningReminderIsAsked() throws Exception {
        launch(); prepare("first"); String old = timed().optString("id"); prepare("second"); call("confirmSent");
        assertTrue(shows("You already have a reminder running")); tap("I sent it · keep the reminder I have"); assertEquals(old, Sessions.active(app).optString("id"));
        prepare("third"); call("confirmSent"); tap("I sent it · end the reminder I have"); assertNull(Sessions.active(app)); assertNull(Sessions.prepared(app));
    }

    // M12
    @Test public void anExpiredMessageCannotStartAReminder() throws Exception {
        launch(); prepare("x"); call("confirmSent"); String id = Sessions.prepared(app).optString("id"); pass(3601);
        call("beginReminder", id); assertNull(Sessions.active(app)); assertTrue(box().isShowing());
    }

    // M13
    @Test public void turningThePhoneKeepsTheMessage() throws Exception {
        launch(); call("newShare"); type("noteInput", "Gate 4"); type("recipientInput", "Sam"); a.onLocationChanged(at(53.0, 9, 0));
        c.recreate(); a = c.get(); idle(); assertEquals("share", page()); assertEquals("Gate 4", ((EditText) field("noteInput")).getText().toString()); assertNotNull(field("fix"));
        call("buildPreview"); c.recreate(); a = c.get(); idle(); assertEquals("preview", page()); assertTrue(shows("Gate 4"));
        call("send", field("editDraft"), "sms"); call("confirmSent"); ((Spinner) field("durationInput")).setSelection(3); idle();
        c.recreate(); a = c.get(); idle(); assertEquals("confirm", page()); assertEquals(3, ((Spinner) field("durationInput")).getSelectedItemPosition());
        assertFalse("never written to storage by itself", ShadowVault.store.contains("resumePage"));
    }

    // M14
    @Test public void storageTroubleIsExplainedNotFatal() throws Exception {
        launch(); prepare("x"); timed(); call("home"); ShadowVault.failSave = true; tap("Stop reminders"); idle();
        assertTrue(box().isShowing()); assertTrue(shadowOf(box()).getTitle().toString().contains("wasn't saved"));
        ShadowVault.failSave = false; box().getButton(AlertDialog.BUTTON_POSITIVE).performClick(); idle(); assertFalse(ShadowVault.store.contains("\"session\""));
        ShadowVault.failLoad = true; Vault.forget(); assertFalse(Sessions.stop(app)); call("guard", (Runnable) () -> Vault.put(a, "name", "Z")); assertTrue(box().isShowing());
        ShadowVault.failLoad = false;
    }

    // M16
    @Test public void aFailedHandoffLeavesThingsAsTheyWere() throws Exception {
        launch(); prepare("older"); String id = Sessions.prepared(app).optString("id"); while (shadowOf(a).getNextStartedActivity() != null) { }
        call("newShare"); type("noteInput", "newer"); a.onLocationChanged(at(53.48, 12, 0)); call("buildPreview"); java.lang.reflect.Field r = MainActivity.class.getDeclaredField("returned"); r.setAccessible(true); r.set(a, false);
        shadowOf(app).checkActivities(true); call("send", field("editDraft"), "sms"); shadowOf(app).checkActivities(false);
        assertEquals(id, Sessions.prepared(app).optString("id")); assertFalse((Boolean) field("returned"));
    }

    // M17, M19
    @Test public void aCancelledDistanceChangesNothing() throws Exception {
        launch(); prepare("x"); call("confirmSent"); Spinner mode = (Spinner) field("modeInput"), d = (Spinner) field("distanceInput");
        assertEquals(View.GONE, d.getVisibility()); mode.setSelection(1); idle(); assertEquals(View.VISIBLE, d.getVisibility());
        d.setSelection(3); idle(); d.setSelection(4); idle(); box().getButton(AlertDialog.BUTTON_NEGATIVE).performClick(); idle(); assertEquals(3, d.getSelectedItemPosition());
        d.setSelection(4); idle(); EditText e = edit(box().getWindow().getDecorView()); e.setText("49"); box().getButton(AlertDialog.BUTTON_POSITIVE).performClick(); idle(); assertTrue(box().isShowing());
        e.setText("10000"); box().getButton(AlertDialog.BUTTON_POSITIVE).performClick(); idle(); assertFalse(box().isShowing()); assertEquals(4, d.getSelectedItemPosition()); assertEquals("Custom · 10,000 m", d.getSelectedItem());
        shot("16_confirm_movement", 300);
    }
    static EditText edit(View v) { if (v instanceof EditText) return (EditText) v; if (v instanceof ViewGroup) for (int i = 0; i < ((ViewGroup) v).getChildCount(); i++) { EditText e = edit(((ViewGroup) v).getChildAt(i)); if (e != null) return e; } return null; }

    // M20
    @Test public void refusedNotificationsHaveAWayForward() throws Exception {
        launch(); prepare("x"); call("confirmSent"); shadowOf(app).denyPermissions("android.permission.POST_NOTIFICATIONS");
        a.onRequestPermissionsResult(6, new String[0], new int[0]); idle(); assertEquals("Open settings", box().getButton(AlertDialog.BUTTON_POSITIVE).getText().toString());
        box().getButton(AlertDialog.BUTTON_NEUTRAL).performClick(); idle(); assertEquals("home", page()); assertNull(Sessions.prepared(app));
    }

    // M21, M22
    @Test public void reducedMotionSkipsTheOpening() throws Exception { launch(); assertFalse((Boolean) field("opening")); }
    @Test public void questionsWaitForTheOpening() throws Exception {
        ShadowVault.set("{}"); ShadowAlertDialog.reset(); c = Robolectric.buildActivity(MainActivity.class).create().start().resume(); a = c.get();
        assertTrue((Boolean) field("opening")); assertNull(ShadowAlertDialog.getLatestDialog()); assertNotNull(field("whenOpen"));
        pass(3); assertFalse((Boolean) field("opening")); assertTrue(box().isShowing());
    }

    // M23, M24
    @Test @Config(qualifiers = "w640dp-h320dp-land-xhdpi", fontScale = 1.3f) public void theOpeningFitsAShortWindow() throws Exception {
        android.view.View v = null; ShadowVault.set("{\"onboarded\":true}"); launch();
        java.lang.reflect.Constructor<?> k = null; for (java.lang.reflect.Constructor<?> x : OpeningView.class.getDeclaredConstructors()) if (x.getParameterCount() == 9) k = x; k.setAccessible(true);
        v = (View) k.newInstance(a, "FindMe", "Share where you are. Stay in control.", 0xFF091421, 0xFFF1F6FC, 0xFF54E4C2, a.getColor(R.color.launcher_bg), 0, R.drawable.ic_launcher_fg);
        java.lang.reflect.Field t = OpeningView.class.getDeclaredField("t"); t.setAccessible(true); t.set(v, 1800f);
        v.setLayerType(View.LAYER_TYPE_NONE, null); v.layout(0, 0, 1280, 640); android.graphics.Bitmap b = android.graphics.Bitmap.createBitmap(1280, 640, android.graphics.Bitmap.Config.ARGB_8888); v.draw(new android.graphics.Canvas(b));
        OUT.mkdirs(); try (java.io.FileOutputStream o = new java.io.FileOutputStream(new java.io.File(OUT, "17_opening_short.png"))) { b.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, o); }
        for (int x = 0; x < 1280; x += 2) assertEquals("nothing touches the bottom edge", b.getPixel(4, 636) , b.getPixel(x, 636));
    }
    @Test @Config(qualifiers = "w800dp-h1100dp-mdpi") public void artworkIsNotStretched() throws Exception { lock(); launch(); shot("18_lock_wide", 0); call("unlocked"); shot("19_home_wide", 0); }

    // M25
    @Test public void choicesSayWhatTheyAre() throws Exception {
        launch(); prepare("x"); call("confirmSent"); Spinner s = (Spinner) field("durationInput"); View v = s.getAdapter().getView(1, null, s);
        assertEquals("Session ends after, 1 hour", v.getContentDescription().toString());
        assertEquals("android.widget.Button", find(a.getWindow().getDecorView(), "I sent it · start reminder").createAccessibilityNodeInfo().getClassName().toString());
    }
}
