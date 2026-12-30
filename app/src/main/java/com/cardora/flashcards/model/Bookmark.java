package com.cardora.flashcards.model;

/**
 * Immutable domain model representing a bookmarked flashcard.
 */
public final class Bookmark {

    private final long id;
    private final String cardId;
    private final long createdAt;

    public Bookmark(long id, String cardId, long createdAt) {
        this.id = id;
        this.cardId = cardId;
        this.createdAt = createdAt;
    }

    public long getId() {
        return id;
    }

    public String getCardId() {
        return cardId;
    }

    public long getCreatedAt() {
        return createdAt;
    }
}
