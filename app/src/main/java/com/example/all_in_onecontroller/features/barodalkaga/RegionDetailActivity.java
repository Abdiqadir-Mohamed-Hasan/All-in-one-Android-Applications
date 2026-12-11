package com.example.all_in_onecontroller.features.barodalkaga;

import android.content.Intent;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.all_in_onecontroller.R;
import com.example.all_in_onecontroller.databinding.ActivityRegionDetailBinding;
import com.example.all_in_onecontroller.features.barodalkaga.data.SomaliaJsonRepository;
import com.example.all_in_onecontroller.features.barodalkaga.model.SomaliaContentModels.JsonRegion;
import com.example.all_in_onecontroller.features.shared.SomaliaUiUtils;
import com.google.android.material.chip.Chip;

/**
 * Region Detail Screen powered by assets/somalia_data.json.
 * Uses CoordinatorLayout + CollapsingToolbarLayout + Glide offline caching + ViewBinding.
 */
public class RegionDetailActivity extends AppCompatActivity {

    private ActivityRegionDetailBinding binding;
    private JsonRegion currentRegion;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SomaliaUiUtils.enableHeroEdgeToEdge(this);

        binding = ActivityRegionDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) binding.toolbarRegion.getLayoutParams();
            lp.topMargin = bars.top;
            binding.toolbarRegion.setLayoutParams(lp);
            binding.scrollRegionDetail.setPadding(0, 0, 0, bars.bottom);
            return insets;
        });

        String regionQuery = "Banaadir";
        if (getIntent() != null && getIntent().hasExtra(RegionsListActivity.EXTRA_REGION_NAME)) {
            String extra = getIntent().getStringExtra(RegionsListActivity.EXTRA_REGION_NAME);
            if (extra != null && !extra.trim().isEmpty()) {
                regionQuery = extra;
            }
        }

        SomaliaJsonRepository repo = SomaliaJsonRepository.getInstance(this);
        currentRegion = repo.findRegionByName(regionQuery);
        if (currentRegion == null && !repo.getRegions().isEmpty()) {
            currentRegion = repo.getRegions().get(0);
        }

        if (currentRegion == null) {
            Toast.makeText(this, "Xogta gobolka lama helin", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        bindRegion();
        setupListeners();
    }

    private void bindRegion() {
        binding.collapsingToolbarRegion.setTitle(currentRegion.region);
        binding.tvDetailCapitalBanner.setText("Caasimadda: " + currentRegion.capital);
        binding.tvRegionCapitalFact.setText(currentRegion.capital);
        binding.tvRegionZoneFact.setText(currentRegion.zone + " Soomaaliya");
        binding.tvRegionDistrictBadge.setText(currentRegion.districtCount + " Degmo");

        binding.tvRegionDescBody.setText(currentRegion.description);
        binding.tvRegionLocBody.setText(currentRegion.location);
        binding.tvRegionStrengthsBody.setText(currentRegion.strengths);

        binding.ivRegionHeroFallbackFlag.setImageResource(currentRegion.flagResId);
        SomaliaUiUtils.loadRealPhotoOrFallback(
                binding.ivRegionHero, currentRegion.imageUrl, binding.layoutRegionHeroFallback);
        binding.ivRegionFlag.setImageResource(currentRegion.flagResId);

        binding.chipGroupDistricts.removeAllViews();
        for (String district : currentRegion.districts) {
            Chip chip = new Chip(this);
            chip.setText("Degmada " + district);
            chip.setCheckable(false);
            chip.setClickable(false);
            chip.setChipCornerRadius(14f * getResources().getDisplayMetrics().density);
            chip.setChipBackgroundColorResource(R.color.somalia_surface_card);
            chip.setChipStrokeColorResource(R.color.somalia_outline_variant);
            chip.setChipStrokeWidth(1f * getResources().getDisplayMetrics().density);
            chip.setTextColor(ContextCompat.getColor(this, R.color.somalia_on_surface));
            binding.chipGroupDistricts.addView(chip);
        }
    }

    private void setupListeners() {
        binding.toolbarRegion.setNavigationOnClickListener(v -> {
            SomaliaUiUtils.performHapticClick(v);
            finish();
        });
        SomaliaUiUtils.bindCollapsingToolbarIconTint(binding.appBarRegion, binding.toolbarRegion);

        binding.btnShareRegion.setOnClickListener(v -> {
            SomaliaUiUtils.animatePop(v);
            shareRegion();
        });

        binding.btnShareRegionBottom.setOnClickListener(v -> {
            SomaliaUiUtils.performHapticClick(v);
            shareRegion();
        });
    }

    private void shareRegion() {
        if (currentRegion == null) return;
        String text = "Baro Dalkaga — Gobolka " + currentRegion.region + "\n\n"
                + "• Caasimadda: " + currentRegion.capital + "\n"
                + "• Tirada Degmooyinka: " + currentRegion.districtCount + "\n"
                + "• Goobta: " + currentRegion.location + "\n\n"
                + currentRegion.description + "\n\n"
                + "Awoodaha Gobolka: " + currentRegion.strengths;

        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_SUBJECT, "Gobolka " + currentRegion.region);
        intent.putExtra(Intent.EXTRA_TEXT, text);
        try {
            startActivity(Intent.createChooser(intent, "La wadaag xogta gobolka"));
        } catch (Exception e) {
            Toast.makeText(this, "Lama wadaagi karo hadda", Toast.LENGTH_SHORT).show();
        }
    }
}
