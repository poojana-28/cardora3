package com.cardora.flashcards.data.repository;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;
import android.util.Log;

import com.cardora.flashcards.data.db.CardoraContract.AchievementEntry;
import com.cardora.flashcards.data.db.CardoraContract.StudyProgressEntry;
import com.cardora.flashcards.data.db.CardoraDbHelper;
import com.cardora.flashcards.model.Achievement;
import com.cardora.flashcards.model.StudyProgress;

import java.util.ArrayList;
import java.util.List;

/**
 * SQLite-backed repository for Study Progress and Achievements.
 */
public class ProgressRepository {

    private static final String TAG = "ProgressRepository";
    private final CardoraDbHelper dbHelper;

    public ProgressRepository(Context context) {
        this(CardoraDbHelper.getInstance(context));
    }

    public ProgressRepository(CardoraDbHelper dbHelper) {
        this.dbHelper = dbHelper;
    }

    // ---- Study Progress CRUD ----

    public StudyProgress recordCardReview(String cardId, boolean mastered) {
        if (cardId == null || cardId.trim().isEmpty()) {
            return null;
        }
        StudyProgress existing = getProgressForCard(cardId);
        int nextCount = (existing != null ? existing.getTimesReviewed() : 0) + 1;
        boolean nextMastered = mastered || (existing != null && existing.isMastered());
        long now = System.currentTimeMillis();

        try {
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            ContentValues cv = new ContentValues();
            cv.put(StudyProgressEntry.COL_CARD_ID, cardId);
            cv.put(StudyProgressEntry.COL_TIMES_REVIEWED, nextCount);
            cv.put(StudyProgressEntry.COL_MASTERED, nextMastered ? 1 : 0);
            cv.put(StudyProgressEntry.COL_LAST_REVIEWED_AT, now);
            db.insertWithOnConflict(
                    StudyProgressEntry.TABLE_NAME, null, cv, SQLiteDatabase.CONFLICT_REPLACE);
            return new StudyProgress(cardId, nextCount, nextMastered, now);
        } catch (SQLiteException | IllegalStateException e) {
            Log.e(TAG, "Error recording card review for " + cardId, e);
            return null;
        }
    }

    public StudyProgress getProgressForCard(String cardId) {
        if (cardId == null || cardId.trim().isEmpty()) {
            return null;
        }
        try {
            SQLiteDatabase db = dbHelper.getReadableDatabase();
            try (Cursor cursor = db.query(
                    StudyProgressEntry.TABLE_NAME, null,
                    StudyProgressEntry.COL_CARD_ID + " = ?", new String[]{cardId},
                    null, null, null)) {
                if (cursor.moveToFirst()) {
                    return readProgress(cursor);
                }
            }
        } catch (SQLiteException | IllegalStateException e) {
            Log.e(TAG, "Error reading progress for " + cardId, e);
        }
        return null;
    }

