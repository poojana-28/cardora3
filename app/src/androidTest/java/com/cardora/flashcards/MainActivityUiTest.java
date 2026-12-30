package com.cardora.flashcards;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.containsString;

import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.cardora.flashcards.ui.main.MainActivity;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Instrumentation UI tests for Home dashboard, Flashcards interactions, bottom navigation,
 * and state preservation across Cardora screens.
 */
@RunWith(AndroidJUnit4.class)
public class MainActivityUiTest {

    @Rule
    public ActivityScenarioRule<MainActivity> activityRule =
            new ActivityScenarioRule<>(MainActivity.class);

    @Test
    public void homeDashboardDisplaysAllSectionsAndShortcutsWork() {
        onView(withId(R.id.cardDailyFact)).check(matches(isDisplayed()));
        onView(withId(R.id.statHomeTotalCards)).check(matches(isDisplayed()));
        onView(withId(R.id.rvHomeCategories)).check(matches(isDisplayed()));
        onView(withId(R.id.rvFeaturedCards)).check(matches(isDisplayed()));

        onView(withId(R.id.btnShortcutQuiz)).perform(scrollTo(), click());
        onView(withId(R.id.tvQuizQuestion)).check(matches(isDisplayed()));

        onView(withId(R.id.nav_home)).perform(click());
        onView(withId(R.id.cardDailyFact)).check(matches(isDisplayed()));
    }

    @Test
    public void flashcardsScreenSupportsCategoryFilterFlipNavigationAndBookmark() {
        onView(withId(R.id.nav_flashcards)).perform(click());
        onView(withId(R.id.chipGroupCategories)).check(matches(isDisplayed()));
        onView(withId(R.id.tvCardCounter)).check(matches(withText(containsString("Card 1 of 42"))));

        // Filter by Japanese category (7 cards)
        onView(withText("Japanese")).perform(click());
        onView(withId(R.id.tvCardCounter)).check(matches(withText(containsString("Card 1 of 7"))));

        // Flip card to reveal answer & explanation
        onView(withId(R.id.btnFlipCard)).perform(click());
        onView(withId(R.id.tvCardSideBadge)).check(matches(withText(R.string.label_answer_side)));
        onView(withId(R.id.layoutExplanationBox)).check(matches(isDisplayed()));

        // Next & Previous navigation
        onView(withId(R.id.btnNextCard)).perform(click());
        onView(withId(R.id.tvCardCounter)).check(matches(withText(containsString("Card 2 of 7"))));
        onView(withId(R.id.btnPrevCard)).perform(click());
        onView(withId(R.id.tvCardCounter)).check(matches(withText(containsString("Card 1 of 7"))));

        // Bookmark toggle
        onView(withId(R.id.btnBookmarkCard)).perform(click());
    }

    @Test
    public void bottomNavigationSwitchesAcrossAllFiveScreens() {
        onView(withId(R.id.bottomNavigation)).check(matches(isDisplayed()));
        onView(withId(R.id.cardDailyFact)).check(matches(isDisplayed()));

        onView(withId(R.id.nav_flashcards)).perform(click());
        onView(withId(R.id.cardFlashcard)).check(matches(isDisplayed()));

        onView(withId(R.id.nav_quiz)).perform(click());
        onView(withId(R.id.tvQuizQuestion)).check(matches(isDisplayed()));

        onView(withId(R.id.nav_learn)).perform(click());
        onView(withId(R.id.rvDecks)).check(matches(isDisplayed()));

        onView(withId(R.id.nav_profile)).perform(click());
        onView(withId(R.id.tvProfileName)).check(matches(isDisplayed()));

        onView(withId(R.id.nav_home)).perform(click());
        onView(withId(R.id.cardDailyFact)).check(matches(isDisplayed()));
    }

    @Test
    public void flashcardStateIsPreservedAcrossTabSwitches() {
        onView(withId(R.id.nav_flashcards)).perform(click());
        onView(withId(R.id.tvCardCounter)).check(matches(withText(containsString("Card 1 of"))));

        onView(withId(R.id.btnNextCard)).perform(click());
        onView(withId(R.id.tvCardCounter)).check(matches(withText(containsString("Card 2 of"))));

        onView(withId(R.id.nav_profile)).perform(click());
        onView(withId(R.id.tvProfileName)).check(matches(isDisplayed()));

        onView(withId(R.id.nav_flashcards)).perform(click());
        onView(withId(R.id.tvCardCounter)).check(matches(withText(containsString("Card 2 of"))));
    }

