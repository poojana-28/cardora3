package com.cardora.flashcards;

import android.app.Application;

import com.cardora.flashcards.data.repository.FlashcardRepository;
import com.google.android.material.color.DynamicColors;

/**
 * Application entry point for Cardora Cultural Flashcards.
 * Applies Material Design 3 dynamic color theming where supported and
 * initializes core app-level dependencies.
 */
public class CardoraApplication extends Application {

    private FlashcardRepository flashcardRepository;

    @Override
    public void onCreate() {
        super.onCreate();
        DynamicColors.applyToActivitiesIfAvailable(this);
        flashcardRepository = new FlashcardRepository();
    }

    public FlashcardRepository getFlashcardRepository() {
        return flashcardRepository;
    }
}
