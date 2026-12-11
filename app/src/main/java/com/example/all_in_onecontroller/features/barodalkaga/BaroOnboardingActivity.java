package com.example.all_in_onecontroller.features.barodalkaga;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.example.all_in_onecontroller.databinding.ActivityBaroOnboardingBinding;
import com.example.all_in_onecontroller.databinding.ItemBaroOnboardingBinding;
import com.example.all_in_onecontroller.features.barodalkaga.data.BaroPreferences;
import com.example.all_in_onecontroller.features.shared.SomaliaUiUtils;

/**
 * 3-Slide Onboarding flow for Baro Dalkaga:
 * 1. Interactive Somalia Map & 18 Regions
 * 2. History, Heroes & Presidents
 * 3. Culture, Af-Soomaali & Quizzes
 */
public class BaroOnboardingActivity extends AppCompatActivity {

    private static final String PREF = "baro_dalkaga_prefs";
    private static final String KEY_DONE = "baro_onboarding_completed";

    private ActivityBaroOnboardingBinding binding;

    public static boolean isCompleted(Context context) {
        SharedPreferences p = context.getSharedPreferences(PREF, MODE_PRIVATE);
        return p.getBoolean(KEY_DONE, false);
    }

    public static void markCompleted(Context context) {
        context.getSharedPreferences(PREF, MODE_PRIVATE).edit().putBoolean(KEY_DONE, true).apply();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        BaroPreferences.applySavedTheme(this);
        super.onCreate(savedInstanceState);
        SomaliaUiUtils.enableAdaptiveEdgeToEdge(this);

        binding = ActivityBaroOnboardingBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        binding.btnBaroOnboardSkip.setText(BaroPreferences.tr(this, "Ka Bood", "Skip"));

        final Slide[] slides = new Slide[]{
                new Slide(
                        BaroPreferences.tr(this, "Khariidadda & 18-ka Gobol", "Somalia Map & 18 Regions"),
                        BaroPreferences.tr(this,
                                "Baadh 18-ka gobol iyo 93-da degmo ee Soomaaliya adigoo taabanaya khariidadda.",
                                "Explore all 18 regions and 93 districts directly on the interactive Somalia map."),
                        null,
                        true
                ),
                new Slide(
                        BaroPreferences.tr(this, "Taariikhda & Madaxweynayaasha", "History, Heroes & Presidents"),
                        BaroPreferences.tr(this,
                                "Akhri taariikhda faahfaahsan ee marxaladaha, halgamaayaasha iyo madaxweynayaasha Soomaaliya.",
                                "Read detailed Somali historical eras, national heroes, and presidential biographies."),
                        "https://upload.wikimedia.org/wikipedia/commons/f/f1/Laas_Geel.jpg",
                        false
                ),
                new Slide(
                        BaroPreferences.tr(this, "Dhaqanka, Af-Soomaaliga & Imtixaanno", "Culture, Language & Quizzes"),
                        BaroPreferences.tr(this,
                                "Baro dhaqanka suubban, afka Soomaaliga, iskuna tijaabi imtixaanno xiiso leh.",
                                "Discover Somali heritage, practice Af-Soomaali, and test your knowledge with quizzes."),
                        "https://upload.wikimedia.org/wikipedia/commons/5/53/Liido_Beach_Muqdisho_2020.jpg",
                        false
                )
        };

        binding.vpBaroOnboarding.setAdapter(new RecyclerView.Adapter<SlideVH>() {
            @NonNull
            @Override
            public SlideVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
                return new SlideVH(ItemBaroOnboardingBinding.inflate(
                        LayoutInflater.from(parent.getContext()), parent, false));
            }

            @Override
            public void onBindViewHolder(@NonNull SlideVH holder, int position) {
                Slide s = slides[position];
                holder.binding.tvBaroOnboardTitle.setText(s.title);
                holder.binding.tvBaroOnboardDesc.setText(s.desc);
                if (s.showMap) {
                    holder.binding.mapBaroOnboardSlide.setVisibility(View.VISIBLE);
                    holder.binding.ivBaroOnboardSlide.setVisibility(View.GONE);
                } else {
                    holder.binding.mapBaroOnboardSlide.setVisibility(View.GONE);
                    holder.binding.ivBaroOnboardSlide.setVisibility(View.VISIBLE);
                    SomaliaUiUtils.loadRealPhotoOrFallback(holder.binding.ivBaroOnboardSlide, s.imageUrl, null);
                }
            }

            @Override
            public int getItemCount() {
                return slides.length;
            }
        });

        binding.vpBaroOnboarding.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                binding.tvBaroOnboardDots.setText((position + 1) + " / " + slides.length);
                boolean isLast = position == slides.length - 1;
                binding.btnBaroOnboardNext.setText(isLast
                        ? BaroPreferences.tr(BaroOnboardingActivity.this, "Bilow Hadda", "Get Started")
                        : BaroPreferences.tr(BaroOnboardingActivity.this, "Xiga", "Next"));
            }
        });

        binding.btnBaroOnboardSkip.setOnClickListener(v -> {
            SomaliaUiUtils.performHapticClick(v);
            finishOnboarding();
        });

        binding.btnBaroOnboardNext.setOnClickListener(v -> {
            SomaliaUiUtils.performHapticClick(v);
            int cur = binding.vpBaroOnboarding.getCurrentItem();
            if (cur < slides.length - 1) {
                binding.vpBaroOnboarding.setCurrentItem(cur + 1, true);
            } else {
                finishOnboarding();
            }
        });
    }

    private void finishOnboarding() {
        markCompleted(this);
        Intent intent = new Intent(this, BaroDalkagaActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }

    private static class Slide {
        final String title, desc, imageUrl;
        final boolean showMap;

        Slide(String title, String desc, String imageUrl, boolean showMap) {
            this.title = title;
            this.desc = desc;
            this.imageUrl = imageUrl;
            this.showMap = showMap;
        }
    }

    private static class SlideVH extends RecyclerView.ViewHolder {
        final ItemBaroOnboardingBinding binding;

        SlideVH(ItemBaroOnboardingBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
