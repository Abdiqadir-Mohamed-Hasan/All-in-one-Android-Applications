package com.example.all_in_onecontroller.features.barodalkaga;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.all_in_onecontroller.R;
import com.example.all_in_onecontroller.databinding.ActivityBaroStoryDetailBinding;
import com.example.all_in_onecontroller.features.barodalkaga.audio.SomaliAudioNarrator;
import com.example.all_in_onecontroller.features.barodalkaga.data.BaroEnglishTranslations;
import com.example.all_in_onecontroller.features.barodalkaga.data.BaroEnglishTranslations.EnglishArticle;
import com.example.all_in_onecontroller.features.barodalkaga.data.BaroPreferences;
import com.example.all_in_onecontroller.features.barodalkaga.data.SomaliaJsonRepository;
import com.example.all_in_onecontroller.features.barodalkaga.model.SomaliaContentModels.CultureCategory;
import com.example.all_in_onecontroller.features.barodalkaga.model.SomaliaContentModels.HistoryStage;
import com.example.all_in_onecontroller.features.barodalkaga.model.SomaliaContentModels.SomaliHero;
import com.example.all_in_onecontroller.features.barodalkaga.model.SomaliaContentModels.SomaliPresident;
import com.example.all_in_onecontroller.features.barodalkaga.model.SomaliaContentModels.StorySection;
import com.example.all_in_onecontroller.features.shared.SomaliaUiUtils;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Interactive, structured reading screen for Taariikhda (8 stages with prev/next timeline stepper,
 * key highlights, and structured sub-sections), National Heroes, Presidents, and Culture Categories.
 */
public class BaroStoryDetailActivity extends AppCompatActivity {

    public static final String EXTRA_NUMBER = "extra_story_number";
    public static final String EXTRA_SECTION = "extra_story_section";
    public static final String EXTRA_BADGE = "extra_story_badge";
    public static final String EXTRA_TITLE = "extra_story_title";
    public static final String EXTRA_BODY = "extra_story_body";
    public static final String EXTRA_IMAGE_URL = "extra_story_image_url";
    public static final String EXTRA_IS_HISTORY_STAGE = "extra_is_history_stage";
    public static final String EXTRA_STORY_CATEGORY = "extra_story_category";

    private ActivityBaroStoryDetailBinding binding;
    private TextToSpeech tts;
    private SomaliAudioNarrator somaliNarrator;
    private boolean isSpeaking = false;
    private boolean isAudioLoading = false;
    private float currentBodySp = 15.5f;
    private final List<TextView> resizableBodyViews = new ArrayList<>();

    private boolean isHistoryStage = false;
    private String storyCategory = null;
    private int storyNumber = 1;
    private boolean showEnglish = false;
    private int currentStageIndex = -1;
    private List<HistoryStage> allStages = new ArrayList<>();

    private String currentTitle = "";
    private String currentBadge = "";
    private String currentBody = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SomaliaUiUtils.enableHeroEdgeToEdge(this);

