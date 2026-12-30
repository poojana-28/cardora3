package com.cardora.flashcards.model;

/**
 * Immutable domain model representing a recorded quiz score.
 */
public final class QuizScore {

    private final long id;
    private final String categoryId;
    private final int correctCount;
    private final int totalCount;
    private final long recordedAt;

    public QuizScore(long id, String categoryId, int correctCount, int totalCount, long recordedAt) {
        this.id = id;
        this.categoryId = categoryId;
        this.correctCount = correctCount;
        this.totalCount = totalCount;
        this.recordedAt = recordedAt;
    }

    public long getId() {
        return id;
    }

    public String getCategoryId() {
        return categoryId;
    }

    public int getCorrectCount() {
        return correctCount;
    }

    public int getTotalCount() {
        return totalCount;
    }

    public long getRecordedAt() {
        return recordedAt;
    }
}
