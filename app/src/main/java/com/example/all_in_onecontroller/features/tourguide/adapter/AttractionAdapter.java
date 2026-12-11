package com.example.all_in_onecontroller.features.tourguide.adapter;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.all_in_onecontroller.R;
import com.example.all_in_onecontroller.databinding.ItemAttractionBinding;
import com.example.all_in_onecontroller.features.shared.SomaliaUiUtils;
import com.example.all_in_onecontroller.features.tourguide.model.Attraction;

import java.util.ArrayList;
import java.util.List;

/**
 * Material 3 Adapter for displaying tourist attractions using ViewBinding, Glide caching, and micro-interactions.
 */
public class AttractionAdapter extends RecyclerView.Adapter<AttractionAdapter.AttractionViewHolder> {

    public interface OnAttractionClickListener {
        void onAttractionClick(Attraction attraction);
    }

    private final List<Attraction> attractionsList = new ArrayList<>();
    private final OnAttractionClickListener listener;

    public AttractionAdapter(Context context, List<Attraction> list, OnAttractionClickListener listener) {
        if (list != null) {
            this.attractionsList.addAll(list);
        }
        this.listener = listener;
    }

    public void updateList(List<Attraction> newList) {
        attractionsList.clear();
        if (newList != null) {
            attractionsList.addAll(newList);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public AttractionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemAttractionBinding binding = ItemAttractionBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new AttractionViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull AttractionViewHolder holder, int position) {
        Attraction attraction = attractionsList.get(position);
        holder.binding.tvAttractionName.setText(attraction.getName());
        holder.binding.tvAttractionLocation.setText(attraction.getLocation());
        holder.binding.tvAttractionBadge.setText(attraction.getCategory());
        SomaliaUiUtils.loadImageOfflineCached(holder.binding.ivAttractionThumb, attraction.getImageResource());

        boolean saved = SomaliaUiUtils.isBookmarked(holder.itemView.getContext(), attraction.getName());
        applyBookmarkStyle(holder, saved);

        holder.binding.btnAttractionBookmark.setOnClickListener(v -> {
            boolean nowSaved = SomaliaUiUtils.toggleBookmark(v.getContext(), attraction.getName());
            applyBookmarkStyle(holder, nowSaved);
            SomaliaUiUtils.animatePop(v);
        });

        holder.binding.getRoot().setOnClickListener(v -> {
            SomaliaUiUtils.performHapticClick(v);
            if (listener != null) {
                listener.onAttractionClick(attraction);
            }
        });
    }

    private void applyBookmarkStyle(AttractionViewHolder holder, boolean saved) {
        holder.binding.btnAttractionBookmark.setIconResource(
                saved ? R.drawable.ic_bookmark : R.drawable.ic_bookmark_outline);
        int tint = ContextCompat.getColor(
                holder.itemView.getContext(),
                saved ? R.color.somalia_secondary : R.color.somalia_on_surface_variant);
        holder.binding.btnAttractionBookmark.setIconTint(ColorStateList.valueOf(tint));
    }

    @Override
    public int getItemCount() {
        return attractionsList.size();
    }

    public static class AttractionViewHolder extends RecyclerView.ViewHolder {
        final ItemAttractionBinding binding;

        public AttractionViewHolder(ItemAttractionBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
