package com.cardora.flashcards;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.cardora.flashcards.model.Achievement;
import com.cardora.flashcards.model.Category;
import com.cardora.flashcards.model.CulturalCard;
import com.cardora.flashcards.model.CultureDeck;
import com.cardora.flashcards.model.QuizQuestion;
import com.cardora.flashcards.model.StudyProgress;

import org.junit.Test;

import java.util.Collections;

/**
 * Unit tests for Cardora domain models.
 */
public class FlashcardRepositoryTest {

    @Test
    public void domainModelsExposeExpectedFields() {
        Category category = new Category("cat-1", "Tea Culture", "East Asia", "Ceremonial traditions");
        CulturalCard card = new CulturalCard(
                "card-1", "cat-1", "Japan", "Tea",
                "Chado", "chah-doh", "The Way of Tea", "Zen-influenced ritual");
        CultureDeck deck = new CultureDeck(
                category.getId(), category.getTitle(), category.getRegion(),
                category.getDescription(), Collections.singletonList(card));
        QuizQuestion question = new QuizQuestion(
                "q-1", "cat-1", "What is Chado?",
                "The Way of Tea", "Mountain Hike", "Boat Festival", "Winter Feast",
                0, "Chado is the traditional Japanese Way of Tea.", "Easy");
        StudyProgress progress = new StudyProgress("card-1", 3, true, 1000L);
        Achievement achievement = new Achievement(
                "ach-1", "Starter", "First review", 1, 1, true, 2000L);

        assertEquals("cat-1", deck.getId());
        assertEquals(1, deck.getCards().size());
        assertEquals(0, question.getCorrectOptionIndex());
        assertTrue(progress.isMastered());
        assertTrue(achievement.isUnlocked());
        assertFalse(card.getTerm().isEmpty());
    }
}
