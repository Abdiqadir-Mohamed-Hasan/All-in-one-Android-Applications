package com.example.all_in_onecontroller.features.barodalkaga;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.example.all_in_onecontroller.databinding.ActivityBaroSplashBinding;
import com.example.all_in_onecontroller.features.barodalkaga.data.BaroPreferences;
import com.example.all_in_onecontroller.features.shared.SomaliaUiUtils;

/**
 * Splash / Launch Screen for Baro Dalkaga featuring the Somalia Map.
 */
public class BaroSplashActivity extends AppCompatActivity {

    public static final String EXTRA_FORCE_ONBOARDING = "extra_baro_force_onboarding";
    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable launchNext;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        BaroPreferences.applySavedTheme(this);
        super.onCreate(savedInstanceState);
        SomaliaUiUtils.enableHeroEdgeToEdge(this);

        ActivityBaroSplashBinding binding = ActivityBaroSplashBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.tvBaroSplashTagline.setText(BaroPreferences.tr(
                this,
                "Baro taariikhda, 18-ka gobol, 93-da degmo iyo dhaqanka Soomaaliya.",
                "Learn About Somalia · 18 Regions, History, Heroes & Culture."
        ));

        boolean forceOnboarding = getIntent().getBooleanExtra(EXTRA_FORCE_ONBOARDING, false);
        launchNext = () -> {
            if (forceOnboarding || !BaroOnboardingActivity.isCompleted(this)) {
                startActivity(new Intent(this, BaroOnboardingActivity.class));
            } else {
                startActivity(new Intent(this, BaroDalkagaActivity.class));
            }
            finish();
        };
        handler.postDelayed(launchNext, 1400);
    }

    @Override
    protected void onDestroy() {
        if (launchNext != null) handler.removeCallbacks(launchNext);
        super.onDestroy();
    }
}
