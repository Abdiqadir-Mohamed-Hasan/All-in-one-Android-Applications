package com.example.all_in_onecontroller.features.barodalkaga;

import android.os.Bundle;
import android.view.Menu;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.example.all_in_onecontroller.R;
import com.example.all_in_onecontroller.databinding.ActivityBaroDalkagaBinding;
import com.example.all_in_onecontroller.features.barodalkaga.data.BaroPreferences;
import com.example.all_in_onecontroller.features.barodalkaga.fragments.BaroCultureLearnFragment;
import com.example.all_in_onecontroller.features.barodalkaga.fragments.BaroHistoryFragment;
import com.example.all_in_onecontroller.features.barodalkaga.fragments.BaroHomeFragment;
import com.example.all_in_onecontroller.features.barodalkaga.fragments.BaroRegionsFragment;
import com.example.all_in_onecontroller.features.barodalkaga.fragments.BaroSettingsFragment;
import com.example.all_in_onecontroller.features.shared.SomaliaUiUtils;

/**
 * Main host Activity for Baro Dalkaga ("Learn about Somalia").
 * Manages 5 Material 3 tabs: Home, Gobollada, Taariikhda, Dhaqanka, and Settings.
 */
public class BaroDalkagaActivity extends AppCompatActivity {

    private static final String STATE_TAB_ID = "state_baro_tab_id";

    private ActivityBaroDalkagaBinding binding;
    private int currentTabId = R.id.nav_baro_home;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        BaroPreferences.applySavedTheme(this);
        super.onCreate(savedInstanceState);
        SomaliaUiUtils.enableAdaptiveEdgeToEdge(this);

        binding = ActivityBaroDalkagaBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            binding.fragmentContainerBaro.setPadding(bars.left, bars.top, bars.right, 0);
            binding.bottomNavBaro.setPadding(bars.left, 0, bars.right, bars.bottom);
            return WindowInsetsCompat.CONSUMED;
        });

        refreshBottomNavLabels();
        setupBottomNav();
        setupBackNavigation();

        if (savedInstanceState != null) {
            currentTabId = savedInstanceState.getInt(STATE_TAB_ID, R.id.nav_baro_home);
            binding.bottomNavBaro.setSelectedItemId(currentTabId);
        } else {
            loadFragment(new BaroHomeFragment(), R.id.nav_baro_home);
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(STATE_TAB_ID, currentTabId);
    }

    public void refreshBottomNavLabels() {
        if (binding == null) return;
        Menu menu = binding.bottomNavBaro.getMenu();
        menu.findItem(R.id.nav_baro_home).setTitle(BaroPreferences.tr(this, "Hoyga", "Home"));
        menu.findItem(R.id.nav_baro_regions).setTitle(BaroPreferences.tr(this, "Gobollada", "Regions"));
        menu.findItem(R.id.nav_baro_history).setTitle(BaroPreferences.tr(this, "Taariikhda", "History"));
        menu.findItem(R.id.nav_baro_culture).setTitle(BaroPreferences.tr(this, "Dhaqanka", "Culture"));
        menu.findItem(R.id.nav_baro_settings).setTitle(BaroPreferences.tr(this, "Dejinta", "Settings"));
    }

    private void setupBackNavigation() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (currentTabId != R.id.nav_baro_home) {
                    switchToTab(R.id.nav_baro_home);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }

    private void setupBottomNav() {
        binding.bottomNavBaro.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == currentTabId && getSupportFragmentManager().findFragmentById(R.id.fragmentContainerBaro) != null) {
                return true;
            }
            SomaliaUiUtils.performHapticClick(binding.bottomNavBaro);

            if (id == R.id.nav_baro_home) {
                loadFragment(new BaroHomeFragment(), id);
            } else if (id == R.id.nav_baro_regions) {
                loadFragment(new BaroRegionsFragment(), id);
            } else if (id == R.id.nav_baro_history) {
                loadFragment(new BaroHistoryFragment(), id);
            } else if (id == R.id.nav_baro_culture) {
                loadFragment(new BaroCultureLearnFragment(), id);
            } else if (id == R.id.nav_baro_settings) {
                loadFragment(new BaroSettingsFragment(), id);
            }
            return true;
        });
    }

    public void switchToTab(int menuItemId) {
        if (binding != null && binding.bottomNavBaro.getSelectedItemId() != menuItemId) {
            binding.bottomNavBaro.setSelectedItemId(menuItemId);
        }
    }

    private void loadFragment(Fragment fragment, int tabId) {
        currentTabId = tabId;
        getSupportFragmentManager()
                .beginTransaction()
                .setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out)
                .replace(R.id.fragmentContainerBaro, fragment)
                .commit();
    }
}
