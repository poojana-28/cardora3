package com.cardora.flashcards;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.cardora.flashcards.ui.splash.SplashActivity;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Instrumentation UI test verifying Cardora's branded splash screen and app name.
 */
@RunWith(AndroidJUnit4.class)
public class SplashActivityTest {

    @Rule
    public ActivityScenarioRule<SplashActivity> splashRule =
            new ActivityScenarioRule<>(SplashActivity.class);

    @Test
    public void splashScreenDisplaysCardoraBrandingAndTagline() {
        onView(withId(R.id.ivSplashLogo)).check(matches(isDisplayed()));
        onView(withId(R.id.tvSplashAppName)).check(matches(withText("Cardora")));
        onView(withId(R.id.tvSplashTagline)).check(matches(isDisplayed()));
        onView(withId(R.id.tvSplashFooter)).check(matches(isDisplayed()));
    }
}
