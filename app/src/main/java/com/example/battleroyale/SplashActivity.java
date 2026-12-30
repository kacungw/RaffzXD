package com.example.battleroyale;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.ProgressBar;

// Splash IRONFALL: progress bar naik lalu lanjut ke game
public class SplashActivity extends Activity {
    private static final int DURATION_MS = 3000;
    private static final int STEP_MS = 30;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private ProgressBar progressBar;
    private int elapsed = 0;

    private final Runnable tick = new Runnable() {
        @Override
        public void run() {
            elapsed += STEP_MS;
            int pct = Math.min(100, elapsed * 100 / DURATION_MS);
            progressBar.setProgress(pct);
            if (pct >= 100) {
                startActivity(new Intent(SplashActivity.this, MainActivity.class));
                finish();
            } else {
                handler.postDelayed(this, STEP_MS);
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
        progressBar = findViewById(R.id.progressBar);
        handler.postDelayed(tick, STEP_MS);
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(tick);
        super.onDestroy();
    }
}
