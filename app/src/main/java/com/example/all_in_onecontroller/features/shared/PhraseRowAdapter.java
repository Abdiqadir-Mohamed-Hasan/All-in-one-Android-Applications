package com.example.all_in_onecontroller.features.shared;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.all_in_onecontroller.databinding.ItemPhraseRowBinding;
import com.example.all_in_onecontroller.features.barodalkaga.model.SomaliaContentModels.SomaliPhrase;

import java.util.ArrayList;
import java.util.List;

/**
 * Material 3 Phrasebook list adapter with animated audio play buttons and ripple feedback.
 */
public class PhraseRowAdapter extends RecyclerView.Adapter<PhraseRowAdapter.PhraseViewHolder> {

    public interface OnAudioPlayListener {
        void onPlay(SomaliPhrase phrase);
    }

    private final List<SomaliPhrase> items = new ArrayList<>();
    private final OnAudioPlayListener listener;

    public PhraseRowAdapter(List<SomaliPhrase> phrases, OnAudioPlayListener listener) {
        if (phrases != null) {
            items.addAll(phrases);
        }
        this.listener = listener;
    }

    public void updateList(List<SomaliPhrase> newItems) {
        items.clear();
        if (newItems != null) {
            items.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public PhraseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemPhraseRowBinding binding = ItemPhraseRowBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new PhraseViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull PhraseViewHolder holder, int position) {
        SomaliPhrase phrase = items.get(position);
        holder.binding.tvPhraseCategory.setText(phrase.category);
        holder.binding.tvPhraseSomali.setText(phrase.somali);
        holder.binding.tvPhraseEnglish.setText(phrase.english);
        holder.binding.tvPhrasePhonetic.setText("Pronunciation: " + phrase.phonetic);

        holder.binding.btnPhraseAudio.setOnClickListener(v -> {
            SomaliaUiUtils.animatePop(v);
            if (listener != null) {
                listener.onPlay(phrase);
            }
        });

        holder.binding.getRoot().setOnClickListener(v -> {
            SomaliaUiUtils.performHapticClick(v);
            SomaliaUiUtils.animatePop(holder.binding.btnPhraseAudio);
            if (listener != null) {
                listener.onPlay(phrase);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class PhraseViewHolder extends RecyclerView.ViewHolder {
        final ItemPhraseRowBinding binding;

        PhraseViewHolder(ItemPhraseRowBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
