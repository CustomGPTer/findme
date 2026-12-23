// SPDX-License-Identifier: GPL-3.0-only
// FindMe – Copyright (C) 2026 Jonathan Jackson – torusapps.com
// Forks must keep the torusapps.com credit. See NOTICE.
package com.jonjackson.findme;

import android.Manifest;
import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.location.Location;
import android.location.LocationManager;
import android.os.SystemClock;
import android.view.View;
import android.widget.EditText;
import android.widget.ScrollView;
import androidx.test.core.app.ApplicationProvider;
import org.json.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;
import org.robolectric.shadows.ShadowLooper;
import java.io.File;
import java.io.FileOutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.concurrent.TimeUnit;
import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

/** Draws FindMe's real screens for the website and walks every page once. Android Keystore does not exist off a phone,
 *  so private storage is held in memory by ShadowVault; everything else is the app's own code. */
@RunWith(RobolectricTestRunner.class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = 36, qualifiers = "w393dp-h852dp-xxhdpi", instrumentedPackages = {"com.jonjackson.findme"}, shadows = {ShotsTest.ShadowVault.class})
public class ShotsTest {
    @Implements(Vault.class)
    public static class ShadowVault {
        static String store = "{}";
        static boolean failLoad = false, failSave = false;
        @Implementation protected static JSONObject load(Context c) { if (failLoad) throw new IllegalStateException("load"); try { return new JSONObject(store); } catch (Exception e) { throw new IllegalStateException(e); } }
        @Implementation protected static void save(Context c, String json) { if (failSave) throw new IllegalStateException("full"); store = json; }
        /** What a phone would hold after a restart: only what was written. */
        static void set(String json) { Vault.flush(); store = json; failLoad = failSave = false; Vault.forget(); }
    }

    static final File OUT = new File("build/shots");
    MainActivity a;

    void call(String name, Object... args) throws Exception {
        for (Method m : MainActivity.class.getDeclaredMethods()) if (m.getName().equals(name) && m.getParameterCount() == args.length) { m.setAccessible(true); m.invoke(a, args); idle(); return; }
        throw new NoSuchMethodException(name);
    }
    Object field(String name) throws Exception { Field f = MainActivity.class.getDeclaredField(name); f.setAccessible(true); return f.get(a); }
    void idle() { Vault.flush(); ShadowLooper.idleMainLooper(400, TimeUnit.MILLISECONDS); }

    void shot(String name, int scrollY) throws Exception {
        ScrollView sv = (ScrollView) field("scroll");
        if (sv != null) { sv.scrollTo(0, scrollY < 0 ? sv.getChildAt(0).getHeight() : scrollY); idle(); }
        View root = a.getWindow().getDecorView();
        Bitmap b = Bitmap.createBitmap(root.getWidth(), root.getHeight(), Bitmap.Config.ARGB_8888);
        root.draw(new Canvas(b));
        OUT.mkdirs();
        try (FileOutputStream o = new FileOutputStream(new File(OUT, name + ".png"))) { b.compress(Bitmap.CompressFormat.PNG, 100, o); }
    }

    Location fix() {
        Location l = new Location(LocationManager.GPS_PROVIDER);
        l.setLatitude(53.480759); l.setLongitude(-2.242631); l.setAccuracy(12f);
        l.setTime(System.currentTimeMillis()); l.setElapsedRealtimeNanos(SystemClock.elapsedRealtimeNanos());
        return l;
    }

    @Test public void screens() throws Exception {
        // Robolectric starts its clock at 1970: move it to 24 Nov 2026, 18:32 UK time so the message shows a real date
        SystemClock.setCurrentTimeMillis(1795545120000L);System.out.println("CLOCK "+System.currentTimeMillis());
        Application app = ApplicationProvider.getApplicationContext();
        shadowOf(app).grantPermissions(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION, "android.permission.POST_NOTIFICATIONS");
        shadowOf(app.getSystemService(LocationManager.class)).setProviderEnabled(LocationManager.GPS_PROVIDER, true);
        ShadowVault.set("{\"onboarded\":true,\"name\":\"Jon\",\"theme\":\"dark\",\"reduced\":true}");
        ActivityController<MainActivity> c = Robolectric.buildActivity(MainActivity.class).setup();
        a = c.get(); idle();
        assertEquals("home", field("page"));
        shot("01_home", 0);

        call("newShare");
        ((EditText) field("noteInput")).setText("Beside the main entrance");
        ((EditText) field("recipientInput")).setText("Sarah");
        a.onLocationChanged(fix()); idle();
        shot("02_share", 0);

        call("buildPreview");
        assertEquals("preview", field("page"));
        shot("03_preview", 0);
        shot("04_send", -1);

        JSONObject draft = (JSONObject) field("editDraft");
        call("send", draft, "sms");
        assertNotNull(Sessions.prepared(a));
        call("confirmSent");
        assertEquals("confirm", field("page"));
        shot("05_confirm", 0);

        call("beginReminder", Sessions.prepared(a).optString("id"));
        assertNotNull("reminder started", Sessions.active(a));
        assertEquals("home", field("page"));
        shot("06_active", 520);

        Sessions.prompt(a, Sessions.active(a).optString("id")); call("home");
        assertTrue(Sessions.active(a).optBoolean("due"));
        shot("07_due", 520);

        call("settings");
        shot("08_settings", 0);
        shot("09_about", -1);

        // More apps opens the website in the browser; FindMe itself stays on Settings
        call("web", "https://torusapps.com/");
        android.content.Intent site = shadowOf(a).getNextStartedActivity();
        while (site != null && !android.content.Intent.ACTION_VIEW.equals(site.getAction())) site = shadowOf(a).getNextStartedActivity();
        assertNotNull(site); assertEquals("https://torusapps.com/", site.getDataString());
        assertEquals("settings", field("page"));

        call("privacy");
        shot("12_privacy", 0);
        call("help");
        shot("13_help", -1);

        Sessions.stop(a);
        Vault.put(a, "theme", "light");
        call("home");
        shot("14_home_light", 0);
        call("settings");
        shot("15_settings_light", 0);
        c.pause().stop().destroy();
    }
}
