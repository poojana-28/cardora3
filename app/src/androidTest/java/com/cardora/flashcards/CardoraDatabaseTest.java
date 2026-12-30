package com.cardora.flashcards;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.cardora.flashcards.data.db.CardoraContract;
import com.cardora.flashcards.data.db.CardoraDbHelper;
import com.cardora.flashcards.data.repository.ArticleRepository;
import com.cardora.flashcards.data.repository.ChallengeRepository;
import com.cardora.flashcards.data.repository.FlashcardRepository;
import com.cardora.flashcards.data.repository.GlobalSearchRepository;
import com.cardora.flashcards.data.repository.ProgressRepository;
import com.cardora.flashcards.data.repository.QuizRepository;
import com.cardora.flashcards.model.Achievement;
import com.cardora.flashcards.model.Category;
import com.cardora.flashcards.model.CulturalArticle;
import com.cardora.flashcards.model.CulturalCard;
import com.cardora.flashcards.model.DailyChallenge;
import com.cardora.flashcards.model.GlobalSearchResult;
import com.cardora.flashcards.model.QuizQuestion;
import com.cardora.flashcards.model.QuizScore;
import com.cardora.flashcards.model.StudyProgress;
import com.cardora.flashcards.util.CulturalAssetUtils;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Instrumentation tests verifying SQLite initialization, CRUD operations across all 7 tables,
 * and offline persistence.
 */
@RunWith(AndroidJUnit4.class)
public class CardoraDatabaseTest {

    private Context context;
    private CardoraDbHelper dbHelper;
    private FlashcardRepository flashcardRepo;
    private QuizRepository quizRepo;
    private ProgressRepository progressRepo;

    @Before
    public void setUp() {
        context = ApplicationProvider.getApplicationContext();
        context.deleteDatabase(CardoraContract.DATABASE_NAME);
        dbHelper = new CardoraDbHelper(context);
        flashcardRepo = new FlashcardRepository(dbHelper);
        quizRepo = new QuizRepository(dbHelper);
        progressRepo = new ProgressRepository(dbHelper);
    }

    @After
    public void tearDown() {
        dbHelper.close();
        context.deleteDatabase(CardoraContract.DATABASE_NAME);
    }

    @Test
    public void databaseInitializesWithSeededOfflineData() {
        assertEquals(6, flashcardRepo.getAllCategories().size());
        List<CulturalCard> allCards = flashcardRepo.getAllFlashcards();
        assertTrue("Expected at least 40 flashcards, found " + allCards.size(),
                allCards.size() >= 40);
        for (CulturalCard card : allCards) {
            assertFalse(card.getTerm().isEmpty());
            assertFalse(card.getMeaning().isEmpty());
            assertFalse(card.getCulturalNote().isEmpty());
            assertFalse(card.getCategory().isEmpty());
            assertFalse(card.getImageResName().isEmpty());
        }
        List<QuizQuestion> allQuestions = quizRepo.getAllQuestions();
        assertTrue("Expected at least 40 quiz questions, found " + allQuestions.size(),
                allQuestions.size() >= 40);
        Set<String> validDifficulties = new HashSet<>(Arrays.asList("Easy", "Medium", "Hard"));
        for (QuizQuestion q : allQuestions) {
            assertFalse(q.getQuestionText().isEmpty());
            assertFalse(q.getOptionA().isEmpty());
            assertFalse(q.getOptionB().isEmpty());
            assertFalse(q.getOptionC().isEmpty());
            assertFalse(q.getOptionD().isEmpty());
            assertTrue(q.getCorrectOptionIndex() >= 0 && q.getCorrectOptionIndex() <= 3);
            assertFalse(q.getExplanation().isEmpty());
            assertTrue("Invalid difficulty: " + q.getDifficulty(),
                    validDifficulties.contains(q.getDifficulty()));
        }
        assertFalse(quizRepo.getQuestionsByDifficulty("Easy").isEmpty());
        assertFalse(quizRepo.getQuestionsByDifficulty("Medium").isEmpty());
        assertFalse(quizRepo.getQuestionsByDifficulty("Hard").isEmpty());
        assertFalse(progressRepo.getAllAchievements().isEmpty());
    }

