package com.jitu.medicsbiocare;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.jitu.medicsbiocare.OtherActivity.AccountCreateActivity;

public class Splash extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_splash);



        ImageView ivSplashLogo = findViewById(R.id.ivSplashLogo);
        TextView tvSplashName = findViewById(R.id.tvSplashName);


        Animation slideUp = AnimationUtils.loadAnimation(this, R.anim.slide_up);
        Animation fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in);

        ivSplashLogo.startAnimation(slideUp);
        tvSplashName.startAnimation(fadeIn);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (FirebaseAuth.getInstance().getCurrentUser() != null) {
                startActivity(new Intent(Splash.this,MainActivity.class));

            } else {
                startActivity(new Intent(Splash.this, AccountCreateActivity.class));
            }
            finish();
        }, 2500);




    }
}