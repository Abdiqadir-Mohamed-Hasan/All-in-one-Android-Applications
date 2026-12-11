package com.example.all_in_onecontroller.features.tourguide.adapter;

import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.all_in_onecontroller.R;
import com.example.all_in_onecontroller.databinding.ItemAttractionBinding;
import com.example.all_in_onecontroller.features.shared.SomaliaUiUtils;
import com.example.all_in_onecontroller.features.tourguide.model.TourGuideModels.Destination;
import com.example.all_in_onecontroller.features.tourguide.repository.TourGuideRepository;

import java.util.ArrayList;
import java.util.List;

/**
 * Vertical destination card adapter backed by SQLite favorites and verified real Wikimedia photos.
 */
public class DestinationListAdapter extends RecyclerView.Adapter<DestinationListAdapter.DestVH> {

    public interface OnDestinationClickListener {
        void onDestinationClick(Destination destination);
    }

    public interface OnFavoriteToggledListener {
        void onFavoriteToggled(Destination destination, boolean isNowFavorite);
    }

    private final List<Destination> items = new ArrayList<>();
    private final OnDestinationClickListener clickListener;
    private final OnFavoriteToggledListener favListener;

    public DestinationListAdapter(List<Destination> items,
                                  OnDestinationClickListener clickListener,
                                  OnFavoriteToggledListener favListener) {
        if (items != null) this.items.addAll(items);
        this.clickListener = clickListener;
        this.favListener = favListener;
    }

    public void updateList(List<Destination> newItems) {
        items.clear();
        if (newItems != null) items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public DestVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new DestVH(ItemAttractionBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull DestVH holder, int position) {
        Destination d = items.get(position);
        TourGuideRepository repo = TourGuideRepository.getInstance(holder.itemView.getContext());

        holder.binding.tvAttractionName.setText(d.name);
        holder.binding.tvAttractionLocation.setText(d.getLocationLabel());
        holder.binding.tvAttractionBadge.setText(d.category);
        holder.binding.tvAttractionBadge.setBackgroundTintList(
                ColorStateList.valueOf(ContextCompat.getColor(holder.itemView.getContext(), R.color.travel_primary_container)));
        holder.binding.tvAttractionBadge.setTextColor(
                ContextCompat.getColor(holder.itemView.getContext(), R.color.travel_on_primary_container));

        SomaliaUiUtils.loadRealPhotoOrFallback(holder.binding.ivAttractionThumb, d.coverImageUrl, null);

        boolean saved = repo.isFavorite(d.id);
        applyBookmark(holder, saved);

        holder.binding.btnAttractionBookmark.setOnClickListener(v -> {
            boolean nowSaved = repo.toggleFavorite(d.id);
            applyBookmark(holder, nowSaved);
            SomaliaUiUtils.animatePop(v);
            if (favListener != null) favListener.onFavoriteToggled(d, nowSaved);
        });

        holder.binding.getRoot().setOnClickListener(v -> {
            SomaliaUiUtils.performHapticClick(v);
            if (clickListener != null) clickListener.onDestinationClick(d);
        });
    }

    private void applyBookmark(DestVH holder, boolean saved) {
        holder.binding.btnAttractionBookmark.setIconResource(
                saved ? R.drawable.ic_bookmark : R.drawable.ic_bookmark_outline);
        int tint = ContextCompat.getColor(holder.itemView.getContext(),
                saved ? R.color.travel_secondary : R.color.travel_on_surface_variant);
        holder.binding.btnAttractionBookmark.setIconTint(ColorStateList.valueOf(tint));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class DestVH extends RecyclerView.ViewHolder {
        final ItemAttractionBinding binding;
        DestVH(ItemAttractionBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
