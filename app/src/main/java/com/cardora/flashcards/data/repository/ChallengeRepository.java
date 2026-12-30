package com.cardora.flashcards.data.repository;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.cardora.flashcards.data.db.CardoraContract.DailyChallengeEntry;
import com.cardora.flashcards.data.db.CardoraDbHelper;
import com.cardora.flashcards.model.DailyChallenge;
import com.cardora.flashcards.model.QuizQuestion;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Random;

/**
 * SQLite-backed repository for Daily Cultural Challenges (Easy, Medium, Hard),
 * random question selection, points rewards, and strict completion-state validation.
 */
public class ChallengeRepository {

    public static final int POINTS_EASY = 50;
    public static final int POINTS_MEDIUM = 100;
    public static final int POINTS_HARD = 150;

    public static final class SubmissionResult {
        private final boolean correct;
        private final boolean alreadyCompleted;
        private final int pointsAwarded;
        private final String explanation;

        public SubmissionResult(
                boolean correct,
                boolean alreadyCompleted,
                int pointsAwarded,
                String explanation) {
            this.correct = correct;
            this.alreadyCompleted = alreadyCompleted;
            this.pointsAwarded = pointsAwarded;
            this.explanation = explanation;
        }

        public boolean isCorrect() {
            return correct;
        }

        public boolean isAlreadyCompleted() {
            return alreadyCompleted;
        }

        public int getPointsAwarded() {
            return pointsAwarded;
        }

        public String getExplanation() {
            return explanation;
        }
    }

    private final CardoraDbHelper dbHelper;
    private final QuizRepository quizRepository;
    private final Random random = new Random();

    public ChallengeRepository(Context context) {
        this(CardoraDbHelper.getInstance(context));
    }

    public ChallengeRepository(CardoraDbHelper dbHelper) {
        this.dbHelper = dbHelper;
        this.quizRepository = new QuizRepository(dbHelper);
    }

