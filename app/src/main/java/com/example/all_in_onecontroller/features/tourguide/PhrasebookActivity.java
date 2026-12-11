package com.example.all_in_onecontroller.features.tourguide;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.all_in_onecontroller.R;
import com.example.all_in_onecontroller.databinding.ActivitySomaliaFragmentHostBinding;
import com.example.all_in_onecontroller.features.shared.SomaliaUiUtils;
import com.example.all_in_onecontroller.features.tourguide.fragments.TourPhrasebookFragment;

/**
 * Standalone Phrasebook Activity hosting the Material 3 interactive Flashcards & Audio Phrasebook.
 */
public class PhrasebookActivity extends AppCompatActivity {

    private ActivitySomaliaFragmentHostBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SomaliaUiUtils.enableAdaptiveEdgeToEdge(this);

        binding = ActivitySomaliaFragmentHostBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        binding.toolbarHost.setTitle("Somali Phrasebook");
        binding.toolbarHost.setNavigationOnClickListener(v -> finish());

        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.hostFragmentContainer, new TourPhrasebookFragment())
                    .commit();
        }
    }
}
