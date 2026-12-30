package com.cardora.flashcards.data.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.cardora.flashcards.data.db.CardoraContract.AchievementEntry;
import com.cardora.flashcards.data.db.CardoraContract.BookmarkEntry;
import com.cardora.flashcards.data.db.CardoraContract.CategoryEntry;
import com.cardora.flashcards.data.db.CardoraContract.FlashcardEntry;
import com.cardora.flashcards.data.db.CardoraContract.QuizQuestionEntry;
import com.cardora.flashcards.data.db.CardoraContract.QuizScoreEntry;
import com.cardora.flashcards.data.db.CardoraContract.StudyProgressEntry;

/**
 * SQLiteOpenHelper managing Cardora's local offline database lifecycle and initial seed data.
 */
public class CardoraDbHelper extends SQLiteOpenHelper {

    private static volatile CardoraDbHelper instance;

    public static CardoraDbHelper getInstance(Context context) {
        if (instance == null) {
            synchronized (CardoraDbHelper.class) {
                if (instance == null) {
                    instance = new CardoraDbHelper(context.getApplicationContext());
                }
            }
        }
        return instance;
    }

    public CardoraDbHelper(Context context) {
        super(context, CardoraContract.DATABASE_NAME, null, CardoraContract.DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + CategoryEntry.TABLE_NAME + " ("
                + CategoryEntry.COL_ID + " TEXT PRIMARY KEY, "
                + CategoryEntry.COL_TITLE + " TEXT NOT NULL, "
                + CategoryEntry.COL_REGION + " TEXT NOT NULL, "
                + CategoryEntry.COL_DESCRIPTION + " TEXT NOT NULL)");

        db.execSQL("CREATE TABLE " + FlashcardEntry.TABLE_NAME + " ("
                + FlashcardEntry.COL_ID + " TEXT PRIMARY KEY, "
                + FlashcardEntry.COL_CATEGORY_ID + " TEXT NOT NULL, "
                + FlashcardEntry.COL_REGION + " TEXT NOT NULL, "
                + FlashcardEntry.COL_CATEGORY_NAME + " TEXT NOT NULL, "
                + FlashcardEntry.COL_TERM + " TEXT NOT NULL, "
                + FlashcardEntry.COL_PRONUNCIATION + " TEXT NOT NULL, "
                + FlashcardEntry.COL_MEANING + " TEXT NOT NULL, "
                + FlashcardEntry.COL_CULTURAL_NOTE + " TEXT NOT NULL, "
                + "FOREIGN KEY(" + FlashcardEntry.COL_CATEGORY_ID + ") REFERENCES "
                + CategoryEntry.TABLE_NAME + "(" + CategoryEntry.COL_ID + ") ON DELETE CASCADE)");

        db.execSQL("CREATE TABLE " + BookmarkEntry.TABLE_NAME + " ("
                + BookmarkEntry._ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + BookmarkEntry.COL_CARD_ID + " TEXT NOT NULL UNIQUE, "
                + BookmarkEntry.COL_CREATED_AT + " INTEGER NOT NULL, "
                + "FOREIGN KEY(" + BookmarkEntry.COL_CARD_ID + ") REFERENCES "
                + FlashcardEntry.TABLE_NAME + "(" + FlashcardEntry.COL_ID + ") ON DELETE CASCADE)");

        db.execSQL("CREATE TABLE " + QuizQuestionEntry.TABLE_NAME + " ("
                + QuizQuestionEntry.COL_ID + " TEXT PRIMARY KEY, "
                + QuizQuestionEntry.COL_CATEGORY_ID + " TEXT NOT NULL, "
                + QuizQuestionEntry.COL_QUESTION_TEXT + " TEXT NOT NULL, "
                + QuizQuestionEntry.COL_OPTION_A + " TEXT NOT NULL, "
                + QuizQuestionEntry.COL_OPTION_B + " TEXT NOT NULL, "
                + QuizQuestionEntry.COL_OPTION_C + " TEXT NOT NULL, "
                + QuizQuestionEntry.COL_CORRECT_INDEX + " INTEGER NOT NULL, "
                + "FOREIGN KEY(" + QuizQuestionEntry.COL_CATEGORY_ID + ") REFERENCES "
                + CategoryEntry.TABLE_NAME + "(" + CategoryEntry.COL_ID + ") ON DELETE CASCADE)");

        db.execSQL("CREATE TABLE " + QuizScoreEntry.TABLE_NAME + " ("
                + QuizScoreEntry._ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + QuizScoreEntry.COL_CATEGORY_ID + " TEXT NOT NULL, "
                + QuizScoreEntry.COL_CORRECT_COUNT + " INTEGER NOT NULL, "
                + QuizScoreEntry.COL_TOTAL_COUNT + " INTEGER NOT NULL, "
                + QuizScoreEntry.COL_RECORDED_AT + " INTEGER NOT NULL)");

        db.execSQL("CREATE TABLE " + StudyProgressEntry.TABLE_NAME + " ("
                + StudyProgressEntry.COL_CARD_ID + " TEXT PRIMARY KEY, "
                + StudyProgressEntry.COL_TIMES_REVIEWED + " INTEGER NOT NULL DEFAULT 0, "
                + StudyProgressEntry.COL_MASTERED + " INTEGER NOT NULL DEFAULT 0, "
                + StudyProgressEntry.COL_LAST_REVIEWED_AT + " INTEGER NOT NULL, "
                + "FOREIGN KEY(" + StudyProgressEntry.COL_CARD_ID + ") REFERENCES "
                + FlashcardEntry.TABLE_NAME + "(" + FlashcardEntry.COL_ID + ") ON DELETE CASCADE)");

        db.execSQL("CREATE TABLE " + AchievementEntry.TABLE_NAME + " ("
                + AchievementEntry.COL_ID + " TEXT PRIMARY KEY, "
                + AchievementEntry.COL_TITLE + " TEXT NOT NULL, "
                + AchievementEntry.COL_DESCRIPTION + " TEXT NOT NULL, "
                + AchievementEntry.COL_TARGET_COUNT + " INTEGER NOT NULL, "
                + AchievementEntry.COL_CURRENT_COUNT + " INTEGER NOT NULL DEFAULT 0, "
                + AchievementEntry.COL_UNLOCKED + " INTEGER NOT NULL DEFAULT 0, "
                + AchievementEntry.COL_UNLOCKED_AT + " INTEGER NOT NULL DEFAULT 0)");

        seedInitialData(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + AchievementEntry.TABLE_NAME);
        db.execSQL("DROP TABLE IF EXISTS " + StudyProgressEntry.TABLE_NAME);
        db.execSQL("DROP TABLE IF EXISTS " + QuizScoreEntry.TABLE_NAME);
        db.execSQL("DROP TABLE IF EXISTS " + QuizQuestionEntry.TABLE_NAME);
        db.execSQL("DROP TABLE IF EXISTS " + BookmarkEntry.TABLE_NAME);
        db.execSQL("DROP TABLE IF EXISTS " + FlashcardEntry.TABLE_NAME);
        db.execSQL("DROP TABLE IF EXISTS " + CategoryEntry.TABLE_NAME);
        onCreate(db);
    }