    @Test
    public void bookmarksScreenSupportsStatusFilterAndRemoval() {
        onView(withId(R.id.nav_flashcards)).perform(click());
        onView(withId(R.id.btnBookmarkCard)).perform(click());

        onView(withId(R.id.nav_profile)).perform(click());
        onView(withId(R.id.btnManageBookmarks)).perform(scrollTo(), click());

        onView(withId(R.id.chipGroupStatusFilter)).check(matches(isDisplayed()));
        onView(withId(R.id.btnRemoveBookmark)).perform(click());
        onView(withId(R.id.tvBookmarksEmpty)).check(matches(isDisplayed()));

        onView(withId(R.id.chipStatusMastered)).perform(click());
        onView(withId(R.id.tvBookmarksEmpty)).check(matches(isDisplayed()));
    }

    @Test
    public void flashcardsSearchSupportsMatchesEmptyStateAndClearFilters() {
        onView(withId(R.id.nav_flashcards)).perform(click());
        onView(withId(R.id.etFlashcardSearch))
                .perform(replaceText("Omotenashi"), closeSoftKeyboard());
        onView(withId(R.id.tvCardCounter)).check(matches(withText(containsString("Card 1 of 1"))));
        onView(withId(R.id.tvFlashcardMain)).check(matches(withText(containsString("Omotenashi"))));

        // Non-matching query shows empty state
        onView(withId(R.id.etFlashcardSearch))
                .perform(replaceText("no_such_cultural_term"), closeSoftKeyboard());
        onView(withId(R.id.layoutEmptyFlashcards)).check(matches(isDisplayed()));

        // Clear filters restores all 42 cards
        onView(withId(R.id.btnClearFilters)).perform(click());
        onView(withId(R.id.tvCardCounter)).check(matches(withText(containsString("Card 1 of 42"))));
    }

    @Test
    public void quizScreenDisplaysFourOptionsDifficultyAndExplanation() {
        onView(withId(R.id.nav_quiz)).perform(click());
        onView(withId(R.id.tvQuizCounter)).check(matches(withText(containsString("Question 1 of 5"))));
        onView(withId(R.id.progressQuiz)).check(matches(isDisplayed()));
        onView(withId(R.id.chipQuizDifficulty)).check(matches(isDisplayed()));
        onView(withId(R.id.btnOption1)).check(matches(withText(containsString("A. "))));
        onView(withId(R.id.btnOption4)).check(matches(withText(containsString("D. "))));

        // Answer all 5 questions in the session
        for (int i = 0; i < 5; i++) {
            onView(withId(R.id.btnOption1)).perform(scrollTo(), click());
            onView(withId(R.id.layoutQuizFeedbackBox)).check(matches(isDisplayed()));
            onView(withId(R.id.tvQuizExplanation)).check(matches(isDisplayed()));
            onView(withId(R.id.btnNextQuestion)).perform(scrollTo(), click());
        }

        // Verify Final Results card and Quiz History
        onView(withId(R.id.layoutQuizResults)).check(matches(isDisplayed()));
        onView(withId(R.id.tvResultsSummary)).check(matches(withText(containsString("accuracy"))));
        onView(withId(R.id.rvQuizHistory)).check(matches(isDisplayed()));

        // Start a new quiz session
        onView(withId(R.id.btnNewQuiz)).perform(scrollTo(), click());
        onView(withId(R.id.tvQuizCounter)).check(matches(withText(containsString("Question 1 of 5"))));
        onView(withId(R.id.tvQuizScore)).check(matches(withText(containsString("Score: 0 / 0"))));
    }

    @Test
    public void learnScreenDisplaysDailyChallengesAndPoints() {
        onView(withId(R.id.nav_learn)).perform(click());
        onView(withId(R.id.rvDailyChallenges)).check(matches(isDisplayed()));
        onView(withId(R.id.tvChallengeTotalPoints)).check(matches(withText(containsString("pts earned"))));
        onView(withText("Easy")).check(matches(isDisplayed()));
        onView(withText("Medium")).check(matches(isDisplayed()));
        onView(withText("Hard")).check(matches(isDisplayed()));
    }

