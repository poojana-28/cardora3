package com.cardora.flashcards.data.db;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import com.cardora.flashcards.data.db.CardoraContract.AchievementEntry;
import com.cardora.flashcards.data.db.CardoraContract.ArticleEntry;
import com.cardora.flashcards.data.db.CardoraContract.BookmarkEntry;
import com.cardora.flashcards.data.db.CardoraContract.CategoryEntry;
import com.cardora.flashcards.data.db.CardoraContract.DailyChallengeEntry;
import com.cardora.flashcards.data.db.CardoraContract.FlashcardEntry;
import com.cardora.flashcards.data.db.CardoraContract.QuizQuestionEntry;
import com.cardora.flashcards.data.db.CardoraContract.QuizScoreEntry;
import com.cardora.flashcards.data.db.CardoraContract.StudyProgressEntry;

/**
 * SQLiteOpenHelper managing Cardora's local offline database lifecycle and initial seed data.
 */
public class CardoraDbHelper extends SQLiteOpenHelper {

    private static final String TAG = "CardoraDbHelper";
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
    public void onOpen(SQLiteDatabase db) {
        super.onOpen(db);
        if (!db.isReadOnly()) {
            ensureOfflineDataPresent(db);
        }
    }

    private void ensureOfflineDataPresent(SQLiteDatabase db) {
        try {
            if (isTableEmpty(db, CategoryEntry.TABLE_NAME)
                    || isTableEmpty(db, FlashcardEntry.TABLE_NAME)
                    || isTableEmpty(db, QuizQuestionEntry.TABLE_NAME)
                    || isTableEmpty(db, ArticleEntry.TABLE_NAME)
                    || isTableEmpty(db, AchievementEntry.TABLE_NAME)) {
                CulturalSeedData.seedAll(db);
            }
        } catch (SQLiteException e) {
            Log.e(TAG, "Failed to verify offline seed data", e);
        }
    }

    private boolean isTableEmpty(SQLiteDatabase db, String tableName) {
        try (Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + tableName, null)) {
            return !cursor.moveToFirst() || cursor.getInt(0) == 0;
        }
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
                + AchievementEntry.COL_BADGE_CATEGORY + " TEXT NOT NULL DEFAULT 'Learning', "
                + AchievementEntry.COL_REWARD_POINTS + " INTEGER NOT NULL DEFAULT 50, "
                + AchievementEntry.COL_TARGET_COUNT + " INTEGER NOT NULL, "
                + AchievementEntry.COL_CURRENT_COUNT + " INTEGER NOT NULL DEFAULT 0, "
                + AchievementEntry.COL_UNLOCKED + " INTEGER NOT NULL DEFAULT 0, "
                + AchievementEntry.COL_UNLOCKED_AT + " INTEGER NOT NULL DEFAULT 0)");

        db.execSQL("CREATE TABLE " + DailyChallengeEntry.TABLE_NAME + " ("
                + DailyChallengeEntry.COL_ID + " TEXT PRIMARY KEY, "
                + DailyChallengeEntry.COL_CHALLENGE_DATE + " TEXT NOT NULL, "
                + DailyChallengeEntry.COL_DIFFICULTY + " TEXT NOT NULL, "
                + DailyChallengeEntry.COL_QUESTION_ID + " TEXT NOT NULL, "
                + DailyChallengeEntry.COL_POINTS_REWARD + " INTEGER NOT NULL, "
                + DailyChallengeEntry.COL_COMPLETED + " INTEGER NOT NULL DEFAULT 0, "
                + DailyChallengeEntry.COL_REWARD_CLAIMED + " INTEGER NOT NULL DEFAULT 0, "
                + DailyChallengeEntry.COL_COMPLETED_AT + " INTEGER NOT NULL DEFAULT 0, "
                + "FOREIGN KEY(" + DailyChallengeEntry.COL_QUESTION_ID + ") REFERENCES "
                + QuizQuestionEntry.TABLE_NAME + "(" + QuizQuestionEntry.COL_ID + ") ON DELETE CASCADE)");

        db.execSQL("CREATE TABLE " + ArticleEntry.TABLE_NAME + " ("
                + ArticleEntry.COL_ID + " TEXT PRIMARY KEY, "
                + ArticleEntry.COL_CATEGORY_ID + " TEXT NOT NULL, "
                + ArticleEntry.COL_COUNTRY + " TEXT NOT NULL, "
                + ArticleEntry.COL_TOPIC + " TEXT NOT NULL, "
                + ArticleEntry.COL_TITLE + " TEXT NOT NULL, "
                + ArticleEntry.COL_SUMMARY + " TEXT NOT NULL, "
                + ArticleEntry.COL_CONTENT + " TEXT NOT NULL, "
                + ArticleEntry.COL_INTERESTING_FACT + " TEXT NOT NULL, "
                + ArticleEntry.COL_READ_TIME + " INTEGER NOT NULL DEFAULT 3, "
                + ArticleEntry.COL_IMAGE_RES_NAME + " TEXT NOT NULL DEFAULT '', "
                + "FOREIGN KEY(" + ArticleEntry.COL_CATEGORY_ID + ") REFERENCES "
                + CategoryEntry.TABLE_NAME + "(" + CategoryEntry.COL_ID + ") ON DELETE CASCADE)");

        CulturalSeedData.seedAll(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + ArticleEntry.TABLE_NAME);
        db.execSQL("DROP TABLE IF EXISTS " + DailyChallengeEntry.TABLE_NAME);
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
