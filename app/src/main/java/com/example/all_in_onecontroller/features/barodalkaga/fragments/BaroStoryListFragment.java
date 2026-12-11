package com.example.all_in_onecontroller.features.barodalkaga.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.all_in_onecontroller.databinding.FragmentBaroStoryListBinding;
import com.example.all_in_onecontroller.features.barodalkaga.data.SomaliaJsonRepository;
import com.example.all_in_onecontroller.features.barodalkaga.model.SomaliaContentModels.CultureCategory;
import com.example.all_in_onecontroller.features.barodalkaga.model.SomaliaContentModels.HistoryStage;
import com.example.all_in_onecontroller.features.barodalkaga.model.SomaliaContentModels.SomaliHero;
import com.example.all_in_onecontroller.features.barodalkaga.model.SomaliaContentModels.SomaliPresident;
import com.example.all_in_onecontroller.features.shared.SomaliaStoryAdapter;

import java.util.ArrayList;
import java.util.List;

public class BaroStoryListFragment extends Fragment {

    public static final String TYPE_HISTORY = "history";
    public static final String TYPE_HEROES = "heroes";
    public static final String TYPE_PRESIDENTS = "presidents";
    public static final String TYPE_CULTURE = "culture";

    private static final String ARG_TYPE = "arg_story_type";
    private FragmentBaroStoryListBinding binding;

    public static BaroStoryListFragment newInstance(String type) {
        BaroStoryListFragment f = new BaroStoryListFragment();
        Bundle args = new Bundle();
        args.putString(ARG_TYPE, type);
        f.setArguments(args);
        return f;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentBaroStoryListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        String type = getArguments() != null ? getArguments().getString(ARG_TYPE, TYPE_HISTORY) : TYPE_HISTORY;
        SomaliaJsonRepository repo = SomaliaJsonRepository.getInstance(requireContext());
        List<SomaliaStoryAdapter.StoryItem> stories = new ArrayList<>();

        if (TYPE_HEROES.equals(type)) {
            int idx = 1;
            for (SomaliHero h : repo.getHeroes()) {
                stories.add(new SomaliaStoryAdapter.StoryItem(
                        idx++, "Halgamaayaasha Gobannimo-doonka", h.era, h.name, h.biography, h.imageUrl));
            }
        } else if (TYPE_PRESIDENTS.equals(type)) {
            for (SomaliPresident p : repo.getPresidents()) {
                stories.add(new SomaliaStoryAdapter.StoryItem(
                        p.order, "Madaxweynayaashii Soomaaliya", p.term, p.name, p.biography, p.imageUrl));
            }
        } else if (TYPE_CULTURE.equals(type)) {
            for (CultureCategory c : repo.getCultureCategories()) {
                stories.add(new SomaliaStoryAdapter.StoryItem(
                        c.categoryNumber, "Dhaqanka Soomaaliyeed", "Qaybta " + c.categoryNumber, c.category, c.content, c.imageUrl));
            }
        } else {
            for (HistoryStage s : repo.getHistoryStages()) {
                stories.add(new SomaliaStoryAdapter.StoryItem(
                        s.stageNumber, "Taariikhda Soomaaliya", s.period, s.title, s.content, s.imageUrl, true));
            }
        }

        binding.rvStoryList.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvStoryList.setAdapter(new SomaliaStoryAdapter(stories));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
