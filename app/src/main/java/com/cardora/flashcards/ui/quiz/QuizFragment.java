package com.cardora.flashcards.ui.quiz;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.cardora.flashcards.CardoraApplication;
import com.cardora.flashcards.R;
import com.cardora.flashcards.data.repository.QuizRepository;
import com.cardora.flashcards.databinding.FragmentQuizBinding;
import com.cardora.flashcards.model.QuizQuestion;
import com.cardora.flashcards.ui.main.MainViewModel;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

/**
 * Interactive Cultural Quiz screen with 4 answer options, question numbers,
 * progress indicator, visual selection feedback, and SQLite-backed questions.
 */
public class QuizFragment extends Fragment {

    private static final String KEY_DIFFICULTY = "key_difficulty";
    private static final String KEY_QUESTION_INDEX = "key_question_index";
    private static final String KEY_ANSWERED = "key_answered";
    private static final String KEY_SELECTED_OPTION = "key_selected_option";
    private static final String DIFFICULTY_ALL = "ALL";

    private FragmentQuizBinding binding;
    private MainViewModel mainViewModel;
    private QuizRepository quizRepository;
    private final List<QuizQuestion> questions = new ArrayList<>();
    private String selectedDifficulty = DIFFICULTY_ALL;
    private int questionIndex = 0;
    private boolean answered = false;
    private int selectedOptionIndex = -1;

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
            selectedDifficulty = savedInstanceState.getString(KEY_DIFFICULTY, DIFFICULTY_ALL);
            questionIndex = savedInstanceState.getInt(KEY_QUESTION_INDEX, 0);
            answered = savedInstanceState.getBoolean(KEY_ANSWERED, false);
            selectedOptionIndex = savedInstanceState.getInt(KEY_SELECTED_OPTION, -1);
        }

        mainViewModel = new ViewModelProvider(requireActivity()).get(MainViewModel.class);
        quizRepository =
                ((CardoraApplication) requireActivity().getApplication()).getQuizRepository();

        binding.quizHeader.tvSectionTitle.setText(R.string.quiz_title);
        binding.quizHeader.tvSectionSubtitle.setText(R.string.quiz_subtitle);

        binding.chipGroupDifficulty.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                return;
            }
            int id = checkedIds.get(0);
            if (id == R.id.chipDiffEasy) {
                selectedDifficulty = "Easy";
            } else if (id == R.id.chipDiffMedium) {
                selectedDifficulty = "Medium";
            } else if (id == R.id.chipDiffHard) {
                selectedDifficulty = "Hard";
            } else {
                selectedDifficulty = DIFFICULTY_ALL;
            }
            questionIndex = 0;
            answered = false;
            selectedOptionIndex = -1;
            loadQuestions();
            renderQuestion();
        });

        mainViewModel.getQuizCorrectCount().observe(getViewLifecycleOwner(), correct -> updateScore());
        mainViewModel.getQuizAttemptedCount().observe(getViewLifecycleOwner(), attempted -> updateScore());

        binding.btnNextQuestion.setOnClickListener(v -> {
            if (!questions.isEmpty()) {
                questionIndex = (questionIndex + 1) % questions.size();
                answered = false;
                selectedOptionIndex = -1;
                renderQuestion();
            }
        });

        loadQuestions();
        renderQuestion();
    }

    private void loadQuestions() {
        questions.clear();
        if (DIFFICULTY_ALL.equals(selectedDifficulty)) {
            questions.addAll(quizRepository.getAllQuestions());
        } else {
            questions.addAll(quizRepository.getQuestionsByDifficulty(selectedDifficulty));
        }
        if (questionIndex >= questions.size()) {
            questionIndex = 0;
        }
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
        if (binding == null || questions.isEmpty()) {
            return;
        }
        QuizQuestion question = questions.get(questionIndex % questions.size());

        binding.tvQuizCounter.setText(getString(
                R.string.quiz_counter_format, questionIndex + 1, questions.size()));
        binding.progressQuiz.setMax(questions.size());
        binding.progressQuiz.setProgressCompat(questionIndex + 1, true);

        binding.chipQuizDifficulty.setText(question.getDifficulty());
        binding.tvQuizQuestion.setText(question.getQuestionText());

        MaterialButton[] optionButtons = {
                binding.btnOption1,
                binding.btnOption2,
                binding.btnOption3,
                binding.btnOption4
        };
        String[] labels = {"A. ", "B. ", "C. ", "D. "};
        String[] optionTexts = {
                question.getOptionA(),
                question.getOptionB(),
                question.getOptionC(),
                question.getOptionD()
        };

        for (int i = 0; i < optionButtons.length; i++) {
            final int optionIdx = i;
            MaterialButton button = optionButtons[i];
            button.setText(labels[i] + optionTexts[i]);
            button.setClickable(!answered);
            button.setOnClickListener(v -> handleAnswer(question, optionIdx));
            applyOptionStyle(button, i, question.getCorrectOptionIndex());
        }

        if (answered) {
            boolean isCorrect = selectedOptionIndex == question.getCorrectOptionIndex();
            binding.layoutQuizFeedbackBox.setVisibility(View.VISIBLE);
            binding.tvQuizFeedback.setText(
                    isCorrect ? R.string.quiz_correct : R.string.quiz_incorrect);
            binding.tvQuizExplanation.setText(question.getExplanation());
        } else {
            binding.layoutQuizFeedbackBox.setVisibility(View.GONE);
        }
    }

    private void applyOptionStyle(MaterialButton button, int optionIndex, int correctIndex) {
        if (!answered) {
            button.setBackgroundTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(requireContext(), R.color.md_theme_light_surfaceContainerLow)));
            button.setTextColor(
                    ContextCompat.getColor(requireContext(), R.color.md_theme_light_onSurface));
            button.setStrokeColor(ColorStateList.valueOf(
                    ContextCompat.getColor(requireContext(), R.color.md_theme_light_outlineVariant)));
            button.setStrokeWidth(getResources().getDimensionPixelSize(R.dimen.card_stroke_width));
            return;
        }

        if (optionIndex == correctIndex) {
            button.setBackgroundTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(requireContext(), R.color.cardora_success_container)));
            button.setTextColor(
                    ContextCompat.getColor(requireContext(), R.color.cardora_success_onContainer));
            button.setStrokeColor(ColorStateList.valueOf(
                    ContextCompat.getColor(requireContext(), R.color.cardora_success_stroke)));
            button.setStrokeWidth(getResources().getDimensionPixelSize(R.dimen.card_stroke_width) * 2);
        } else if (optionIndex == selectedOptionIndex) {
            button.setBackgroundTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(requireContext(), R.color.cardora_error_container)));
            button.setTextColor(
                    ContextCompat.getColor(requireContext(), R.color.cardora_error_onContainer));
            button.setStrokeColor(ColorStateList.valueOf(
                    ContextCompat.getColor(requireContext(), R.color.cardora_error_stroke)));
            button.setStrokeWidth(getResources().getDimensionPixelSize(R.dimen.card_stroke_width) * 2);
        } else {
            button.setBackgroundTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(requireContext(), R.color.md_theme_light_surfaceContainerLow)));
            button.setTextColor(
                    ContextCompat.getColor(requireContext(), R.color.md_theme_light_onSurfaceVariant));
            button.setStrokeColor(ColorStateList.valueOf(
                    ContextCompat.getColor(requireContext(), R.color.md_theme_light_outlineVariant)));
            button.setStrokeWidth(getResources().getDimensionPixelSize(R.dimen.card_stroke_width));
        }
    }

    private void handleAnswer(QuizQuestion question, int chosenIndex) {
        if (answered) {
            return;
        }
        answered = true;
        selectedOptionIndex = chosenIndex;
        boolean isCorrect = chosenIndex == question.getCorrectOptionIndex();
        mainViewModel.recordQuizAnswer(question.getCategoryId(), isCorrect);
        renderQuestion();
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(KEY_DIFFICULTY, selectedDifficulty);
        outState.putInt(KEY_QUESTION_INDEX, questionIndex);
        outState.putBoolean(KEY_ANSWERED, answered);
        outState.putInt(KEY_SELECTED_OPTION, selectedOptionIndex);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
