package com.example.all_in_onecontroller.features.tourguide.adapter;

import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.all_in_onecontroller.R;
import com.example.all_in_onecontroller.databinding.ItemFeaturedDestinationCarouselBinding;
import com.example.all_in_onecontroller.features.shared.SomaliaUiUtils;
import com.example.all_in_onecontroller.features.tourguide.model.TourGuideModels.Destination;
import com.example.all_in_onecontroller.features.tourguide.repository.TourGuideRepository;

import java.util.ArrayList;
import java.util.List;

/**
 * Horizontal featured destination carousel adapter backed by SQLite favorites and Glide offline cache.
 */
public class DestinationCarouselAdapter extends RecyclerView.Adapter<DestinationCarouselAdapter.CarouselVH> {

    public interface OnDestinationClickListener {
        void onDestinationClick(Destination destination);
    }

    private final List<Destination> items = new ArrayList<>();
    private final OnDestinationClickListener listener;

    public DestinationCarouselAdapter(List<Destination> items, OnDestinationClickListener listener) {
        if (items != null) this.items.addAll(items);
        this.listener = listener;
    }

    public void updateList(List<Destination> newItems) {
        items.clear();
        if (newItems != null) items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CarouselVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new CarouselVH(ItemFeaturedDestinationCarouselBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull CarouselVH holder, int position) {
        Destination d = items.get(position);
        TourGuideRepository repo = TourGuideRepository.getInstance(holder.itemView.getContext());

        holder.binding.tvCarouselTitle.setText(d.name);
        holder.binding.tvCarouselLocation.setText(d.getLocationLabel());
        holder.binding.tvCarouselCategory.setText(d.category);
        SomaliaUiUtils.loadRealPhotoOrFallback(holder.binding.ivCarouselHero, d.coverImageUrl, null);

        applyBookmark(holder, repo.isFavorite(d.id));

        holder.binding.btnCarouselBookmark.setOnClickListener(v -> {
            boolean saved = repo.toggleFavorite(d.id);
            applyBookmark(holder, saved);
            SomaliaUiUtils.animatePop(v);
        });

        holder.binding.getRoot().setOnClickListener(v -> {
            SomaliaUiUtils.performHapticClick(v);
            if (listener != null) listener.onDestinationClick(d);
        });
    }

    private void applyBookmark(CarouselVH holder, boolean saved) {
        holder.binding.btnCarouselBookmark.setIconResource(
                saved ? R.drawable.ic_bookmark : R.drawable.ic_bookmark_outline);
        int tint = ContextCompat.getColor(holder.itemView.getContext(),
                saved ? R.color.travel_secondary : R.color.white);
        holder.binding.btnCarouselBookmark.setIconTint(ColorStateList.valueOf(tint));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class CarouselVH extends RecyclerView.ViewHolder {
        final ItemFeaturedDestinationCarouselBinding binding;
        CarouselVH(ItemFeaturedDestinationCarouselBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