        binding = ActivityBaroStoryDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) binding.toolbarStory.getLayoutParams();
            lp.topMargin = bars.top;
            binding.toolbarStory.setLayoutParams(lp);
            int extraBottom = dp(24);
            binding.scrollStoryDetail.setPadding(0, 0, 0, bars.bottom + extraBottom);
            return insets;
        });

        somaliNarrator = new SomaliAudioNarrator(this);
        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS && tts != null) {
                tts.setLanguage(Locale.US);
                tts.setSpeechRate(0.92f);
            }
        });

        binding.toolbarStory.setNavigationOnClickListener(v -> {
            SomaliaUiUtils.performHapticClick(v);
            finish();
        });
        SomaliaUiUtils.bindCollapsingToolbarIconTint(binding.appBarStory, binding.toolbarStory);

        binding.btnShareStory.setOnClickListener(v -> {
            SomaliaUiUtils.animatePop(v);
            Intent share = new Intent(Intent.ACTION_SEND);
            share.setType("text/plain");
            share.putExtra(Intent.EXTRA_SUBJECT, currentTitle);
            share.putExtra(Intent.EXTRA_TEXT, currentTitle + " (" + currentBadge + ")\n\n" + currentBody);
            startActivity(Intent.createChooser(share, "Share"));
        });

        binding.btnStoryListen.setOnClickListener(v -> {
            SomaliaUiUtils.animatePop(v);
            toggleReadAloud();
        });

        binding.btnStoryLanguage.setOnClickListener(v -> {
            SomaliaUiUtils.animatePop(v);
            stopSpeaking();
            showEnglish = !showEnglish;
            updateLanguageButtonUi();
            bindCurrentContent();
        });

        binding.btnTextSmaller.setOnClickListener(v -> {
            SomaliaUiUtils.performHapticClick(v);
            if (currentBodySp > 13f) {
                currentBodySp -= 1.5f;
                applyBodyTextSize();
            }
        });

        binding.btnTextLarger.setOnClickListener(v -> {
            SomaliaUiUtils.performHapticClick(v);
            if (currentBodySp < 22f) {
                currentBodySp += 1.5f;
                applyBodyTextSize();
            }
        });

        showEnglish = BaroPreferences.isEnglish(this);
        isHistoryStage = getIntent().getBooleanExtra(EXTRA_IS_HISTORY_STAGE, false);
        storyCategory = getIntent().getStringExtra(EXTRA_STORY_CATEGORY);
        storyNumber = getIntent().getIntExtra(EXTRA_NUMBER, 1);

        if (isHistoryStage) {
            allStages = SomaliaJsonRepository.getInstance(this).getHistoryStages();
            currentStageIndex = Math.max(0, Math.min(storyNumber - 1, allStages.size() - 1));
            setupStageNavigation();
        }
        updateLanguageButtonUi();
        bindCurrentContent();
    }

    private void updateLanguageButtonUi() {
        binding.btnStoryLanguage.setText(showEnglish ? "Soomaali" : "English");
        if (!isSpeaking) {
            binding.btnStoryListen.setText(showEnglish ? "Listen" : "Dhageyso");
        }
    }

    private void bindCurrentContent() {
        if (isHistoryStage) {
            bindHistoryStage(currentStageIndex);
        } else if ("hero".equals(storyCategory)) {
            List<SomaliHero> heroes = SomaliaJsonRepository.getInstance(this).getHeroes();
            SomaliHero found = null;
            for (SomaliHero h : heroes) {
                if (h.order == storyNumber) {
                    found = h;
                    break;
                }
            }
            if (found != null) {
                EnglishArticle en = showEnglish ? BaroEnglishTranslations.getArticle(this, "heroes", found.order) : null;
                bindStructuredArticle(found.order,
                        showEnglish ? "Somali National Heroes" : "Halgamaayaasha Gobannimo-doonka",
                        en != null ? en.badge : found.era,
                        en != null ? en.title : found.name,
                        en != null ? en.summary : found.biography,
                        found.imageUrl,
                        en != null ? en.highlights : found.highlights,
                        en != null ? en.sections : found.sections);
            } else {
                bindGenericStory(storyNumber, getIntent().getStringExtra(EXTRA_SECTION),
                        getIntent().getStringExtra(EXTRA_BADGE), getIntent().getStringExtra(EXTRA_TITLE),
                        getIntent().getStringExtra(EXTRA_BODY), getIntent().getStringExtra(EXTRA_IMAGE_URL));
            }
        } else if ("president".equals(storyCategory)) {
            List<SomaliPresident> presidents = SomaliaJsonRepository.getInstance(this).getPresidents();
            SomaliPresident found = null;
            for (SomaliPresident p : presidents) {
                if (p.order == storyNumber) {
                    found = p;
                    break;
                }
            }
            if (found != null) {
                EnglishArticle en = showEnglish ? BaroEnglishTranslations.getArticle(this, "presidents", found.order) : null;
                bindStructuredArticle(found.order,
                        showEnglish ? "Presidents of Somalia" : "Madaxweynayaashii Soomaaliya",
                        en != null ? en.badge : found.term,
                        en != null ? en.title : found.name,
                        en != null ? en.summary : found.biography,
                        found.imageUrl,
                        en != null ? en.highlights : found.highlights,
                        en != null ? en.sections : found.sections);
            } else {
                bindGenericStory(storyNumber, getIntent().getStringExtra(EXTRA_SECTION),
                        getIntent().getStringExtra(EXTRA_BADGE), getIntent().getStringExtra(EXTRA_TITLE),
                        getIntent().getStringExtra(EXTRA_BODY), getIntent().getStringExtra(EXTRA_IMAGE_URL));
            }
        } else if ("culture".equals(storyCategory)) {
            List<CultureCategory> cats = SomaliaJsonRepository.getInstance(this).getCultureCategories();
            CultureCategory found = null;
            for (CultureCategory c : cats) {
                if (c.categoryNumber == storyNumber) {
                    found = c;
                    break;
                }
            }
            if (found != null) {
                EnglishArticle en = showEnglish ? BaroEnglishTranslations.getArticle(this, "culture", found.categoryNumber) : null;
                bindStructuredArticle(found.categoryNumber,
                        showEnglish ? "Somali Culture & Heritage" : "Dhaqanka Soomaaliyeed",
                        en != null ? en.badge : ("Qaybta " + found.categoryNumber),
                        en != null ? en.title : found.category,
                        en != null ? en.summary : found.content,
                        found.imageUrl,
                        en != null ? en.highlights : found.highlights,
                        en != null ? en.sections : found.sections);
            } else {
                bindGenericStory(storyNumber, getIntent().getStringExtra(EXTRA_SECTION),
                        getIntent().getStringExtra(EXTRA_BADGE), getIntent().getStringExtra(EXTRA_TITLE),
                        getIntent().getStringExtra(EXTRA_BODY), getIntent().getStringExtra(EXTRA_IMAGE_URL));
            }
        } else {
            binding.btnStoryLanguage.setVisibility(View.GONE);
            bindGenericStory(storyNumber, getIntent().getStringExtra(EXTRA_SECTION),
                    getIntent().getStringExtra(EXTRA_BADGE), getIntent().getStringExtra(EXTRA_TITLE),
                    getIntent().getStringExtra(EXTRA_BODY), getIntent().getStringExtra(EXTRA_IMAGE_URL));
        }
    }

    private void bindHistoryStage(int index) {
        if (index < 0 || index >= allStages.size()) return;
        stopSpeaking();

        HistoryStage stage = allStages.get(index);
        EnglishArticle en = showEnglish ? BaroEnglishTranslations.getArticle(this, "stages", stage.stageNumber) : null;
        String displayTitle = en != null ? en.title : stage.title;
        String displayPeriod = en != null ? en.badge : stage.period;
        String displaySummary = en != null ? en.summary : stage.content;
        List<String> displayHighlights = en != null ? en.highlights : stage.highlights;
        List<StorySection> displaySections = en != null ? en.sections : stage.sections;

        currentTitle = displayTitle;
        currentBadge = displayPeriod;
        currentBody = buildReadableText(displaySummary, displaySections);

        binding.collapsingToolbarStory.setTitle(displayTitle);
        binding.tvStoryHeroBadge.setText(displayPeriod);
        binding.tvStoryHeroMonogram.setText(String.format(Locale.US, "%02d", stage.stageNumber));
        binding.tvStoryDetailSection.setText(showEnglish ? "History of Somalia" : "Taariikhda Soomaaliya");
        binding.tvStageStepIndicator.setVisibility(View.VISIBLE);
        binding.tvStageStepIndicator.setText(showEnglish
                ? ("Era " + stage.stageNumber + " / " + allStages.size())
                : ("Marxaladda " + stage.stageNumber + " / " + allStages.size()));
        binding.tvStoryDetailTitle.setText(displayTitle);
        binding.tvHighlightsHeader.setText(showEnglish ? "Key Highlights" : "Qodobbo Muhiim ah");

        SomaliaUiUtils.loadRealPhotoOrFallback(binding.ivStoryHero, stage.imageUrl, binding.layoutStoryHeroFallback);

        // Render Key Highlights
        binding.containerHighlights.removeAllViews();
        if (displayHighlights != null && !displayHighlights.isEmpty()) {
            binding.cardKeyHighlights.setVisibility(View.VISIBLE);
            int textColor = ContextCompat.getColor(this, R.color.somalia_on_primary_container);
            for (String h : displayHighlights) {
                TextView tv = new TextView(this);
                tv.setText("•  " + h);
                tv.setTextColor(textColor);
                tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
                tv.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
                tv.setLineSpacing(0f, 1.3f);
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                params.bottomMargin = dp(6);
                tv.setLayoutParams(params);
                binding.containerHighlights.addView(tv);
            }
        } else {
            binding.cardKeyHighlights.setVisibility(View.GONE);
        }

        // Render Structured Sections as clean Material 3 reading cards
        renderStructuredSections(displaySections, displaySummary);

        // Update Prev/Next button states
        binding.layoutStageNavigation.setVisibility(View.VISIBLE);
        binding.btnPrevStage.setEnabled(index > 0);
        binding.btnPrevStage.setAlpha(index > 0 ? 1f : 0.45f);
        binding.btnNextStage.setEnabled(index < allStages.size() - 1);
        binding.btnNextStage.setAlpha(index < allStages.size() - 1 ? 1f : 0.45f);
        binding.btnPrevStage.setText(showEnglish ? "Previous Era" : "Marxaladdii Hore");
        binding.btnNextStage.setText(showEnglish ? "Next Era" : "Marxaladda Xigta");

        binding.scrollStoryDetail.smoothScrollTo(0, 0);
        binding.appBarStory.setExpanded(true, true);
    }

    private void setupStageNavigation() {
        binding.btnPrevStage.setOnClickListener(v -> {
            if (currentStageIndex > 0) {
                SomaliaUiUtils.performHapticClick(v);
                currentStageIndex--;
                bindHistoryStage(currentStageIndex);
            }
        });
        binding.btnNextStage.setOnClickListener(v -> {
            if (currentStageIndex < allStages.size() - 1) {
                SomaliaUiUtils.performHapticClick(v);
                currentStageIndex++;
                bindHistoryStage(currentStageIndex);
            }
        });
    }

    private void bindStructuredArticle(int number, String section, String badge, String title,
                                       String body, String imageUrl, List<String> highlights,
                                       List<StorySection> sections) {
        currentTitle = title != null ? title : "";
        currentBadge = badge != null ? badge : "";
        currentBody = buildReadableText(body != null ? body : "", sections);

        binding.collapsingToolbarStory.setTitle(currentTitle);
        binding.tvStoryHeroBadge.setText(currentBadge);
        binding.tvStoryHeroMonogram.setText(String.format(Locale.US, "%02d", number));
        binding.tvStoryDetailSection.setText(section != null ? section : "Baro Dalkaga");
        binding.tvStoryDetailTitle.setText(currentTitle);
        binding.tvHighlightsHeader.setText(showEnglish ? "Key Highlights" : "Qodobbo Muhiim ah");
        binding.layoutStageNavigation.setVisibility(View.GONE);

        SomaliaUiUtils.loadRealPhotoOrFallback(binding.ivStoryHero, imageUrl, binding.layoutStoryHeroFallback);

        binding.containerHighlights.removeAllViews();
        if (highlights != null && !highlights.isEmpty()) {
            binding.cardKeyHighlights.setVisibility(View.VISIBLE);
            int textColor = ContextCompat.getColor(this, R.color.somalia_on_primary_container);
            for (String h : highlights) {
                TextView tv = new TextView(this);
                tv.setText("•  " + h);
                tv.setTextColor(textColor);
                tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
                tv.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
                tv.setLineSpacing(0f, 1.3f);
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                params.bottomMargin = dp(6);
                tv.setLayoutParams(params);
                binding.containerHighlights.addView(tv);
            }
        } else {
            binding.cardKeyHighlights.setVisibility(View.GONE);
        }

        renderStructuredSections(sections, currentBody);
    }

    private void bindGenericStory(int number, String section, String badge, String title, String body, String imageUrl) {
        currentTitle = title != null ? title : "";
        currentBadge = badge != null ? badge : "";
        currentBody = body != null ? body : "";

        binding.collapsingToolbarStory.setTitle(currentTitle);
        binding.tvStoryHeroBadge.setText(currentBadge);
        binding.tvStoryHeroMonogram.setText(String.format(Locale.US, "%02d", number));
        binding.tvStoryDetailSection.setText(section != null ? section : "Baro Dalkaga");
        binding.tvStoryDetailTitle.setText(currentTitle);
        binding.cardKeyHighlights.setVisibility(View.GONE);
        binding.layoutStageNavigation.setVisibility(View.GONE);

        SomaliaUiUtils.loadRealPhotoOrFallback(binding.ivStoryHero, imageUrl, binding.layoutStoryHeroFallback);

        // Auto-split long biographies/culture text into readable 2-sentence paragraphs inside a clean card
        List<StorySection> autoSections = new ArrayList<>();
        if (!currentBody.isEmpty()) {
            String[] sentences = currentBody.split("(?<=\\.)\\s+");
            StringBuilder chunk = new StringBuilder();
            int count = 0;
            int part = 1;
            for (String s : sentences) {
                if (chunk.length() > 0) chunk.append(" ");
                chunk.append(s);
                count++;
                if (count >= 2) {
                    autoSections.add(new StorySection(part == 1 ? BaroPreferences.tr(this, "Taariikh Kooban", "Overview") : "", chunk.toString()));
                    chunk.setLength(0);
                    count = 0;
                    part++;
                }
            }
            if (chunk.length() > 0) {
                autoSections.add(new StorySection(part == 1 ? BaroPreferences.tr(this, "Taariikh Kooban", "Overview") : "", chunk.toString()));
            }
        }
        renderStructuredSections(autoSections, currentBody);
    }

    private void renderStructuredSections(List<StorySection> sections, String fallbackBody) {
        binding.containerStructuredSections.removeAllViews();
        resizableBodyViews.clear();

        if (sections == null || sections.isEmpty()) {
            binding.tvStoryDetailBody.setVisibility(View.VISIBLE);
            binding.tvStoryDetailBody.setText(fallbackBody);
            resizableBodyViews.add(binding.tvStoryDetailBody);
            applyBodyTextSize();
            return;
        }

        binding.tvStoryDetailBody.setVisibility(View.GONE);
        int cardBg = ContextCompat.getColor(this, R.color.somalia_surface_card);
        int cardStroke = ContextCompat.getColor(this, R.color.somalia_outline_variant);
        int headingColor = ContextCompat.getColor(this, R.color.somalia_primary);
        int bodyColor = ContextCompat.getColor(this, R.color.somalia_on_surface);

        for (StorySection sec : sections) {
            MaterialCardView card = new MaterialCardView(this);
            LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            cardParams.bottomMargin = dp(12);
            card.setLayoutParams(cardParams);
            card.setRadius(dp(20));
            card.setCardElevation(0f);
            card.setCardBackgroundColor(cardBg);
            card.setStrokeColor(cardStroke);
            card.setStrokeWidth(dp(1));

            LinearLayout inner = new LinearLayout(this);
            inner.setOrientation(LinearLayout.VERTICAL);
            inner.setPadding(dp(18), dp(16), dp(18), dp(16));

            if (sec.heading != null && !sec.heading.trim().isEmpty()) {
                TextView tvHeading = new TextView(this);
                tvHeading.setText(sec.heading);
                tvHeading.setTextColor(headingColor);
                tvHeading.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
                tvHeading.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
                LinearLayout.LayoutParams hParams = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                hParams.bottomMargin = dp(8);
                tvHeading.setLayoutParams(hParams);
                inner.addView(tvHeading);
            }

            TextView tvBody = new TextView(this);
            tvBody.setText(sec.body);
            tvBody.setTextColor(bodyColor);
            tvBody.setTextSize(TypedValue.COMPLEX_UNIT_SP, currentBodySp);
            tvBody.setTypeface(Typeface.SANS_SERIF, Typeface.NORMAL);
            tvBody.setLineSpacing(0f, 1.45f);
            inner.addView(tvBody);
            resizableBodyViews.add(tvBody);

            card.addView(inner);
            binding.containerStructuredSections.addView(card);
        }
    }

    private void applyBodyTextSize() {
        for (TextView tv : resizableBodyViews) {
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, currentBodySp);
        }
    }

    private void toggleReadAloud() {
        if (isSpeaking || isAudioLoading) {
            stopSpeaking();
            return;
        }

        if (showEnglish) {
            if (tts == null) return;
            isSpeaking = true;
            binding.btnStoryListen.setText("Stop");
            binding.btnStoryListen.setIconResource(R.drawable.ic_pause);
            tts.speak(currentTitle + ". " + currentBody, TextToSpeech.QUEUE_FLUSH, null, "baro_story_tts");
            return;
        }

        // Somali narration via Microsoft Azure Neural voice: so-SO-MuuseNeural (Male) + local MP3 cache
        String articleKey = (isHistoryStage ? "stage_" + (currentStageIndex + 1)
                : (storyCategory != null ? storyCategory : "story") + "_" + storyNumber);
        String fullSomaliText = currentTitle + ". " + currentBody;

        somaliNarrator.play(articleKey, fullSomaliText, SomaliAudioNarrator.VOICE_MUUSE,
                new SomaliAudioNarrator.Callback() {
                    @Override
                    public void onLoading() {
                        if (binding == null) return;
                        isAudioLoading = true;
                        binding.btnStoryListen.setEnabled(false);
                        binding.btnStoryListen.setText("Diyaarinaya...");
                    }

                    @Override
                    public void onPlaying() {
                        if (binding == null) return;
                        isAudioLoading = false;
                        isSpeaking = true;
                        binding.btnStoryListen.setEnabled(true);
                        binding.btnStoryListen.setText("Jooji");
                        binding.btnStoryListen.setIconResource(R.drawable.ic_pause);
                    }

                    @Override
                    public void onCompleted() {
                        stopSpeaking();
                    }

                    @Override
                    public void onError(String message) {
                        stopSpeaking();
                        if (binding != null) {
                            com.google.android.material.snackbar.Snackbar
                                    .make(binding.getRoot(), message,
                                            com.google.android.material.snackbar.Snackbar.LENGTH_LONG)
                                    .show();
                        }
                    }
                });
    }

    private void stopSpeaking() {
        isSpeaking = false;
        isAudioLoading = false;
        if (tts != null) tts.stop();
        if (somaliNarrator != null) somaliNarrator.stop();
        if (binding != null) {
            binding.btnStoryListen.setEnabled(true);
            binding.btnStoryListen.setText(showEnglish ? "Listen" : "Dhageyso");
            binding.btnStoryListen.setIconResource(R.drawable.ic_volume_up);
        }
    }

    private String buildReadableText(String fallback, List<StorySection> sections) {
        if (sections == null || sections.isEmpty()) return fallback;
        StringBuilder sb = new StringBuilder();
        for (StorySection s : sections) {
            if (s.heading != null && !s.heading.isEmpty()) {
                sb.append(s.heading).append(". ");
            }
            if (s.body != null && !s.body.isEmpty()) {
                sb.append(s.body).append(" ");
            }
        }
        return sb.length() > 0 ? sb.toString().trim() : fallback;
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onStop() {
        stopSpeaking();
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        if (somaliNarrator != null) {
            somaliNarrator.release();
        }
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        super.onDestroy();
    }
}
