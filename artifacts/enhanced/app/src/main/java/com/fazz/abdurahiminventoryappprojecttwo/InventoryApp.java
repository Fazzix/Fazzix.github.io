package com.fazz.abdurahiminventoryappprojecttwo;

import android.app.Application;
import android.content.Context;

/**
 * Application entry point that owns the {@link AppContainer}.
 */
public class InventoryApp extends Application {

    private AppContainer container;

    @Override
    public void onCreate() {
        super.onCreate();
        container = new AppContainer(this);
    }

    public static AppContainer container(Context context) {
        return ((InventoryApp) context.getApplicationContext()).container;
    }
}
