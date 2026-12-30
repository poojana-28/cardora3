package com.cardora.flashcards.data.db;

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
                + FlashcardEntry.COL_IMAGE_RES_NAME + " TEXT NOT NULL DEFAULT '', "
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
                + QuizQuestionEntry.COL_OPTION_D + " TEXT NOT NULL, "
                + QuizQuestionEntry.COL_CORRECT_INDEX + " INTEGER NOT NULL, "
                + QuizQuestionEntry.COL_EXPLANATION + " TEXT NOT NULL, "
                + QuizQuestionEntry.COL_DIFFICULTY + " TEXT NOT NULL, "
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

        CulturalSeedData.seedAll(db);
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
}
