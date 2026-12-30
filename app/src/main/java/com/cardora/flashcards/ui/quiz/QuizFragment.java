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
import com.cardora.flashcards.data.repository.QuizRepository;
import com.cardora.flashcards.databinding.FragmentQuizBinding;
import com.cardora.flashcards.model.QuizQuestion;
import com.cardora.flashcards.ui.main.MainViewModel;

import java.util.ArrayList;
import java.util.List;

/**
 * Cultural Quiz destination backed by SQLite quiz questions and persistent score tracking.
 */
public class QuizFragment extends Fragment {

    private static final String KEY_QUESTION_INDEX = "key_question_index";
    private static final String KEY_ANSWERED = "key_answered";
    private static final String KEY_LAST_CORRECT = "key_last_correct";

    private FragmentQuizBinding binding;
    private MainViewModel mainViewModel;
    private final List<QuizQuestion> questions = new ArrayList<>();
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

        QuizRepository quizRepository =
                ((CardoraApplication) requireActivity().getApplication()).getQuizRepository();
        questions.clear();
        questions.addAll(quizRepository.getAllQuestions());

        mainViewModel.getQuizCorrectCount().observe(getViewLifecycleOwner(), correct -> updateScore());
        mainViewModel.getQuizAttemptedCount().observe(getViewLifecycleOwner(), attempted -> updateScore());

        binding.btnNextQuestion.setOnClickListener(v -> {
            if (!questions.isEmpty()) {
                questionIndex = (questionIndex + 1) % questions.size();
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
        if (binding == null || questions.isEmpty()) {
            return;
        }
        QuizQuestion question = questions.get(questionIndex % questions.size());

        binding.tvQuizQuestion.setText(question.getQuestionText());
        binding.btnOption1.setText(question.getOptionA());
        binding.btnOption2.setText(question.getOptionB());
        binding.btnOption3.setText(question.getOptionC());

        binding.btnOption1.setOnClickListener(
                v -> handleAnswer(question.getCategoryId(), 0 == question.getCorrectOptionIndex()));
        binding.btnOption2.setOnClickListener(
                v -> handleAnswer(question.getCategoryId(), 1 == question.getCorrectOptionIndex()));
        binding.btnOption3.setOnClickListener(
                v -> handleAnswer(question.getCategoryId(), 2 == question.getCorrectOptionIndex()));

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

    private void handleAnswer(String categoryId, boolean isCorrect) {
        if (answered) {
            return;
        }
        answered = true;
        lastCorrect = isCorrect;
        mainViewModel.recordQuizAnswer(categoryId, isCorrect);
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