    public List<StudyProgress> getAllProgress() {
        List<StudyProgress> result = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.query(
                StudyProgressEntry.TABLE_NAME, null, null, null, null, null,
                StudyProgressEntry.COL_LAST_REVIEWED_AT + " DESC")) {
            while (cursor.moveToNext()) {
                result.add(readProgress(cursor));
            }
        }
        return result;
    }

    public int getTotalReviewedCount() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.rawQuery(
                "SELECT COALESCE(SUM(" + StudyProgressEntry.COL_TIMES_REVIEWED + "), 0) FROM "
                        + StudyProgressEntry.TABLE_NAME, null)) {
            if (cursor.moveToFirst()) {
                return cursor.getInt(0);
            }
        }
        return 0;
    }

    public int getUniqueStudiedCardsCount() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + StudyProgressEntry.TABLE_NAME
                        + " WHERE " + StudyProgressEntry.COL_TIMES_REVIEWED + " > 0", null)) {
            if (cursor.moveToFirst()) {
                return cursor.getInt(0);
            }
        }
        return 0;
    }

    public int deleteProgress(String cardId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.delete(StudyProgressEntry.TABLE_NAME,
                StudyProgressEntry.COL_CARD_ID + " = ?", new String[]{cardId});
    }

    // ---- Achievements CRUD ----

    public boolean insertAchievement(Achievement achievement) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(AchievementEntry.COL_ID, achievement.getId());
        cv.put(AchievementEntry.COL_TITLE, achievement.getTitle());
        cv.put(AchievementEntry.COL_DESCRIPTION, achievement.getDescription());
        cv.put(AchievementEntry.COL_BADGE_CATEGORY, achievement.getBadgeCategory());
        cv.put(AchievementEntry.COL_REWARD_POINTS, achievement.getRewardPoints());
        cv.put(AchievementEntry.COL_TARGET_COUNT, achievement.getTargetCount());
        cv.put(AchievementEntry.COL_CURRENT_COUNT, achievement.getCurrentCount());
        cv.put(AchievementEntry.COL_UNLOCKED, achievement.isUnlocked() ? 1 : 0);
        cv.put(AchievementEntry.COL_UNLOCKED_AT, achievement.getUnlockedAt());
        return db.insertWithOnConflict(
                AchievementEntry.TABLE_NAME, null, cv, SQLiteDatabase.CONFLICT_REPLACE) != -1;
    }

    public Achievement syncAchievementProgress(String achievementId, int actualCount) {
        Achievement current = getAchievementById(achievementId);
        if (current == null) {
            return null;
        }
        int clampedCount = Math.min(actualCount, current.getTargetCount());
        boolean nowUnlocked = current.isUnlocked() || actualCount >= current.getTargetCount();
        long unlockedAt = current.isUnlocked()
                ? current.getUnlockedAt()
                : (nowUnlocked ? System.currentTimeMillis() : 0L);

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(AchievementEntry.COL_CURRENT_COUNT, clampedCount);
        cv.put(AchievementEntry.COL_UNLOCKED, nowUnlocked ? 1 : 0);
        cv.put(AchievementEntry.COL_UNLOCKED_AT, unlockedAt);
        db.update(AchievementEntry.TABLE_NAME, cv,
                AchievementEntry.COL_ID + " = ?", new String[]{achievementId});

        return new Achievement(
                current.getId(),
                current.getTitle(),
                current.getDescription(),
                current.getBadgeCategory(),
                current.getRewardPoints(),
                current.getTargetCount(),
                clampedCount,
                nowUnlocked,
                unlockedAt
        );
    }

    /**
     * Evaluates all achievement milestones against actual SQLite records and persists
     * any newly unlocked achievements locally. Returns the list of newly unlocked badges.
     */
    public List<Achievement> evaluateAndUnlockAchievements(
            FlashcardRepository flashcardRepo,
            QuizRepository quizRepo,
            ChallengeRepository challengeRepo) {
        List<Achievement> newlyUnlocked = new ArrayList<>();

        int studiedCards = getUniqueStudiedCardsCount();
        int completedQuizzes = quizRepo.getCompletedQuizzesCount();
        int correctAnswers = quizRepo.getTotalCorrectAnswers();
        int completedChallenges = challengeRepo.getCompletedChallengesCount();
        int bookmarkCount = flashcardRepo.getAllBookmarks().size();

        checkAndRecord("ach-first-flip", studiedCards, newlyUnlocked);
        checkAndRecord("ach-globe-trotter", studiedCards, newlyUnlocked);
        checkAndRecord("ach-quiz-starter", completedQuizzes, newlyUnlocked);
        checkAndRecord("ach-quiz-master", correctAnswers, newlyUnlocked);
        checkAndRecord("ach-daily-champion", completedChallenges, newlyUnlocked);
        checkAndRecord("ach-collector", bookmarkCount, newlyUnlocked);

        return newlyUnlocked;
    }

    private void checkAndRecord(
            String achievementId,
            int actualCount,
            List<Achievement> newlyUnlocked) {
        Achievement before = getAchievementById(achievementId);
        Achievement after = syncAchievementProgress(achievementId, actualCount);
        if (before != null && !before.isUnlocked() && after != null && after.isUnlocked()) {
            newlyUnlocked.add(after);
        }
    }

    public int getUnlockedAchievementsCount() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + AchievementEntry.TABLE_NAME
                        + " WHERE " + AchievementEntry.COL_UNLOCKED + " = 1", null)) {
            if (cursor.moveToFirst()) {
                return cursor.getInt(0);
            }
        }
        return 0;
    }

    public int getTotalAchievementRewardPoints() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.rawQuery(
                "SELECT COALESCE(SUM(" + AchievementEntry.COL_REWARD_POINTS + "), 0) FROM "
                        + AchievementEntry.TABLE_NAME
                        + " WHERE " + AchievementEntry.COL_UNLOCKED + " = 1", null)) {
            if (cursor.moveToFirst()) {
                return cursor.getInt(0);
            }
        }
        return 0;
    }

    public List<Achievement> getAllAchievements() {
        List<Achievement> result = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.query(
                AchievementEntry.TABLE_NAME, null, null, null, null, null, null)) {
            while (cursor.moveToNext()) {
                result.add(readAchievement(cursor));
            }
        }
        return result;
    }

    public Achievement getAchievementById(String achievementId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.query(
                AchievementEntry.TABLE_NAME, null,
                AchievementEntry.COL_ID + " = ?", new String[]{achievementId},
                null, null, null)) {
            if (cursor.moveToFirst()) {
                return readAchievement(cursor);
            }
        }
        return null;
    }

    public Achievement incrementAchievementProgress(String achievementId, int delta) {
        Achievement current = getAchievementById(achievementId);
        if (current == null) {
            return null;
        }
        int nextCount = current.getCurrentCount() + delta;
        boolean nowUnlocked = current.isUnlocked() || nextCount >= current.getTargetCount();
        long unlockedAt = current.isUnlocked()
                ? current.getUnlockedAt()
                : (nowUnlocked ? System.currentTimeMillis() : 0L);

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(AchievementEntry.COL_CURRENT_COUNT, nextCount);
        cv.put(AchievementEntry.COL_UNLOCKED, nowUnlocked ? 1 : 0);
        cv.put(AchievementEntry.COL_UNLOCKED_AT, unlockedAt);
        db.update(AchievementEntry.TABLE_NAME, cv,
                AchievementEntry.COL_ID + " = ?", new String[]{achievementId});

        return new Achievement(
                current.getId(),
                current.getTitle(),
                current.getDescription(),
                current.getBadgeCategory(),
                current.getRewardPoints(),
                current.getTargetCount(),
                nextCount,
                nowUnlocked,
                unlockedAt
        );
    }

    public int deleteAchievement(String achievementId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.delete(AchievementEntry.TABLE_NAME,
                AchievementEntry.COL_ID + " = ?", new String[]{achievementId});
    }

    private StudyProgress readProgress(Cursor cursor) {
        return new StudyProgress(
                cursor.getString(cursor.getColumnIndexOrThrow(StudyProgressEntry.COL_CARD_ID)),
                cursor.getInt(cursor.getColumnIndexOrThrow(StudyProgressEntry.COL_TIMES_REVIEWED)),
                cursor.getInt(cursor.getColumnIndexOrThrow(StudyProgressEntry.COL_MASTERED)) == 1,
                cursor.getLong(cursor.getColumnIndexOrThrow(StudyProgressEntry.COL_LAST_REVIEWED_AT))
        );
    }

    private Achievement readAchievement(Cursor cursor) {
        return new Achievement(
                cursor.getString(cursor.getColumnIndexOrThrow(AchievementEntry.COL_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(AchievementEntry.COL_TITLE)),
                cursor.getString(cursor.getColumnIndexOrThrow(AchievementEntry.COL_DESCRIPTION)),
                cursor.getString(cursor.getColumnIndexOrThrow(AchievementEntry.COL_BADGE_CATEGORY)),
                cursor.getInt(cursor.getColumnIndexOrThrow(AchievementEntry.COL_REWARD_POINTS)),
                cursor.getInt(cursor.getColumnIndexOrThrow(AchievementEntry.COL_TARGET_COUNT)),
                cursor.getInt(cursor.getColumnIndexOrThrow(AchievementEntry.COL_CURRENT_COUNT)),
                cursor.getInt(cursor.getColumnIndexOrThrow(AchievementEntry.COL_UNLOCKED)) == 1,
                cursor.getLong(cursor.getColumnIndexOrThrow(AchievementEntry.COL_UNLOCKED_AT))
        );
    }
}
