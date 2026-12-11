package com.example.all_in_onecontroller.features.barodalkaga;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.all_in_onecontroller.R;
import com.example.all_in_onecontroller.databinding.ActivityBaroQuizBinding;
import com.example.all_in_onecontroller.features.barodalkaga.data.BaroPreferences;
import com.example.all_in_onecontroller.features.barodalkaga.data.BaroQuizBank;
import com.example.all_in_onecontroller.features.barodalkaga.data.BaroQuizBank.QuizQuestion;
import com.example.all_in_onecontroller.features.shared.SomaliaUiUtils;
import com.google.android.material.card.MaterialCardView;

import java.util.List;

/**
 * Interactive Material Design 3 Quiz Activity for Gobollada, Taariikhda (Marxaladaha, Halgamaayaasha,
 * Madaxweynayaashii), and Dhaqanka.
 */
public class BaroQuizActivity extends AppCompatActivity {

    public static final String EXTRA_QUIZ_TOPIC = "extra_quiz_topic";
    private static final String STATE_INDEX = "state_quiz_index";
    private static final String STATE_SCORE = "state_quiz_score";

    private ActivityBaroQuizBinding binding;
    private String topic;
    private List<QuizQuestion> questions;
    private int currentIndex = 0;
    private int score = 0;
    private boolean answeredCurrent = false;

    private MaterialCardView[] optionCards;
    private TextView[] optionTexts;

