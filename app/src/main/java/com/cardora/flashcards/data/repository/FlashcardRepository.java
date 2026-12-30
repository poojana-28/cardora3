package com.cardora.flashcards.data.repository;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;
import android.util.Log;

import com.cardora.flashcards.data.db.CardoraContract.BookmarkEntry;
import com.cardora.flashcards.data.db.CardoraContract.CategoryEntry;
import com.cardora.flashcards.data.db.CardoraContract.FlashcardEntry;
import com.cardora.flashcards.data.db.CardoraDbHelper;
import com.cardora.flashcards.model.Bookmark;
import com.cardora.flashcards.model.Category;
import com.cardora.flashcards.model.CulturalCard;
import com.cardora.flashcards.model.CultureDeck;

import java.util.ArrayList;
import java.util.List;

/**
 * SQLite-backed repository for Categories, Flashcards, and Bookmarks.
 */
public class FlashcardRepository {

    private static final String TAG = "FlashcardRepository";
    private final CardoraDbHelper dbHelper;

    public FlashcardRepository(Context context) {
        this(CardoraDbHelper.getInstance(context));
    }

    public FlashcardRepository(CardoraDbHelper dbHelper) {
        this.dbHelper = dbHelper;
    }

    // ---- Categories CRUD ----

    public boolean insertCategory(Category category) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(CategoryEntry.COL_ID, category.getId());
        cv.put(CategoryEntry.COL_TITLE, category.getTitle());
        cv.put(CategoryEntry.COL_REGION, category.getRegion());
        cv.put(CategoryEntry.COL_DESCRIPTION, category.getDescription());
        return db.insertWithOnConflict(
                CategoryEntry.TABLE_NAME, null, cv, SQLiteDatabase.CONFLICT_REPLACE) != -1;
    }

    public List<Category> getAllCategories() {
        List<Category> result = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.query(
                CategoryEntry.TABLE_NAME, null, null, null, null, null,
                CategoryEntry.COL_TITLE + " ASC")) {
            while (cursor.moveToNext()) {
                result.add(readCategory(cursor));
            }
        }
        return result;
    }

    public Category getCategoryById(String categoryId) {
        if (categoryId == null || categoryId.trim().isEmpty()) {
            return null;
        }
        try {
            SQLiteDatabase db = dbHelper.getReadableDatabase();
            try (Cursor cursor = db.query(
                    CategoryEntry.TABLE_NAME, null,
                    CategoryEntry.COL_ID + " = ?", new String[]{categoryId},
                    null, null, null)) {
                if (cursor.moveToFirst()) {
                    return readCategory(cursor);
                }
            }
        } catch (SQLiteException | IllegalStateException e) {
            Log.e(TAG, "Error reading category " + categoryId, e);
        }
        return null;
    }

    public int updateCategory(Category category) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(CategoryEntry.COL_TITLE, category.getTitle());
        cv.put(CategoryEntry.COL_REGION, category.getRegion());
        cv.put(CategoryEntry.COL_DESCRIPTION, category.getDescription());
        return db.update(CategoryEntry.TABLE_NAME, cv,
                CategoryEntry.COL_ID + " = ?", new String[]{category.getId()});
    }

    public int deleteCategory(String categoryId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.delete(CategoryEntry.TABLE_NAME,
                CategoryEntry.COL_ID + " = ?", new String[]{categoryId});
    }

    // ---- Flashcards CRUD ----

    public boolean insertFlashcard(CulturalCard card) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = toFlashcardValues(card);
        return db.insertWithOnConflict(
                FlashcardEntry.TABLE_NAME, null, cv, SQLiteDatabase.CONFLICT_REPLACE) != -1;
    }

    public List<CulturalCard> getAllFlashcards() {
        List<CulturalCard> result = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.query(
                FlashcardEntry.TABLE_NAME, null, null, null, null, null, null)) {
            while (cursor.moveToNext()) {
                result.add(readFlashcard(cursor));
            }
        }
        return result;
    }

    public List<CulturalCard> getFlashcardsByCategory(String categoryId) {
        List<CulturalCard> result = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.query(
                FlashcardEntry.TABLE_NAME, null,
                FlashcardEntry.COL_CATEGORY_ID + " = ?", new String[]{categoryId},
                null, null, null)) {
            while (cursor.moveToNext()) {
                result.add(readFlashcard(cursor));
            }
        }
        return result;
    }

    public List<CulturalCard> searchFlashcards(String query, String categoryId) {
        List<CulturalCard> result = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String trimmedQuery = query != null ? query.trim() : "";
        boolean hasQuery = !trimmedQuery.isEmpty();
        boolean hasCategory = categoryId != null && !categoryId.isEmpty() && !"ALL".equals(categoryId);

        StringBuilder selection = new StringBuilder();
        List<String> args = new ArrayList<>();

        if (hasCategory) {
            selection.append(FlashcardEntry.COL_CATEGORY_ID).append(" = ?");
            args.add(categoryId);
        }

        if (hasQuery) {
            if (selection.length() > 0) {
                selection.append(" AND ");
            }
            selection.append("(")
                    .append(FlashcardEntry.COL_TERM).append(" LIKE ? OR ")
                    .append(FlashcardEntry.COL_PRONUNCIATION).append(" LIKE ? OR ")
                    .append(FlashcardEntry.COL_MEANING).append(" LIKE ? OR ")
                    .append(FlashcardEntry.COL_CULTURAL_NOTE).append(" LIKE ? OR ")
                    .append(FlashcardEntry.COL_CATEGORY_NAME).append(" LIKE ? OR ")
                    .append(FlashcardEntry.COL_REGION).append(" LIKE ?)");
            String pattern = "%" + trimmedQuery + "%";
            for (int i = 0; i < 6; i++) {
                args.add(pattern);
            }
        }

        String selectionStr = selection.length() > 0 ? selection.toString() : null;
        String[] selectionArgs = args.isEmpty() ? null : args.toArray(new String[0]);

        try (Cursor cursor = db.query(
                FlashcardEntry.TABLE_NAME, null,
                selectionStr, selectionArgs,
                null, null, null)) {
            while (cursor.moveToNext()) {
                result.add(readFlashcard(cursor));
            }
        }
        return result;
    }

    public CulturalCard getFlashcardById(String cardId) {
        if (cardId == null || cardId.trim().isEmpty()) {
            return null;
        }
        try {
            SQLiteDatabase db = dbHelper.getReadableDatabase();
            try (Cursor cursor = db.query(
                    FlashcardEntry.TABLE_NAME, null,
                    FlashcardEntry.COL_ID + " = ?", new String[]{cardId},
                    null, null, null)) {
                if (cursor.moveToFirst()) {
                    return readFlashcard(cursor);
                }
            }
        } catch (SQLiteException | IllegalStateException e) {
            Log.e(TAG, "Error reading flashcard " + cardId, e);
        }
        return null;
    }

    public int updateFlashcard(CulturalCard card) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = toFlashcardValues(card);
        return db.update(FlashcardEntry.TABLE_NAME, cv,
                FlashcardEntry.COL_ID + " = ?", new String[]{card.getId()});
    }

    public int deleteFlashcard(String cardId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.delete(FlashcardEntry.TABLE_NAME,
                FlashcardEntry.COL_ID + " = ?", new String[]{cardId});
    }

    // ---- Bookmarks CRUD ----

    public long addBookmark(String cardId) {
        if (cardId == null || cardId.trim().isEmpty()) {
            return -1L;
        }
        try {
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            ContentValues cv = new ContentValues();
            cv.put(BookmarkEntry.COL_CARD_ID, cardId);
            cv.put(BookmarkEntry.COL_CREATED_AT, System.currentTimeMillis());
            return db.insertWithOnConflict(
                    BookmarkEntry.TABLE_NAME, null, cv, SQLiteDatabase.CONFLICT_IGNORE);
        } catch (SQLiteException | IllegalStateException e) {
            Log.e(TAG, "Error adding bookmark for " + cardId, e);
            return -1L;
        }
    }

    public int removeBookmark(String cardId) {
        if (cardId == null || cardId.trim().isEmpty()) {
            return 0;
        }
        try {
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            return db.delete(BookmarkEntry.TABLE_NAME,
                    BookmarkEntry.COL_CARD_ID + " = ?", new String[]{cardId});
        } catch (SQLiteException | IllegalStateException e) {
            Log.e(TAG, "Error removing bookmark for " + cardId, e);
            return 0;
        }
    }

    public boolean isBookmarked(String cardId) {
        if (cardId == null || cardId.trim().isEmpty()) {
            return false;
        }
        try {
            SQLiteDatabase db = dbHelper.getReadableDatabase();
            try (Cursor cursor = db.query(
                    BookmarkEntry.TABLE_NAME, new String[]{BookmarkEntry._ID},
                    BookmarkEntry.COL_CARD_ID + " = ?", new String[]{cardId},
                    null, null, null)) {
                return cursor.moveToFirst();
            }
        } catch (SQLiteException | IllegalStateException e) {
            Log.e(TAG, "Error checking bookmark for " + cardId, e);
            return false;
        }
    }

    public boolean toggleBookmark(String cardId) {
        if (isBookmarked(cardId)) {
            removeBookmark(cardId);
            return false;
        } else {
            addBookmark(cardId);
            return true;
        }
    }

    public List<Bookmark> getAllBookmarks() {
        List<Bookmark> result = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.query(
                BookmarkEntry.TABLE_NAME, null, null, null, null, null,
                BookmarkEntry.COL_CREATED_AT + " DESC")) {
            while (cursor.moveToNext()) {
                result.add(new Bookmark(
                        cursor.getLong(cursor.getColumnIndexOrThrow(BookmarkEntry._ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(BookmarkEntry.COL_CARD_ID)),
                        cursor.getLong(cursor.getColumnIndexOrThrow(BookmarkEntry.COL_CREATED_AT))
                ));
            }
        }
        return result;
    }

    public List<CulturalCard> getBookmarkedFlashcards() {
        List<CulturalCard> result = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT f.* FROM " + FlashcardEntry.TABLE_NAME + " f "
                + "INNER JOIN " + BookmarkEntry.TABLE_NAME + " b "
                + "ON f." + FlashcardEntry.COL_ID + " = b." + BookmarkEntry.COL_CARD_ID + " "
                + "ORDER BY b." + BookmarkEntry.COL_CREATED_AT + " DESC";
        try (Cursor cursor = db.rawQuery(sql, null)) {
            while (cursor.moveToNext()) {
                result.add(readFlashcard(cursor));
            }
        }
        return result;
    }

    public List<CulturalCard> getFlashcardsByMasteryStatus(boolean mastered) {
        List<CulturalCard> result = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT f.* FROM " + FlashcardEntry.TABLE_NAME + " f "
                + "INNER JOIN " + com.cardora.flashcards.data.db.CardoraContract.StudyProgressEntry.TABLE_NAME + " p "
                + "ON f." + FlashcardEntry.COL_ID + " = p."
                + com.cardora.flashcards.data.db.CardoraContract.StudyProgressEntry.COL_CARD_ID + " "
                + "WHERE p." + com.cardora.flashcards.data.db.CardoraContract.StudyProgressEntry.COL_MASTERED + " = ? "
                + "ORDER BY p." + com.cardora.flashcards.data.db.CardoraContract.StudyProgressEntry.COL_LAST_REVIEWED_AT + " DESC";
        try (Cursor cursor = db.rawQuery(sql, new String[]{mastered ? "1" : "0"})) {
            while (cursor.moveToNext()) {
                result.add(readFlashcard(cursor));
            }
        }
        return result;
    }

    // ---- Deck Helpers ----

    public List<CultureDeck> getAllDecks() {
        List<CultureDeck> decks = new ArrayList<>();
        for (Category category : getAllCategories()) {
            List<CulturalCard> cards = getFlashcardsByCategory(category.getId());
            decks.add(new CultureDeck(
                    category.getId(),
                    category.getTitle(),
                    category.getRegion(),
                    category.getDescription(),
                    cards
            ));
        }
        return decks;
    }

    public CulturalCard getFeaturedCard() {
        List<CulturalCard> all = getAllFlashcards();
        return all.isEmpty() ? null : all.get(0);
    }

    private ContentValues toFlashcardValues(CulturalCard card) {
        ContentValues cv = new ContentValues();
        cv.put(FlashcardEntry.COL_ID, card.getId());
        cv.put(FlashcardEntry.COL_CATEGORY_ID, card.getCategoryId());
        cv.put(FlashcardEntry.COL_REGION, card.getRegion());
        cv.put(FlashcardEntry.COL_CATEGORY_NAME, card.getCategory());
        cv.put(FlashcardEntry.COL_TERM, card.getTerm());
        cv.put(FlashcardEntry.COL_PRONUNCIATION, card.getPronunciation());
        cv.put(FlashcardEntry.COL_MEANING, card.getMeaning());
        cv.put(FlashcardEntry.COL_CULTURAL_NOTE, card.getCulturalNote());
        cv.put(FlashcardEntry.COL_IMAGE_RES_NAME, card.getImageResName());
        return cv;
    }

    private Category readCategory(Cursor cursor) {
        return new Category(
                cursor.getString(cursor.getColumnIndexOrThrow(CategoryEntry.COL_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(CategoryEntry.COL_TITLE)),
                cursor.getString(cursor.getColumnIndexOrThrow(CategoryEntry.COL_REGION)),
                cursor.getString(cursor.getColumnIndexOrThrow(CategoryEntry.COL_DESCRIPTION))
        );
    }

    private CulturalCard readFlashcard(Cursor cursor) {
        return new CulturalCard(
                cursor.getString(cursor.getColumnIndexOrThrow(FlashcardEntry.COL_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(FlashcardEntry.COL_CATEGORY_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(FlashcardEntry.COL_REGION)),
                cursor.getString(cursor.getColumnIndexOrThrow(FlashcardEntry.COL_CATEGORY_NAME)),
                cursor.getString(cursor.getColumnIndexOrThrow(FlashcardEntry.COL_TERM)),
                cursor.getString(cursor.getColumnIndexOrThrow(FlashcardEntry.COL_PRONUNCIATION)),
                cursor.getString(cursor.getColumnIndexOrThrow(FlashcardEntry.COL_MEANING)),
                cursor.getString(cursor.getColumnIndexOrThrow(FlashcardEntry.COL_CULTURAL_NOTE)),
                cursor.getString(cursor.getColumnIndexOrThrow(FlashcardEntry.COL_IMAGE_RES_NAME))
        );
    }
}
