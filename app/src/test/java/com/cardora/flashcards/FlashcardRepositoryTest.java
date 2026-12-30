package com.cardora.flashcards;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;

import com.cardora.flashcards.data.repository.FlashcardRepository;

import org.junit.Test;

/**
 * Unit tests for {@link FlashcardRepository}.
 */
public class FlashcardRepositoryTest {

    @Test
    public void repositoryProvidesSeedDecksAndFeaturedCard() {
        FlashcardRepository repository = new FlashcardRepository();
        assertFalse(repository.getAllDecks().isEmpty());
        assertNotNull(repository.getFeaturedCard());
    }
}