    @Test
    public void categoriesAndFlashcardsCrudWorksAndPersists() {
        Category category = new Category(
                "cat-test", "Andean Heritage", "South America", "Mountain traditions");
        assertTrue(flashcardRepo.insertCategory(category));

        Category loaded = flashcardRepo.getCategoryById("cat-test");
        assertNotNull(loaded);
        assertEquals("Andean Heritage", loaded.getTitle());

        Category updated = new Category(
                "cat-test", "Andean Textiles & Heritage", "South America", "Weaving & customs");
        assertEquals(1, flashcardRepo.updateCategory(updated));
        assertEquals("Andean Textiles & Heritage",
                flashcardRepo.getCategoryById("cat-test").getTitle());

        CulturalCard card = new CulturalCard(
                "card-test", "cat-test", "Peru", "Community",
                "Ayni", "eye-nee", "Sacred reciprocity", "Mutual aid in Andean communities");
        assertTrue(flashcardRepo.insertFlashcard(card));
        assertEquals(1, flashcardRepo.getFlashcardsByCategory("cat-test").size());

        CulturalCard updatedCard = new CulturalCard(
                "card-test", "cat-test", "Peru", "Community",
                "Ayni", "eye-nee", "Today for you, tomorrow for me", "Reciprocity principle");
        assertEquals(1, flashcardRepo.updateFlashcard(updatedCard));
        assertEquals("Today for you, tomorrow for me",
                flashcardRepo.getFlashcardById("card-test").getMeaning());

        assertEquals(1, flashcardRepo.deleteFlashcard("card-test"));
        assertNull(flashcardRepo.getFlashcardById("card-test"));
        assertEquals(1, flashcardRepo.deleteCategory("cat-test"));
        assertNull(flashcardRepo.getCategoryById("cat-test"));
    }

    @Test
    public void bookmarksCrudWorks() {
        assertFalse(flashcardRepo.isBookmarked("in-1"));
        assertTrue(flashcardRepo.toggleBookmark("in-1"));
        assertTrue(flashcardRepo.isBookmarked("in-1"));
        assertEquals(1, flashcardRepo.getAllBookmarks().size());

        assertFalse(flashcardRepo.toggleBookmark("in-1"));
        assertFalse(flashcardRepo.isBookmarked("in-1"));
        assertTrue(flashcardRepo.getAllBookmarks().isEmpty());
    }

    @Test
    public void quizQuestionsAndScoresCrudWorks() {
        QuizQuestion question = new QuizQuestion(
                "q-test", "deck-japanese", "What is Ikigai?",
                "Reason for being", "Tea bowl", "Winter festival", "Silk sash", 0,
                "Ikigai means a motivating reason for being.", "Medium");
        assertTrue(quizRepo.insertQuestion(question));

        QuizQuestion updated = new QuizQuestion(
                "q-test", "deck-japanese", "What does Ikigai mean?",
                "Reason for being", "Tea bowl", "Winter festival", "Silk sash", 0,
                "Ikigai refers to one's purpose in life.", "Medium");
        assertEquals(1, quizRepo.updateQuestion(updated));
        assertTrue(quizRepo.getQuestionsByCategory("deck-japanese").size() >= 7);

        long scoreId = quizRepo.recordScore("deck-japanese", 2, 3);
        assertTrue(scoreId > 0);
        List<QuizScore> scores = quizRepo.getAllScores();
        assertEquals(1, scores.size());
        assertEquals(2, quizRepo.getTotalCorrectAnswers());

        assertEquals(1, quizRepo.deleteScore(scoreId));
        assertEquals(1, quizRepo.deleteQuestion("q-test"));
    }

