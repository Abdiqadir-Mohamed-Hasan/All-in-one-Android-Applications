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
import androidx.recyclerview.widget.PagerSnapHelper;

import com.example.all_in_onecontroller.databinding.FragmentTourExploreBinding;
import com.example.all_in_onecontroller.features.shared.SomaliaUiUtils;
import com.example.all_in_onecontroller.features.tourguide.AttractionDetailActivity;
import com.example.all_in_onecontroller.features.tourguide.TourGuideHomeActivity;
import com.example.all_in_onecontroller.features.tourguide.TravelEssentialsActivity;
import com.example.all_in_onecontroller.features.tourguide.adapter.DestinationCarouselAdapter;
import com.example.all_in_onecontroller.features.tourguide.adapter.DestinationListAdapter;
import com.example.all_in_onecontroller.features.tourguide.model.TourGuideModels.Destination;
import com.example.all_in_onecontroller.features.tourguide.repository.TourGuideRepository;

import java.util.Calendar;
import java.util.List;

/**
 * Home Screen for Somalia Travel Guide:
 * Personalized welcome, Search bar, Featured carousel, Categories, Popular, Regions, Recently Added, Travel Tips.
 */
public class TourExploreFragment extends Fragment {

    private FragmentTourExploreBinding binding;
    private DestinationCarouselAdapter featuredAdapter;
    private DestinationListAdapter popularAdapter;
    private DestinationListAdapter recentAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentTourExploreBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        setupGreeting();
        setupLists();
        setupActions();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (featuredAdapter != null) featuredAdapter.notifyDataSetChanged();
        if (popularAdapter != null) popularAdapter.notifyDataSetChanged();
        if (recentAdapter != null) recentAdapter.notifyDataSetChanged();
    }

    private void setupGreeting() {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        String greeting = hour < 12 ? "Subax wanaagsan • Good morning"
                : (hour < 18 ? "Galab wanaagsan • Good afternoon" : "Habeen wanaagsan • Good evening");
        binding.tvWelcomeGreeting.setText(greeting);
    }

    private void setupLists() {
        TourGuideRepository repo = TourGuideRepository.getInstance(requireContext());

        featuredAdapter = new DestinationCarouselAdapter(repo.getFeaturedDestinations(), this::openDetail);
        binding.rvFeaturedCarousel.setLayoutManager(
                new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        binding.rvFeaturedCarousel.setAdapter(featuredAdapter);
        new PagerSnapHelper().attachToRecyclerView(binding.rvFeaturedCarousel);

        List<Destination> popular = repo.getPopularDestinations();
        popularAdapter = new DestinationListAdapter(
                popular.subList(0, Math.min(4, popular.size())), this::openDetail, null);
        binding.rvPopularDestinations.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvPopularDestinations.setAdapter(popularAdapter);

        List<Destination> recent = repo.getRecentDestinations();
        recentAdapter = new DestinationListAdapter(
                recent.subList(0, Math.min(3, recent.size())), this::openDetail, null);
        binding.rvRecentDestinations.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvRecentDestinations.setAdapter(recentAdapter);
    }

    private void setupActions() {
        binding.btnBackTourExplore.setOnClickListener(v -> {
            SomaliaUiUtils.performHapticClick(v);
            requireActivity().finish();
        });

        binding.cardHomeSearchBar.setOnClickListener(v -> {
            SomaliaUiUtils.performHapticClick(v);
            openExplore(null, null, true);
        });

        binding.btnSeeAllFeatured.setOnClickListener(v -> {
            SomaliaUiUtils.performHapticClick(v);
            openExplore(null, null, false);
        });

        // Category shortcuts
        binding.chipHomeBeaches.setOnClickListener(v -> openExplore("Beaches", null, false));
        binding.chipHomeHistory.setOnClickListener(v -> openExplore("Historical Places", null, false));
        binding.chipHomeNature.setOnClickListener(v -> openExplore("Mountains & Nature", null, false));
        binding.chipHomeParks.setOnClickListener(v -> openExplore("National Parks", null, false));
        binding.chipHomeCities.setOnClickListener(v -> openExplore("Cities & Landmarks", null, false));

        // Region shortcuts
        binding.chipRegBanaadir.setOnClickListener(v -> openExplore(null, "Banaadir", false));
        binding.chipRegSomaliland.setOnClickListener(v -> openExplore(null, "Somaliland", false));
        binding.chipRegPuntland.setOnClickListener(v -> openExplore(null, "Puntland", false));
        binding.chipRegJubaland.setOnClickListener(v -> openExplore(null, "Jubaland", false));
        binding.chipRegLowerShabelle.setOnClickListener(v -> openExplore(null, "Lower Shabelle", false));
        binding.chipRegSanaag.setOnClickListener(v -> openExplore(null, "Sanaag", false));

        binding.cardTravelEssentials.setOnClickListener(v -> {
            SomaliaUiUtils.performHapticClick(v);
            startActivity(new Intent(requireContext(), TravelEssentialsActivity.class));
        });
    }

    private void openExplore(String category, String region, boolean focusSearch) {
        if (getActivity() instanceof TourGuideHomeActivity) {
            ((TourGuideHomeActivity) getActivity()).openExploreWithFilter(category, region, focusSearch);
        }
    }

    private void openDetail(Destination destination) {
        Intent intent = new Intent(requireContext(), AttractionDetailActivity.class);
        intent.putExtra(AttractionDetailActivity.EXTRA_DESTINATION_ID, destination.id);
        startActivity(intent);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
