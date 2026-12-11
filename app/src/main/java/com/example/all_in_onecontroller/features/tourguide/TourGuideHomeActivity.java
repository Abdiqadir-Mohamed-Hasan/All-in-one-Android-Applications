package com.example.all_in_onecontroller.features.tourguide;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.example.all_in_onecontroller.R;
import com.example.all_in_onecontroller.databinding.ActivityTourGuideHomeBinding;
import com.example.all_in_onecontroller.features.barodalkaga.data.BaroPreferences;
import com.example.all_in_onecontroller.features.shared.SomaliaUiUtils;
import com.example.all_in_onecontroller.features.tourguide.fragments.TourDestinationsFragment;
import com.example.all_in_onecontroller.features.tourguide.fragments.TourExploreFragment;
import com.example.all_in_onecontroller.features.tourguide.fragments.TourFavoritesFragment;
import com.example.all_in_onecontroller.features.tourguide.fragments.TourMapFragment;
import com.example.all_in_onecontroller.features.tourguide.fragments.TourMoreFragment;

/**
 * Main 5-tab Host Activity for Somalia Travel Guide:
 * 1. Home  2. Explore  3. Map  4. Favorites  5. More / Profile
 */
public class TourGuideHomeActivity extends AppCompatActivity {

    public static final String EXTRA_CATEGORY_NAME = "extra_category_name";
    private static final String STATE_TAB_ID = "state_tour_tab_id";

    private ActivityTourGuideHomeBinding binding;
    private int currentTabId = R.id.nav_tour_home;
    private String pendingExploreCategory = null;
    private String pendingExploreRegion = null;
    private boolean pendingExploreFocusSearch = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        BaroPreferences.applySavedTheme(this);
        super.onCreate(savedInstanceState);
        SomaliaUiUtils.enableAdaptiveEdgeToEdge(this);

        if (savedInstanceState == null && !TourOnboardingActivity.isCompleted(this)) {
            startActivity(new Intent(this, TourOnboardingActivity.class));
        }

        binding = ActivityTourGuideHomeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            binding.fragmentContainerTour.setPadding(bars.left, bars.top, bars.right, 0);
            binding.bottomNavTour.setPadding(bars.left, 0, bars.right, bars.bottom);
            return WindowInsetsCompat.CONSUMED;
        });

        setupBottomNav();
        refreshBottomNavLabels();
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (currentTabId != R.id.nav_tour_home) {
                    switchToTab(R.id.nav_tour_home);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });

        if (savedInstanceState != null) {
            currentTabId = savedInstanceState.getInt(STATE_TAB_ID, R.id.nav_tour_home);
            binding.bottomNavTour.setSelectedItemId(currentTabId);
        } else {
            loadFragment(new TourExploreFragment(), R.id.nav_tour_home);
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(STATE_TAB_ID, currentTabId);
    }

    private void setupBottomNav() {
        binding.bottomNavTour.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == currentTabId
                    && getSupportFragmentManager().findFragmentById(R.id.fragmentContainerTour) != null
                    && pendingExploreCategory == null && pendingExploreRegion == null && !pendingExploreFocusSearch) {
                return true;
            }
            SomaliaUiUtils.performHapticClick(binding.bottomNavTour);

            if (id == R.id.nav_tour_home) {
                loadFragment(new TourExploreFragment(), id);
            } else if (id == R.id.nav_tour_explore) {
                TourDestinationsFragment f = TourDestinationsFragment.newInstance(
                        pendingExploreCategory, pendingExploreRegion, pendingExploreFocusSearch);
                pendingExploreCategory = null;
                pendingExploreRegion = null;
                pendingExploreFocusSearch = false;
                loadFragment(f, id);
            } else if (id == R.id.nav_tour_map) {
                loadFragment(new TourMapFragment(), id);
            } else if (id == R.id.nav_tour_favorites) {
                loadFragment(new TourFavoritesFragment(), id);
            } else if (id == R.id.nav_tour_more) {
                loadFragment(new TourMoreFragment(), id);
            }
            return true;
        });
    }

    public void refreshBottomNavLabels() {
        if (binding == null) return;
        android.view.Menu menu = binding.bottomNavTour.getMenu();
        menu.findItem(R.id.nav_tour_home).setTitle(BaroPreferences.tr(this, "Bogga Hore", "Home"));
        menu.findItem(R.id.nav_tour_explore).setTitle(BaroPreferences.tr(this, "Baadh", "Explore"));
        menu.findItem(R.id.nav_tour_map).setTitle(BaroPreferences.tr(this, "Khariidad", "Map"));
        menu.findItem(R.id.nav_tour_favorites).setTitle(BaroPreferences.tr(this, "Kaydsan", "Favorites"));
        menu.findItem(R.id.nav_tour_more).setTitle(BaroPreferences.tr(this, "Dejinta", "More"));
    }

    public void switchToTab(int menuItemId) {
        if (binding != null) {
            binding.bottomNavTour.setSelectedItemId(menuItemId);
        }
    }

    public void openExploreWithFilter(String category, String region, boolean focusSearch) {
        pendingExploreCategory = category;
        pendingExploreRegion = region;
        pendingExploreFocusSearch = focusSearch;
        if (currentTabId == R.id.nav_tour_explore) {
            TourDestinationsFragment f = TourDestinationsFragment.newInstance(category, region, focusSearch);
            pendingExploreCategory = null;
            pendingExploreRegion = null;
            pendingExploreFocusSearch = false;
            loadFragment(f, R.id.nav_tour_explore);
        } else {
            binding.bottomNavTour.setSelectedItemId(R.id.nav_tour_explore);
        }
    }

    private void loadFragment(Fragment fragment, int tabId) {
        currentTabId = tabId;
        getSupportFragmentManager()
                .beginTransaction()
                .setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out)
                .replace(R.id.fragmentContainerTour, fragment)
                .commit();
    }
}
