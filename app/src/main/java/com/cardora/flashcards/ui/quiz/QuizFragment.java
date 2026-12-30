package com.cardora.flashcards.ui.quiz;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.cardora.flashcards.CardoraApplication;
import com.cardora.flashcards.R;
import com.cardora.flashcards.data.repository.FlashcardRepository;
import com.cardora.flashcards.databinding.FragmentQuizBinding;
import com.cardora.flashcards.model.CulturalCard;
import com.cardora.flashcards.model.CultureDeck;
import com.cardora.flashcards.ui.main.MainViewModel;

import java.util.ArrayList;
import java.util.List;

/**
 * Cultural Quiz destination testing knowledge of cultural terms across decks.
 */
public class QuizFragment extends Fragment {

    private static final String KEY_QUESTION_INDEX = "key_question_index";
    private static final String KEY_ANSWERED = "key_answered";
    private static final String KEY_LAST_CORRECT = "key_last_correct";

    private FragmentQuizBinding binding;
    private MainViewModel mainViewModel;
    private final List<CulturalCard> allCards = new ArrayList<>();
    private int questionIndex = 0;
    private boolean answered = false;
    private boolean lastCorrect = false;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        binding = FragmentQuizBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        if (savedInstanceState != null) {
            questionIndex = savedInstanceState.getInt(KEY_QUESTION_INDEX, 0);
            answered = savedInstanceState.getBoolean(KEY_ANSWERED, false);
            lastCorrect = savedInstanceState.getBoolean(KEY_LAST_CORRECT, false);
        }

        mainViewModel = new ViewModelProvider(requireActivity()).get(MainViewModel.class);
        binding.quizHeader.tvSectionTitle.setText(R.string.quiz_title);
        binding.quizHeader.tvSectionSubtitle.setText(R.string.quiz_subtitle);

        FlashcardRepository repository =
                ((CardoraApplication) requireActivity().getApplication()).getFlashcardRepository();
        allCards.clear();
        for (CultureDeck deck : repository.getAllDecks()) {
            allCards.addAll(deck.getCards());
        }

        mainViewModel.getQuizCorrectCount().observe(getViewLifecycleOwner(), correct -> updateScore());
        mainViewModel.getQuizAttemptedCount().observe(getViewLifecycleOwner(), attempted -> updateScore());

        binding.btnNextQuestion.setOnClickListener(v -> {
            if (!allCards.isEmpty()) {
                questionIndex = (questionIndex + 1) % allCards.size();
                answered = false;
                renderQuestion();
            }
        });

        renderQuestion();
    }

    private void updateScore() {
        if (binding == null) {
            return;
        }
        Integer correct = mainViewModel.getQuizCorrectCount().getValue();
        Integer attempted = mainViewModel.getQuizAttemptedCount().getValue();
        binding.tvQuizScore.setText(getString(
                R.string.quiz_score_format,
                correct != null ? correct : 0,
                attempted != null ? attempted : 0));
    }

    private void renderQuestion() {
        if (binding == null || allCards.size() < 3) {
            return;
        }
        CulturalCard target = allCards.get(questionIndex % allCards.size());
        CulturalCard distractor1 = allCards.get((questionIndex + 1) % allCards.size());
        CulturalCard distractor2 = allCards.get((questionIndex + 2) % allCards.size());

        binding.tvQuizQuestion.setText(
                getString(R.string.quiz_question_format, target.getTerm(), target.getRegion()));

        int correctSlot = questionIndex % 3;
        String[] options = new String[3];
        options[correctSlot] = target.getMeaning();
        options[(correctSlot + 1) % 3] = distractor1.getMeaning();
        options[(correctSlot + 2) % 3] = distractor2.getMeaning();

        binding.btnOption1.setText(options[0]);
        binding.btnOption2.setText(options[1]);
        binding.btnOption3.setText(options[2]);

        binding.btnOption1.setOnClickListener(v -> handleAnswer(0 == correctSlot));
        binding.btnOption2.setOnClickListener(v -> handleAnswer(1 == correctSlot));
        binding.btnOption3.setOnClickListener(v -> handleAnswer(2 == correctSlot));

        binding.btnOption1.setEnabled(!answered);
        binding.btnOption2.setEnabled(!answered);
        binding.btnOption3.setEnabled(!answered);

        if (answered) {
            binding.tvQuizFeedback.setVisibility(View.VISIBLE);
            binding.tvQuizFeedback.setText(
                    lastCorrect ? R.string.quiz_correct : R.string.quiz_incorrect);
        } else {
            binding.tvQuizFeedback.setVisibility(View.GONE);
        }
    }

    private void handleAnswer(boolean isCorrect) {
        if (answered) {
            return;
        }
        answered = true;
        lastCorrect = isCorrect;
        mainViewModel.recordQuizAnswer(isCorrect);
        renderQuestion();
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_QUESTION_INDEX, questionIndex);
        outState.putBoolean(KEY_ANSWERED, answered);
        outState.putBoolean(KEY_LAST_CORRECT, lastCorrect);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
