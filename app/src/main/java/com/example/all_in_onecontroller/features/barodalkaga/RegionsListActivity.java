package com.example.all_in_onecontroller.features.barodalkaga;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.all_in_onecontroller.R;
import com.example.all_in_onecontroller.databinding.ActivitySomaliaFragmentHostBinding;
import com.example.all_in_onecontroller.features.barodalkaga.fragments.BaroRegionsFragment;
import com.example.all_in_onecontroller.features.shared.SomaliaUiUtils;

public class RegionsListActivity extends AppCompatActivity {

    public static final String EXTRA_REGION_ID = "extra_region_id";
    public static final String EXTRA_REGION_NAME = "extra_region_name";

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

        binding.toolbarHost.setTitle("18-ka Gobol ee Soomaaliya");
        binding.toolbarHost.setNavigationOnClickListener(v -> finish());

        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.hostFragmentContainer, new BaroRegionsFragment())
                    .commit();
        }
    }
}
