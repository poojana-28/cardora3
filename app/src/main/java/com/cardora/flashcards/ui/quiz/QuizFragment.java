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
import androidx.recyclerview.widget.LinearLayoutManager;

import com.cardora.flashcards.CardoraApplication;
import com.cardora.flashcards.R;
import com.cardora.flashcards.data.repository.QuizRepository;
import com.cardora.flashcards.databinding.FragmentQuizBinding;
import com.cardora.flashcards.model.QuizQuestion;
import com.cardora.flashcards.model.QuizScore;
import com.cardora.flashcards.ui.main.MainViewModel;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

/**
 * Interactive Cultural Quiz screen with 4-option answer validation, explanations,
 * session scoring, accuracy calculation, final results summary, and SQLite quiz history.
 */
public class QuizFragment extends Fragment {

    private static final String KEY_DIFFICULTY = "key_difficulty";
    private static final String KEY_SESSION_OFFSET = "key_session_offset";
    private static final String KEY_QUESTION_INDEX = "key_question_index";
    private static final String KEY_ANSWERED = "key_answered";
    private static final String KEY_SELECTED_OPTION = "key_selected_option";
    private static final String KEY_SESSION_CORRECT = "key_session_correct";
    private static final String KEY_SESSION_ATTEMPTED = "key_session_attempted";
    private static final String KEY_SESSION_FINISHED = "key_session_finished";
    private static final String DIFFICULTY_ALL = "ALL";
    private static final int SESSION_LENGTH = 5;

    private FragmentQuizBinding binding;
    private MainViewModel mainViewModel;
    private QuizRepository quizRepository;
    private final List<QuizQuestion> questions = new ArrayList<>();