    @Test
    public void progressAndAchievementsCrudWorks() {
        StudyProgress first = progressRepo.recordCardReview("in-1", false);
        assertEquals(1, first.getTimesReviewed());
        assertFalse(first.isMastered());

        StudyProgress second = progressRepo.recordCardReview("in-1", true);
        assertEquals(2, second.getTimesReviewed());
        assertTrue(second.isMastered());

        Achievement ach = progressRepo.incrementAchievementProgress("ach-first-flip", 1);
        assertNotNull(ach);
        assertTrue(ach.isUnlocked());

        assertEquals(1, progressRepo.deleteProgress("in-1"));
        assertNull(progressRepo.getProgressForCard("in-1"));
    }

    @Test
    public void bookmarksAndStatusSurviveAppRestart() {
        assertTrue(flashcardRepo.toggleBookmark("jp-1"));
        progressRepo.recordCardReview("jp-1", true);
        progressRepo.recordCardReview("cn-1", false);

        // Simulate app restart by closing and reopening SQLiteOpenHelper
        dbHelper.close();
        CardoraDbHelper restartedHelper = new CardoraDbHelper(context);
        FlashcardRepository restartedFlashcardRepo = new FlashcardRepository(restartedHelper);

        assertTrue(restartedFlashcardRepo.isBookmarked("jp-1"));
        assertEquals(1, restartedFlashcardRepo.getBookmarkedFlashcards().size());
        assertEquals("jp-1", restartedFlashcardRepo.getBookmarkedFlashcards().get(0).getId());
        assertEquals(1, restartedFlashcardRepo.getFlashcardsByMasteryStatus(true).size());
        assertEquals(1, restartedFlashcardRepo.getFlashcardsByMasteryStatus(false).size());

        // Remove bookmark and verify removal survives restart
        assertEquals(1, restartedFlashcardRepo.removeBookmark("jp-1"));
        restartedHelper.close();

        CardoraDbHelper thirdHelper = new CardoraDbHelper(context);
        FlashcardRepository thirdRepo = new FlashcardRepository(thirdHelper);
        assertFalse(thirdRepo.isBookmarked("jp-1"));
        assertTrue(thirdRepo.getBookmarkedFlashcards().isEmpty());
        thirdHelper.close();
    }

    @Test
    public void searchFlashcardsMatchesQuestionsAnswersAndCategoriesAccurately() {
        // Search by question/term
        List<CulturalCard> byTerm = flashcardRepo.searchFlashcards("Omotenashi", "ALL");
        assertEquals(1, byTerm.size());
        assertEquals("jp-1", byTerm.get(0).getId());

        // Search by answer/meaning
        List<CulturalCard> byMeaning = flashcardRepo.searchFlashcards("Festival of Lights", "ALL");
        assertEquals(1, byMeaning.size());
        assertEquals("in-1", byMeaning.get(0).getId());

        // Search by category topic ("Festivals") scoped to Indian category
        List<CulturalCard> byCategory = flashcardRepo.searchFlashcards("Festivals", "deck-indian");
        assertEquals(2, byCategory.size());

        // Non-matching query returns empty list
        List<CulturalCard> empty = flashcardRepo.searchFlashcards("zzzz_nonexistent", "ALL");
        assertTrue(empty.isEmpty());

        // Clearing filters returns all 42 cards
        assertEquals(42, flashcardRepo.searchFlashcards("", "ALL").size());
    }

    @Test
    public void quizHistoryPersistsAcrossMultipleSessions() {
        long s1 = quizRepo.recordScore("ALL", 4, 5);
        long s2 = quizRepo.recordScore("Easy", 5, 5);
        assertTrue(s1 > 0 && s2 > 0);

        dbHelper.close();
        CardoraDbHelper reopened = new CardoraDbHelper(context);
        QuizRepository reopenedQuizRepo = new QuizRepository(reopened);

        List<QuizScore> history = reopenedQuizRepo.getAllScores();
        assertEquals(2, history.size());
        assertEquals(9, reopenedQuizRepo.getTotalCorrectAnswers());
        reopened.close();
    }

