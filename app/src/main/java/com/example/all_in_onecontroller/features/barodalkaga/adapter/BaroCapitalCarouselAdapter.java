package com.example.all_in_onecontroller.features.barodalkaga.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.all_in_onecontroller.databinding.ItemBaroCapitalCarouselBinding;
import com.example.all_in_onecontroller.features.barodalkaga.model.SomaliaContentModels.JsonRegion;
import com.example.all_in_onecontroller.features.shared.SomaliaUiUtils;

import java.util.ArrayList;
import java.util.List;

public class BaroCapitalCarouselAdapter extends RecyclerView.Adapter<BaroCapitalCarouselAdapter.CapitalVH> {

    public interface OnCapitalClickListener {
        void onCapitalClick(JsonRegion region);
    }

    private final List<JsonRegion> items = new ArrayList<>();
    private final OnCapitalClickListener listener;

    public BaroCapitalCarouselAdapter(List<JsonRegion> regions, OnCapitalClickListener listener) {
        if (regions != null) {
            items.addAll(regions);
        }
        this.listener = listener;
    }

    @NonNull
    @Override
    public CapitalVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemBaroCapitalCarouselBinding binding = ItemBaroCapitalCarouselBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new CapitalVH(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull CapitalVH holder, int position) {
        JsonRegion r = items.get(position);
        holder.binding.tvBaroCapitalZone.setText(r.zone);
        holder.binding.tvBaroCapitalName.setText(r.capital);
        holder.binding.tvBaroCapitalRegion.setText(r.region + " • " + r.districtCount + " Degmo");
        SomaliaUiUtils.loadRealPhotoOrFallback(holder.binding.ivBaroCapitalHero, r.imageUrl, null);

        holder.binding.getRoot().setOnClickListener(v -> {
            SomaliaUiUtils.performHapticClick(v);
            if (listener != null) {
                listener.onCapitalClick(r);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class CapitalVH extends RecyclerView.ViewHolder {
        final ItemBaroCapitalCarouselBinding binding;

        CapitalVH(ItemBaroCapitalCarouselBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