    public static void start(Context context, String topic) {
        Intent intent = new Intent(context, BaroQuizActivity.class);
        intent.putExtra(EXTRA_QUIZ_TOPIC, topic);
        context.startActivity(intent);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SomaliaUiUtils.enableAdaptiveEdgeToEdge(this);

        binding = ActivityBaroQuizBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        topic = getIntent().getStringExtra(EXTRA_QUIZ_TOPIC);
        if (topic == null) topic = BaroQuizBank.TOPIC_GOBOLLADA;

        binding.toolbarQuiz.setTitle(BaroQuizBank.getTopicTitle(topic));
        binding.toolbarQuiz.setNavigationOnClickListener(v -> {
            SomaliaUiUtils.performHapticClick(v);
            finish();
        });

        optionCards = new MaterialCardView[]{
                binding.cardOption0, binding.cardOption1, binding.cardOption2, binding.cardOption3
        };
        optionTexts = new TextView[]{
                binding.tvOption0, binding.tvOption1, binding.tvOption2, binding.tvOption3
        };

        for (int i = 0; i < optionCards.length; i++) {
            final int choiceIndex = i;
            optionCards[i].setOnClickListener(v -> onAnswerSelected(choiceIndex));
        }

        binding.btnQuizNext.setOnClickListener(v -> {
            SomaliaUiUtils.performHapticClick(v);
            currentIndex++;
            if (currentIndex < questions.size()) {
                renderQuestion();
            } else {
                showResult();
            }
        });

        binding.btnQuizRetry.setOnClickListener(v -> {
            SomaliaUiUtils.performHapticClick(v);
            startNewSession();
        });

        binding.btnQuizDone.setOnClickListener(v -> {
            SomaliaUiUtils.performHapticClick(v);
            finish();
        });

        if (savedInstanceState != null) {
            questions = BaroQuizBank.getQuestionsForTopic(topic);
            currentIndex = Math.min(savedInstanceState.getInt(STATE_INDEX, 0), Math.max(0, questions.size() - 1));
            score = savedInstanceState.getInt(STATE_SCORE, 0);
            binding.scrollQuizActive.setVisibility(View.VISIBLE);
            binding.layoutQuizResult.setVisibility(View.GONE);
            renderQuestion();
        } else {
            startNewSession();
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(STATE_INDEX, currentIndex);
        outState.putInt(STATE_SCORE, score);
    }

    private void startNewSession() {
        questions = BaroQuizBank.getQuestionsForTopic(topic);
        currentIndex = 0;
        score = 0;
        binding.scrollQuizActive.setVisibility(View.VISIBLE);
        binding.layoutQuizResult.setVisibility(View.GONE);
        renderQuestion();
    }

    private void renderQuestion() {
        answeredCurrent = false;
        QuizQuestion q = questions.get(currentIndex);

        int progress = (int) (((currentIndex + 1) / (float) questions.size()) * 100);
        binding.progressQuiz.setProgressCompat(progress, true);
        binding.tvQuizCounter.setText(BaroPreferences.tr(this,
                "Su'aasha " + (currentIndex + 1) + " / " + questions.size(),
                "Question " + (currentIndex + 1) + " / " + questions.size()));
        binding.tvQuizScoreBadge.setText(BaroPreferences.tr(this,
                "Dhibcaha: " + score,
                "Score: " + score));
        binding.tvQuizQuestion.setText(q.question);

        int defaultBg = ContextCompat.getColor(this, R.color.somalia_surface_card);
        int defaultStroke = ContextCompat.getColor(this, R.color.somalia_outline_variant);
        int defaultText = ContextCompat.getColor(this, R.color.somalia_on_surface);

        for (int i = 0; i < optionCards.length; i++) {
            optionCards[i].setCardBackgroundColor(defaultBg);
            optionCards[i].setStrokeColor(defaultStroke);
            optionCards[i].setStrokeWidth(dp(1));
            optionCards[i].setClickable(true);
            optionTexts[i].setText(q.options[i]);
            optionTexts[i].setTextColor(defaultText);
        }

        binding.cardExplanation.setVisibility(View.GONE);
        binding.btnQuizNext.setVisibility(View.GONE);
    }

    private void onAnswerSelected(int selectedIndex) {
        if (answeredCurrent) return;
        answeredCurrent = true;
        SomaliaUiUtils.performHapticClick(optionCards[selectedIndex]);

        QuizQuestion q = questions.get(currentIndex);
        boolean isCorrect = (selectedIndex == q.correctIndex);
        if (isCorrect) {
            score++;
            binding.tvQuizScoreBadge.setText(BaroPreferences.tr(this,
                    "Dhibcaha: " + score,
                    "Score: " + score));
        }

        int greenStroke = ContextCompat.getColor(this, R.color.color_active_green);
        int greenBg = ContextCompat.getColor(this, R.color.color_active_green_bg);
        int redStroke = ContextCompat.getColor(this, R.color.power_off);
        int redBg = ContextCompat.getColor(this, R.color.power_off_bg);
        int darkText = ContextCompat.getColor(this, R.color.text_primary);

        // Highlight correct answer with explicit non-color marker
        optionCards[q.correctIndex].setStrokeColor(greenStroke);
        optionCards[q.correctIndex].setStrokeWidth(dp(2));
        optionCards[q.correctIndex].setCardBackgroundColor(greenBg);
        optionTexts[q.correctIndex].setTextColor(darkText);
        optionTexts[q.correctIndex].setText("✓  " + q.options[q.correctIndex]);

        // Highlight wrong choice if different with explicit non-color marker
        if (!isCorrect) {
            optionCards[selectedIndex].setStrokeColor(redStroke);
            optionCards[selectedIndex].setStrokeWidth(dp(2));
            optionCards[selectedIndex].setCardBackgroundColor(redBg);
            optionTexts[selectedIndex].setTextColor(darkText);
            optionTexts[selectedIndex].setText("✗  " + q.options[selectedIndex]);
        }

        for (MaterialCardView card : optionCards) {
            card.setClickable(false);
        }

        String statusPrefix = isCorrect
                ? BaroPreferences.tr(this, "Sax ✓ — ", "Correct ✓ — ")
                : BaroPreferences.tr(this, "Khalad ✗ — ", "Incorrect ✗ — ");
        binding.tvQuizExplanation.setText(statusPrefix + q.explanation);
        binding.cardExplanation.setVisibility(View.VISIBLE);
        binding.cardExplanation.announceForAccessibility(statusPrefix + q.explanation);
        binding.btnQuizNext.setText(currentIndex == questions.size() - 1
                ? BaroPreferences.tr(this, "Arag Natiijada", "View Results")
                : BaroPreferences.tr(this, "Su'aasha Xigta", "Next Question"));
        binding.btnQuizNext.setVisibility(View.VISIBLE);
    }

    private void showResult() {
        binding.scrollQuizActive.setVisibility(View.GONE);
        binding.layoutQuizResult.setVisibility(View.VISIBLE);
        binding.progressQuiz.setProgressCompat(100, true);

        binding.tvResultScoreBig.setText(score + " / " + questions.size());
        int pct = (int) ((score / (float) questions.size()) * 100);
        if (pct >= 80) {
            binding.tvResultTitle.setText(BaroPreferences.tr(this, "Hambalyo! Aad baad u fiican tahay!", "Excellent Work!"));
            binding.tvResultSubtitle.setText(BaroPreferences.tr(this,
                    "Waxaad si wanaagsan u taqaannaa xogta dalkaaga (" + pct + "%).",
                    "You know Somalia's history and heritage very well (" + pct + "%)."));
        } else if (pct >= 50) {
            binding.tvResultTitle.setText(BaroPreferences.tr(this, "Shaqo Wanaagsan!", "Good Effort!"));
            binding.tvResultSubtitle.setText(BaroPreferences.tr(this,
                    "Waxaad keentay " + pct + "%. Sii akhri qaybaha Baro Dalkaga si aad 100% u gaarto.",
                    "You scored " + pct + "%. Review the lessons to reach 100%."));
        } else {
            binding.tvResultTitle.setText(BaroPreferences.tr(this, "Sii Baro Dalkaaga", "Keep Learning!"));
            binding.tvResultSubtitle.setText(BaroPreferences.tr(this,
                    "Waxaad keentay " + pct + "%. Mar kale isku day kaddib markaad akhrido xogta.",
                    "You scored " + pct + "%. Try again after reading the cards."));
        }

        binding.btnQuizRetry.setText(BaroPreferences.tr(this, "Ku Celi Imtixaanka", "Try Again"));
        binding.btnQuizDone.setText(BaroPreferences.tr(this, "Ku Laabo", "Back"));
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
