package com.cardora.flashcards.model;

/**
 * Immutable domain model representing a single cultural flashcard.
 */
public final class CulturalCard {

    private final String id;
    private final String region;
    private final String category;
    private final String term;
    private final String pronunciation;
    private final String meaning;
    private final String culturalNote;

    public CulturalCard(
            String id,
            String region,
            String category,
            String term,
            String pronunciation,
            String meaning,
            String culturalNote) {
        this.id = id;
        this.region = region;
        this.category = category;
        this.term = term;
        this.pronunciation = pronunciation;
        this.meaning = meaning;
        this.culturalNote = culturalNote;
    }

    public String getId() {
        return id;
    }

    public String getRegion() {
        return region;
    }

    public String getCategory() {
        return category;
    }

    public String getTerm() {
        return term;
    }

    public String getPronunciation() {
        return pronunciation;
    }

    public String getMeaning() {
        return meaning;
    }

    public String getCulturalNote() {
        return culturalNote;
    }
}
