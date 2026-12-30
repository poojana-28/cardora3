package com.cardora.flashcards.model;

/**
 * Immutable domain model representing a cultural quiz question.
 */
public final class QuizQuestion {

    private final String id;
    private final String categoryId;
    private final String questionText;
    private final String optionA;
    private final String optionB;
    private final String optionC;
    private final int correctOptionIndex;

    public QuizQuestion(
            String id,
            String categoryId,
            String questionText,
            String optionA,
            String optionB,
            String optionC,
            int correctOptionIndex) {
        this.id = id;
        this.categoryId = categoryId;
        this.questionText = questionText;
        this.optionA = optionA;
        this.optionB = optionB;
        this.optionC = optionC;
        this.correctOptionIndex = correctOptionIndex;
    }

    public String getId() {
        return id;
    }

    public String getCategoryId() {
        return categoryId;
    }

    public String getQuestionText() {
        return questionText;
    }

    public String getOptionA() {
        return optionA;
    }

    public String getOptionB() {
        return optionB;
    }

    public String getOptionC() {
        return optionC;
    }

    public int getCorrectOptionIndex() {
        return correctOptionIndex;
    }
}
