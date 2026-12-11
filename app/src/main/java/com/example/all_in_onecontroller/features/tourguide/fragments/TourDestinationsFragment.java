package com.example.all_in_onecontroller.features.tourguide.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.all_in_onecontroller.R;
import com.example.all_in_onecontroller.databinding.FragmentTourDestinationsBinding;
import com.example.all_in_onecontroller.features.shared.SomaliaUiUtils;
import com.example.all_in_onecontroller.features.tourguide.AttractionDetailActivity;
import com.example.all_in_onecontroller.features.tourguide.adapter.DestinationListAdapter;
import com.example.all_in_onecontroller.features.tourguide.model.TourGuideModels.Destination;
import com.example.all_in_onecontroller.features.tourguide.repository.TourGuideRepository;

import java.util.ArrayList;
import java.util.List;

/**
 * Explore Screen with SQLite live search + Category & Region filtering + Clear Filters empty state.
 */
public class TourDestinationsFragment extends Fragment {

    private static final String ARG_CATEGORY = "arg_cat";
    private static final String ARG_REGION = "arg_reg";
    private static final String ARG_FOCUS_SEARCH = "arg_focus_search";

    private FragmentTourDestinationsBinding binding;
    private DestinationListAdapter adapter;
    private TourGuideRepository repo;

    private String selectedCategory = "All";
    private String selectedRegion = "All Regions";
    private String searchQuery = "";

    public static TourDestinationsFragment newInstance(String category, String region, boolean focusSearch) {
        TourDestinationsFragment f = new TourDestinationsFragment();
        Bundle b = new Bundle();
        if (category != null) b.putString(ARG_CATEGORY, category);
        if (region != null) b.putString(ARG_REGION, region);
        b.putBoolean(ARG_FOCUS_SEARCH, focusSearch);
        f.setArguments(b);
        return f;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentTourDestinationsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        repo = TourGuideRepository.getInstance(requireContext());

        adapter = new DestinationListAdapter(new ArrayList<>(), destination -> {
            Intent intent = new Intent(requireContext(), AttractionDetailActivity.class);
            intent.putExtra(AttractionDetailActivity.EXTRA_DESTINATION_ID, destination.id);
            startActivity(intent);
        }, null);
        binding.rvTourDestinations.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvTourDestinations.setAdapter(adapter);

        applyInitialArgs();
        setupSearch();
        setupChips();

        binding.btnClearExploreFilters.setOnClickListener(v -> {
            SomaliaUiUtils.performHapticClick(v);
            selectedCategory = "All";
            selectedRegion = "All Regions";
            searchQuery = "";
            binding.etSearchDestinations.setText("");
            binding.chipPlacesAll.setChecked(true);
            binding.chipRegionAll.setChecked(true);
            applyFilters();
        });

        applyFilters();
    }

    @Override
    public void onResume() {
        super.onResume();
        applyFilters();
    }

    private void applyInitialArgs() {
        Bundle args = getArguments();
        if (args == null) return;
        String cat = args.getString(ARG_CATEGORY);
        if (cat != null) {
            selectedCategory = cat;
            if ("Beaches".equalsIgnoreCase(cat)) binding.chipPlacesBeaches.setChecked(true);
            else if ("Historical Places".equalsIgnoreCase(cat)) binding.chipPlacesHistory.setChecked(true);
            else if ("Mountains & Nature".equalsIgnoreCase(cat)) binding.chipPlacesNature.setChecked(true);
            else if ("National Parks".equalsIgnoreCase(cat)) binding.chipPlacesParks.setChecked(true);
            else if ("Cities & Landmarks".equalsIgnoreCase(cat)) binding.chipPlacesCities.setChecked(true);
        }
        String reg = args.getString(ARG_REGION);
        if (reg != null) {
            selectedRegion = reg;
            if ("Banaadir".equalsIgnoreCase(reg)) binding.chipRegionBanaadir.setChecked(true);
            else if ("Somaliland".equalsIgnoreCase(reg)) binding.chipRegionSomaliland.setChecked(true);
            else if ("Puntland".equalsIgnoreCase(reg)) binding.chipRegionPuntland.setChecked(true);
            else if ("Jubaland".equalsIgnoreCase(reg)) binding.chipRegionJubaland.setChecked(true);
            else if ("Lower Shabelle".equalsIgnoreCase(reg)) binding.chipRegionLowerShabelle.setChecked(true);
            else if ("Sanaag".equalsIgnoreCase(reg)) binding.chipRegionSanaag.setChecked(true);
        }
        if (args.getBoolean(ARG_FOCUS_SEARCH, false)) {
            binding.etSearchDestinations.requestFocus();
        }
    }

    private void setupSearch() {
        binding.etSearchDestinations.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchQuery = s != null ? s.toString().trim() : "";
                applyFilters();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void setupChips() {
        binding.chipGroupPlaces.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            SomaliaUiUtils.performHapticClick(group);
            int id = checkedIds.get(0);
            if (id == R.id.chipPlacesBeaches) selectedCategory = "Beaches";
            else if (id == R.id.chipPlacesHistory) selectedCategory = "Historical Places";
            else if (id == R.id.chipPlacesNature) selectedCategory = "Mountains & Nature";
            else if (id == R.id.chipPlacesParks) selectedCategory = "National Parks";
            else if (id == R.id.chipPlacesCities) selectedCategory = "Cities & Landmarks";
            else selectedCategory = "All";
            applyFilters();
        });

        binding.chipGroupRegions.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            SomaliaUiUtils.performHapticClick(group);
            int id = checkedIds.get(0);
            if (id == R.id.chipRegionBanaadir) selectedRegion = "Banaadir";
            else if (id == R.id.chipRegionSomaliland) selectedRegion = "Somaliland";
            else if (id == R.id.chipRegionPuntland) selectedRegion = "Puntland";
            else if (id == R.id.chipRegionJubaland) selectedRegion = "Jubaland";
            else if (id == R.id.chipRegionLowerShabelle) selectedRegion = "Lower Shabelle";
            else if (id == R.id.chipRegionSanaag) selectedRegion = "Sanaag";
            else selectedRegion = "All Regions";
            applyFilters();
        });
    }

    private void applyFilters() {
        if (binding == null) return;
        List<Destination> filtered = repo.searchAndFilter(searchQuery, selectedCategory, selectedRegion);
        adapter.updateList(filtered);
        binding.tvPlacesCount.setText(filtered.size() + (filtered.size() == 1 ? " Destination" : " Destinations"));
        binding.layoutPlacesEmpty.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
        binding.rvTourDestinations.setVisibility(filtered.isEmpty() ? View.GONE : View.VISIBLE);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
