package com.cardora.flashcards;

import android.app.Application;

import androidx.appcompat.app.AppCompatDelegate;

import com.cardora.flashcards.data.repository.FlashcardRepository;

/**
 * Application entry point for Cardora Cultural Flashcards.
 * Enforces consistent light-theme styling with the purple, indigo, and lavender palette
 * and initializes core app-level dependencies.
 */
public class CardoraApplication extends Application {

    private FlashcardRepository flashcardRepository;

    @Override
    public void onCreate() {
        super.onCreate();
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        flashcardRepository = new FlashcardRepository();
    }

    public FlashcardRepository getFlashcardRepository() {
        return flashcardRepository;
    }
}
