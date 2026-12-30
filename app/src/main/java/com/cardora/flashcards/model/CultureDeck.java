package com.cardora.flashcards.model;

import java.util.Collections;
import java.util.List;

/**
 * Immutable domain model representing a themed deck of cultural flashcards.
 */
public final class CultureDeck {

    private final String id;
    private final String title;
    private final String region;
    private final String description;
    private final List<CulturalCard> cards;

    public CultureDeck(
            String id,
            String title,
            String region,
            String description,
            List<CulturalCard> cards) {
        this.id = id;
        this.title = title;
        this.region = region;
        this.description = description;
        this.cards = Collections.unmodifiableList(cards);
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

    public List<CulturalCard> getCards() {
        return cards;
    }
}
