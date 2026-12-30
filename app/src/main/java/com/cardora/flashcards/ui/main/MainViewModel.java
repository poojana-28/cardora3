package com.cardora.flashcards.ui.main;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.cardora.flashcards.R;

/**
 * Shared ViewModel managing app-wide navigation requests, selected deck,
 * and learner progress state across Cardora's bottom-navigation destinations.
 */
public class MainViewModel extends ViewModel {

    private final MutableLiveData<Integer> selectedTabId = new MutableLiveData<>(R.id.nav_home);
    private final MutableLiveData<String> selectedDeckId = new MutableLiveData<>();
    private final MutableLiveData<Integer> cardsReviewedCount = new MutableLiveData<>(0);
    private final MutableLiveData<Integer> quizCorrectCount = new MutableLiveData<>(0);
    private final MutableLiveData<Integer> quizAttemptedCount = new MutableLiveData<>(0);
    private final MutableLiveData<Integer> streakDays = new MutableLiveData<>(1);

    public LiveData<Integer> getSelectedTabId() {
        return selectedTabId;
    }

    public void navigateToTab(int menuItemId) {
        Integer current = selectedTabId.getValue();
        if (current == null || current != menuItemId) {
            selectedTabId.setValue(menuItemId);
        }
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

    public void incrementCardsReviewed() {
        Integer current = cardsReviewedCount.getValue();
        cardsReviewedCount.setValue((current != null ? current : 0) + 1);
    }

    public LiveData<Integer> getQuizCorrectCount() {
        return quizCorrectCount;
    }

    public LiveData<Integer> getQuizAttemptedCount() {
        return quizAttemptedCount;
    }

    public void recordQuizAnswer(boolean isCorrect) {
        Integer attempted = quizAttemptedCount.getValue();
        quizAttemptedCount.setValue((attempted != null ? attempted : 0) + 1);
        if (isCorrect) {
            Integer correct = quizCorrectCount.getValue();
            quizCorrectCount.setValue((correct != null ? correct : 0) + 1);
        }
    }

    public LiveData<Integer> getStreakDays() {
        return streakDays;
    }
}
