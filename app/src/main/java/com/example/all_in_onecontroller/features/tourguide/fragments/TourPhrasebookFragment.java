package com.example.all_in_onecontroller.features.tourguide.fragments;

import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.viewpager2.widget.ViewPager2;

import com.example.all_in_onecontroller.R;
import com.example.all_in_onecontroller.databinding.FragmentTourPhrasebookBinding;
import com.example.all_in_onecontroller.features.barodalkaga.data.SomaliaJsonRepository;
import com.example.all_in_onecontroller.features.barodalkaga.model.SomaliaContentModels.SomaliPhrase;
import com.example.all_in_onecontroller.features.shared.FlashcardAdapter;
import com.example.all_in_onecontroller.features.shared.PhraseRowAdapter;
import com.example.all_in_onecontroller.features.shared.SomaliaUiUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Phrasebook & Learn Somali Fragment:
 * - ViewPager2 interactive flashcards with smooth 3D Y-axis flip animation
 * - Clean MaterialCardView rows with TTS audio play buttons and animated ripple feedback
 */
public class TourPhrasebookFragment extends Fragment {

    private FragmentTourPhrasebookBinding binding;
    private TextToSpeech tts;
    private List<SomaliPhrase> allPhrases;
    private FlashcardAdapter flashcardAdapter;
    private PhraseRowAdapter phraseRowAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentTourPhrasebookBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        allPhrases = SomaliaJsonRepository.getEssentialPhrases();

        tts = new TextToSpeech(requireContext(), status -> {
            if (status == TextToSpeech.SUCCESS && tts != null) {
                tts.setLanguage(Locale.US);
                tts.setSpeechRate(0.92f);
            }
        });

        setupFlashcards();
        setupPhraseList();
        setupCategoryChips();
    }

    private void setupFlashcards() {
        flashcardAdapter = new FlashcardAdapter(allPhrases, this::speakPhrase);
        binding.vpFlashcards.setAdapter(flashcardAdapter);
        binding.vpFlashcards.setOffscreenPageLimit(1);

        updateCounter(0, allPhrases.size());

        binding.vpFlashcards.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                updateCounter(position, flashcardAdapter.getItemCount());
            }
        });

        binding.btnFlashPrev.setOnClickListener(v -> {
            SomaliaUiUtils.performHapticClick(v);
            int cur = binding.vpFlashcards.getCurrentItem();
            if (cur > 0) binding.vpFlashcards.setCurrentItem(cur - 1, true);
        });

        binding.btnFlashNext.setOnClickListener(v -> {
            SomaliaUiUtils.performHapticClick(v);
            int cur = binding.vpFlashcards.getCurrentItem();
            if (cur < flashcardAdapter.getItemCount() - 1) {
                binding.vpFlashcards.setCurrentItem(cur + 1, true);
            }
        });
    }

    private void setupPhraseList() {
        phraseRowAdapter = new PhraseRowAdapter(allPhrases, this::speakPhrase);
        binding.rvPhraseRows.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvPhraseRows.setAdapter(phraseRowAdapter);
    }

    private void setupCategoryChips() {
        binding.chipGroupPhrases.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            SomaliaUiUtils.performHapticClick(group);
            int id = checkedIds.get(0);
            String filter = null;
            if (id == R.id.chipPhraseGreetings) filter = "Greetings";
            else if (id == R.id.chipPhraseTravel) filter = "Travel";
            else if (id == R.id.chipPhraseDining) filter = "Dining";
            else if (id == R.id.chipPhraseMarket) filter = "Market";
            else if (id == R.id.chipPhraseEmergency) filter = "Emergency";

            List<SomaliPhrase> filtered = new ArrayList<>();
            for (SomaliPhrase p : allPhrases) {
                if (filter == null || p.category.equalsIgnoreCase(filter)) {
                    filtered.add(p);
                }
            }
            phraseRowAdapter.updateList(filtered);
            flashcardAdapter.updateItems(filtered);
            binding.vpFlashcards.setCurrentItem(0, false);
            updateCounter(0, filtered.size());
        });
    }

    private void updateCounter(int position, int total) {
        if (binding == null) return;
        if (total <= 0) {
            binding.tvFlashCounter.setText("0 / 0");
        } else {
            binding.tvFlashCounter.setText((position + 1) + " / " + total);
        }
    }

    private void speakPhrase(SomaliPhrase phrase) {
        if (tts != null) {
            tts.speak(phrase.somali, TextToSpeech.QUEUE_FLUSH, null, "somali_phrase");
        }
        if (getContext() != null) {
            Toast.makeText(getContext(), phrase.somali + " — " + phrase.english, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onDestroyView() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
            tts = null;
        }
        super.onDestroyView();
        binding = null;
    }
}
