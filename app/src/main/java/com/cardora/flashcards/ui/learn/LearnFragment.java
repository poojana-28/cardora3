package com.cardora.flashcards.ui.learn;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.cardora.flashcards.CardoraApplication;
import com.cardora.flashcards.R;
import com.cardora.flashcards.data.repository.ArticleRepository;
import com.cardora.flashcards.data.repository.ChallengeRepository;
import com.cardora.flashcards.data.repository.FlashcardRepository;
import com.cardora.flashcards.databinding.DialogArticleReaderBinding;
import com.cardora.flashcards.databinding.FragmentLearnBinding;
import com.cardora.flashcards.model.Category;
import com.cardora.flashcards.model.CulturalArticle;
import com.cardora.flashcards.model.CultureDeck;
import com.cardora.flashcards.model.DailyChallenge;
import com.cardora.flashcards.model.QuizQuestion;
import com.cardora.flashcards.ui.main.MainViewModel;
import com.google.android.material.chip.Chip;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Learn destination featuring Daily Cultural Challenges, country/topic category navigation,
 * offline Cultural Articles & Interesting Facts with a readable article viewer, and Cultural Decks.
 */
public class LearnFragment extends Fragment {

    private static final String KEY_LEARN_CATEGORY = "key_learn_category";
    private static final String CATEGORY_ALL = "ALL";

    private FragmentLearnBinding binding;
    private MainViewModel mainViewModel;
    private ChallengeRepository challengeRepository;
    private ArticleRepository articleRepository;
    private FlashcardRepository flashcardRepository;

    private final Map<String, Integer> categoryChipIds = new HashMap<>();
    private String selectedCategoryId = CATEGORY_ALL;
    private boolean suppressChipCallback = false;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        binding = FragmentLearnBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        if (savedInstanceState != null) {
            selectedCategoryId = savedInstanceState.getString(KEY_LEARN_CATEGORY, CATEGORY_ALL);
        }

        mainViewModel = new ViewModelProvider(requireActivity()).get(MainViewModel.class);
        CardoraApplication app = (CardoraApplication) requireActivity().getApplication();
        challengeRepository = app.getChallengeRepository();
        articleRepository = app.getArticleRepository();
        flashcardRepository = app.getFlashcardRepository();

        binding.articlesHeader.tvSectionTitle.setText(R.string.articles_section_title);
        binding.articlesHeader.tvSectionSubtitle.setText(R.string.articles_section_subtitle);
        binding.learnHeader.tvSectionTitle.setText(R.string.learn_title);
        binding.learnHeader.tvSectionSubtitle.setText(R.string.learn_subtitle);

        binding.rvDailyChallenges.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvCulturalArticles.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvDecks.setLayoutManager(new LinearLayoutManager(requireContext()));

