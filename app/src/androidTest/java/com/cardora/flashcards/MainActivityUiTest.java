package com.cardora.flashcards;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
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
 * Instrumentation UI tests for Home dashboard sections, bottom navigation,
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
}
