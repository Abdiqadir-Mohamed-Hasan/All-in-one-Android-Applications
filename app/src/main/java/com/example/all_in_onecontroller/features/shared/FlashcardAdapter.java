package com.example.all_in_onecontroller.features.shared;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.all_in_onecontroller.databinding.ItemFlashcardBinding;
import com.example.all_in_onecontroller.features.barodalkaga.model.SomaliaContentModels.SomaliPhrase;

import java.util.ArrayList;
import java.util.List;

/**
 * ViewPager2 adapter for interactive Somali flashcards featuring a smooth 3D Y-axis flip animation.
 */
public class FlashcardAdapter extends RecyclerView.Adapter<FlashcardAdapter.FlashcardViewHolder> {

    public interface OnSpeakClickListener {
        void onSpeak(SomaliPhrase phrase);
    }

    private final List<SomaliPhrase> items = new ArrayList<>();
    private final OnSpeakClickListener speakListener;

    public FlashcardAdapter(List<SomaliPhrase> phrases, OnSpeakClickListener speakListener) {
        if (phrases != null) {
            this.items.addAll(phrases);
        }
        this.speakListener = speakListener;
    }

    public void updateItems(List<SomaliPhrase> newItems) {
        items.clear();
        if (newItems != null) {
            items.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public FlashcardViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemFlashcardBinding binding = ItemFlashcardBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new FlashcardViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull FlashcardViewHolder holder, int position) {
        holder.bind(items.get(position), speakListener);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class FlashcardViewHolder extends RecyclerView.ViewHolder {
        private final ItemFlashcardBinding binding;
        private boolean isFlipped = false;
        private boolean isAnimating = false;

        FlashcardViewHolder(ItemFlashcardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            float scale = binding.getRoot().getResources().getDisplayMetrics().density;
            binding.cardFlashFront.setCameraDistance(8000f * scale);
            binding.cardFlashBack.setCameraDistance(8000f * scale);
        }

        void bind(SomaliPhrase phrase, OnSpeakClickListener speakListener) {
            // Reset face state on rebind
            isFlipped = false;
            isAnimating = false;
            binding.cardFlashFront.setVisibility(View.VISIBLE);
            binding.cardFlashFront.setRotationY(0f);
            binding.cardFlashBack.setVisibility(View.GONE);
            binding.cardFlashBack.setRotationY(0f);

            binding.tvFrontCategory.setText(phrase.category);
            binding.tvFrontSomali.setText(phrase.somali);
            binding.tvFrontPhonetic.setText("/" + phrase.phonetic + "/");

            binding.tvBackEnglish.setText(phrase.english);
            binding.tvBackNote.setText(phrase.usageNote);

            binding.btnFlashSpeak.setOnClickListener(v -> {
                SomaliaUiUtils.animatePop(v);
                if (speakListener != null) {
                    speakListener.onSpeak(phrase);
                }
            });

            View.OnClickListener flipClick = v -> flipCard();
            binding.cardFlashFront.setOnClickListener(flipClick);
            binding.cardFlashBack.setOnClickListener(flipClick);
        }

        private void flipCard() {
            if (isAnimating) return;
            SomaliaUiUtils.performHapticClick(binding.getRoot());

            View visibleCard = isFlipped ? binding.cardFlashBack : binding.cardFlashFront;
            View hiddenCard = isFlipped ? binding.cardFlashFront : binding.cardFlashBack;

            if (SomaliaUiUtils.isReducedMotion(binding.getRoot().getContext())) {
                visibleCard.setVisibility(View.GONE);
                hiddenCard.setVisibility(View.VISIBLE);
                hiddenCard.setRotationY(0f);
                isFlipped = !isFlipped;
                return;
            }

            isAnimating = true;

            ObjectAnimator flipOut = ObjectAnimator.ofFloat(visibleCard, View.ROTATION_Y, 0f, 90f);
            flipOut.setDuration(180);
            flipOut.setInterpolator(new AccelerateDecelerateInterpolator());

            flipOut.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                    visibleCard.setVisibility(View.GONE);
                    hiddenCard.setVisibility(View.VISIBLE);
                    hiddenCard.setRotationY(-90f);

                    ObjectAnimator flipIn = ObjectAnimator.ofFloat(hiddenCard, View.ROTATION_Y, -90f, 0f);
                    flipIn.setDuration(180);
                    flipIn.setInterpolator(new AccelerateDecelerateInterpolator());
                    flipIn.addListener(new AnimatorListenerAdapter() {
                        @Override
                        public void onAnimationEnd(Animator anim) {
                            isFlipped = !isFlipped;
                            isAnimating = false;
                        }
                    });
                    flipIn.start();
                }
            });

            flipOut.start();
        }
    }
}
