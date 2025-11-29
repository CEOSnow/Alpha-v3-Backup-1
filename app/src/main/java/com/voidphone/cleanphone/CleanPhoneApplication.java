package com.voidphone.cleanphone;

import android.app.Application;

public class CleanPhoneApplication extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        // Initialize TrustedTimeProvider for the entire app
        TrustedTimeProvider.initialize(this);
    }
}
