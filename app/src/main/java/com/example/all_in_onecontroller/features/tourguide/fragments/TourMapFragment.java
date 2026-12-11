package com.example.all_in_onecontroller.features.tourguide.fragments;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.all_in_onecontroller.R;
import com.example.all_in_onecontroller.databinding.FragmentTourMapBinding;
import com.example.all_in_onecontroller.features.shared.SomaliaUiUtils;
import com.example.all_in_onecontroller.features.tourguide.AttractionDetailActivity;
import com.example.all_in_onecontroller.features.tourguide.model.TourGuideModels.Destination;
import com.example.all_in_onecontroller.features.tourguide.repository.TourGuideRepository;
import com.google.android.material.chip.Chip;

import java.util.List;
import java.util.Locale;

/**
 * Tab 3: Interactive Explore Map Screen showing all verified Somali destinations
 * on an offline vector map with preview card and external Google Maps directions.
 */
public class TourMapFragment extends Fragment {

    private FragmentTourMapBinding binding;
    private List<Destination> destinations;
    private Destination selectedDestination;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentTourMapBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        destinations = TourGuideRepository.getInstance(requireContext()).getAllDestinations();
        binding.somaliaTravelMapView.setDestinations(destinations);

        setupQuickChips();

        binding.somaliaTravelMapView.setOnMarkerSelectedListener(dest -> {
            SomaliaUiUtils.performHapticClick(binding.somaliaTravelMapView);
            selectDestination(dest, true);
        });

        binding.btnMapDetails.setOnClickListener(v -> {
            if (selectedDestination == null) return;
            SomaliaUiUtils.performHapticClick(v);
            Intent intent = new Intent(requireContext(), AttractionDetailActivity.class);
            intent.putExtra(AttractionDetailActivity.EXTRA_DESTINATION_ID, selectedDestination.id);
            startActivity(intent);
        });

        binding.btnMapDirections.setOnClickListener(v -> {
            if (selectedDestination == null) return;
            SomaliaUiUtils.performHapticClick(v);
            openDirections(selectedDestination);
        });

        if (!destinations.isEmpty()) {
            selectDestination(destinations.get(0), true);
        }
    }

    private void setupQuickChips() {
        binding.chipGroupMapPins.removeAllViews();
        for (int i = 0; i < destinations.size(); i++) {
            Destination d = destinations.get(i);
            Chip chip = new Chip(requireContext(), null, R.style.Widget_Travel_FilterChip);
            chip.setId(View.generateViewId());
            chip.setTag(d.id);
            chip.setText(d.name);
            chip.setCheckable(true);
            chip.setCheckedIconVisible(false);
            chip.setChipBackgroundColorResource(R.color.selector_travel_chip_bg);
            chip.setTextColor(getResources().getColorStateList(R.color.selector_travel_chip_text, requireContext().getTheme()));
            chip.setOnClickListener(v -> {
                SomaliaUiUtils.performHapticClick(v);
                selectDestination(d, false);
            });
            binding.chipGroupMapPins.addView(chip);
        }
    }

    private void selectDestination(Destination d, boolean syncChip) {
        selectedDestination = d;
        binding.somaliaTravelMapView.setSelectedDestinationId(d.id);

        binding.tvMapPreviewCategory.setText(d.category);
        binding.tvMapPreviewName.setText(d.name);
        binding.tvMapPreviewLocation.setText(d.getLocationLabel());
        String latDir = d.latitude >= 0 ? "N" : "S";
        binding.tvMapPreviewCoords.setText(String.format(Locale.US,
                "%.4f° %s, %.4f° E", Math.abs(d.latitude), latDir, d.longitude));
        SomaliaUiUtils.loadRealPhotoOrFallback(binding.ivMapPreviewPhoto, d.coverImageUrl, null);

        if (syncChip) {
            for (int i = 0; i < binding.chipGroupMapPins.getChildCount(); i++) {
                View child = binding.chipGroupMapPins.getChildAt(i);
                if (child instanceof Chip && Integer.valueOf(d.id).equals(child.getTag())) {
                    ((Chip) child).setChecked(true);
                    break;
                }
            }
        }
    }

    private void openDirections(Destination d) {
        String label = Uri.encode(d.name);
        Uri geoUri = Uri.parse("geo:" + d.latitude + "," + d.longitude
                + "?q=" + d.latitude + "," + d.longitude + "(" + label + ")");
        Intent mapIntent = new Intent(Intent.ACTION_VIEW, geoUri);
        try {
            startActivity(mapIntent);
        } catch (Exception e) {
            Uri webUri = Uri.parse("https://www.google.com/maps/search/?api=1&query="
                    + d.latitude + "," + d.longitude);
            startActivity(new Intent(Intent.ACTION_VIEW, webUri));
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
