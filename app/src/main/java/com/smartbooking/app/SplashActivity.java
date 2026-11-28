package com.smartbooking.app;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.smartbooking.app.utils.TokenManager;

public class SplashActivity extends AppCompatActivity {

    private static final long DEMORA_MS = 1000;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        TokenManager tokenManager = new TokenManager(this);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            String access = tokenManager.getAccess();
            boolean haySesion = access != null && !access.isEmpty();

            Class<?> destino = haySesion ? MainActivity.class : LoginActivity.class;
            startActivity(new Intent(SplashActivity.this, destino));
            finish();
        }, DEMORA_MS);
    }
}