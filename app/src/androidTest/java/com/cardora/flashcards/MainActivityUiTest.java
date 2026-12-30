package com.cardora.flashcards;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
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
 * Instrumentation UI tests for {@link MainActivity} and Cardora Material 3 components.
 */
@RunWith(AndroidJUnit4.class)
public class MainActivityUiTest {

    @Rule
    public ActivityScenarioRule<MainActivity> activityRule =
            new ActivityScenarioRule<>(MainActivity.class);

    @Test
    public void mainScreenDisplaysThemeComponentsAndFeaturedCard() {
        onView(withId(R.id.toolbar)).check(matches(isDisplayed()));
        onView(withId(R.id.tvWelcomeTitle)).check(matches(isDisplayed()));
        onView(withId(R.id.cardPreview)).check(matches(isDisplayed()));
        onView(withId(R.id.chipCardRegion)).check(matches(withText(containsString("Japan"))));
        onView(withId(R.id.tvCardTerm)).check(matches(withText(containsString("Omotenashi"))));
        onView(withId(R.id.btnBrowseDecks)).check(matches(isDisplayed()));
        onView(withId(R.id.btnStartLearning)).check(matches(isDisplayed()));
    }

    @Test
    public void startLearningButtonShowsDeckFeedback() {
        onView(withId(R.id.btnStartLearning)).perform(click());
        onView(withText(containsString("cultural decks ready"))).check(matches(isDisplayed()));
    }
}