    private void seedInitialData(SQLiteDatabase db) {
        db.beginTransaction();
        try {
            insertCategory(db, "deck-japan", "Japanese Etiquette", "East Asia",
                    "Core concepts of hospitality, respect, and seasonal mindfulness.");
            insertCategory(db, "deck-nordic", "Nordic Traditions", "Northern Europe",
                    "Everyday customs centered on warmth, balance, and community.");
            insertCategory(db, "deck-ubuntu", "Global Philosophies", "Africa",
                    "Proverbs and guiding values passed down across generations.");

            insertFlashcard(db, "jp-1", "deck-japan", "Japan", "Etiquette",
                    "Omotenashi (おもてなし)", "oh-moh-teh-nah-shee",
                    "Wholehearted hospitality—anticipating a guest's needs without expecting anything in return.",
                    "Deeply rooted in Japanese tea ceremony traditions.");
            insertFlashcard(db, "dk-1", "deck-nordic", "Denmark", "Lifestyle",
                    "Hygge", "hoo-gah",
                    "A quality of coziness and comfortable conviviality that engenders contentment.",
                    "Often shared over warm drinks and candlelight during long winters.");
            insertFlashcard(db, "za-1", "deck-ubuntu", "South Africa", "Philosophy",
                    "Ubuntu", "oo-boon-too",
                    "I am because we are—a universal bond of sharing that connects all humanity.",
                    "Derived from Nguni Bantu philosophy emphasizing compassion and community.");

            insertQuizQuestion(db, "q-1", "deck-japan",
                    "What does \"Omotenashi\" (Japan) represent?",
                    "Wholehearted hospitality without expectation",
                    "A seasonal autumn harvest festival",
                    "A traditional calligraphy brush style", 0);
            insertQuizQuestion(db, "q-2", "deck-nordic",
                    "What does \"Hygge\" (Denmark) describe?",
                    "Competitive winter mountaineering",
                    "Cozy conviviality that engenders contentment",
                    "A formal royal greeting", 1);
            insertQuizQuestion(db, "q-3", "deck-ubuntu",
                    "What is the core meaning of \"Ubuntu\" (South Africa)?",
                    "Individual triumph above all else",
                    "Silent meditation at sunrise",
                    "I am because we are—shared humanity", 2);

            insertAchievement(db, "ach-first-flip", "First Cultural Spark",
                    "Review your first cultural flashcard.", 1);
            insertAchievement(db, "ach-quiz-starter", "Curious Mind",
                    "Answer 3 cultural quiz questions correctly.", 3);
            insertAchievement(db, "ach-collector", "Heritage Collector",
                    "Bookmark 2 cultural flashcards for quick review.", 2);

            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    private void insertCategory(
            SQLiteDatabase db, String id, String title, String region, String description) {
        ContentValues cv = new ContentValues();
        cv.put(CategoryEntry.COL_ID, id);
        cv.put(CategoryEntry.COL_TITLE, title);
        cv.put(CategoryEntry.COL_REGION, region);
        cv.put(CategoryEntry.COL_DESCRIPTION, description);
        db.insert(CategoryEntry.TABLE_NAME, null, cv);
    }

    private void insertFlashcard(
            SQLiteDatabase db, String id, String categoryId, String region,
            String categoryName, String term, String pronunciation,
            String meaning, String culturalNote) {
        ContentValues cv = new ContentValues();
        cv.put(FlashcardEntry.COL_ID, id);
        cv.put(FlashcardEntry.COL_CATEGORY_ID, categoryId);
        cv.put(FlashcardEntry.COL_REGION, region);
        cv.put(FlashcardEntry.COL_CATEGORY_NAME, categoryName);
        cv.put(FlashcardEntry.COL_TERM, term);
        cv.put(FlashcardEntry.COL_PRONUNCIATION, pronunciation);
        cv.put(FlashcardEntry.COL_MEANING, meaning);
        cv.put(FlashcardEntry.COL_CULTURAL_NOTE, culturalNote);
        db.insert(FlashcardEntry.TABLE_NAME, null, cv);
    }

    private void insertQuizQuestion(
            SQLiteDatabase db, String id, String categoryId, String questionText,
            String optionA, String optionB, String optionC, int correctIndex) {
        ContentValues cv = new ContentValues();
        cv.put(QuizQuestionEntry.COL_ID, id);
        cv.put(QuizQuestionEntry.COL_CATEGORY_ID, categoryId);
        cv.put(QuizQuestionEntry.COL_QUESTION_TEXT, questionText);
        cv.put(QuizQuestionEntry.COL_OPTION_A, optionA);
        cv.put(QuizQuestionEntry.COL_OPTION_B, optionB);
        cv.put(QuizQuestionEntry.COL_OPTION_C, optionC);
        cv.put(QuizQuestionEntry.COL_CORRECT_INDEX, correctIndex);
        db.insert(QuizQuestionEntry.TABLE_NAME, null, cv);
    }

    private void insertAchievement(
            SQLiteDatabase db, String id, String title, String description, int targetCount) {
        ContentValues cv = new ContentValues();
        cv.put(AchievementEntry.COL_ID, id);
        cv.put(AchievementEntry.COL_TITLE, title);
        cv.put(AchievementEntry.COL_DESCRIPTION, description);
        cv.put(AchievementEntry.COL_TARGET_COUNT, targetCount);
        cv.put(AchievementEntry.COL_CURRENT_COUNT, 0);
        cv.put(AchievementEntry.COL_UNLOCKED, 0);
        cv.put(AchievementEntry.COL_UNLOCKED_AT, 0L);
        db.insert(AchievementEntry.TABLE_NAME, null, cv);
    }
}