        setupCategoryChips();
        refreshChallenges();
        refreshArticlesAndDecks();
    }

    private void setupCategoryChips() {
        binding.chipGroupLearnCategories.removeAllViews();
        categoryChipIds.clear();

        Chip allChip = createCategoryChip(getString(R.string.category_all), CATEGORY_ALL);
        binding.chipGroupLearnCategories.addView(allChip);

        for (Category category : flashcardRepository.getAllCategories()) {
            Chip chip = createCategoryChip(category.getRegion(), category.getId());
            binding.chipGroupLearnCategories.addView(chip);
        }

        Integer initialChipId = categoryChipIds.get(selectedCategoryId);
        if (initialChipId != null) {
            suppressChipCallback = true;
            binding.chipGroupLearnCategories.check(initialChipId);
            suppressChipCallback = false;
        }

        binding.chipGroupLearnCategories.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (suppressChipCallback || checkedIds.isEmpty()) {
                return;
            }
            View chipView = group.findViewById(checkedIds.get(0));
            if (chipView != null && chipView.getTag() instanceof String) {
                selectedCategoryId = (String) chipView.getTag();
                refreshArticlesAndDecks();
            }
        });
    }

    private Chip createCategoryChip(String label, String categoryId) {
        Chip chip = new Chip(requireContext());
        int id = View.generateViewId();
        chip.setId(id);
        chip.setText(label);
        chip.setTag(categoryId);
        chip.setCheckable(true);
        chip.setClickable(true);
        categoryChipIds.put(categoryId, id);
        return chip;
    }

    private void refreshArticlesAndDecks() {
        if (binding == null) {
            return;
        }
        List<CulturalArticle> articles =
                articleRepository.getArticlesByCategory(selectedCategoryId);
        binding.rvCulturalArticles.setAdapter(
                new CulturalArticleAdapter(articles, this::openArticleReader));

        List<CultureDeck> decks = new ArrayList<>();
        for (CultureDeck deck : flashcardRepository.getAllDecks()) {
            if (CATEGORY_ALL.equals(selectedCategoryId)
                    || selectedCategoryId.equals(deck.getId())) {
                decks.add(deck);
            }
        }
        binding.rvDecks.setAdapter(new CultureDeckAdapter(
                decks,
                deck -> mainViewModel.openDeckInFlashcards(deck.getId())
        ));
    }

    private void openArticleReader(CulturalArticle article) {
        DialogArticleReaderBinding readerBinding =
                DialogArticleReaderBinding.inflate(getLayoutInflater());
        readerBinding.chipReaderCountryTopic.setText(
                article.getCountry() + " • " + article.getTopic());
        readerBinding.tvReaderTitle.setText(article.getTitle());
        readerBinding.tvReaderReadTime.setText(
                getString(R.string.article_read_time_format, article.getReadTimeMinutes()));
        readerBinding.tvReaderContent.setText(article.getContent());
        readerBinding.tvReaderFact.setText(article.getInterestingFact());

        new MaterialAlertDialogBuilder(requireContext())
                .setView(readerBinding.getRoot())
                .setPositiveButton(R.string.action_close, null)
                .show();
    }

    private void refreshChallenges() {
        if (binding == null) {
            return;
        }
        List<DailyChallenge> challenges = challengeRepository.getOrCreateTodaysChallenges();
        int totalPoints = challengeRepository.getTotalRewardPoints();
        binding.tvChallengeTotalPoints.setText(
                getString(R.string.challenge_points_total_format, totalPoints));

        binding.rvDailyChallenges.setAdapter(new DailyChallengeAdapter(
                challenges,
                this::onChallengeSelected
        ));
    }

    private void onChallengeSelected(DailyChallenge challenge) {
        if (challenge.isCompleted()) {
            Snackbar.make(
                    binding.getRoot(),
                    R.string.challenge_already_completed,
                    Snackbar.LENGTH_SHORT
            ).show();
            return;
        }

        QuizQuestion question = challengeRepository.getQuestionForChallenge(challenge);
        if (question == null) {
            return;
        }

        String[] options = {
                question.getOptionA(),
                question.getOptionB(),
                question.getOptionC(),
                question.getOptionD()
        };
        final int[] selected = {0};

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(challenge.getDifficulty() + " • +" + challenge.getPointsReward() + " pts")
                .setSingleChoiceItems(options, 0, (dialog, which) -> selected[0] = which)
                .setPositiveButton(R.string.action_submit_answer, (dialog, which) -> {
                    ChallengeRepository.SubmissionResult result =
                            challengeRepository.submitChallengeAnswer(challenge.getId(), selected[0]);
                    if (result.isCorrect()) {
                        mainViewModel.refreshAchievements();
                        Snackbar.make(
                                binding.getRoot(),
                                getString(R.string.challenge_correct_reward, result.getPointsAwarded())
                                        + " " + result.getExplanation(),
                                Snackbar.LENGTH_LONG
                        ).show();
                        refreshChallenges();
                    } else {
                        Snackbar.make(
                                binding.getRoot(),
                                R.string.challenge_incorrect_retry,
                                Snackbar.LENGTH_SHORT
                        ).show();
                    }
                })
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        if (!hidden && binding != null) {
            refreshChallenges();
            refreshArticlesAndDecks();
        }
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(KEY_LEARN_CATEGORY, selectedCategoryId);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
