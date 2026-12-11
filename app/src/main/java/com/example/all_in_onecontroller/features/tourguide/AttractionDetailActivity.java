package com.example.all_in_onecontroller.features.tourguide;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.net.Uri;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.all_in_onecontroller.R;
import com.example.all_in_onecontroller.databinding.ActivityAttractionDetailBinding;
import com.example.all_in_onecontroller.databinding.ItemGalleryPhotoBinding;
import com.example.all_in_onecontroller.databinding.ItemNearbyDestinationBinding;
import com.example.all_in_onecontroller.features.shared.SomaliaUiUtils;
import com.example.all_in_onecontroller.features.tourguide.model.TourGuideModels.Destination;
import com.example.all_in_onecontroller.features.tourguide.repository.TourGuideRepository;

import java.util.List;
import java.util.Locale;

/**
 * Destination Details Screen backed by SQLite TourGuideRepository.
 * Displays cover photo, photo gallery, description, historical background,
 * cultural info, best time to visit, verified coordinates, travel recommendations,
 * nearby attractions, Save to Favorites, and View on Map / Directions.
 */
public class AttractionDetailActivity extends AppCompatActivity {

    public static final String EXTRA_DESTINATION_ID = "extra_destination_id";
    public static final String EXTRA_ATTRACTION = "extra_attraction";

    private ActivityAttractionDetailBinding binding;
    private TourGuideRepository repository;
    private Destination destination;
    private boolean isFavorite = false;
    private boolean isAudioPlaying = false;
    private TextToSpeech tts;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SomaliaUiUtils.enableHeroEdgeToEdge(this);

