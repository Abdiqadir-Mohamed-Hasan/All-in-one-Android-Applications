package com.example.all_in_onecontroller.features.barodalkaga.fragments;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.all_in_onecontroller.R;
import com.example.all_in_onecontroller.databinding.FragmentBaroHistoryBinding;
import com.example.all_in_onecontroller.features.barodalkaga.BaroQuizActivity;
import com.example.all_in_onecontroller.features.barodalkaga.data.BaroPreferences;
import com.example.all_in_onecontroller.features.barodalkaga.data.BaroQuizBank;
import com.example.all_in_onecontroller.features.barodalkaga.data.SomaliaJsonRepository;
import com.example.all_in_onecontroller.features.barodalkaga.model.SomaliaContentModels.HistoryStage;
import com.example.all_in_onecontroller.features.barodalkaga.model.SomaliaContentModels.SomaliHero;
import com.example.all_in_onecontroller.features.barodalkaga.model.SomaliaContentModels.SomaliPresident;
import com.example.all_in_onecontroller.features.shared.SomaliaStoryAdapter;
import com.example.all_in_onecontroller.features.shared.SomaliaUiUtils;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;

/**
 * Taariikhda Tab with 3 direct, high-contrast Material 3 buttons (Marxaladaha, Halgamaayaasha,
 * Madaxweynayaasha) bound directly to a RecyclerView plus a bottom topic-picker Quiz CTA.
 */
public class BaroHistoryFragment extends Fragment {

    private static final int SECTION_STAGES = 0;
    private static final int SECTION_HEROES = 1;
    private static final int SECTION_PRESIDENTS = 2;

    private FragmentBaroHistoryBinding binding;
    private SomaliaStoryAdapter storyAdapter;
    private SomaliaJsonRepository repo;
    private int activeSection = SECTION_STAGES;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentBaroHistoryBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        repo = SomaliaJsonRepository.getInstance(requireContext());

        binding.tvHistoryTabTitle.setText(BaroPreferences.tr(requireContext(),
                "Taariikhda Soomaaliya", "History of Somalia"));
        binding.btnHistoryStages.setText(BaroPreferences.tr(requireContext(),
                "Marxaladaha", "Eras (8)"));
        binding.btnHistoryHeroes.setText(BaroPreferences.tr(requireContext(),
                "Halgamaayaal", "Heroes (5)"));
        binding.btnHistoryPresidents.setText(BaroPreferences.tr(requireContext(),
                "Madaxweyne", "Presidents"));

        binding.tvQuizHistoryTitle.setText(BaroPreferences.tr(requireContext(),
                "Bilow Imtixaanka Taariikhda", "Start History Quiz"));
        binding.tvQuizHistorySub.setText(BaroPreferences.tr(requireContext(),
                "Dooro mawduuca: Marxaladaha, Halgamaayaasha, ama Madaxweynayaashii.",
                "Choose a topic: Historical Eras, National Heroes, or Presidents."));

        storyAdapter = new SomaliaStoryAdapter(new ArrayList<>());
        binding.rvHistoryContent.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvHistoryContent.setAdapter(storyAdapter);

        binding.btnHistoryStages.setOnClickListener(v -> {
            SomaliaUiUtils.performHapticClick(v);
            selectSection(SECTION_STAGES);
        });

        binding.btnHistoryHeroes.setOnClickListener(v -> {
            SomaliaUiUtils.performHapticClick(v);
            selectSection(SECTION_HEROES);
        });

        binding.btnHistoryPresidents.setOnClickListener(v -> {
            SomaliaUiUtils.performHapticClick(v);
            selectSection(SECTION_PRESIDENTS);
        });

        binding.cardQuizTaariikhda.setOnClickListener(v -> {
            SomaliaUiUtils.performHapticClick(v);
            showHistoryQuizTopicPicker();
        });

        selectSection(activeSection);
    }

    private void selectSection(int section) {
        activeSection = section;
        styleTabButton(binding.btnHistoryStages, section == SECTION_STAGES);
        styleTabButton(binding.btnHistoryHeroes, section == SECTION_HEROES);
        styleTabButton(binding.btnHistoryPresidents, section == SECTION_PRESIDENTS);

        List<SomaliaStoryAdapter.StoryItem> stories = new ArrayList<>();
        if (section == SECTION_HEROES) {
            for (SomaliHero h : repo.getHeroes()) {
                stories.add(new SomaliaStoryAdapter.StoryItem(
                        h.order, "Halgamaayaasha Gobannimo-doonka", h.era, h.name, h.biography, h.imageUrl, false, "hero"));
            }
        } else if (section == SECTION_PRESIDENTS) {
            for (SomaliPresident p : repo.getPresidents()) {
                stories.add(new SomaliaStoryAdapter.StoryItem(
                        p.order, "Madaxweynayaashii Soomaaliya", p.term, p.name, p.biography, p.imageUrl, false, "president"));
            }
        } else {
            for (HistoryStage s : repo.getHistoryStages()) {
                stories.add(new SomaliaStoryAdapter.StoryItem(
                        s.stageNumber, "Taariikhda Soomaaliya", s.period, s.title, s.content, s.imageUrl, true, "history"));
            }
        }

        storyAdapter.updateItems(stories);
        binding.rvHistoryContent.scrollToPosition(0);
    }

    private void styleTabButton(MaterialButton btn, boolean selected) {
        int bgColor = ContextCompat.getColor(requireContext(),
                selected ? R.color.somalia_primary : R.color.somalia_surface_card);
        int textColor = ContextCompat.getColor(requireContext(),
                selected ? R.color.somalia_on_primary : R.color.somalia_on_surface);
        int strokeColor = ContextCompat.getColor(requireContext(),
                selected ? R.color.somalia_primary : R.color.somalia_outline_variant);

        btn.setBackgroundTintList(ColorStateList.valueOf(bgColor));
        btn.setTextColor(textColor);
        btn.setStrokeColor(ColorStateList.valueOf(strokeColor));
    }

    private void showHistoryQuizTopicPicker() {
        String[] topics = new String[]{
                "Marxaladaha (Taariikhda)",
                "Halgamaayaasha",
                "Madaxweynayaashii"
        };

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(BaroPreferences.tr(requireContext(),
                        "Dooro Mawduuca Imtixaanka", "Choose History Quiz Topic"))
                .setItems(topics, (dialog, which) -> {
                    if (which == 0) {
                        BaroQuizActivity.start(requireContext(), BaroQuizBank.TOPIC_MARXALADAHA);
                    } else if (which == 1) {
                        BaroQuizActivity.start(requireContext(), BaroQuizBank.TOPIC_HALGAMAAYAASHA);
                    } else {
                        BaroQuizActivity.start(requireContext(), BaroQuizBank.TOPIC_MADAXWEYNAYAASHA);
                    }
                })
                .setNegativeButton(BaroPreferences.tr(requireContext(), "Ka Noqo", "Cancel"), null)
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
