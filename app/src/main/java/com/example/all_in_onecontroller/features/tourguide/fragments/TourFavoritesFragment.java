package com.example.all_in_onecontroller.features.tourguide.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.all_in_onecontroller.R;
import com.example.all_in_onecontroller.databinding.FragmentTourFavoritesBinding;
import com.example.all_in_onecontroller.features.shared.SomaliaUiUtils;
import com.example.all_in_onecontroller.features.tourguide.AttractionDetailActivity;
import com.example.all_in_onecontroller.features.tourguide.TourGuideHomeActivity;
import com.example.all_in_onecontroller.features.tourguide.adapter.DestinationListAdapter;
import com.example.all_in_onecontroller.features.tourguide.model.TourGuideModels.Destination;
import com.example.all_in_onecontroller.features.tourguide.repository.TourGuideRepository;
import com.google.android.material.snackbar.Snackbar;

import java.util.List;

/**
 * Tab 4: Favorites Screen backed by SQLite favorites table with Undo Snackbar.
 */
public class TourFavoritesFragment extends Fragment {

    private FragmentTourFavoritesBinding binding;
    private DestinationListAdapter adapter;
    private TourGuideRepository repository;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentTourFavoritesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        repository = TourGuideRepository.getInstance(requireContext());

        adapter = new DestinationListAdapter(
                new java.util.ArrayList<>(),
                destination -> {
                    Intent intent = new Intent(requireContext(), AttractionDetailActivity.class);
                    intent.putExtra(AttractionDetailActivity.EXTRA_DESTINATION_ID, destination.id);
                    startActivity(intent);
                },
                (destination, isFavorite) -> {
                    loadFavorites();
                    if (!isFavorite && binding != null) {
                        Snackbar.make(binding.getRoot(), "Removed " + destination.name, Snackbar.LENGTH_LONG)
                                .setAction("Undo", v -> {
                                    repository.setFavorite(destination.id, true);
                                    loadFavorites();
                                })
                                .show();
                    }
                }
        );

        binding.rvFavorites.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvFavorites.setAdapter(adapter);

        binding.btnExploreFromFavorites.setOnClickListener(v -> {
            SomaliaUiUtils.performHapticClick(v);
            if (getActivity() instanceof TourGuideHomeActivity) {
                ((TourGuideHomeActivity) getActivity()).switchToTab(R.id.nav_tour_explore);
            }
        });

        loadFavorites();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (binding != null) {
            loadFavorites();
        }
    }

    private void loadFavorites() {
        List<Destination> saved = repository.getFavoriteDestinations();
        adapter.updateList(saved);
        boolean empty = saved.isEmpty();
        binding.layoutFavoritesEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        binding.rvFavorites.setVisibility(empty ? View.GONE : View.VISIBLE);
        binding.tvFavoritesSubtitle.setText(empty
                ? "Stored locally for offline access"
                : saved.size() + (saved.size() == 1 ? " place saved offline" : " places saved offline"));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
