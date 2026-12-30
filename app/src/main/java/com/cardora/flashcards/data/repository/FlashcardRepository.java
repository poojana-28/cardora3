package com.cardora.flashcards.data.repository;

import com.cardora.flashcards.model.CulturalCard;
import com.cardora.flashcards.model.CultureDeck;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Repository providing cultural flashcard decks.
 * Structured to support future Room/network data sources without changing callers.
 */
public class FlashcardRepository {

    private final List<CultureDeck> decks;

    public FlashcardRepository() {
        this.decks = createSeedDecks();
    }

    public List<CultureDeck> getAllDecks() {
        return Collections.unmodifiableList(decks);
    }

    public CulturalCard getFeaturedCard() {
        if (!decks.isEmpty() && !decks.get(0).getCards().isEmpty()) {
            return decks.get(0).getCards().get(0);
        }
        return null;
    }

    private List<CultureDeck> createSeedDecks() {
        List<CultureDeck> seed = new ArrayList<>();

        List<CulturalCard> japanCards = new ArrayList<>();
        japanCards.add(new CulturalCard(
                "jp-1",
                "Japan",
                "Etiquette",
                "Omotenashi (おもてなし)",
                "oh-moh-teh-nah-shee",
                "Wholehearted hospitality—anticipating a guest's needs without expecting anything in return.",
                "Deeply rooted in Japanese tea ceremony traditions."
        ));
        seed.add(new CultureDeck(
                "deck-japan",
                "Japanese Etiquette",
                "East Asia",
                "Core concepts of hospitality, respect, and seasonal mindfulness.",
                japanCards
        ));

        List<CulturalCard> nordicCards = new ArrayList<>();
        nordicCards.add(new CulturalCard(
                "dk-1",
                "Denmark",
                "Lifestyle",
                "Hygge",
                "hoo-gah",
                "A quality of coziness and comfortable conviviality that engenders contentment.",
                "Often shared over warm drinks and candlelight during long winters."
        ));
        seed.add(new CultureDeck(
                "deck-nordic",
                "Nordic Traditions",
                "Northern Europe",
                "Everyday customs centered on warmth, balance, and community.",
                nordicCards
        ));

        List<CulturalCard> southAfricaCards = new ArrayList<>();
        southAfricaCards.add(new CulturalCard(
                "za-1",
                "South Africa",
                "Philosophy",
                "Ubuntu",
                "oo-boon-too",
                "I am because we are—a universal bond of sharing that connects all humanity.",
                "Derived from Nguni Bantu philosophy emphasizing compassion and community."
        ));
        seed.add(new CultureDeck(
                "deck-ubuntu",
                "Global Philosophies",
                "Africa",
                "Proverbs and guiding values passed down across generations.",
                southAfricaCards
        ));

        return seed;
    }
}
