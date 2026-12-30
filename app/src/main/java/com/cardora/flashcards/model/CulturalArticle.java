package com.cardora.flashcards.model;

/**
 * Immutable domain model representing an offline cultural article, interesting fact,
 * and educational material organized by country and topic.
 */
public final class CulturalArticle {

    private final String id;
    private final String categoryId;
    private final String country;
    private final String topic;
    private final String title;
    private final String summary;
    private final String content;
    private final String interestingFact;
    private final int readTimeMinutes;
    private final String imageResName;

    public CulturalArticle(
            String id,
            String categoryId,
            String country,
            String topic,
            String title,
            String summary,
            String content,
            String interestingFact,
            int readTimeMinutes,
            String imageResName) {
        this.id = id;
        this.categoryId = categoryId;
        this.country = country;
        this.topic = topic;
        this.title = title;
        this.summary = summary;
        this.content = content;
        this.interestingFact = interestingFact;
        this.readTimeMinutes = readTimeMinutes;
        this.imageResName = imageResName != null ? imageResName : "";
    }

    public String getId() {
        return id;
    }

    public String getCategoryId() {
        return categoryId;
    }

    public String getCountry() {
        return country;
    }

    public String getTopic() {
        return topic;
    }

    public String getTitle() {
        return title;
    }

    public String getSummary() {
        return summary;
    }

    public String getContent() {
        return content;
    }

    public String getInterestingFact() {
        return interestingFact;
    }

    public int getReadTimeMinutes() {
        return readTimeMinutes;
    }

    public String getImageResName() {
        return imageResName;
    }
}
