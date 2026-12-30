package com.cardora.flashcards.ui.profile;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.cardora.flashcards.CardoraApplication;
import com.cardora.flashcards.R;
import com.cardora.flashcards.data.repository.ChallengeRepository;
import com.cardora.flashcards.data.repository.FlashcardRepository;
import com.cardora.flashcards.data.repository.ProgressRepository;
import com.cardora.flashcards.data.repository.QuizRepository;
import com.cardora.flashcards.databinding.FragmentProfileBinding;
import com.cardora.flashcards.model.Achievement;
import com.cardora.flashcards.ui.main.MainViewModel;

import java.util.List;

/**
 * Profile destination displaying SQLite-backed learning statistics: studied cards,
 * completed quizzes, correct/incorrect answers, quiz accuracy, challenge points,
 * and overall learning progress.
 */
public class ProfileFragment extends Fragment {

    private FragmentProfileBinding binding;
    private MainViewModel mainViewModel;
    private ProgressRepository progressRepository;
    private QuizRepository quizRepository;
    private FlashcardRepository flashcardRepository;
    private ChallengeRepository challengeRepository;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        mainViewModel = new ViewModelProvider(requireActivity()).get(MainViewModel.class);
        CardoraApplication app = (CardoraApplication) requireActivity().getApplication();
        progressRepository = app.getProgressRepository();
        quizRepository = app.getQuizRepository();
        flashcardRepository = app.getFlashcardRepository();
        challengeRepository = app.getChallengeRepository();

        binding.profileHeader.tvSectionTitle.setText(R.string.profile_title);
        binding.profileHeader.tvSectionSubtitle.setText(R.string.profile_subtitle);

        binding.statCardsReviewed.tvStatLabel.setText(R.string.stat_cards_reviewed);
        binding.statCompletedQuizzes.tvStatLabel.setText(R.string.stat_completed_quizzes);
        binding.statQuizCorrect.tvStatLabel.setText(R.string.stat_quiz_score);
        binding.statQuizIncorrect.tvStatLabel.setText(R.string.stat_quiz_incorrect);
        binding.statQuizAccuracy.tvStatLabel.setText(R.string.stat_quiz_accuracy);
        binding.statChallengePoints.tvStatLabel.setText(R.string.stat_challenge_points);

        binding.rvProfileAchievements.setLayoutManager(new LinearLayoutManager(requireContext()));

        mainViewModel.getCardsReviewedCount().observe(getViewLifecycleOwner(), count -> refreshStats());
        mainViewModel.getQuizCorrectCount().observe(getViewLifecycleOwner(), count -> refreshStats());

        binding.btnManageBookmarks.setOnClickListener(
                v -> mainViewModel.openBookmarksScreen());

        refreshStats();
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshStats();
    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        if (!hidden && binding != null) {
            refreshStats();
        }
    }

    private void refreshStats() {
        if (binding == null) {
            return;
        }
        progressRepository.evaluateAndUnlockAchievements(
                flashcardRepository, quizRepository, challengeRepository);

        int totalCards = flashcardRepository.getAllFlashcards().size();
        int studiedCards = progressRepository.getUniqueStudiedCardsCount();
        int completedQuizzes = quizRepository.getCompletedQuizzesCount();
        int correctAnswers = quizRepository.getTotalCorrectAnswers();
        int incorrectAnswers = quizRepository.getTotalIncorrectAnswers();
        int accuracyPercent = quizRepository.getOverallQuizAccuracyPercent();
        int totalPoints = challengeRepository.getTotalRewardPoints()
                + progressRepository.getTotalAchievementRewardPoints();

        int overallPercent = totalCards > 0
                ? Math.min(100, Math.round((studiedCards * 100f) / totalCards))
                : 0;

        binding.tvOverallProgressPercent.setText(
                getString(R.string.profile_overall_progress_percent_format, overallPercent));
        binding.progressOverallLearning.setMax(Math.max(1, totalCards));
        binding.progressOverallLearning.setProgressCompat(studiedCards, true);
        binding.tvOverallProgressDetail.setText(getString(
                R.string.profile_overall_progress_detail_format, studiedCards, totalCards));

        if (overallPercent >= 60) {
            binding.tvProfileLevel.setText(R.string.profile_level_3);
        } else if (overallPercent >= 25) {
            binding.tvProfileLevel.setText(R.string.profile_level_2);
        } else {
            binding.tvProfileLevel.setText(R.string.profile_learner_level);
        }

        binding.statCardsReviewed.tvStatValue.setText(String.valueOf(studiedCards));
        binding.statCompletedQuizzes.tvStatValue.setText(String.valueOf(completedQuizzes));
        binding.statQuizCorrect.tvStatValue.setText(String.valueOf(correctAnswers));
        binding.statQuizIncorrect.tvStatValue.setText(String.valueOf(incorrectAnswers));
        binding.statQuizAccuracy.tvStatValue.setText(
                getString(R.string.profile_overall_progress_percent_format, accuracyPercent));
        binding.statChallengePoints.tvStatValue.setText(String.valueOf(totalPoints));

        List<Achievement> achievements = progressRepository.getAllAchievements();
        int unlockedCount = progressRepository.getUnlockedAchievementsCount();
        binding.tvAchievementsSummary.setText(getString(
                R.string.achievements_unlocked_count_format, unlockedCount, achievements.size()));
        binding.rvProfileAchievements.setAdapter(new AchievementAdapter(achievements));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
