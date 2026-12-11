package com.example.all_in_onecontroller.features.barodalkaga.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.all_in_onecontroller.databinding.ItemBaroRegionBinding;
import com.example.all_in_onecontroller.features.barodalkaga.model.SomaliaContentModels.JsonRegion;
import com.example.all_in_onecontroller.features.shared.SomaliaUiUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Adapter rendering Somalia's 18 regions with verified Wikimedia Commons photos
 * or clean regional flag + code cards (no AI images).
 */
public class JsonRegionAdapter extends RecyclerView.Adapter<JsonRegionAdapter.RegionVH> {

    public interface OnJsonRegionClickListener {
        void onRegionClick(JsonRegion region);
    }

    private final List<JsonRegion> items = new ArrayList<>();
    private final OnJsonRegionClickListener listener;

    public JsonRegionAdapter(List<JsonRegion> regions, OnJsonRegionClickListener listener) {
        if (regions != null) {
            items.addAll(regions);
        }
        this.listener = listener;
    }

    public void updateList(List<JsonRegion> newItems) {
        items.clear();
        if (newItems != null) {
            items.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RegionVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemBaroRegionBinding binding = ItemBaroRegionBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new RegionVH(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull RegionVH holder, int position) {
        JsonRegion r = items.get(position);
        holder.binding.tvJsonRegionName.setText(r.region);
        holder.binding.tvJsonRegionCapital.setText("Caasimadda: " + r.capital);
        holder.binding.tvJsonRegionZone.setText(r.zone);
        holder.binding.tvJsonRegionDistricts.setText(r.districtCount + " Degmo");

        String cleanCode = r.region.replaceAll("[^A-Za-z]", "").toUpperCase(Locale.US);
        holder.binding.tvJsonRegionCode.setText(cleanCode.length() >= 3 ? cleanCode.substring(0, 3) : cleanCode);
        holder.binding.ivJsonRegionFlag.setImageResource(r.flagResId);

        SomaliaUiUtils.loadRealPhotoOrFallback(
                holder.binding.ivJsonRegionThumb, r.imageUrl, holder.binding.layoutRegionFallback);

        holder.binding.getRoot().setOnClickListener(v -> {
            SomaliaUiUtils.performHapticClick(v);
            if (listener != null) {
                listener.onRegionClick(r);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class RegionVH extends RecyclerView.ViewHolder {
        final ItemBaroRegionBinding binding;

        RegionVH(ItemBaroRegionBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