        binding = ActivityAttractionDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        int baseBottomPad = Math.round(24 * getResources().getDisplayMetrics().density);
        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) binding.toolbarAttraction.getLayoutParams();
            lp.topMargin = bars.top;
            binding.toolbarAttraction.setLayoutParams(lp);
            binding.scrollAttractionDetail.setPadding(0, 0, 0, bars.bottom + baseBottomPad);
            return insets;
        });

        repository = TourGuideRepository.getInstance(this);
        int destId = getIntent() != null ? getIntent().getIntExtra(EXTRA_DESTINATION_ID, -1) : -1;
        if (destId != -1) {
            destination = repository.getDestinationById(destId);
        }
        if (destination == null) {
            List<Destination> all = repository.getAllDestinations();
            if (!all.isEmpty()) {
                destination = all.get(0);
            }
        }

        if (destination == null) {
            Toast.makeText(this, "Destination details unavailable", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initTts();
        bindDetails();
        setupListeners();
    }

    private void initTts() {
        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS && tts != null) {
                tts.setLanguage(Locale.US);
                tts.setSpeechRate(0.95f);
            }
        });
    }

    private void bindDetails() {
        binding.collapsingToolbarAttraction.setTitle(destination.name);
        binding.tvDetailType.setText(destination.category);
        binding.tvDetailLocationBanner.setText(destination.getLocationLabel());
        binding.tvPhotoAttribution.setText("Photograph: " + destination.imageAttribution);

        String latDir = destination.latitude >= 0 ? "N" : "S";
        binding.tvDetailCoordinates.setText(String.format(
                Locale.US, "%s · %.4f° %s, %.4f° E",
                destination.getLocationLabel(),
                Math.abs(destination.latitude), latDir, destination.longitude));

        binding.tvDetailFullDescription.setText(destination.description);
        binding.tvDetailHistory.setText(destination.historicalBackground);
        binding.tvDetailCulture.setText(destination.culturalInfo);
        binding.tvDetailBestTime.setText(destination.bestTimeToVisit);
        binding.tvDetailRecommendations.setText(destination.travelRecommendations);

        SomaliaUiUtils.loadRealPhotoOrFallback(binding.ivAttractionHero, destination.coverImageUrl, null);

        // Photo Gallery
        if (destination.galleryUrls.isEmpty()) {
            binding.tvGalleryHeading.setVisibility(View.GONE);
            binding.rvDetailGallery.setVisibility(View.GONE);
        } else {
            binding.rvDetailGallery.setLayoutManager(
                    new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
            binding.rvDetailGallery.setAdapter(new GalleryAdapter(destination.galleryUrls, url -> {
                SomaliaUiUtils.performHapticClick(binding.ivAttractionHero);
                SomaliaUiUtils.loadRealPhotoOrFallback(binding.ivAttractionHero, url, null);
                binding.appBarAttraction.setExpanded(true, true);
            }));
        }

        // Nearby Attractions
        List<Destination> nearby = repository.getNearbyDestinations(destination);
        if (nearby.isEmpty()) {
            binding.tvNearbyHeading.setVisibility(View.GONE);
            binding.rvNearbyDestinations.setVisibility(View.GONE);
        } else {
            binding.rvNearbyDestinations.setLayoutManager(
                    new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
            binding.rvNearbyDestinations.setAdapter(new NearbyAdapter(nearby, d -> {
                SomaliaUiUtils.performHapticClick(binding.rvNearbyDestinations);
                Intent intent = new Intent(this, AttractionDetailActivity.class);
                intent.putExtra(EXTRA_DESTINATION_ID, d.id);
                startActivity(intent);
            }));
        }

        isFavorite = repository.isFavorite(destination.id);
        updateFavoriteUi();
    }

    private void setupListeners() {
        binding.toolbarAttraction.setNavigationOnClickListener(v -> {
            SomaliaUiUtils.performHapticClick(v);
            finish();
        });
        SomaliaUiUtils.bindCollapsingToolbarIconTint(binding.appBarAttraction, binding.toolbarAttraction);

        View.OnClickListener favToggle = v -> {
            isFavorite = repository.toggleFavorite(destination.id);
            updateFavoriteUi();
            SomaliaUiUtils.animatePop(v);
            Toast.makeText(this,
                    isFavorite ? "Saved to Favorites" : "Removed from Favorites",
                    Toast.LENGTH_SHORT).show();
        };
        binding.btnBookmarkDetail.setOnClickListener(favToggle);
        binding.btnSaveFavoriteAction.setOnClickListener(favToggle);

        binding.btnPlayAudioGuide.setOnClickListener(v -> {
            SomaliaUiUtils.animatePop(v);
            toggleAudioGuide();
        });

        binding.btnOpenGoogleMaps.setOnClickListener(v -> {
            SomaliaUiUtils.performHapticClick(v);
            openInMaps();
        });
    }

    private void updateFavoriteUi() {
        int iconRes = isFavorite ? R.drawable.ic_bookmark : R.drawable.ic_bookmark_outline;
        binding.btnBookmarkDetail.setIconResource(iconRes);
        int heroTint = ContextCompat.getColor(this, isFavorite ? R.color.travel_secondary : R.color.white);
        binding.btnBookmarkDetail.setIconTint(ColorStateList.valueOf(heroTint));

        binding.btnSaveFavoriteAction.setIconResource(iconRes);
        binding.btnSaveFavoriteAction.setText(isFavorite ? "Saved" : "Save");
    }

    private void toggleAudioGuide() {
        if (tts == null) return;
        isAudioPlaying = !isAudioPlaying;
        if (isAudioPlaying) {
            binding.btnPlayAudioGuide.setIconResource(R.drawable.ic_pause);
            binding.tvAudioSubtitle.setText("Playing audio overview...");
            String narration = destination.name + ", located in "
                    + destination.getLocationLabel() + ". " + destination.description;
            tts.speak(narration, TextToSpeech.QUEUE_FLUSH, null, "travel_guide_narration");
        } else {
            tts.stop();
            binding.btnPlayAudioGuide.setIconResource(R.drawable.ic_play);
            binding.tvAudioSubtitle.setText("Tap play to listen offline");
        }
    }

    private void openInMaps() {
        double lat = destination.latitude;
        double lng = destination.longitude;
        String label = Uri.encode(destination.name);
        Uri geoUri = Uri.parse("geo:" + lat + "," + lng + "?q=" + lat + "," + lng + "(" + label + ")");
        Intent mapIntent = new Intent(Intent.ACTION_VIEW, geoUri);
        try {
            startActivity(mapIntent);
        } catch (Exception e) {
            Uri webUri = Uri.parse("https://www.google.com/maps/search/?api=1&query=" + lat + "," + lng);
            startActivity(new Intent(Intent.ACTION_VIEW, webUri));
        }
    }

    @Override
    protected void onDestroy() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        super.onDestroy();
    }

    private interface OnUrlClick {
        void onClick(String url);
    }

    private interface OnDestinationClick {
        void onClick(Destination d);
    }

    private static class GalleryAdapter extends RecyclerView.Adapter<GalleryAdapter.VH> {
        private final List<String> urls;
        private final OnUrlClick listener;

        GalleryAdapter(List<String> urls, OnUrlClick listener) {
            this.urls = urls;
            this.listener = listener;
        }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new VH(ItemGalleryPhotoBinding.inflate(
                    LayoutInflater.from(parent.getContext()), parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull VH holder, int position) {
            String url = urls.get(position);
            SomaliaUiUtils.loadRealPhotoOrFallback(holder.binding.ivGalleryPhoto, url, null);
            holder.binding.getRoot().setOnClickListener(v -> listener.onClick(url));
        }

        @Override
        public int getItemCount() {
            return urls.size();
        }

        static class VH extends RecyclerView.ViewHolder {
            final ItemGalleryPhotoBinding binding;
            VH(ItemGalleryPhotoBinding binding) {
                super(binding.getRoot());
                this.binding = binding;
            }
        }
    }

    private static class NearbyAdapter extends RecyclerView.Adapter<NearbyAdapter.VH> {
        private final List<Destination> items;
        private final OnDestinationClick listener;

        NearbyAdapter(List<Destination> items, OnDestinationClick listener) {
            this.items = items;
            this.listener = listener;
        }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new VH(ItemNearbyDestinationBinding.inflate(
                    LayoutInflater.from(parent.getContext()), parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull VH holder, int position) {
            Destination d = items.get(position);
            holder.binding.tvNearbyName.setText(d.name);
            holder.binding.tvNearbyLocation.setText(d.getLocationLabel());
            SomaliaUiUtils.loadRealPhotoOrFallback(holder.binding.ivNearbyPhoto, d.coverImageUrl, null);
            holder.binding.getRoot().setOnClickListener(v -> listener.onClick(d));
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        static class VH extends RecyclerView.ViewHolder {
            final ItemNearbyDestinationBinding binding;
            VH(ItemNearbyDestinationBinding binding) {
                super(binding.getRoot());
                this.binding = binding;
            }
        }
    }
}
