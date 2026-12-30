package com.cardora.flashcards.data.repository;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.cardora.flashcards.data.db.CardoraContract.ArticleEntry;
import com.cardora.flashcards.data.db.CardoraContract.CategoryEntry;
import com.cardora.flashcards.data.db.CardoraContract.FlashcardEntry;
import com.cardora.flashcards.data.db.CardoraDbHelper;
import com.cardora.flashcards.model.GlobalSearchResult;
import com.cardora.flashcards.model.GlobalSearchResult.ResultType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * SQLite-backed unified search repository querying flashcards, categories,
 * cultural facts, and learning articles from a single query.
 */
public class GlobalSearchRepository {

    private final CardoraDbHelper dbHelper;

    public GlobalSearchRepository(Context context) {
        this(CardoraDbHelper.getInstance(context));
    }

    public GlobalSearchRepository(CardoraDbHelper dbHelper) {
        this.dbHelper = dbHelper;
    }

    public List<GlobalSearchResult> searchAll(String rawQuery) {
        if (rawQuery == null || rawQuery.trim().isEmpty()) {
            return Collections.emptyList();
        }
        String pattern = "%" + rawQuery.trim() + "%";
        List<GlobalSearchResult> results = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        searchCategories(db, pattern, results);
        searchFlashcards(db, pattern, results);
        searchCulturalFacts(db, pattern, results);
        searchArticles(db, pattern, results);

        return results;
    }

    private void searchCategories(
            SQLiteDatabase db,
            String pattern,
            List<GlobalSearchResult> results) {
        String selection = CategoryEntry.COL_TITLE + " LIKE ? OR "
                + CategoryEntry.COL_REGION + " LIKE ? OR "
                + CategoryEntry.COL_DESCRIPTION + " LIKE ?";
        String[] args = {pattern, pattern, pattern};
        try (Cursor cursor = db.query(
                CategoryEntry.TABLE_NAME, null, selection, args, null, null,
                CategoryEntry.COL_TITLE + " ASC")) {
            while (cursor.moveToNext()) {
                String id = cursor.getString(cursor.getColumnIndexOrThrow(CategoryEntry.COL_ID));
                String title = cursor.getString(cursor.getColumnIndexOrThrow(CategoryEntry.COL_TITLE));
                String region = cursor.getString(cursor.getColumnIndexOrThrow(CategoryEntry.COL_REGION));
                String desc = cursor.getString(cursor.getColumnIndexOrThrow(CategoryEntry.COL_DESCRIPTION));
                results.add(new GlobalSearchResult(
                        ResultType.CATEGORY,
                        id,
                        id,
                        title + " (" + region + ")",
                        desc,
                        "Category"
                ));
            }
        }
    }

    private void searchFlashcards(
            SQLiteDatabase db,
            String pattern,
            List<GlobalSearchResult> results) {
        String selection = FlashcardEntry.COL_TERM + " LIKE ? OR "
                + FlashcardEntry.COL_PRONUNCIATION + " LIKE ? OR "
                + FlashcardEntry.COL_MEANING + " LIKE ? OR "
                + FlashcardEntry.COL_CATEGORY_NAME + " LIKE ? OR "
                + FlashcardEntry.COL_REGION + " LIKE ?";
        String[] args = {pattern, pattern, pattern, pattern, pattern};
        try (Cursor cursor = db.query(
                FlashcardEntry.TABLE_NAME, null, selection, args, null, null, null)) {
            while (cursor.moveToNext()) {
                String id = cursor.getString(cursor.getColumnIndexOrThrow(FlashcardEntry.COL_ID));
                String catId = cursor.getString(cursor.getColumnIndexOrThrow(FlashcardEntry.COL_CATEGORY_ID));
                String term = cursor.getString(cursor.getColumnIndexOrThrow(FlashcardEntry.COL_TERM));
                String meaning = cursor.getString(cursor.getColumnIndexOrThrow(FlashcardEntry.COL_MEANING));
                String region = cursor.getString(cursor.getColumnIndexOrThrow(FlashcardEntry.COL_REGION));
                results.add(new GlobalSearchResult(
                        ResultType.FLASHCARD,
                        id,
                        catId,
                        term,
                        meaning,
                        "Flashcard • " + region
                ));
            }
        }
    }