    public String getTodayDateKey() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
    }

    public List<DailyChallenge> getOrCreateTodaysChallenges() {
        String today = getTodayDateKey();
        List<DailyChallenge> existing = getChallengesForDate(today);
        if (existing.size() == 3) {
            return existing;
        }

        createChallengeIfMissing(today, "Easy", POINTS_EASY);
        createChallengeIfMissing(today, "Medium", POINTS_MEDIUM);
        createChallengeIfMissing(today, "Hard", POINTS_HARD);
        return getChallengesForDate(today);
    }

    public List<DailyChallenge> getChallengesForDate(String dateKey) {
        List<DailyChallenge> result = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.query(
                DailyChallengeEntry.TABLE_NAME, null,
                DailyChallengeEntry.COL_CHALLENGE_DATE + " = ?", new String[]{dateKey},
                null, null,
                DailyChallengeEntry.COL_POINTS_REWARD + " ASC")) {
            while (cursor.moveToNext()) {
                result.add(readChallenge(cursor));
            }
        }
        return result;
    }

    public DailyChallenge getChallengeById(String challengeId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.query(
                DailyChallengeEntry.TABLE_NAME, null,
                DailyChallengeEntry.COL_ID + " = ?", new String[]{challengeId},
                null, null, null)) {
            if (cursor.moveToFirst()) {
                return readChallenge(cursor);
            }
        }
        return null;
    }

    public QuizQuestion getQuestionForChallenge(DailyChallenge challenge) {
        for (QuizQuestion q : quizRepository.getQuestionsByDifficulty(challenge.getDifficulty())) {
            if (q.getId().equals(challenge.getQuestionId())) {
                return q;
            }
        }
        for (QuizQuestion q : quizRepository.getAllQuestions()) {
            if (q.getId().equals(challenge.getQuestionId())) {
                return q;
            }
        }
        return null;
    }

    /**
     * Validates the chosen option against the challenge's question.
     * Prevents incorrect answers from marking the challenge completed or awarding points,
     * and prevents duplicate reward claims on already-completed challenges.
     */
    public SubmissionResult submitChallengeAnswer(String challengeId, int chosenOptionIndex) {
        DailyChallenge challenge = getChallengeById(challengeId);
        if (challenge == null) {
            return new SubmissionResult(false, false, 0, "");
        }

        QuizQuestion question = getQuestionForChallenge(challenge);
        if (question == null) {
            return new SubmissionResult(false, challenge.isCompleted(), 0, "");
        }

        if (challenge.isCompleted() || challenge.isRewardClaimed()) {
            return new SubmissionResult(true, true, 0, question.getExplanation());
        }

        if (chosenOptionIndex < 0 || chosenOptionIndex > 3
                || chosenOptionIndex != question.getCorrectOptionIndex()) {
            return new SubmissionResult(false, false, 0, question.getExplanation());
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(DailyChallengeEntry.COL_COMPLETED, 1);
        cv.put(DailyChallengeEntry.COL_REWARD_CLAIMED, 1);
        cv.put(DailyChallengeEntry.COL_COMPLETED_AT, System.currentTimeMillis());
        db.update(DailyChallengeEntry.TABLE_NAME, cv,
                DailyChallengeEntry.COL_ID + " = ?", new String[]{challengeId});

        return new SubmissionResult(
                true, false, challenge.getPointsReward(), question.getExplanation());
    }

    public int getTotalRewardPoints() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.rawQuery(
                "SELECT COALESCE(SUM(" + DailyChallengeEntry.COL_POINTS_REWARD + "), 0) FROM "
                        + DailyChallengeEntry.TABLE_NAME
                        + " WHERE " + DailyChallengeEntry.COL_COMPLETED + " = 1"
                        + " AND " + DailyChallengeEntry.COL_REWARD_CLAIMED + " = 1",
                null)) {
            if (cursor.moveToFirst()) {
                return cursor.getInt(0);
            }
        }
        return 0;
    }

    public int getCompletedChallengesCount() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + DailyChallengeEntry.TABLE_NAME
                        + " WHERE " + DailyChallengeEntry.COL_COMPLETED + " = 1",
                null)) {
            if (cursor.moveToFirst()) {
                return cursor.getInt(0);
            }
        }
        return 0;
    }

    private void createChallengeIfMissing(String dateKey, String difficulty, int points) {
        String id = dateKey + "-" + difficulty;
        if (getChallengeById(id) != null) {
            return;
        }
        List<QuizQuestion> pool = quizRepository.getQuestionsByDifficulty(difficulty);
        if (pool.isEmpty()) {
            return;
        }
        Collections.shuffle(pool, random);
        QuizQuestion picked = pool.get(0);

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(DailyChallengeEntry.COL_ID, id);
        cv.put(DailyChallengeEntry.COL_CHALLENGE_DATE, dateKey);
        cv.put(DailyChallengeEntry.COL_DIFFICULTY, difficulty);
        cv.put(DailyChallengeEntry.COL_QUESTION_ID, picked.getId());
        cv.put(DailyChallengeEntry.COL_POINTS_REWARD, points);
        cv.put(DailyChallengeEntry.COL_COMPLETED, 0);
        cv.put(DailyChallengeEntry.COL_REWARD_CLAIMED, 0);
        cv.put(DailyChallengeEntry.COL_COMPLETED_AT, 0L);
        db.insertWithOnConflict(
                DailyChallengeEntry.TABLE_NAME, null, cv, SQLiteDatabase.CONFLICT_IGNORE);
    }

    private DailyChallenge readChallenge(Cursor cursor) {
        return new DailyChallenge(
                cursor.getString(cursor.getColumnIndexOrThrow(DailyChallengeEntry.COL_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(DailyChallengeEntry.COL_CHALLENGE_DATE)),
                cursor.getString(cursor.getColumnIndexOrThrow(DailyChallengeEntry.COL_DIFFICULTY)),
                cursor.getString(cursor.getColumnIndexOrThrow(DailyChallengeEntry.COL_QUESTION_ID)),
                cursor.getInt(cursor.getColumnIndexOrThrow(DailyChallengeEntry.COL_POINTS_REWARD)),
                cursor.getInt(cursor.getColumnIndexOrThrow(DailyChallengeEntry.COL_COMPLETED)) == 1,
                cursor.getInt(cursor.getColumnIndexOrThrow(DailyChallengeEntry.COL_REWARD_CLAIMED)) == 1,
                cursor.getLong(cursor.getColumnIndexOrThrow(DailyChallengeEntry.COL_COMPLETED_AT))
        );
    }
}