    @Test
    public void dailyChallengesPreventIncorrectCompletionAndPersistRewards() {
        ChallengeRepository challengeRepo = new ChallengeRepository(dbHelper);
        List<DailyChallenge> challenges = challengeRepo.getOrCreateTodaysChallenges();
        assertEquals(3, challenges.size());
        assertEquals("Easy", challenges.get(0).getDifficulty());
        assertEquals(50, challenges.get(0).getPointsReward());
        assertEquals("Medium", challenges.get(1).getDifficulty());
        assertEquals(100, challenges.get(1).getPointsReward());
        assertEquals("Hard", challenges.get(2).getDifficulty());
        assertEquals(150, challenges.get(2).getPointsReward());

        DailyChallenge easy = challenges.get(0);
        QuizQuestion question = challengeRepo.getQuestionForChallenge(easy);
        assertNotNull(question);

        // Incorrect answer must NOT mark completed or award points
        int wrongIndex = (question.getCorrectOptionIndex() + 1) % 4;
        ChallengeRepository.SubmissionResult wrongResult =
                challengeRepo.submitChallengeAnswer(easy.getId(), wrongIndex);
        assertFalse(wrongResult.isCorrect());
        assertEquals(0, wrongResult.getPointsAwarded());
        assertFalse(challengeRepo.getChallengeById(easy.getId()).isCompleted());
        assertEquals(0, challengeRepo.getTotalRewardPoints());

        // Correct answer marks completed and awards points
        ChallengeRepository.SubmissionResult rightResult =
                challengeRepo.submitChallengeAnswer(easy.getId(), question.getCorrectOptionIndex());
        assertTrue(rightResult.isCorrect());
        assertFalse(rightResult.isAlreadyCompleted());
        assertEquals(50, rightResult.getPointsAwarded());
        assertTrue(challengeRepo.getChallengeById(easy.getId()).isCompleted());
        assertEquals(50, challengeRepo.getTotalRewardPoints());

        // Duplicate submission must NOT award extra points
        ChallengeRepository.SubmissionResult duplicate =
                challengeRepo.submitChallengeAnswer(easy.getId(), question.getCorrectOptionIndex());
        assertTrue(duplicate.isAlreadyCompleted());
        assertEquals(0, duplicate.getPointsAwarded());
        assertEquals(50, challengeRepo.getTotalRewardPoints());
    }

    @Test
    public void culturalArticlesAreSeededOfflineAndFilterableByCategory() {
        ArticleRepository articleRepo = new ArticleRepository(dbHelper);
        List<CulturalArticle> allArticles = articleRepo.getAllArticles();
        assertEquals(12, allArticles.size());

        for (CulturalArticle article : allArticles) {
            assertFalse(article.getCountry().isEmpty());
            assertFalse(article.getTopic().isEmpty());
            assertFalse(article.getTitle().isEmpty());
            assertFalse(article.getContent().isEmpty());
            assertFalse(article.getInterestingFact().isEmpty());
            assertTrue(article.getReadTimeMinutes() > 0);
        }

        List<CulturalArticle> japaneseArticles =
                articleRepo.getArticlesByCategory("deck-japanese");
        assertEquals(2, japaneseArticles.size());
        assertEquals("Japan", japaneseArticles.get(0).getCountry());
        assertNotNull(articleRepo.getArticleById("art-in-1"));
    }

    @Test
    public void profileStatisticsAggregatesUpdateFromSqliteRecords() {
        assertEquals(0, progressRepo.getUniqueStudiedCardsCount());
        assertEquals(0, quizRepo.getCompletedQuizzesCount());
        assertEquals(0, quizRepo.getOverallQuizAccuracyPercent());

        // Study 2 distinct cards (one reviewed twice)
        progressRepo.recordCardReview("in-1", false);
        progressRepo.recordCardReview("in-1", true);
        progressRepo.recordCardReview("jp-1", false);
        assertEquals(2, progressRepo.getUniqueStudiedCardsCount());
        assertEquals(3, progressRepo.getTotalReviewedCount());

        // Complete 2 quizzes: 4/5 and 4/5 -> 8 correct, 2 incorrect, 80% accuracy
        quizRepo.recordScore("ALL", 4, 5);
        quizRepo.recordScore("Easy", 4, 5);
        assertEquals(2, quizRepo.getCompletedQuizzesCount());
        assertEquals(8, quizRepo.getTotalCorrectAnswers());
        assertEquals(2, quizRepo.getTotalIncorrectAnswers());
        assertEquals(80, quizRepo.getOverallQuizAccuracyPercent());
    }

