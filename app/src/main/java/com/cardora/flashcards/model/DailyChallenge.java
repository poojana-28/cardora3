package com.cardora.flashcards.model;

/**
 * Immutable domain model representing a daily cultural challenge with difficulty,
 * points reward, and local completion/reward state.
 */
public final class DailyChallenge {

    private final String id;
    private final String challengeDate;
    private final String difficulty;
    private final String questionId;
    private final int pointsReward;
    private final boolean completed;
    private final boolean rewardClaimed;
    private final long completedAt;

    public DailyChallenge(
            String id,
            String challengeDate,
            String difficulty,
            String questionId,
            int pointsReward,
            boolean completed,
            boolean rewardClaimed,
            long completedAt) {
        this.id = id;
        this.challengeDate = challengeDate;
        this.difficulty = difficulty;
        this.questionId = questionId;
        this.pointsReward = pointsReward;
        this.completed = completed;
        this.rewardClaimed = rewardClaimed;
        this.completedAt = completedAt;
    }

    public String getId() {
        return id;
    }

    public String getChallengeDate() {
        return challengeDate;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public String getQuestionId() {
        return questionId;
    }

    public int getPointsReward() {
        return pointsReward;
    }

    public boolean isCompleted() {
        return completed;
    }

    public boolean isRewardClaimed() {
        return rewardClaimed;
    }

    public long getCompletedAt() {
        return completedAt;
    }
}
