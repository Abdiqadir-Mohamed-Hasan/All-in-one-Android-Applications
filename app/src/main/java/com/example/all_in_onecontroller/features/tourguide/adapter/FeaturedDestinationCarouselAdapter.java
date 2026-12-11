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
import com.example.all_in_onecontroller.features.tourguide.model.Attraction;

import java.util.ArrayList;
import java.util.List;

/**
 * Horizontal carousel adapter for featured Somali destinations (paired with PagerSnapHelper).
 */
public class FeaturedDestinationCarouselAdapter extends RecyclerView.Adapter<FeaturedDestinationCarouselAdapter.CarouselViewHolder> {

    public interface OnDestinationClickListener {
        void onDestinationClick(Attraction attraction);
    }

    private final List<Attraction> items = new ArrayList<>();
    private final OnDestinationClickListener listener;

    public FeaturedDestinationCarouselAdapter(List<Attraction> items, OnDestinationClickListener listener) {
        if (items != null) {
            this.items.addAll(items);
        }
        this.listener = listener;
    }

    public void updateList(List<Attraction> newItems) {
        items.clear();
        if (newItems != null) {
            items.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CarouselViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemFeaturedDestinationCarouselBinding binding = ItemFeaturedDestinationCarouselBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new CarouselViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull CarouselViewHolder holder, int position) {
        Attraction item = items.get(position);
        holder.binding.tvCarouselTitle.setText(item.getName());
        holder.binding.tvCarouselLocation.setText(item.getLocation());
        holder.binding.tvCarouselCategory.setText(item.getCategory());
        SomaliaUiUtils.loadImageOfflineCached(holder.binding.ivCarouselHero, item.getImageResource());

        boolean saved = SomaliaUiUtils.isBookmarked(holder.itemView.getContext(), item.getName());
        applyBookmarkStyle(holder, saved);

        holder.binding.btnCarouselBookmark.setOnClickListener(v -> {
            boolean nowSaved = SomaliaUiUtils.toggleBookmark(v.getContext(), item.getName());
            applyBookmarkStyle(holder, nowSaved);
            SomaliaUiUtils.animatePop(v);
        });

        holder.binding.getRoot().setOnClickListener(v -> {
            SomaliaUiUtils.performHapticClick(v);
            if (listener != null) {
                listener.onDestinationClick(item);
            }
        });
    }

    private void applyBookmarkStyle(CarouselViewHolder holder, boolean saved) {
        holder.binding.btnCarouselBookmark.setIconResource(
                saved ? R.drawable.ic_bookmark : R.drawable.ic_bookmark_outline);
        int tint = ContextCompat.getColor(
                holder.itemView.getContext(),
                saved ? R.color.somalia_secondary : R.color.white);
        holder.binding.btnCarouselBookmark.setIconTint(ColorStateList.valueOf(tint));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class CarouselViewHolder extends RecyclerView.ViewHolder {
        final ItemFeaturedDestinationCarouselBinding binding;

        CarouselViewHolder(ItemFeaturedDestinationCarouselBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
