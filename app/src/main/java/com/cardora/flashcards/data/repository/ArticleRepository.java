package com.cardora.flashcards.data.repository;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;
import android.util.Log;

import com.cardora.flashcards.data.db.CardoraContract.ArticleEntry;
import com.cardora.flashcards.data.db.CardoraDbHelper;
import com.cardora.flashcards.model.CulturalArticle;

import java.util.ArrayList;
import java.util.List;

/**
 * SQLite-backed repository for offline cultural articles, interesting facts,
 * and educational materials organized by country and topic.
 */
public class ArticleRepository {

    private static final String TAG = "ArticleRepository";
    private final CardoraDbHelper dbHelper;

    public ArticleRepository(Context context) {
        this(CardoraDbHelper.getInstance(context));
    }

    public ArticleRepository(CardoraDbHelper dbHelper) {
        this.dbHelper = dbHelper;
    }

    public List<CulturalArticle> getAllArticles() {
        List<CulturalArticle> result = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.query(
                ArticleEntry.TABLE_NAME, null, null, null, null, null,
                ArticleEntry.COL_COUNTRY + " ASC")) {
            while (cursor.moveToNext()) {
                result.add(readArticle(cursor));
            }
        }
        return result;
    }

    public List<CulturalArticle> getArticlesByCategory(String categoryId) {
        if (categoryId == null || categoryId.isEmpty() || "ALL".equals(categoryId)) {
            return getAllArticles();
        }
        List<CulturalArticle> result = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.query(
                ArticleEntry.TABLE_NAME, null,
                ArticleEntry.COL_CATEGORY_ID + " = ?", new String[]{categoryId},
                null, null, ArticleEntry.COL_TOPIC + " ASC")) {
            while (cursor.moveToNext()) {
                result.add(readArticle(cursor));
            }
        }
        return result;
    }

    public CulturalArticle getArticleById(String articleId) {
        if (articleId == null || articleId.trim().isEmpty()) {
            return null;
        }
        try {
            SQLiteDatabase db = dbHelper.getReadableDatabase();
            try (Cursor cursor = db.query(
                    ArticleEntry.TABLE_NAME, null,
                    ArticleEntry.COL_ID + " = ?", new String[]{articleId},
                    null, null, null)) {
                if (cursor.moveToFirst()) {
                    return readArticle(cursor);
                }
            }
        } catch (SQLiteException | IllegalStateException e) {
            Log.e(TAG, "Error reading article " + articleId, e);
        }
        return null;
    }

    private CulturalArticle readArticle(Cursor cursor) {
        return new CulturalArticle(
                cursor.getString(cursor.getColumnIndexOrThrow(ArticleEntry.COL_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(ArticleEntry.COL_CATEGORY_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(ArticleEntry.COL_COUNTRY)),
                cursor.getString(cursor.getColumnIndexOrThrow(ArticleEntry.COL_TOPIC)),
                cursor.getString(cursor.getColumnIndexOrThrow(ArticleEntry.COL_TITLE)),
                cursor.getString(cursor.getColumnIndexOrThrow(ArticleEntry.COL_SUMMARY)),
                cursor.getString(cursor.getColumnIndexOrThrow(ArticleEntry.COL_CONTENT)),
                cursor.getString(cursor.getColumnIndexOrThrow(ArticleEntry.COL_INTERESTING_FACT)),
                cursor.getInt(cursor.getColumnIndexOrThrow(ArticleEntry.COL_READ_TIME)),
                cursor.getString(cursor.getColumnIndexOrThrow(ArticleEntry.COL_IMAGE_RES_NAME))
        );
    }
}
