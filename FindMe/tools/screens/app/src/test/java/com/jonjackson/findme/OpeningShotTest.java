// SPDX-License-Identifier: GPL-3.0-only
// FindMe – Copyright (C) 2026 Jonathan Jackson – torusapps.com
// Forks must keep the torusapps.com credit. See NOTICE.
package com.jonjackson.findme;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.view.View;
import android.view.ViewGroup;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import java.io.File;
import java.io.FileOutputStream;
import java.lang.reflect.Field;

/** Draws the opening screen at a few moments so it can be checked by eye. */
@RunWith(RobolectricTestRunner.class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = 36, qualifiers = "w393dp-h852dp-xxhdpi")
public class OpeningShotTest {
    @Test public void frames() throws Exception {
        Activity a = Robolectric.buildActivity(Activity.class).setup().get();
        OpeningView.show(a, "FindMe", "Share where you are. Stay in control.", 0xFF091421, 0xFFF1F6FC, 0xFF54E4C2, 0xFF0B1929, 0, R.drawable.ic_launcher_fg, null);
        ViewGroup decor = (ViewGroup) a.getWindow().getDecorView();
        View v = decor.getChildAt(decor.getChildCount() - 1);
        Field t = OpeningView.class.getDeclaredField("t"); t.setAccessible(true);
        File dir = new File("build/shots"); dir.mkdirs();
        for (float ms : new float[]{150f, 700f, 1600f, 2300f}) {
            t.setFloat(v, ms);
            Bitmap b = Bitmap.createBitmap(1179, 2556, Bitmap.Config.ARGB_8888);
            v.measure(View.MeasureSpec.makeMeasureSpec(1179, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(2556, View.MeasureSpec.EXACTLY));
            v.layout(0, 0, 1179, 2556);
            v.draw(new Canvas(b));
            try (FileOutputStream o = new FileOutputStream(new File(dir, "opening_" + (int) ms + ".png"))) { b.compress(Bitmap.CompressFormat.PNG, 100, o); }
        }
    }
}
