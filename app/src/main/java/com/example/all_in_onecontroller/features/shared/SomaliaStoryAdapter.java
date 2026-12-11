package com.example.all_in_onecontroller.features.shared;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.example.all_in_onecontroller.databinding.ItemSomaliaStoryCardBinding;
import com.example.all_in_onecontroller.features.barodalkaga.BaroStoryDetailActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Reusable Material 3 card adapter for Somali History Stages, Heroes, Presidents, and Culture Categories.
 * Displays real Wikimedia photo (if available) or clean numbered monogram badge, title, and short preview.
 * Tapping any card opens BaroStoryDetailActivity with the full description.
 */
public class SomaliaStoryAdapter extends RecyclerView.Adapter<SomaliaStoryAdapter.StoryViewHolder> {

    public static class StoryItem {
        public final int number;
        public final String sectionLabel;
        public final String badge;
        public final String title;
        public final String body;
        @Nullable public final String imageUrl;
        public final boolean isHistoryStage;
        public final String storyCategory;

        public StoryItem(int number, String badge, String title, String body) {
            this(number, badge, badge, title, body, null, false, "");
        }

        public StoryItem(int number, String sectionLabel, String badge, String title, String body, @Nullable String imageUrl) {
            this(number, sectionLabel, badge, title, body, imageUrl, false, "");
        }

        public StoryItem(int number, String sectionLabel, String badge, String title, String body,
                         @Nullable String imageUrl, boolean isHistoryStage) {
            this(number, sectionLabel, badge, title, body, imageUrl, isHistoryStage, isHistoryStage ? "history" : "");
        }

        public StoryItem(int number, String sectionLabel, String badge, String title, String body,
                         @Nullable String imageUrl, boolean isHistoryStage, String storyCategory) {
            this.number = number;
            this.sectionLabel = sectionLabel;
            this.badge = badge;
            this.title = title;
            this.body = body;
            this.imageUrl = imageUrl;
            this.isHistoryStage = isHistoryStage;
            this.storyCategory = storyCategory != null ? storyCategory : "";
        }
    }

    private final List<StoryItem> items = new ArrayList<>();

    public SomaliaStoryAdapter(List<StoryItem> items) {
        if (items != null) {
            this.items.addAll(items);
        }
    }

    public void updateItems(List<StoryItem> newItems) {
        items.clear();
        if (newItems != null) {
            items.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public StoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemSomaliaStoryCardBinding binding = ItemSomaliaStoryCardBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new StoryViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull StoryViewHolder holder, int position) {
        StoryItem item = items.get(position);
        holder.binding.tvStoryOrder.setText(String.format(Locale.US, "%02d", item.number));
        holder.binding.tvStoryBadge.setText(item.badge);
        holder.binding.tvStoryTitle.setText(item.title);
        holder.binding.tvStoryBody.setText(item.body);

        SomaliaUiUtils.loadRealPhotoOrFallback(
                holder.binding.ivStoryThumb, item.imageUrl, holder.binding.tvStoryOrder);

        holder.binding.getRoot().setOnClickListener(v -> {
            SomaliaUiUtils.performHapticClick(v);
            Context ctx = v.getContext();
            Intent intent = new Intent(ctx, BaroStoryDetailActivity.class);
            intent.putExtra(BaroStoryDetailActivity.EXTRA_NUMBER, item.number);
            intent.putExtra(BaroStoryDetailActivity.EXTRA_SECTION, item.sectionLabel);
            intent.putExtra(BaroStoryDetailActivity.EXTRA_BADGE, item.badge);
            intent.putExtra(BaroStoryDetailActivity.EXTRA_TITLE, item.title);
            intent.putExtra(BaroStoryDetailActivity.EXTRA_BODY, item.body);
            intent.putExtra(BaroStoryDetailActivity.EXTRA_IMAGE_URL, item.imageUrl);
            intent.putExtra(BaroStoryDetailActivity.EXTRA_IS_HISTORY_STAGE, item.isHistoryStage);
            intent.putExtra(BaroStoryDetailActivity.EXTRA_STORY_CATEGORY, item.storyCategory);
            ctx.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class StoryViewHolder extends RecyclerView.ViewHolder {
        final ItemSomaliaStoryCardBinding binding;

        StoryViewHolder(ItemSomaliaStoryCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
