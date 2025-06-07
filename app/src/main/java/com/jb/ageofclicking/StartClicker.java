package com.jb.ageofclicking;

import android.app.Activity;
import android.content.Context;
import android.graphics.PixelFormat;
import android.os.Bundle;
import android.view.ViewGroup;
import android.view.WindowManager;

public class StartClicker extends Activity {

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        System.out.println("#################################################################################");
        System.out.println("Trying to start clicker activity");
        System.out.println("#################################################################################");
        //        setContentView(R.layout.activity_clicker);

        final WindowManager.LayoutParams params = new WindowManager.LayoutParams(
            WindowManager.LayoutParams.TYPE_APPLICATION_PANEL,
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN | WindowManager.LayoutParams.FLAG_FULLSCREEN,
            PixelFormat.TRANSLUCENT
        );

        WindowManager windowManager = (WindowManager) this.getSystemService(Context.WINDOW_SERVICE);

        ViewGroup clicker = (ViewGroup) this.getLayoutInflater().inflate(R.layout.activity_clicker, null);
        getWindow().setAttributes(params);
        windowManager.addView(clicker, params);

    }

}
