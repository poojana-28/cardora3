package com.cardora.flashcards.model;

/**
 * Immutable domain model representing a learner achievement badge and reward milestone.
 */
public final class Achievement {

    private final String id;
    private final String title;
    private final String description;
    private final String badgeCategory;
    private final int rewardPoints;
    private final int targetCount;
    private final int currentCount;
    private final boolean unlocked;
    private final long unlockedAt;

    public Achievement(
            String id,
            String title,
            String description,
            int targetCount,
            int currentCount,
            boolean unlocked,
            long unlockedAt) {
        this(id, title, description, "Learning", 50, targetCount, currentCount, unlocked, unlockedAt);
    }

    public Achievement(
            String id,
            String title,
            String description,
            String badgeCategory,
            int rewardPoints,
            int targetCount,
            int currentCount,
            boolean unlocked,
            long unlockedAt) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.badgeCategory = badgeCategory;
        this.rewardPoints = rewardPoints;
        this.targetCount = targetCount;
        this.currentCount = currentCount;
        this.unlocked = unlocked;
        this.unlockedAt = unlockedAt;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getBadgeCategory() {
        return badgeCategory;
    }

    public int getRewardPoints() {
        return rewardPoints;
    }

    public int getTargetCount() {
        return targetCount;
    }

    public int getCurrentCount() {
        return currentCount;
    }

    public boolean isUnlocked() {
        return unlocked;
    }

    public long getUnlockedAt() {
        return unlockedAt;
    }
}