    @Test
    public void achievementsAutoUnlockAndPersistFromActualProgress() {
        ChallengeRepository challengeRepo = new ChallengeRepository(dbHelper);
        assertEquals(6, progressRepo.getAllAchievements().size());
        assertEquals(0, progressRepo.getUnlockedAchievementsCount());

        // 1. Learning milestone (1 studied card -> unlocks First Cultural Spark, +25 pts)
        progressRepo.recordCardReview("in-1", false);
        // 2. Completed quiz milestone (1 quiz -> unlocks Quiz Apprentice, +50 pts)
        quizRepo.recordScore("ALL", 5, 5);
        // 3. Daily challenge milestone (1 completed -> unlocks Daily Challenge Winner, +75 pts)
        List<DailyChallenge> challenges = challengeRepo.getOrCreateTodaysChallenges();
        DailyChallenge easy = challenges.get(0);
        QuizQuestion easyQ = challengeRepo.getQuestionForChallenge(easy);
        challengeRepo.submitChallengeAnswer(easy.getId(), easyQ.getCorrectOptionIndex());
        // 4. Bookmarked cards milestone (2 bookmarks -> unlocks Heritage Collector, +50 pts)
        flashcardRepo.toggleBookmark("in-1");
        flashcardRepo.toggleBookmark("jp-1");

        List<Achievement> unlocked = progressRepo.evaluateAndUnlockAchievements(
                flashcardRepo, quizRepo, challengeRepo);
        assertEquals(4, unlocked.size());
        assertEquals(4, progressRepo.getUnlockedAchievementsCount());
        assertEquals(200, progressRepo.getTotalAchievementRewardPoints());

        // Verify persistence across restart
        dbHelper.close();
        CardoraDbHelper reopened = new CardoraDbHelper(context);
        ProgressRepository reopenedProgress = new ProgressRepository(reopened);
        assertEquals(4, reopenedProgress.getUnlockedAchievementsCount());
        assertTrue(reopenedProgress.getAchievementById("ach-first-flip").isUnlocked());
        assertTrue(reopenedProgress.getAchievementById("ach-quiz-starter").isUnlocked());
        assertTrue(reopenedProgress.getAchievementById("ach-daily-champion").isUnlocked());
        assertTrue(reopenedProgress.getAchievementById("ach-collector").isUnlocked());
        reopened.close();
    }

    @Test
    public void globalSearchFindsFlashcardsCategoriesFactsAndArticles() {
        GlobalSearchRepository searchRepo = new GlobalSearchRepository(dbHelper);

        // Empty / whitespace queries return empty list
        assertTrue(searchRepo.searchAll("").isEmpty());
        assertTrue(searchRepo.searchAll("   ").isEmpty());

        // "Kintsugi" matches flashcard, cultural fact, and article
        List<GlobalSearchResult> kintsugiResults = searchRepo.searchAll("Kintsugi");
        boolean hasFlashcard = false;
        boolean hasArticle = false;
        for (GlobalSearchResult r : kintsugiResults) {
            if (r.getType() == GlobalSearchResult.ResultType.FLASHCARD) {
                hasFlashcard = true;
            } else if (r.getType() == GlobalSearchResult.ResultType.ARTICLE) {
                hasArticle = true;
            }
        }
        assertTrue(hasFlashcard);
        assertTrue(hasArticle);

        // "Japanese" matches category
        List<GlobalSearchResult> categoryResults = searchRepo.searchAll("Japanese");
        boolean hasCategory = false;
        for (GlobalSearchResult r : categoryResults) {
            if (r.getType() == GlobalSearchResult.ResultType.CATEGORY) {
                hasCategory = true;
                break;
            }
        }
        assertTrue(hasCategory);

        // "kolam" matches cultural fact from article
        List<GlobalSearchResult> factResults = searchRepo.searchAll("kolam");
        boolean hasFact = false;
        for (GlobalSearchResult r : factResults) {
            if (r.getType() == GlobalSearchResult.ResultType.CULTURAL_FACT) {
                hasFact = true;
                break;
            }
        }
        assertTrue(hasFact);
    }

