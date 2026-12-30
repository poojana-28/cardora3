package com.cardora.flashcards.model;

/**
 * Immutable domain model representing study progress for a single flashcard.
 */
public final class StudyProgress {

    private final String cardId;
    private final int timesReviewed;
    private final boolean mastered;
    private final long lastReviewedAt;

    public StudyProgress(String cardId, int timesReviewed, boolean mastered, long lastReviewedAt) {
        this.cardId = cardId;
        this.timesReviewed = timesReviewed;
        this.mastered = mastered;
        this.lastReviewedAt = lastReviewedAt;
    }

    public String getCardId() {
        return cardId;
    }

    public int getTimesReviewed() {
        return timesReviewed;
    }

    public boolean isMastered() {
        return mastered;
    }

    public long getLastReviewedAt() {
        return lastReviewedAt;
    }
}
