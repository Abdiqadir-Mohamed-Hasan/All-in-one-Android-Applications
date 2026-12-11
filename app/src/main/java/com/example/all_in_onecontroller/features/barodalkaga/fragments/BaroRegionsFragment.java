package com.example.all_in_onecontroller.features.barodalkaga.fragments;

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
import com.example.all_in_onecontroller.databinding.FragmentBaroRegionsBinding;
import com.example.all_in_onecontroller.features.barodalkaga.BaroQuizActivity;
import com.example.all_in_onecontroller.features.barodalkaga.RegionDetailActivity;
import com.example.all_in_onecontroller.features.barodalkaga.RegionsListActivity;
import com.example.all_in_onecontroller.features.barodalkaga.adapter.JsonRegionAdapter;
import com.example.all_in_onecontroller.features.barodalkaga.data.BaroPreferences;
import com.example.all_in_onecontroller.features.barodalkaga.data.BaroQuizBank;
import com.example.all_in_onecontroller.features.barodalkaga.data.SomaliaJsonRepository;
import com.example.all_in_onecontroller.features.barodalkaga.model.SomaliaContentModels.JsonRegion;
import com.example.all_in_onecontroller.features.shared.SomaliaUiUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class BaroRegionsFragment extends Fragment {

    private FragmentBaroRegionsBinding binding;
    private JsonRegionAdapter adapter;
    private List<JsonRegion> allRegions;
    private String selectedZone = "ALL";
    private String searchQuery = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentBaroRegionsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.tvBaroRegionsTitle.setText(BaroPreferences.tr(requireContext(),
                "18-ka Gobol ee Soomaaliya", "18 Regions of Somalia"));
        binding.tilSearchRegions.setHint(BaroPreferences.tr(requireContext(),
                "Raadi gobol, caasimad, ama degmo...", "Search region, capital, or district..."));
        binding.tvQuizGobolladaTitle.setText(BaroPreferences.tr(requireContext(),
                "Bilow Imtixaanka Gobollada", "Start Regions Quiz"));
        binding.tvQuizGobolladaSub.setText(BaroPreferences.tr(requireContext(),
                "Tijaabi aqoontaada ku saabsan 18-ka gobol, caasimadaha iyo degmooyinka.",
                "Test your knowledge of Somalia's 18 regions, capitals, and districts."));

        allRegions = SomaliaJsonRepository.getInstance(requireContext()).getRegions();
        adapter = new JsonRegionAdapter(new ArrayList<>(), region -> {
            Intent intent = new Intent(requireContext(), RegionDetailActivity.class);
            intent.putExtra(RegionsListActivity.EXTRA_REGION_NAME, region.region);
            startActivity(intent);
        });
        binding.rvBaroRegions.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvBaroRegions.setAdapter(adapter);

        setupSearch();
        setupChips();
        applyFilters();

        binding.cardQuizGobollada.setOnClickListener(v -> {
            SomaliaUiUtils.performHapticClick(v);
            BaroQuizActivity.start(requireContext(), BaroQuizBank.TOPIC_GOBOLLADA);
        });
    }

    private void setupSearch() {
        binding.etSearchBaroRegions.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchQuery = s != null ? s.toString().trim().toLowerCase(Locale.US) : "";
                applyFilters();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void setupChips() {
        binding.chipGroupBaroZones.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            SomaliaUiUtils.performHapticClick(group);
            int id = checkedIds.get(0);
            if (id == R.id.chipZoneNorth) selectedZone = "Waqooyi";
            else if (id == R.id.chipZoneCentral) selectedZone = "Bartamaha";
            else if (id == R.id.chipZoneSouth) selectedZone = "Koonfur";
            else selectedZone = "ALL";
            applyFilters();
        });
    }

    private void applyFilters() {
        if (binding == null) return;
        List<JsonRegion> filtered = new ArrayList<>();
        int districtTotal = 0;

        for (JsonRegion r : allRegions) {
            boolean matchesZone = "ALL".equals(selectedZone) || r.zone.equalsIgnoreCase(selectedZone);
            boolean matchesQuery = searchQuery.isEmpty()
                    || r.region.toLowerCase(Locale.US).contains(searchQuery)
                    || r.capital.toLowerCase(Locale.US).contains(searchQuery)
                    || containsDistrict(r.districts, searchQuery);

            if (matchesZone && matchesQuery) {
                filtered.add(r);
                districtTotal += r.districtCount;
            }
        }

        adapter.updateList(filtered);
        binding.tvBaroRegionsCount.setText(filtered.size() + " Gobol • " + districtTotal + " Degmo");
        binding.tvBaroRegionsEmpty.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
        binding.rvBaroRegions.setVisibility(filtered.isEmpty() ? View.GONE : View.VISIBLE);
    }

    private boolean containsDistrict(List<String> districts, String q) {
        for (String d : districts) {
            if (d.toLowerCase(Locale.US).contains(q)) return true;
        }
        return false;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
