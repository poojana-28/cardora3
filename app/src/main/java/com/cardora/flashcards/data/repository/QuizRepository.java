package com.cardora.flashcards.data.repository;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.cardora.flashcards.data.db.CardoraContract.QuizQuestionEntry;
import com.cardora.flashcards.data.db.CardoraContract.QuizScoreEntry;
import com.cardora.flashcards.data.db.CardoraDbHelper;
import com.cardora.flashcards.model.QuizQuestion;
import com.cardora.flashcards.model.QuizScore;

import java.util.ArrayList;
import java.util.List;

/**
 * SQLite-backed repository for Quiz Questions and Quiz Scores.
 */
public class QuizRepository {

    private final CardoraDbHelper dbHelper;

    public QuizRepository(Context context) {
        this(CardoraDbHelper.getInstance(context));
    }

    public QuizRepository(CardoraDbHelper dbHelper) {
        this.dbHelper = dbHelper;
    }

    // ---- Quiz Questions CRUD ----

    public boolean insertQuestion(QuizQuestion question) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = toQuestionValues(question);
        return db.insertWithOnConflict(
                QuizQuestionEntry.TABLE_NAME, null, cv, SQLiteDatabase.CONFLICT_REPLACE) != -1;
    }

    public List<QuizQuestion> getAllQuestions() {
        List<QuizQuestion> result = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.query(
                QuizQuestionEntry.TABLE_NAME, null, null, null, null, null, null)) {
            while (cursor.moveToNext()) {
                result.add(readQuestion(cursor));
            }
        }
        return result;
    }

    public List<QuizQuestion> getQuestionsByCategory(String categoryId) {
        List<QuizQuestion> result = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.query(
                QuizQuestionEntry.TABLE_NAME, null,
                QuizQuestionEntry.COL_CATEGORY_ID + " = ?", new String[]{categoryId},
                null, null, null)) {
            while (cursor.moveToNext()) {
                result.add(readQuestion(cursor));
            }
        }
        return result;
    }

    public List<QuizQuestion> getQuestionsByDifficulty(String difficulty) {
        List<QuizQuestion> result = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.query(
                QuizQuestionEntry.TABLE_NAME, null,
                QuizQuestionEntry.COL_DIFFICULTY + " = ?", new String[]{difficulty},
                null, null, null)) {
            while (cursor.moveToNext()) {
                result.add(readQuestion(cursor));
            }
        }
        return result;
    }

    public int updateQuestion(QuizQuestion question) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = toQuestionValues(question);
        return db.update(QuizQuestionEntry.TABLE_NAME, cv,
                QuizQuestionEntry.COL_ID + " = ?", new String[]{question.getId()});
    }

    public int deleteQuestion(String questionId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.delete(QuizQuestionEntry.TABLE_NAME,
                QuizQuestionEntry.COL_ID + " = ?", new String[]{questionId});
    }

    // ---- Quiz Scores CRUD ----

    public long recordScore(String categoryId, int correctCount, int totalCount) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(QuizScoreEntry.COL_CATEGORY_ID, categoryId);
        cv.put(QuizScoreEntry.COL_CORRECT_COUNT, correctCount);
        cv.put(QuizScoreEntry.COL_TOTAL_COUNT, totalCount);
        cv.put(QuizScoreEntry.COL_RECORDED_AT, System.currentTimeMillis());
        return db.insert(QuizScoreEntry.TABLE_NAME, null, cv);
    }

    public List<QuizScore> getAllScores() {
        List<QuizScore> result = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.query(
                QuizScoreEntry.TABLE_NAME, null, null, null, null, null,
                QuizScoreEntry.COL_RECORDED_AT + " DESC")) {
            while (cursor.moveToNext()) {
                result.add(new QuizScore(
                        cursor.getLong(cursor.getColumnIndexOrThrow(QuizScoreEntry._ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(QuizScoreEntry.COL_CATEGORY_ID)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(QuizScoreEntry.COL_CORRECT_COUNT)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(QuizScoreEntry.COL_TOTAL_COUNT)),
                        cursor.getLong(cursor.getColumnIndexOrThrow(QuizScoreEntry.COL_RECORDED_AT))
                ));
            }
        }
        return result;
    }

    public int getTotalCorrectAnswers() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.rawQuery(
                "SELECT COALESCE(SUM(" + QuizScoreEntry.COL_CORRECT_COUNT + "), 0) FROM "
                        + QuizScoreEntry.TABLE_NAME, null)) {
            if (cursor.moveToFirst()) {
                return cursor.getInt(0);
            }
        }
        return 0;
    }

    public int getTotalAttemptedAnswers() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.rawQuery(
                "SELECT COALESCE(SUM(" + QuizScoreEntry.COL_TOTAL_COUNT + "), 0) FROM "
                        + QuizScoreEntry.TABLE_NAME, null)) {
            if (cursor.moveToFirst()) {
                return cursor.getInt(0);
            }
        }
        return 0;
    }

    public int getTotalIncorrectAnswers() {
        return Math.max(0, getTotalAttemptedAnswers() - getTotalCorrectAnswers());
    }

    public int getCompletedQuizzesCount() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + QuizScoreEntry.TABLE_NAME, null)) {
            if (cursor.moveToFirst()) {
                return cursor.getInt(0);
            }
        }
        return 0;
    }

    public int getOverallQuizAccuracyPercent() {
        int attempted = getTotalAttemptedAnswers();
        if (attempted <= 0) {
            return 0;
        }
        return Math.round((getTotalCorrectAnswers() * 100f) / attempted);
    }

    public int deleteScore(long scoreId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.delete(QuizScoreEntry.TABLE_NAME,
                QuizScoreEntry._ID + " = ?", new String[]{String.valueOf(scoreId)});
    }

    private ContentValues toQuestionValues(QuizQuestion question) {
        ContentValues cv = new ContentValues();
        cv.put(QuizQuestionEntry.COL_ID, question.getId());
        cv.put(QuizQuestionEntry.COL_CATEGORY_ID, question.getCategoryId());
        cv.put(QuizQuestionEntry.COL_QUESTION_TEXT, question.getQuestionText());
        cv.put(QuizQuestionEntry.COL_OPTION_A, question.getOptionA());
        cv.put(QuizQuestionEntry.COL_OPTION_B, question.getOptionB());
        cv.put(QuizQuestionEntry.COL_OPTION_C, question.getOptionC());
        cv.put(QuizQuestionEntry.COL_OPTION_D, question.getOptionD());
        cv.put(QuizQuestionEntry.COL_CORRECT_INDEX, question.getCorrectOptionIndex());
        cv.put(QuizQuestionEntry.COL_EXPLANATION, question.getExplanation());
        cv.put(QuizQuestionEntry.COL_DIFFICULTY, question.getDifficulty());
        return cv;
    }

    private QuizQuestion readQuestion(Cursor cursor) {
        return new QuizQuestion(
                cursor.getString(cursor.getColumnIndexOrThrow(QuizQuestionEntry.COL_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(QuizQuestionEntry.COL_CATEGORY_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(QuizQuestionEntry.COL_QUESTION_TEXT)),
                cursor.getString(cursor.getColumnIndexOrThrow(QuizQuestionEntry.COL_OPTION_A)),
                cursor.getString(cursor.getColumnIndexOrThrow(QuizQuestionEntry.COL_OPTION_B)),
                cursor.getString(cursor.getColumnIndexOrThrow(QuizQuestionEntry.COL_OPTION_C)),
                cursor.getString(cursor.getColumnIndexOrThrow(QuizQuestionEntry.COL_OPTION_D)),
                cursor.getInt(cursor.getColumnIndexOrThrow(QuizQuestionEntry.COL_CORRECT_INDEX)),
                cursor.getString(cursor.getColumnIndexOrThrow(QuizQuestionEntry.COL_EXPLANATION)),
                cursor.getString(cursor.getColumnIndexOrThrow(QuizQuestionEntry.COL_DIFFICULTY))
        );
    }
}
