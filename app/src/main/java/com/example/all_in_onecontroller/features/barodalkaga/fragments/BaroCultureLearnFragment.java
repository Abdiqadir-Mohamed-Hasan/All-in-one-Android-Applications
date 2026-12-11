package com.example.all_in_onecontroller.features.barodalkaga.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.all_in_onecontroller.databinding.FragmentBaroCultureLearnBinding;
import com.example.all_in_onecontroller.features.barodalkaga.BaroQuizActivity;
import com.example.all_in_onecontroller.features.barodalkaga.LearnSomaliActivity;
import com.example.all_in_onecontroller.features.barodalkaga.data.BaroPreferences;
import com.example.all_in_onecontroller.features.barodalkaga.data.BaroQuizBank;
import com.example.all_in_onecontroller.features.barodalkaga.data.SomaliaJsonRepository;
import com.example.all_in_onecontroller.features.barodalkaga.model.SomaliaContentModels.CultureCategory;
import com.example.all_in_onecontroller.features.shared.SomaliaStoryAdapter;
import com.example.all_in_onecontroller.features.shared.SomaliaUiUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Dedicated Dhaqanka (Somali Culture) tab:
 * - Lists all 8 authentic Somali culture categories (tapping opens full BaroStoryDetailActivity)
 * - Bottom card 1: Baro Afka Soomaaliga -> opens LearnSomaliActivity (3D Flashcards & Audio Phrasebook)
 * - Bottom card 2: Start Quiz about Dhaqanka -> opens BaroQuizActivity
 */
public class BaroCultureLearnFragment extends Fragment {

    private FragmentBaroCultureLearnBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentBaroCultureLearnBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.tvCultureTabHeader.setText(BaroPreferences.tr(requireContext(),
                "Dhaqanka iyo Hiddaha", "Somali Culture & Heritage"));
        binding.tvCultureTabSub.setText(BaroPreferences.tr(requireContext(),
                "Suugaanta, martisoorka, xeerka, dharka, cuntada, ciyaaraha iyo farshaxanka.",
                "Poetry, hospitality, Xeer customary law, attire, cuisine, dances, and crafts."));
        binding.tvLearnSomaliCardTitle.setText(BaroPreferences.tr(requireContext(),
                "Baro Afka Soomaaliga", "Learn Somali Language"));
        binding.tvLearnSomaliCardSub.setText(BaroPreferences.tr(requireContext(),
                "Kaararka barashada iyo ku dhawaaqista ereyada Af-Soomaaliga.",
                "Interactive flashcards and audio pronunciation guide."));
        binding.tvQuizCultureTitle.setText(BaroPreferences.tr(requireContext(),
                "Bilow Imtixaanka Dhaqanka", "Start Culture Quiz"));
        binding.tvQuizCultureSub.setText(BaroPreferences.tr(requireContext(),
                "Tijaabi aqoontaada ku saabsan suugaanta, xeerka, cuntada iyo hiddaha.",
                "Test your knowledge of Somali poetry, customs, attire, and cuisine."));

        List<CultureCategory> categories = SomaliaJsonRepository.getInstance(requireContext()).getCultureCategories();
        List<SomaliaStoryAdapter.StoryItem> stories = new ArrayList<>();
        for (CultureCategory c : categories) {
            stories.add(new SomaliaStoryAdapter.StoryItem(
                    c.categoryNumber,
                    "Dhaqanka Soomaaliyeed",
                    "Qaybta " + c.categoryNumber,
                    c.category,
                    c.content,
                    c.imageUrl,
                    false,
                    "culture"
            ));
        }

        binding.rvBaroCulture.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvBaroCulture.setAdapter(new SomaliaStoryAdapter(stories));

        binding.cardOpenLearnSomali.setOnClickListener(v -> {
            SomaliaUiUtils.performHapticClick(v);
            startActivity(new Intent(requireContext(), LearnSomaliActivity.class));
        });

        binding.cardQuizDhaqanka.setOnClickListener(v -> {
            SomaliaUiUtils.performHapticClick(v);
            BaroQuizActivity.start(requireContext(), BaroQuizBank.TOPIC_DHAQANKA);
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
