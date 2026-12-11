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

import com.example.all_in_onecontroller.R;
import com.example.all_in_onecontroller.databinding.FragmentBaroHomeBinding;
import com.example.all_in_onecontroller.features.barodalkaga.BaroDalkagaActivity;
import com.example.all_in_onecontroller.features.barodalkaga.RegionDetailActivity;
import com.example.all_in_onecontroller.features.barodalkaga.RegionsListActivity;
import com.example.all_in_onecontroller.features.barodalkaga.adapter.JsonRegionAdapter;
import com.example.all_in_onecontroller.features.barodalkaga.data.BaroPreferences;
import com.example.all_in_onecontroller.features.barodalkaga.data.SomaliaJsonRepository;
import com.example.all_in_onecontroller.features.barodalkaga.model.SomaliaContentModels.JsonRegion;
import com.example.all_in_onecontroller.features.shared.SomaliaUiUtils;

import java.util.List;

public class BaroHomeFragment extends Fragment {

    private FragmentBaroHomeBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentBaroHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.tvBaroSubtitle.setText("Learn about Somalia");
        binding.tvMapTitle.setText(BaroPreferences.tr(requireContext(), "Khariidadda Soomaaliya", "Map of Somalia"));
        binding.tvMapHint.setText(BaroPreferences.tr(requireContext(),
                "Taabo gobol kasta ama fidi khariidadda si aad u eegto 18-ka gobol.",
                "Tap any region or pinch to zoom across all 18 regions."));
        binding.tvHomeRegionsHeader.setText(BaroPreferences.tr(requireContext(), "Gobollada Soomaaliya", "Regions of Somalia"));
        binding.btnSeeAllRegionsHome.setText(BaroPreferences.tr(requireContext(), "Eeg dhammaan", "See all"));

        List<JsonRegion> regions = SomaliaJsonRepository.getInstance(requireContext()).getRegions();
        JsonRegionAdapter adapter = new JsonRegionAdapter(regions, this::openRegionDetail);
        binding.rvHomeRegions.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvHomeRegions.setAdapter(adapter);

        binding.btnBackBaroHome.setOnClickListener(v -> {
            SomaliaUiUtils.performHapticClick(v);
            requireActivity().finish();
        });

        binding.ivSomaliaMapHome.setOnRegionClickListener((regionName, regionId) -> {
            SomaliaUiUtils.performHapticClick(binding.ivSomaliaMapHome);
            Intent intent = new Intent(requireContext(), RegionDetailActivity.class);
            intent.putExtra(RegionsListActivity.EXTRA_REGION_NAME, regionName);
            startActivity(intent);
        });

        binding.btnSeeAllRegionsHome.setOnClickListener(v -> {
            SomaliaUiUtils.performHapticClick(v);
            if (getActivity() instanceof BaroDalkagaActivity) {
                ((BaroDalkagaActivity) getActivity()).switchToTab(R.id.nav_baro_regions);
            }
        });
    }

    private void openRegionDetail(JsonRegion region) {
        Intent intent = new Intent(requireContext(), RegionDetailActivity.class);
        intent.putExtra(RegionsListActivity.EXTRA_REGION_NAME, region.region);
        startActivity(intent);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
