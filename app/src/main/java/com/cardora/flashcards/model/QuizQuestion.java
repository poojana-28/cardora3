package com.cardora.flashcards.model;

/**
 * Immutable domain model representing a 4-option multiple-choice cultural quiz question.
 */
public final class QuizQuestion {

    private final String id;
    private final String categoryId;
    private final String questionText;
    private final String optionA;
    private final String optionB;
    private final String optionC;
    private final String optionD;
    private final int correctOptionIndex;
    private final String explanation;
    private final String difficulty;

    public QuizQuestion(
            String id,
            String categoryId,
            String questionText,
            String optionA,
            String optionB,
            String optionC,
            String optionD,
            int correctOptionIndex,
            String explanation,
            String difficulty) {
        this.id = id;
        this.categoryId = categoryId;
        this.questionText = questionText;
        this.optionA = optionA;
        this.optionB = optionB;
        this.optionC = optionC;
        this.optionD = optionD;
        this.correctOptionIndex = correctOptionIndex;
        this.explanation = explanation;
        this.difficulty = difficulty;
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

    public String getOptionD() {
        return optionD;
    }

    public int getCorrectOptionIndex() {
        return correctOptionIndex;
    }

    public String getExplanation() {
        return explanation;
    }

    public String getDifficulty() {
        return difficulty;
    }
}
