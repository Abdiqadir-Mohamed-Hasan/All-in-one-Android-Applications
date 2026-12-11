package com.example.all_in_onecontroller.features.tourguide.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.all_in_onecontroller.R;
import com.example.all_in_onecontroller.databinding.FragmentTourMoreBinding;
import com.example.all_in_onecontroller.features.barodalkaga.data.BaroPreferences;
import com.example.all_in_onecontroller.features.shared.SomaliaUiUtils;
import com.example.all_in_onecontroller.features.tourguide.CultureHubActivity;
import com.example.all_in_onecontroller.features.tourguide.PhrasebookActivity;
import com.example.all_in_onecontroller.features.tourguide.TourAboutActivity;
import com.example.all_in_onecontroller.features.tourguide.TourGuideHomeActivity;
import com.example.all_in_onecontroller.features.tourguide.TourSplashActivity;
import com.example.all_in_onecontroller.features.tourguide.TravelEssentialsActivity;
import com.example.all_in_onecontroller.features.tourguide.repository.TourGuideRepository;

/**
 * Tab 5: Profile, Settings & More hub providing Appearance (System/Light/Dark),
 * Language (English/Af-Soomaali), Travel Tips, Culture & History,
 * Somali Phrasebook, Onboarding Replay, and About Somalia Travel Guide.
 */
public class TourMoreFragment extends Fragment {

    private FragmentTourMoreBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentTourMoreBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        refreshLabels();
        updateStats();
        setupAppearanceToggle();
        setupLanguageToggle();

        binding.cardMoreTravelTips.setOnClickListener(v -> {
            SomaliaUiUtils.performHapticClick(v);
            startActivity(new Intent(requireContext(), TravelEssentialsActivity.class));
        });

        binding.cardMoreCulture.setOnClickListener(v -> {
            SomaliaUiUtils.performHapticClick(v);
            startActivity(new Intent(requireContext(), CultureHubActivity.class));
        });

        binding.cardMorePhrasebook.setOnClickListener(v -> {
            SomaliaUiUtils.performHapticClick(v);
            startActivity(new Intent(requireContext(), PhrasebookActivity.class));
        });

        binding.cardMoreOnboarding.setOnClickListener(v -> {
            SomaliaUiUtils.performHapticClick(v);
            Intent intent = new Intent(requireContext(), TourSplashActivity.class);
            intent.putExtra(TourSplashActivity.EXTRA_FORCE_ONBOARDING, true);
            startActivity(intent);
        });

        binding.cardMoreAbout.setOnClickListener(v -> {
            SomaliaUiUtils.performHapticClick(v);
            startActivity(new Intent(requireContext(), TourAboutActivity.class));
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        if (binding != null) {
            refreshLabels();
            updateStats();
        }
    }

    private void refreshLabels() {
        binding.tvMoreTitle.setText(BaroPreferences.tr(requireContext(), "Dejinta & Kale", "More & Settings"));
        binding.tvMoreSubtitle.setText(BaroPreferences.tr(requireContext(),
                "Hagaha Dalxiiska Soomaaliya · Barnaamij Waxbarasho",
                "Somalia Travel Guide · Educational Digital Guide"));
        binding.tvSettingsSectionHeader.setText(BaroPreferences.tr(requireContext(),
                "MUUQAALKA IYO LUUQADDA", "APPEARANCE & LANGUAGE"));
        binding.tvTourAppearanceTitle.setText(BaroPreferences.tr(requireContext(), "Muuqaalka", "Appearance"));
        binding.tvTourAppearanceDesc.setText(BaroPreferences.tr(requireContext(),
                "Dooro iftiin, madow, ama habka caadiga ah ee taleefanka.",
                "Choose Light, Dark, or follow your device system theme."));
        binding.btnTourThemeSystem.setText(BaroPreferences.tr(requireContext(), "Nidaamka", "System"));
        binding.btnTourThemeLight.setText(BaroPreferences.tr(requireContext(), "Iftiin", "Light"));
        binding.btnTourThemeDark.setText(BaroPreferences.tr(requireContext(), "Madow", "Dark"));
        binding.tvTourLanguageTitle.setText(BaroPreferences.tr(requireContext(), "Luuqadda", "Language"));
        binding.tvTourLanguageDesc.setText(BaroPreferences.tr(requireContext(),
                "U beddel qoraallada Ingiriisi ama Af-Soomaali.",
                "Switch interface labels between English and Af-Soomaali."));
        binding.tvResourcesSectionHeader.setText(BaroPreferences.tr(requireContext(),
                "KHEYRAADKA DALXIISKA", "TRAVEL RESOURCES"));
    }

    private void setupAppearanceToggle() {
        int savedMode = BaroPreferences.getThemeMode(requireContext());
        if (savedMode == BaroPreferences.THEME_LIGHT) {
            binding.toggleTourTheme.check(R.id.btnTourThemeLight);
        } else if (savedMode == BaroPreferences.THEME_DARK) {
            binding.toggleTourTheme.check(R.id.btnTourThemeDark);
        } else {
            binding.toggleTourTheme.check(R.id.btnTourThemeSystem);
        }

        binding.toggleTourTheme.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked) return;
            SomaliaUiUtils.performHapticClick(group);
            int targetMode = BaroPreferences.THEME_SYSTEM;
            if (checkedId == R.id.btnTourThemeLight) targetMode = BaroPreferences.THEME_LIGHT;
            else if (checkedId == R.id.btnTourThemeDark) targetMode = BaroPreferences.THEME_DARK;

            if (targetMode != BaroPreferences.getThemeMode(requireContext())) {
                BaroPreferences.setThemeMode(requireContext(), targetMode);
            }
        });
    }

    private void setupLanguageToggle() {
        if (BaroPreferences.isEnglish(requireContext())) {
            binding.toggleTourLanguage.check(R.id.btnTourLangEnglish);
        } else {
            binding.toggleTourLanguage.check(R.id.btnTourLangSomali);
        }

        binding.toggleTourLanguage.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked) return;
            SomaliaUiUtils.performHapticClick(group);
            String targetLang = (checkedId == R.id.btnTourLangEnglish)
                    ? BaroPreferences.LANG_ENGLISH
                    : BaroPreferences.LANG_SOMALI;

            if (!targetLang.equals(BaroPreferences.getLanguage(requireContext()))) {
                BaroPreferences.setLanguage(requireContext(), targetLang);
                refreshLabels();
                updateStats();
                if (getActivity() instanceof TourGuideHomeActivity) {
                    ((TourGuideHomeActivity) getActivity()).refreshBottomNavLabels();
                }
                Toast.makeText(requireContext(),
                        BaroPreferences.tr(requireContext(),
                                "Luuqadda waxaa loo beddelay Af-Soomaali",
                                "Language switched to English"),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateStats() {
        TourGuideRepository repo = TourGuideRepository.getInstance(requireContext());
        int destCount = repo.getAllDestinations().size();
        int favCount = repo.getFavoriteDestinations().size();
        int tipCount = repo.getAllTravelTips().size();
        binding.tvMoreStats.setText(BaroPreferences.tr(requireContext(),
                destCount + " goobood oo sugan · " + favCount + " kaydsan · " + tipCount + " talo safar oo offline ah.",
                destCount + " verified destinations · " + favCount + " saved · " + tipCount + " travel tips available offline."));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
