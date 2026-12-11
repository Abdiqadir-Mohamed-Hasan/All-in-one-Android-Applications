package com.example.all_in_onecontroller.features.tourguide;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.example.all_in_onecontroller.databinding.ActivityTourOnboardingBinding;
import com.example.all_in_onecontroller.databinding.ItemTourOnboardingBinding;
import com.example.all_in_onecontroller.features.shared.SomaliaUiUtils;

/**
 * 3-Slide Onboarding flow for Somalia Travel Guide:
 * 1. Discover Somalia  2. Explore Culture  3. Plan Your Journey
 */
public class TourOnboardingActivity extends AppCompatActivity {

    private static final String PREF = "somalia_travel_prefs";
    private static final String KEY_DONE = "onboarding_completed";

    private ActivityTourOnboardingBinding binding;

    public static boolean isCompleted(Context context) {
        SharedPreferences p = context.getSharedPreferences(PREF, MODE_PRIVATE);
        return p.getBoolean(KEY_DONE, false);
    }

    public static void markCompleted(Context context) {
        context.getSharedPreferences(PREF, MODE_PRIVATE).edit().putBoolean(KEY_DONE, true).apply();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SomaliaUiUtils.enableAdaptiveEdgeToEdge(this);

        binding = ActivityTourOnboardingBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        final Slide[] slides = new Slide[]{
                new Slide("Discover Somalia",
                        "Explore Liido Beach, Laas Geel rock art, Daallo highlands, and hidden coastal oases.",
                        "https://upload.wikimedia.org/wikipedia/commons/5/53/Liido_Beach_Muqdisho_2020.jpg"),
                new Slide("Explore Culture",
                        "Learn about Somali oral poetry, ancient trading sultanates, traditional cuisine, and living heritage.",
                        "https://upload.wikimedia.org/wikipedia/commons/f/f1/Laas_Geel.jpg"),
                new Slide("Plan Your Journey",
                        "Save favorite places offline, browse interactive maps, and read practical travel tips.",
                        "https://upload.wikimedia.org/wikipedia/commons/9/9a/Somalia,_Puntland,_Bari,_Iskushuban_%2807%29.jpg")
        };

        binding.vpOnboarding.setAdapter(new RecyclerView.Adapter<SlideVH>() {
            @NonNull
            @Override
            public SlideVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
                return new SlideVH(ItemTourOnboardingBinding.inflate(
                        LayoutInflater.from(parent.getContext()), parent, false));
            }

            @Override
            public void onBindViewHolder(@NonNull SlideVH holder, int position) {
                Slide s = slides[position];
                holder.binding.tvOnboardTitle.setText(s.title);
                holder.binding.tvOnboardDesc.setText(s.desc);
                SomaliaUiUtils.loadRealPhotoOrFallback(holder.binding.ivOnboardSlide, s.imageUrl, null);
            }

            @Override
            public int getItemCount() {
                return slides.length;
            }
        });

        binding.vpOnboarding.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                binding.tvOnboardDots.setText((position + 1) + " / " + slides.length);
                binding.btnOnboardNext.setText(position == slides.length - 1 ? "Get Started" : "Next");
            }
        });

        binding.btnOnboardSkip.setOnClickListener(v -> {
            SomaliaUiUtils.performHapticClick(v);
            finishOnboarding();
        });

        binding.btnOnboardNext.setOnClickListener(v -> {
            SomaliaUiUtils.performHapticClick(v);
            int cur = binding.vpOnboarding.getCurrentItem();
            if (cur < slides.length - 1) {
                binding.vpOnboarding.setCurrentItem(cur + 1, true);
            } else {
                finishOnboarding();
            }
        });
    }

    private void finishOnboarding() {
        markCompleted(this);
        Intent intent = new Intent(this, TourGuideHomeActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }

    private static class Slide {
        final String title, desc, imageUrl;
        Slide(String title, String desc, String imageUrl) {
            this.title = title;
            this.desc = desc;
            this.imageUrl = imageUrl;
        }
    }

    private static class SlideVH extends RecyclerView.ViewHolder {
        final ItemTourOnboardingBinding binding;
        SlideVH(ItemTourOnboardingBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
