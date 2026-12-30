package com.cardora.flashcards;

import android.app.Application;

import androidx.appcompat.app.AppCompatDelegate;

import com.cardora.flashcards.data.db.CardoraDbHelper;
import com.cardora.flashcards.data.repository.ArticleRepository;
import com.cardora.flashcards.data.repository.ChallengeRepository;
import com.cardora.flashcards.data.repository.FlashcardRepository;
import com.cardora.flashcards.data.repository.GlobalSearchRepository;
import com.cardora.flashcards.data.repository.ProgressRepository;
import com.cardora.flashcards.data.repository.QuizRepository;

/**
 * Application entry point for Cardora Cultural Flashcards.
 * Enforces consistent light-theme styling and initializes offline SQLite repositories.
 */
public class CardoraApplication extends Application {

    private FlashcardRepository flashcardRepository;
    private QuizRepository quizRepository;
    private ProgressRepository progressRepository;
    private ChallengeRepository challengeRepository;
    private ArticleRepository articleRepository;
    private GlobalSearchRepository globalSearchRepository;

    @Override
    public void onCreate() {
        super.onCreate();
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        CardoraDbHelper dbHelper = CardoraDbHelper.getInstance(this);
        flashcardRepository = new FlashcardRepository(dbHelper);
        quizRepository = new QuizRepository(dbHelper);
        progressRepository = new ProgressRepository(dbHelper);
        challengeRepository = new ChallengeRepository(dbHelper);
        articleRepository = new ArticleRepository(dbHelper);
        globalSearchRepository = new GlobalSearchRepository(dbHelper);
    }

    public FlashcardRepository getFlashcardRepository() {
        return flashcardRepository;
    }

    public QuizRepository getQuizRepository() {
        return quizRepository;
    }

    public ProgressRepository getProgressRepository() {
        return progressRepository;
    }

    public ChallengeRepository getChallengeRepository() {
        return challengeRepository;
    }

    public ArticleRepository getArticleRepository() {
        return articleRepository;
    }

    public GlobalSearchRepository getGlobalSearchRepository() {
        return globalSearchRepository;
    }
}
