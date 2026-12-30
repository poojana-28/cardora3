package com.cardora.flashcards.data.db;

import android.provider.BaseColumns;

/**
 * SQLite schema contract for Cardora's offline cultural flashcards database.
 */
public final class CardoraContract {

    private CardoraContract() {
    }

    public static final String DATABASE_NAME = "cardora.db";
    public static final int DATABASE_VERSION = 6;

    public static final class CategoryEntry implements BaseColumns {
        public static final String TABLE_NAME = "categories";
        public static final String COL_ID = "id";
        public static final String COL_TITLE = "title";
        public static final String COL_REGION = "region";
        public static final String COL_DESCRIPTION = "description";
    }

    public static final class FlashcardEntry implements BaseColumns {
        public static final String TABLE_NAME = "flashcards";
        public static final String COL_ID = "id";
        public static final String COL_CATEGORY_ID = "category_id";
        public static final String COL_REGION = "region";
        public static final String COL_CATEGORY_NAME = "category_name";
        public static final String COL_TERM = "term";
        public static final String COL_PRONUNCIATION = "pronunciation";
        public static final String COL_MEANING = "meaning";
        public static final String COL_CULTURAL_NOTE = "cultural_note";
        public static final String COL_IMAGE_RES_NAME = "image_res_name";
    }

    public static final class BookmarkEntry implements BaseColumns {
        public static final String TABLE_NAME = "bookmarks";
        public static final String COL_CARD_ID = "card_id";
        public static final String COL_CREATED_AT = "created_at";
    }

    public static final class QuizQuestionEntry implements BaseColumns {
        public static final String TABLE_NAME = "quiz_questions";
        public static final String COL_ID = "id";
        public static final String COL_CATEGORY_ID = "category_id";
        public static final String COL_QUESTION_TEXT = "question_text";
        public static final String COL_OPTION_A = "option_a";
        public static final String COL_OPTION_B = "option_b";
        public static final String COL_OPTION_C = "option_c";
        public static final String COL_OPTION_D = "option_d";
        public static final String COL_CORRECT_INDEX = "correct_option_index";
        public static final String COL_EXPLANATION = "explanation";
        public static final String COL_DIFFICULTY = "difficulty";
    }

    public static final class QuizScoreEntry implements BaseColumns {
        public static final String TABLE_NAME = "quiz_scores";
        public static final String COL_CATEGORY_ID = "category_id";
        public static final String COL_CORRECT_COUNT = "correct_count";
        public static final String COL_TOTAL_COUNT = "total_count";
        public static final String COL_RECORDED_AT = "recorded_at";
    }

    public static final class StudyProgressEntry implements BaseColumns {
        public static final String TABLE_NAME = "study_progress";
        public static final String COL_CARD_ID = "card_id";
        public static final String COL_TIMES_REVIEWED = "times_reviewed";
        public static final String COL_MASTERED = "mastered";
        public static final String COL_LAST_REVIEWED_AT = "last_reviewed_at";
    }

    public static final class AchievementEntry implements BaseColumns {
        public static final String TABLE_NAME = "achievements";
        public static final String COL_ID = "id";
        public static final String COL_TITLE = "title";
        public static final String COL_DESCRIPTION = "description";
        public static final String COL_BADGE_CATEGORY = "badge_category";
        public static final String COL_REWARD_POINTS = "reward_points";
        public static final String COL_TARGET_COUNT = "target_count";
        public static final String COL_CURRENT_COUNT = "current_count";
        public static final String COL_UNLOCKED = "unlocked";
        public static final String COL_UNLOCKED_AT = "unlocked_at";
    }

    public static final class DailyChallengeEntry implements BaseColumns {
        public static final String TABLE_NAME = "daily_challenges";
        public static final String COL_ID = "id";
        public static final String COL_CHALLENGE_DATE = "challenge_date";
        public static final String COL_DIFFICULTY = "difficulty";
        public static final String COL_QUESTION_ID = "question_id";
        public static final String COL_POINTS_REWARD = "points_reward";
        public static final String COL_COMPLETED = "completed";
        public static final String COL_REWARD_CLAIMED = "reward_claimed";
        public static final String COL_COMPLETED_AT = "completed_at";
    }

    public static final class ArticleEntry implements BaseColumns {
        public static final String TABLE_NAME = "cultural_articles";
        public static final String COL_ID = "id";
        public static final String COL_CATEGORY_ID = "category_id";
        public static final String COL_COUNTRY = "country";
        public static final String COL_TOPIC = "topic";
        public static final String COL_TITLE = "title";
        public static final String COL_SUMMARY = "summary";
        public static final String COL_CONTENT = "content";
        public static final String COL_INTERESTING_FACT = "interesting_fact";
        public static final String COL_READ_TIME = "read_time_minutes";
        public static final String COL_IMAGE_RES_NAME = "image_res_name";
    }
}
