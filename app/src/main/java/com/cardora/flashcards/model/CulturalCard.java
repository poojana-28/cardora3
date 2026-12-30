package com.cardora.flashcards.model;

/**
 * Immutable domain model representing a single cultural flashcard.
 */
public final class CulturalCard {

    private final String id;
    private final String categoryId;
    private final String region;
    private final String category;
    private final String term;
    private final String pronunciation;
    private final String meaning;
    private final String culturalNote;
    private final String imageResName;

    public CulturalCard(
            String id,
            String region,
            String category,
            String term,
            String pronunciation,
            String meaning,
            String culturalNote) {
        this(id, "", region, category, term, pronunciation, meaning, culturalNote, "");
    }

    public CulturalCard(
            String id,
            String categoryId,
            String region,
            String category,
            String term,
            String pronunciation,
            String meaning,
            String culturalNote) {
        this(id, categoryId, region, category, term, pronunciation, meaning, culturalNote, "");
    }

    public CulturalCard(
            String id,
            String categoryId,
            String region,
            String category,
            String term,
            String pronunciation,
            String meaning,
            String culturalNote,
            String imageResName) {
        this.id = id;
        this.categoryId = categoryId;
        this.region = region;
        this.category = category;
        this.term = term;
        this.pronunciation = pronunciation;
        this.meaning = meaning;
        this.culturalNote = culturalNote;
        this.imageResName = imageResName != null ? imageResName : "";
    }

    public String getId() {
        return id;
    }

    public String getCategoryId() {
        return categoryId;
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

    public String getImageResName() {
        return imageResName;
    }
}
