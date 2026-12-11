package com.example.all_in_onecontroller.features.tourguide;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.example.all_in_onecontroller.databinding.ActivityTourSplashBinding;
import com.example.all_in_onecontroller.features.barodalkaga.data.BaroPreferences;
import com.example.all_in_onecontroller.features.shared.SomaliaUiUtils;

/**
 * Splash Screen for Somalia Travel Guide with real Liido Beach photography.
 */
public class TourSplashActivity extends AppCompatActivity {

    public static final String EXTRA_FORCE_ONBOARDING = "extra_force_onboarding";
    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable launchNext;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        BaroPreferences.applySavedTheme(this);
        super.onCreate(savedInstanceState);
        SomaliaUiUtils.enableHeroEdgeToEdge(this);

        ActivityTourSplashBinding binding = ActivityTourSplashBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        SomaliaUiUtils.loadRealPhotoOrFallback(
                binding.ivSplashBg,
                "https://upload.wikimedia.org/wikipedia/commons/5/53/Liido_Beach_Muqdisho_2020.jpg",
                null
        );

        boolean forceOnboarding = getIntent().getBooleanExtra(EXTRA_FORCE_ONBOARDING, false);
        launchNext = () -> {
            if (forceOnboarding || !TourOnboardingActivity.isCompleted(this)) {
                startActivity(new Intent(this, TourOnboardingActivity.class));
            } else {
                startActivity(new Intent(this, TourGuideHomeActivity.class));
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