    private void searchCulturalFacts(
            SQLiteDatabase db,
            String pattern,
            List<GlobalSearchResult> results) {
        String flashcardSelection = FlashcardEntry.COL_CULTURAL_NOTE + " LIKE ?";
        try (Cursor cursor = db.query(
                FlashcardEntry.TABLE_NAME, null, flashcardSelection, new String[]{pattern},
                null, null, null)) {
            while (cursor.moveToNext()) {
                String id = cursor.getString(cursor.getColumnIndexOrThrow(FlashcardEntry.COL_ID));
                String catId = cursor.getString(cursor.getColumnIndexOrThrow(FlashcardEntry.COL_CATEGORY_ID));
                String term = cursor.getString(cursor.getColumnIndexOrThrow(FlashcardEntry.COL_TERM));
                String note = cursor.getString(cursor.getColumnIndexOrThrow(FlashcardEntry.COL_CULTURAL_NOTE));
                results.add(new GlobalSearchResult(
                        ResultType.CULTURAL_FACT,
                        id,
                        catId,
                        "Fact: " + term,
                        note,
                        "Cultural Fact"
                ));
            }
        }

        String articleFactSelection = ArticleEntry.COL_INTERESTING_FACT + " LIKE ?";
        try (Cursor cursor = db.query(
                ArticleEntry.TABLE_NAME, null, articleFactSelection, new String[]{pattern},
                null, null, null)) {
            while (cursor.moveToNext()) {
                String id = cursor.getString(cursor.getColumnIndexOrThrow(ArticleEntry.COL_ID));
                String catId = cursor.getString(cursor.getColumnIndexOrThrow(ArticleEntry.COL_CATEGORY_ID));
                String title = cursor.getString(cursor.getColumnIndexOrThrow(ArticleEntry.COL_TITLE));
                String fact = cursor.getString(cursor.getColumnIndexOrThrow(ArticleEntry.COL_INTERESTING_FACT));
                results.add(new GlobalSearchResult(
                        ResultType.CULTURAL_FACT,
                        id,
                        catId,
                        "Fact: " + title,
                        fact,
                        "Cultural Fact"
                ));
            }
        }
    }

    private void searchArticles(
            SQLiteDatabase db,
            String pattern,
            List<GlobalSearchResult> results) {
        String selection = ArticleEntry.COL_TITLE + " LIKE ? OR "
                + ArticleEntry.COL_SUMMARY + " LIKE ? OR "
                + ArticleEntry.COL_CONTENT + " LIKE ? OR "
                + ArticleEntry.COL_COUNTRY + " LIKE ? OR "
                + ArticleEntry.COL_TOPIC + " LIKE ?";
        String[] args = {pattern, pattern, pattern, pattern, pattern};
        try (Cursor cursor = db.query(
                ArticleEntry.TABLE_NAME, null, selection, args, null, null,
                ArticleEntry.COL_TITLE + " ASC")) {
            while (cursor.moveToNext()) {
                String id = cursor.getString(cursor.getColumnIndexOrThrow(ArticleEntry.COL_ID));
                String catId = cursor.getString(cursor.getColumnIndexOrThrow(ArticleEntry.COL_CATEGORY_ID));
                String title = cursor.getString(cursor.getColumnIndexOrThrow(ArticleEntry.COL_TITLE));
                String summary = cursor.getString(cursor.getColumnIndexOrThrow(ArticleEntry.COL_SUMMARY));
                String country = cursor.getString(cursor.getColumnIndexOrThrow(ArticleEntry.COL_COUNTRY));
                results.add(new GlobalSearchResult(
                        ResultType.ARTICLE,
                        id,
                        catId,
                        title,
                        summary,
                        "Article • " + country
                ));
            }
        }
    }
}
