package com.jitu.medicsbiocare;

import android.app.Application;

import com.cloudinary.android.MediaManager;

import java.util.HashMap;
import java.util.Map;

public class MyApplication extends Application {

    @Override
    public void onCreate() {
        super.onCreate();

        Map<String, String> config = new HashMap<>();
        config.put("cloud_name", "dhexlgjnc");
        config.put("api_key", "691189889191136");
        config.put("api_secret", "4fxohqb8Rp4Z8jbULyYw54Gn4Aw");

        MediaManager.init(this, config);







    }
}
