package com.cardora.flashcards.model;

/**
 * Unified search result representing a match across flashcards, categories,
 * cultural facts, or learning articles.
 */
public final class GlobalSearchResult {

    public enum ResultType {
        FLASHCARD,
        CATEGORY,
        CULTURAL_FACT,
        ARTICLE
    }

    private final ResultType type;
    private final String itemId;
    private final String categoryId;
    private final String title;
    private final String subtitle;
    private final String badgeLabel;

    public GlobalSearchResult(
            ResultType type,
            String itemId,
            String categoryId,
            String title,
            String subtitle,
            String badgeLabel) {
        this.type = type;
        this.itemId = itemId;
        this.categoryId = categoryId;
        this.title = title;
        this.subtitle = subtitle;
        this.badgeLabel = badgeLabel;
    }

    public ResultType getType() {
        return type;
    }

    public String getItemId() {
        return itemId;
    }

    public String getCategoryId() {
        return categoryId;
    }

    public String getTitle() {
        return title;
    }

    public String getSubtitle() {
        return subtitle;
    }

    public String getBadgeLabel() {
        return badgeLabel;
    }
}
