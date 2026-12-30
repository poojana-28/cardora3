package com.cardora.flashcards.ui.main;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.ViewModelProvider;

import com.cardora.flashcards.R;
import com.cardora.flashcards.databinding.ActivityMainBinding;
import com.cardora.flashcards.ui.bookmarks.BookmarksFragment;
import com.cardora.flashcards.ui.flashcards.FlashcardsFragment;
import com.cardora.flashcards.ui.home.HomeFragment;
import com.cardora.flashcards.ui.learn.LearnFragment;
import com.cardora.flashcards.ui.profile.ProfileFragment;
import com.cardora.flashcards.ui.quiz.QuizFragment;
import com.cardora.flashcards.ui.search.GlobalSearchFragment;

/**
 * Main host activity managing bottom navigation across Home, Flashcards, Quiz, Learn,
 * and Profile while preserving each destination's fragment instance and UI state.
 */
public class MainActivity extends AppCompatActivity {

    private static final String KEY_ACTIVE_TAG = "key_active_tag";
    private static final String TAG_HOME = "tab_home";
    private static final String TAG_FLASHCARDS = "tab_flashcards";
    private static final String TAG_QUIZ = "tab_quiz";
    private static final String TAG_LEARN = "tab_learn";
    private static final String TAG_PROFILE = "tab_profile";
    private static final String TAG_BOOKMARKS = "tab_bookmarks";
    private static final String TAG_GLOBAL_SEARCH = "tab_global_search";

    private ActivityMainBinding binding;
    private MainViewModel mainViewModel;
    private String activeTag = TAG_HOME;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setSupportActionBar(binding.toolbar);

        mainViewModel = new ViewModelProvider(this).get(MainViewModel.class);

        if (savedInstanceState != null) {
            activeTag = savedInstanceState.getString(KEY_ACTIVE_TAG, TAG_HOME);
            switchToTag(activeTag);
        } else {
            switchToTag(TAG_HOME);
        }

        binding.bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            mainViewModel.navigateToTab(itemId);
            switchToTag(tagForMenuId(itemId));
            return true;
        });

        binding.bottomNavigation.setOnItemReselectedListener(item -> {
            int itemId = item.getItemId();
            if (TAG_BOOKMARKS.equals(activeTag) || TAG_GLOBAL_SEARCH.equals(activeTag)) {
                mainViewModel.navigateToTab(itemId);
                switchToTag(tagForMenuId(itemId));
            }
        });

        mainViewModel.getSelectedTabId().observe(this, tabId -> {
            if (tabId != null) {
                if (binding.bottomNavigation.getSelectedItemId() != tabId) {
                    binding.bottomNavigation.setSelectedItemId(tabId);
                } else if (TAG_BOOKMARKS.equals(activeTag) || TAG_GLOBAL_SEARCH.equals(activeTag)) {
                    switchToTag(tagForMenuId(tabId));
                }
            }
        });

        mainViewModel.getOpenBookmarksEvent().observe(this, shouldOpen -> {
            if (Boolean.TRUE.equals(shouldOpen)) {
                switchToTag(TAG_BOOKMARKS);
            }
        });

        mainViewModel.getOpenGlobalSearchEvent().observe(this, shouldOpen -> {
            if (Boolean.TRUE.equals(shouldOpen)) {
                switchToTag(TAG_GLOBAL_SEARCH);
            }
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main_toolbar, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_global_search) {
            mainViewModel.openGlobalSearchScreen();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void switchToTag(@NonNull String targetTag) {
        FragmentManager fm = getSupportFragmentManager();
        FragmentTransaction transaction = fm.beginTransaction();
        transaction.setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out);

        Fragment currentFragment = fm.findFragmentByTag(activeTag);
        if (currentFragment != null && !targetTag.equals(activeTag)) {
            transaction.hide(currentFragment);
        }

        Fragment targetFragment = fm.findFragmentByTag(targetTag);
        if (targetFragment == null) {
            targetFragment = createFragmentForTag(targetTag);
            transaction.add(R.id.navHostContainer, targetFragment, targetTag);
        } else {
            transaction.show(targetFragment);
        }

        activeTag = targetTag;
        updateToolbarSubtitle(targetTag);
        transaction.commit();
    }

    private void updateToolbarSubtitle(String tag) {
        if (getSupportActionBar() == null) {
            return;
        }
        int subtitleRes;
        switch (tag) {
            case TAG_FLASHCARDS:
                subtitleRes = R.string.flashcards_title;
                break;
            case TAG_QUIZ:
                subtitleRes = R.string.quiz_title;
                break;
            case TAG_LEARN:
                subtitleRes = R.string.nav_learn;
                break;
            case TAG_PROFILE:
                subtitleRes = R.string.nav_profile;
                break;
            case TAG_BOOKMARKS:
                subtitleRes = R.string.bookmarks_title;
                break;
            case TAG_GLOBAL_SEARCH:
                subtitleRes = R.string.global_search_title;
                break;
            case TAG_HOME:
            default:
                subtitleRes = R.string.home_subtitle;
                break;
        }
        getSupportActionBar().setTitle(R.string.app_name);
        getSupportActionBar().setSubtitle(subtitleRes);
    }

    private Fragment createFragmentForTag(String tag) {
        switch (tag) {
            case TAG_FLASHCARDS:
                return new FlashcardsFragment();
            case TAG_QUIZ:
                return new QuizFragment();
            case TAG_LEARN:
                return new LearnFragment();
            case TAG_PROFILE:
                return new ProfileFragment();
            case TAG_BOOKMARKS:
                return new BookmarksFragment();
            case TAG_GLOBAL_SEARCH:
                return new GlobalSearchFragment();
            case TAG_HOME:
            default:
                return new HomeFragment();
        }
    }

    private String tagForMenuId(int menuId) {
        if (menuId == R.id.nav_flashcards) {
            return TAG_FLASHCARDS;
        } else if (menuId == R.id.nav_quiz) {
            return TAG_QUIZ;
        } else if (menuId == R.id.nav_learn) {
            return TAG_LEARN;
        } else if (menuId == R.id.nav_profile) {
            return TAG_PROFILE;
        }
        return TAG_HOME;
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(KEY_ACTIVE_TAG, activeTag);
    }
}