    private String selectedDifficulty = DIFFICULTY_ALL;
    private int sessionOffset = 0;
    private int questionIndex = 0;
    private boolean answered = false;
    private int selectedOptionIndex = -1;
    private int sessionCorrect = 0;
    private int sessionAttempted = 0;
    private boolean sessionFinished = false;
    private boolean suppressDifficultyCallback = false;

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
            sessionOffset = savedInstanceState.getInt(KEY_SESSION_OFFSET, 0);
            questionIndex = savedInstanceState.getInt(KEY_QUESTION_INDEX, 0);
            answered = savedInstanceState.getBoolean(KEY_ANSWERED, false);
            selectedOptionIndex = savedInstanceState.getInt(KEY_SELECTED_OPTION, -1);
            sessionCorrect = savedInstanceState.getInt(KEY_SESSION_CORRECT, 0);
            sessionAttempted = savedInstanceState.getInt(KEY_SESSION_ATTEMPTED, 0);
            sessionFinished = savedInstanceState.getBoolean(KEY_SESSION_FINISHED, false);
        }

        mainViewModel = new ViewModelProvider(requireActivity()).get(MainViewModel.class);
        quizRepository =
                ((CardoraApplication) requireActivity().getApplication()).getQuizRepository();

        binding.quizHeader.tvSectionTitle.setText(R.string.quiz_title);
        binding.quizHeader.tvSectionSubtitle.setText(R.string.quiz_subtitle);
        binding.rvQuizHistory.setLayoutManager(new LinearLayoutManager(requireContext()));

        binding.chipGroupDifficulty.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (suppressDifficultyCallback || checkedIds.isEmpty()) {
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
            sessionOffset = 0;
            resetSession();
            loadQuestions();
            renderQuestion();
        });

        suppressDifficultyCallback = true;
        if ("Easy".equals(selectedDifficulty)) {
            binding.chipGroupDifficulty.check(R.id.chipDiffEasy);
        } else if ("Medium".equals(selectedDifficulty)) {
            binding.chipGroupDifficulty.check(R.id.chipDiffMedium);
        } else if ("Hard".equals(selectedDifficulty)) {
            binding.chipGroupDifficulty.check(R.id.chipDiffHard);
        } else {
            binding.chipGroupDifficulty.check(R.id.chipDiffAll);
        }
        suppressDifficultyCallback = false;

        binding.btnNextQuestion.setOnClickListener(v -> {
            int sessionTotal = getSessionTotal();
            if (sessionTotal == 0) {
                return;
            }
            if (questionIndex + 1 >= sessionTotal) {
                finishSession(sessionTotal);
            } else {
                questionIndex++;
                answered = false;
                selectedOptionIndex = -1;
                renderQuestion();
            }
        });

        binding.btnNewQuiz.setOnClickListener(v -> {
            if (!questions.isEmpty()) {
                sessionOffset = (sessionOffset + getSessionTotal()) % questions.size();
            }
            resetSession();
            renderQuestion();
        });

        loadQuestions();
        renderQuestion();
        refreshQuizHistory();
    }

    private void resetSession() {
        questionIndex = 0;
        answered = false;
        selectedOptionIndex = -1;
        sessionCorrect = 0;
        sessionAttempted = 0;
        sessionFinished = false;
    }

    private void loadQuestions() {
        questions.clear();
        if (DIFFICULTY_ALL.equals(selectedDifficulty)) {
            questions.addAll(quizRepository.getAllQuestions());
        } else {
            questions.addAll(quizRepository.getQuestionsByDifficulty(selectedDifficulty));
        }
    }

    private int getSessionTotal() {
        return Math.min(SESSION_LENGTH, questions.size());
    }

    private void updateScoreAndAccuracy() {
        if (binding == null) {
            return;
        }
        int accuracy = sessionAttempted > 0
                ? Math.round((sessionCorrect * 100f) / sessionAttempted)
                : 0;
        binding.tvQuizScore.setText(getString(
                R.string.quiz_score_format, sessionCorrect, sessionAttempted));
        binding.tvQuizAccuracy.setText(getString(R.string.quiz_accuracy_format, accuracy));
    }

    private void finishSession(int sessionTotal) {
        sessionFinished = true;
        mainViewModel.saveCompletedQuizSession(selectedDifficulty, sessionCorrect, sessionTotal);
        refreshQuizHistory();
        renderQuestion();
    }

    private void refreshQuizHistory() {
        if (binding == null) {
            return;
        }
        List<QuizScore> scores = quizRepository.getAllScores();
        binding.tvQuizHistoryEmpty.setVisibility(scores.isEmpty() ? View.VISIBLE : View.GONE);
        binding.rvQuizHistory.setAdapter(new QuizHistoryAdapter(scores));
    }

    private void renderQuestion() {
        if (binding == null) {
            return;
        }
        if (questions.isEmpty()) {
            binding.cardQuizQuestion.setVisibility(View.GONE);
            binding.btnOption1.setVisibility(View.GONE);
            binding.btnOption2.setVisibility(View.GONE);
            binding.btnOption3.setVisibility(View.GONE);
            binding.btnOption4.setVisibility(View.GONE);
            binding.layoutQuizFeedbackBox.setVisibility(View.GONE);
            binding.btnNextQuestion.setVisibility(View.GONE);
            binding.layoutQuizResults.setVisibility(View.GONE);
            binding.tvQuizCounter.setText(R.string.flashcard_counter_empty);
            binding.progressQuiz.setMax(1);
            binding.progressQuiz.setProgressCompat(0, true);
            return;
        }
        int sessionTotal = getSessionTotal();
        updateScoreAndAccuracy();

        if (sessionFinished) {
            int accuracy = sessionTotal > 0
                    ? Math.round((sessionCorrect * 100f) / sessionTotal)
                    : 0;
            binding.cardQuizQuestion.setVisibility(View.GONE);
            binding.btnOption1.setVisibility(View.GONE);
            binding.btnOption2.setVisibility(View.GONE);
            binding.btnOption3.setVisibility(View.GONE);
            binding.btnOption4.setVisibility(View.GONE);
            binding.layoutQuizFeedbackBox.setVisibility(View.GONE);
            binding.btnNextQuestion.setVisibility(View.GONE);

            binding.layoutQuizResults.setVisibility(View.VISIBLE);
            binding.tvResultsSummary.setText(getString(
                    R.string.quiz_results_summary_format,
                    sessionCorrect,
                    sessionTotal,
                    accuracy));
            binding.tvQuizCounter.setText(getString(
                    R.string.quiz_counter_format, sessionTotal, sessionTotal));
            binding.progressQuiz.setMax(sessionTotal);
            binding.progressQuiz.setProgressCompat(sessionTotal, true);
            return;
        }

        binding.layoutQuizResults.setVisibility(View.GONE);
        binding.cardQuizQuestion.setVisibility(View.VISIBLE);
        binding.btnOption1.setVisibility(View.VISIBLE);
        binding.btnOption2.setVisibility(View.VISIBLE);
        binding.btnOption3.setVisibility(View.VISIBLE);
        binding.btnOption4.setVisibility(View.VISIBLE);
        binding.btnNextQuestion.setVisibility(View.VISIBLE);

        QuizQuestion question = questions.get((sessionOffset + questionIndex) % questions.size());

        binding.tvQuizCounter.setText(getString(
                R.string.quiz_counter_format, questionIndex + 1, sessionTotal));
        binding.progressQuiz.setMax(sessionTotal);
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

        binding.btnNextQuestion.setText(
                questionIndex + 1 >= sessionTotal
                        ? R.string.action_view_results
                        : R.string.action_next_question);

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
        if (answered || chosenIndex < 0 || chosenIndex > 3) {
            return;
        }
        answered = true;
        selectedOptionIndex = chosenIndex;
        boolean isCorrect = chosenIndex == question.getCorrectOptionIndex();
        sessionAttempted++;
        if (isCorrect) {
            sessionCorrect++;
        }
        mainViewModel.recordQuizAnswer(question.getCategoryId(), isCorrect);
        renderQuestion();
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(KEY_DIFFICULTY, selectedDifficulty);
        outState.putInt(KEY_SESSION_OFFSET, sessionOffset);
        outState.putInt(KEY_QUESTION_INDEX, questionIndex);
        outState.putBoolean(KEY_ANSWERED, answered);
        outState.putInt(KEY_SELECTED_OPTION, selectedOptionIndex);
        outState.putInt(KEY_SESSION_CORRECT, sessionCorrect);
        outState.putInt(KEY_SESSION_ATTEMPTED, sessionAttempted);
        outState.putBoolean(KEY_SESSION_FINISHED, sessionFinished);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