    @Test
    public void learnSectionDisplaysArticlesCategoryFilterAndReader() {
        onView(withId(R.id.nav_learn)).perform(click());
        onView(withId(R.id.chipGroupLearnCategories)).perform(scrollTo()).check(matches(isDisplayed()));
        onView(withId(R.id.rvCulturalArticles)).perform(scrollTo()).check(matches(isDisplayed()));

        // Filter by Japanese category and open article reader
        onView(withText("Japanese")).perform(scrollTo(), click());
        onView(withText(containsString("Kintsugi"))).perform(scrollTo(), click());
        onView(withId(R.id.tvReaderContent)).check(matches(isDisplayed()));
        onView(withId(R.id.tvReaderFact)).check(matches(isDisplayed()));
        onView(withText(R.string.action_close)).perform(click());
    }

    @Test
    public void profileScreenDisplaysSqliteStatisticsAndUpdatesProgress() {
        onView(withId(R.id.nav_flashcards)).perform(click());
        onView(withId(R.id.btnFlipCard)).perform(click());

        onView(withId(R.id.nav_profile)).perform(click());
        onView(withId(R.id.progressOverallLearning)).check(matches(isDisplayed()));
        onView(withId(R.id.tvOverallProgressDetail))
                .check(matches(withText(containsString("of 42 cultural cards studied"))));
        onView(withId(R.id.statCardsReviewed)).check(matches(isDisplayed()));
        onView(withId(R.id.statCompletedQuizzes)).check(matches(isDisplayed()));
        onView(withId(R.id.statQuizCorrect)).check(matches(isDisplayed()));
        onView(withId(R.id.statQuizIncorrect)).check(matches(isDisplayed()));
        onView(withId(R.id.statQuizAccuracy)).check(matches(isDisplayed()));
        onView(withId(R.id.tvAchievementsSummary))
                .perform(scrollTo())
                .check(matches(withText(containsString("of 6 unlocked"))));
        onView(withId(R.id.rvProfileAchievements)).perform(scrollTo()).check(matches(isDisplayed()));
    }

    @Test
    public void globalSearchHandlesEmptyInputAndNavigatesToResults() {
        onView(withId(R.id.action_global_search)).perform(click());
        onView(withId(R.id.tvGlobalSearchEmptyMessage))
                .check(matches(withText(R.string.global_search_prompt)));

        // Non-matching query shows empty-results state with clear button
        onView(withId(R.id.etGlobalSearch))
                .perform(replaceText("zzzz_no_match"), closeSoftKeyboard());
        onView(withId(R.id.tvGlobalSearchEmptyMessage))
                .check(matches(withText(R.string.global_search_no_results)));
        onView(withId(R.id.btnClearGlobalSearch)).perform(click());
        onView(withId(R.id.tvGlobalSearchEmptyMessage))
                .check(matches(withText(R.string.global_search_prompt)));

        // Search for "Kintsugi" and verify results appear
        onView(withId(R.id.etGlobalSearch))
                .perform(replaceText("Kintsugi"), closeSoftKeyboard());
        onView(withId(R.id.tvGlobalSearchCount)).check(matches(isDisplayed()));
        onView(withId(R.id.rvGlobalSearchResults)).check(matches(isDisplayed()));
    }

    @Test
    public void activityRecreationPreservesSelectedScreenAndState() {
        onView(withId(R.id.nav_flashcards)).perform(click());
        onView(withId(R.id.btnNextCard)).perform(click());
        onView(withId(R.id.tvCardCounter)).check(matches(withText(containsString("Card 2 of"))));

        // Simulate configuration/orientation change via ActivityScenario.recreate()
        activityRule.getScenario().recreate();

        onView(withId(R.id.cardFlashcard)).check(matches(isDisplayed()));
        onView(withId(R.id.tvCardCounter)).check(matches(withText(containsString("Card 2 of"))));
    }

    @Test
    public void reselectingCurrentTabFromBookmarksReturnsToProfile() {
        onView(withId(R.id.nav_profile)).perform(click());
        onView(withId(R.id.btnManageBookmarks)).perform(scrollTo(), click());
        onView(withId(R.id.chipGroupStatusFilter)).check(matches(isDisplayed()));

        // Reselecting already-selected Profile tab must return from Bookmarks to Profile
        onView(withId(R.id.nav_profile)).perform(click());
        onView(withId(R.id.tvProfileName)).check(matches(isDisplayed()));
    }
}
