package com.example.all_in_onecontroller.features.tourguide;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.all_in_onecontroller.databinding.ActivityTourAboutBinding;
import com.example.all_in_onecontroller.features.shared.SomaliaUiUtils;
import com.example.all_in_onecontroller.features.tourguide.model.TourGuideModels.Destination;
import com.example.all_in_onecontroller.features.tourguide.repository.TourGuideRepository;

import java.util.List;

/**
 * About Screen for Somalia Travel Guide showing project details, version,
 * developer/contact placeholders, offline behavior, and Wikimedia Commons attributions.
 */
public class TourAboutActivity extends AppCompatActivity {

    private ActivityTourAboutBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SomaliaUiUtils.enableAdaptiveEdgeToEdge(this);

        binding = ActivityTourAboutBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        binding.toolbarAbout.setNavigationOnClickListener(v -> {
            SomaliaUiUtils.performHapticClick(v);
            finish();
        });

        List<Destination> destinations = TourGuideRepository.getInstance(this).getAllDestinations();
        StringBuilder sb = new StringBuilder();
        sb.append("All destination and cultural photographs are genuine images sourced from Wikimedia Commons under open licenses:\n\n");
        for (Destination d : destinations) {
            sb.append("• ").append(d.name).append(": ").append(d.imageAttribution).append("\n");
        }
        binding.tvAboutAttributions.setText(sb.toString().trim());
    }
}