    @Test
    public void offlineFunctionalityHandlesErrorsMissingDataAndAppRestarts() {
        ArticleRepository articleRepo = new ArticleRepository(dbHelper);
        ChallengeRepository challengeRepo = new ChallengeRepository(dbHelper);

        // 1. Null / empty / missing IDs must return safe defaults without crashing
        assertNull(flashcardRepo.getCategoryById(null));
        assertNull(flashcardRepo.getCategoryById(""));
        assertNull(flashcardRepo.getCategoryById("nonexistent-id"));
        assertNull(flashcardRepo.getFlashcardById(null));
        assertNull(flashcardRepo.getFlashcardById("missing-card"));
        assertFalse(flashcardRepo.isBookmarked(null));
        assertEquals(0, flashcardRepo.removeBookmark(null));
        assertNull(articleRepo.getArticleById(null));
        assertNull(progressRepo.recordCardReview(null, false));
        assertNull(progressRepo.getProgressForCard("missing-card"));
        assertFalse(challengeRepo.submitChallengeAnswer("missing-challenge", 0).isCorrect());

        // 2. Record offline activity across all features
        flashcardRepo.toggleBookmark("in-1");
        progressRepo.recordCardReview("in-1", true);
        quizRepo.recordScore("ALL", 5, 5);
        List<DailyChallenge> challenges = challengeRepo.getOrCreateTodaysChallenges();
        QuizQuestion q = challengeRepo.getQuestionForChallenge(challenges.get(0));
        challengeRepo.submitChallengeAnswer(challenges.get(0).getId(), q.getCorrectOptionIndex());
        progressRepo.evaluateAndUnlockAchievements(flashcardRepo, quizRepo, challengeRepo);

        // 3. Simulate app restart and verify all offline state is intact
        dbHelper.close();
        CardoraDbHelper restarted = new CardoraDbHelper(context);
        FlashcardRepository restartedFlashcards = new FlashcardRepository(restarted);
        QuizRepository restartedQuiz = new QuizRepository(restarted);
        ProgressRepository restartedProgress = new ProgressRepository(restarted);
        ChallengeRepository restartedChallenges = new ChallengeRepository(restarted);
        ArticleRepository restartedArticles = new ArticleRepository(restarted);

        assertEquals(42, restartedFlashcards.getAllFlashcards().size());
        assertEquals(42, restartedQuiz.getAllQuestions().size());
        assertEquals(12, restartedArticles.getAllArticles().size());
        assertTrue(restartedFlashcards.isBookmarked("in-1"));
        assertEquals(1, restartedProgress.getUniqueStudiedCardsCount());
        assertEquals(1, restartedQuiz.getCompletedQuizzesCount());
        assertEquals(50, restartedChallenges.getTotalRewardPoints());
        assertTrue(restartedProgress.getUnlockedAchievementsCount() >= 4);
        restarted.close();
    }

    @Test
    public void allCulturalIllustrationsAndTopicIconsResolveOffline() {
        for (CulturalCard card : flashcardRepo.getAllFlashcards()) {
            int resId = context.getResources().getIdentifier(
                    card.getImageResName(), "drawable", context.getPackageName());
            assertTrue("Missing drawable for card " + card.getId(), resId != 0);
            assertTrue(CulturalAssetUtils.resolveTopicIcon(card.getCategory()) != 0);
        }

        ArticleRepository articleRepo = new ArticleRepository(dbHelper);
        for (CulturalArticle article : articleRepo.getAllArticles()) {
            int resId = context.getResources().getIdentifier(
                    article.getImageResName(), "drawable", context.getPackageName());
            assertTrue("Missing drawable for article " + article.getId(), resId != 0);
            assertTrue(CulturalAssetUtils.resolveTopicIcon(article.getTopic()) != 0);
        }
    }
}
