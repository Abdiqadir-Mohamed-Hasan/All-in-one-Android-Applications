package com.example.all_in_onecontroller.features.barodalkaga.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.all_in_onecontroller.R;
import com.example.all_in_onecontroller.databinding.FragmentBaroSettingsBinding;
import com.example.all_in_onecontroller.features.barodalkaga.BaroDalkagaActivity;
import com.example.all_in_onecontroller.features.barodalkaga.data.BaroPreferences;
import com.example.all_in_onecontroller.features.shared.SomaliaUiUtils;

/**
 * Settings Tab for Baro Dalkaga:
 * - Appearance: System / Light / Dark Mode
 * - Language: Af-Soomaali / English
 */
public class BaroSettingsFragment extends Fragment {

    private FragmentBaroSettingsBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentBaroSettingsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        refreshLabels();
        setupThemeToggle();
        setupLanguageToggle();
    }

    private void refreshLabels() {
        binding.tvSettingsTitle.setText(BaroPreferences.tr(requireContext(), "Dejinta", "Settings"));
        binding.tvSettingsSubtitle.setText(BaroPreferences.tr(requireContext(),
                "Habee muuqaalka iyo luuqadda app-ka.",
                "Customize the app appearance and language."));
        binding.tvAppearanceHeader.setText(BaroPreferences.tr(requireContext(), "Muuqaalka", "Appearance"));
        binding.tvAppearanceDesc.setText(BaroPreferences.tr(requireContext(),
                "Dooro iftiin, madow, ama habka caadiga ah ee taleefanka.",
                "Choose Light, Dark, or follow your device system theme."));
        binding.btnThemeSystem.setText(BaroPreferences.tr(requireContext(), "Nidaamka", "System"));
        binding.btnThemeLight.setText(BaroPreferences.tr(requireContext(), "Iftiin", "Light"));
        binding.btnThemeDark.setText(BaroPreferences.tr(requireContext(), "Madow", "Dark"));
        binding.tvLanguageHeader.setText(BaroPreferences.tr(requireContext(), "Luuqadda", "Language"));
        binding.tvLanguageDesc.setText(BaroPreferences.tr(requireContext(),
                "U beddel qoraallada Af-Soomaali ama Ingiriisi.",
                "Switch interface labels between Somali and English."));
        binding.tvAboutAppBody.setText(BaroPreferences.tr(requireContext(),
                "Baro taariikhda, 18-ka gobol, 93-da degmo, halgamaayaasha, madaxweynayaasha, dhaqanka iyo afka Soomaaliya adigoo adeegsanaya xog sugan iyo imtixaanno.",
                "Explore Somalia's history, 18 regions, 93 districts, national heroes, presidents, culture, and language with verified information and interactive quizzes."));
    }

    private void setupThemeToggle() {
        int savedMode = BaroPreferences.getThemeMode(requireContext());
        if (savedMode == BaroPreferences.THEME_LIGHT) {
            binding.toggleThemeGroup.check(R.id.btnThemeLight);
        } else if (savedMode == BaroPreferences.THEME_DARK) {
            binding.toggleThemeGroup.check(R.id.btnThemeDark);
        } else {
            binding.toggleThemeGroup.check(R.id.btnThemeSystem);
        }

        binding.toggleThemeGroup.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked) return;
            SomaliaUiUtils.performHapticClick(group);
            int targetMode = BaroPreferences.THEME_SYSTEM;
            if (checkedId == R.id.btnThemeLight) targetMode = BaroPreferences.THEME_LIGHT;
            else if (checkedId == R.id.btnThemeDark) targetMode = BaroPreferences.THEME_DARK;

            if (targetMode != BaroPreferences.getThemeMode(requireContext())) {
                BaroPreferences.setThemeMode(requireContext(), targetMode);
            }
        });
    }

    private void setupLanguageToggle() {
        if (BaroPreferences.isEnglish(requireContext())) {
            binding.toggleLanguageGroup.check(R.id.btnLangEnglish);
        } else {
            binding.toggleLanguageGroup.check(R.id.btnLangSomali);
        }

        binding.toggleLanguageGroup.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked) return;
            SomaliaUiUtils.performHapticClick(group);
            String targetLang = (checkedId == R.id.btnLangEnglish)
                    ? BaroPreferences.LANG_ENGLISH
                    : BaroPreferences.LANG_SOMALI;

            if (!targetLang.equals(BaroPreferences.getLanguage(requireContext()))) {
                BaroPreferences.setLanguage(requireContext(), targetLang);
                refreshLabels();
                if (getActivity() instanceof BaroDalkagaActivity) {
                    ((BaroDalkagaActivity) getActivity()).refreshBottomNavLabels();
                }
                Toast.makeText(requireContext(),
                        BaroPreferences.tr(requireContext(),
                                "Luuqadda waxaa loo beddelay Af-Soomaali",
                                "Language switched to English"),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
