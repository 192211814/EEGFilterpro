package com.simats.eegfilterpro;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;

import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    private static final int SPLASH_TIME_OUT = 3000;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        com.simats.eegfilterpro.api.RetrofitClient.init(this);

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                String token = getSharedPreferences("AuthPrefs", MODE_PRIVATE).getString("token", null);
                Intent i;
                if (token != null) {
                    i = new Intent(SplashActivity.this, DashboardActivity.class);
                } else {
                    i = new Intent(SplashActivity.this, MainActivity.class);
                }
                startActivity(i);
                finish();
            }
        }, SPLASH_TIME_OUT);
    }
}