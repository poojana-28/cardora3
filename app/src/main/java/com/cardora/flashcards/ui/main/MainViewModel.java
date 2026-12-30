package com.cardora.flashcards.ui.main;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.cardora.flashcards.CardoraApplication;
import com.cardora.flashcards.R;
import com.cardora.flashcards.data.repository.ProgressRepository;
import com.cardora.flashcards.data.repository.QuizRepository;

/**
 * Shared ViewModel managing app-wide navigation requests, selected deck,
 * and offline-persisted learner progress state across Cardora's destinations.
 */
public class MainViewModel extends AndroidViewModel {

    private final ProgressRepository progressRepository;
    private final QuizRepository quizRepository;

    private final MutableLiveData<Integer> selectedTabId = new MutableLiveData<>(R.id.nav_home);
    private final MutableLiveData<Boolean> openBookmarksEvent = new MutableLiveData<>(false);
    private final MutableLiveData<String> selectedDeckId = new MutableLiveData<>();
    private final MutableLiveData<Integer> cardsReviewedCount = new MutableLiveData<>(0);
    private final MutableLiveData<Integer> quizCorrectCount = new MutableLiveData<>(0);
    private final MutableLiveData<Integer> quizAttemptedCount = new MutableLiveData<>(0);
    private final MutableLiveData<Integer> streakDays = new MutableLiveData<>(1);

    public MainViewModel(@NonNull Application application) {
        super(application);
        CardoraApplication app = (CardoraApplication) application;
        this.progressRepository = app.getProgressRepository();
        this.quizRepository = app.getQuizRepository();

        cardsReviewedCount.setValue(progressRepository.getTotalReviewedCount());
        quizCorrectCount.setValue(quizRepository.getTotalCorrectAnswers());
    }

    public LiveData<Integer> getSelectedTabId() {
        return selectedTabId;
    }

    public void navigateToTab(int menuItemId) {
        openBookmarksEvent.setValue(false);
        Integer current = selectedTabId.getValue();
        if (current == null || current != menuItemId) {
            selectedTabId.setValue(menuItemId);
        }
    }

    public LiveData<Boolean> getOpenBookmarksEvent() {
        return openBookmarksEvent;
    }

    public void openBookmarksScreen() {
        openBookmarksEvent.setValue(true);
    }

    public LiveData<String> getSelectedDeckId() {
        return selectedDeckId;
    }

    public void openDeckInFlashcards(String deckId) {
        selectedDeckId.setValue(deckId);
        navigateToTab(R.id.nav_flashcards);
    }

    public LiveData<Integer> getCardsReviewedCount() {
        return cardsReviewedCount;
    }

    public void recordCardReviewed(String cardId) {
        progressRepository.recordCardReview(cardId, false);
        progressRepository.incrementAchievementProgress("ach-first-flip", 1);
        cardsReviewedCount.setValue(progressRepository.getTotalReviewedCount());
    }

    public LiveData<Integer> getQuizCorrectCount() {
        return quizCorrectCount;
    }

    public LiveData<Integer> getQuizAttemptedCount() {
        return quizAttemptedCount;
    }

    public void recordQuizAnswer(String categoryId, boolean isCorrect) {
        Integer attempted = quizAttemptedCount.getValue();
        quizAttemptedCount.setValue((attempted != null ? attempted : 0) + 1);
        if (isCorrect) {
            Integer currentCorrect = quizCorrectCount.getValue();
            quizCorrectCount.setValue((currentCorrect != null ? currentCorrect : 0) + 1);
            progressRepository.incrementAchievementProgress("ach-quiz-starter", 1);
        }
    }

    public void saveCompletedQuizSession(String scope, int correctCount, int totalCount) {
        quizRepository.recordScore(scope, correctCount, totalCount);
        quizCorrectCount.setValue(quizRepository.getTotalCorrectAnswers());
    }

    public LiveData<Integer> getStreakDays() {
        return streakDays;
    }
}
