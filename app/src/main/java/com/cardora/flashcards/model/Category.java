package com.cardora.flashcards.model;

/**
 * Immutable domain model representing a cultural category/deck.
 */
public final class Category {

    private final String id;
    private final String title;
    private final String region;
    private final String description;

    public Category(String id, String title, String region, String description) {
        this.id = id;
        this.title = title;
        this.region = region;
        this.description = description;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getRegion() {
        return region;
    }

    public String getDescription() {
        return description;
    }
}
