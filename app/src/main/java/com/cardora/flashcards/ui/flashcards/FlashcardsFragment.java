package com.cardora.flashcards.ui.flashcards;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.cardora.flashcards.CardoraApplication;
import com.cardora.flashcards.R;
import com.cardora.flashcards.data.repository.FlashcardRepository;
import com.cardora.flashcards.databinding.FragmentFlashcardsBinding;
import com.cardora.flashcards.model.Category;
import com.cardora.flashcards.model.CulturalCard;
import com.cardora.flashcards.ui.main.MainViewModel;
import com.google.android.material.chip.Chip;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Interactive cultural flashcards screen with SQLite category filtering,
 * question/answer/explanation flip animation, bookmarking, and previous/next navigation.
 */
public class FlashcardsFragment extends Fragment {

    private static final String KEY_CATEGORY_ID = "key_category_id";
    private static final String KEY_SEARCH_QUERY = "key_search_query";
    private static final String KEY_CARD_INDEX = "key_card_index";
    private static final String KEY_IS_FLIPPED = "key_is_flipped";
    private static final String CATEGORY_ALL = "ALL";
    private static final long FLIP_HALF_DURATION_MS = 130L;
    private static final long SLIDE_DURATION_MS = 140L;

    private FragmentFlashcardsBinding binding;
    private MainViewModel mainViewModel;
    private FlashcardRepository flashcardRepository;

    private final List<CulturalCard> cards = new ArrayList<>();
    private final Map<String, Integer> categoryChipIds = new HashMap<>();

    private String selectedCategoryId = CATEGORY_ALL;
    private String searchQuery = "";
    private int currentIndex = 0;
    private boolean isFlipped = false;
    private boolean suppressChipCallback = false;
    private boolean suppressSearchCallback = false;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        binding = FragmentFlashcardsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        if (savedInstanceState != null) {
            selectedCategoryId = savedInstanceState.getString(KEY_CATEGORY_ID, CATEGORY_ALL);
            searchQuery = savedInstanceState.getString(KEY_SEARCH_QUERY, "");
            currentIndex = savedInstanceState.getInt(KEY_CARD_INDEX, 0);
            isFlipped = savedInstanceState.getBoolean(KEY_IS_FLIPPED, false);
        }

        mainViewModel = new ViewModelProvider(requireActivity()).get(MainViewModel.class);
        flashcardRepository =
                ((CardoraApplication) requireActivity().getApplication()).getFlashcardRepository();

        binding.flashcardsHeader.tvSectionTitle.setText(R.string.flashcards_title);
        binding.flashcardsHeader.tvSectionSubtitle.setText(R.string.flashcards_subtitle);

        float density = getResources().getDisplayMetrics().density;
        binding.cardFlashcard.setCameraDistance(8000f * density);

        setupCategoryChips();
        setupSearchInput();
        loadCards(selectedCategoryId);
        renderCard();

        binding.btnClearFilters.setOnClickListener(v -> clearFilters());

        mainViewModel.getSelectedDeckId().observe(getViewLifecycleOwner(), deckId -> {
            if (deckId != null && !deckId.equals(selectedCategoryId)) {
                selectCategory(deckId);
            }
        });

        View.OnClickListener flipListener = v -> flipCurrentCard();
        binding.cardFlashcard.setOnClickListener(flipListener);
        binding.btnFlipCard.setOnClickListener(flipListener);

        binding.btnPrevCard.setOnClickListener(v -> navigateCard(-1));
        binding.btnNextCard.setOnClickListener(v -> navigateCard(1));

        binding.btnBookmarkCard.setOnClickListener(v -> {
            if (!cards.isEmpty()) {
                CulturalCard card = cards.get(currentIndex);
                boolean bookmarked = flashcardRepository.toggleBookmark(card.getId());
                if (bookmarked) {
                    ((CardoraApplication) requireActivity().getApplication())
                            .getProgressRepository()
                            .incrementAchievementProgress("ach-collector", 1);
                }
                updateBookmarkIcon(card.getId());
            }
        });
    }

    private void setupCategoryChips() {
        binding.chipGroupCategories.removeAllViews();
        categoryChipIds.clear();

        Chip allChip = createCategoryChip(getString(R.string.category_all), CATEGORY_ALL);
        binding.chipGroupCategories.addView(allChip);

        for (Category category : flashcardRepository.getAllCategories()) {
            Chip chip = createCategoryChip(category.getRegion(), category.getId());
            binding.chipGroupCategories.addView(chip);
        }

        Integer initialChipId = categoryChipIds.get(selectedCategoryId);
        if (initialChipId != null) {
            suppressChipCallback = true;
            binding.chipGroupCategories.check(initialChipId);
            suppressChipCallback = false;
        }

        binding.chipGroupCategories.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (suppressChipCallback || checkedIds.isEmpty()) {
                return;
            }
            int checkedId = checkedIds.get(0);
            View chipView = group.findViewById(checkedId);
            if (chipView != null && chipView.getTag() instanceof String) {
                String catId = (String) chipView.getTag();
                if (!catId.equals(selectedCategoryId)) {
                    selectedCategoryId = catId;
                    currentIndex = 0;
                    isFlipped = false;
                    loadCards(selectedCategoryId);
                    renderCard();
                }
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

    private void selectCategory(String categoryId) {
        selectedCategoryId = categoryId;
        currentIndex = 0;
        isFlipped = false;
        Integer chipId = categoryChipIds.get(categoryId);
        if (chipId != null && binding != null) {
            suppressChipCallback = true;
            binding.chipGroupCategories.check(chipId);
            suppressChipCallback = false;
        }
        loadCards(selectedCategoryId);
        renderCard();
    }

    private void loadCards(String categoryId) {
        cards.clear();
        cards.addAll(flashcardRepository.searchFlashcards(searchQuery, categoryId));
        if (currentIndex >= cards.size()) {
            currentIndex = 0;
        }
    }

    private void setupSearchInput() {
        if (!searchQuery.isEmpty()) {
            suppressSearchCallback = true;
            binding.etFlashcardSearch.setText(searchQuery);
            suppressSearchCallback = false;
        }
        binding.etFlashcardSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (suppressSearchCallback) {
                    return;
                }
                searchQuery = s != null ? s.toString().trim() : "";
                currentIndex = 0;
                isFlipped = false;
                loadCards(selectedCategoryId);
                renderCard();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void clearFilters() {
        searchQuery = "";
        selectedCategoryId = CATEGORY_ALL;
        currentIndex = 0;
        isFlipped = false;

        suppressSearchCallback = true;
        binding.etFlashcardSearch.setText("");
        suppressSearchCallback = false;

        Integer allChipId = categoryChipIds.get(CATEGORY_ALL);
        if (allChipId != null) {
            suppressChipCallback = true;
            binding.chipGroupCategories.check(allChipId);
            suppressChipCallback = false;
        }
        loadCards(selectedCategoryId);
        renderCard();
    }

    private void flipCurrentCard() {
        if (binding == null || cards.isEmpty()) {
            return;
        }
        isFlipped = !isFlipped;
        if (isFlipped) {
            mainViewModel.recordCardReviewed(cards.get(currentIndex).getId());
        }
        binding.cardFlashcard.animate()
                .rotationY(90f)
                .setDuration(FLIP_HALF_DURATION_MS)
                .setInterpolator(new AccelerateDecelerateInterpolator())
                .withEndAction(() -> {
                    if (binding == null) {
                        return;
                    }
                    renderCard();
                    binding.cardFlashcard.setRotationY(-90f);
                    binding.cardFlashcard.animate()
                            .rotationY(0f)
                            .setDuration(FLIP_HALF_DURATION_MS)
                            .setInterpolator(new AccelerateDecelerateInterpolator())
                            .start();
                })
                .start();
    }

    private void navigateCard(int delta) {
        if (binding == null || cards.isEmpty()) {
            return;
        }
        currentIndex = (currentIndex + delta + cards.size()) % cards.size();
        isFlipped = false;
        float offset = delta > 0 ? 32f : -32f;
        binding.cardFlashcard.animate()
                .alpha(0.3f)
                .translationX(-offset)
                .setDuration(SLIDE_DURATION_MS / 2)
                .withEndAction(() -> {
                    if (binding == null) {
                        return;
                    }
                    renderCard();
                    binding.cardFlashcard.setTranslationX(offset);
                    binding.cardFlashcard.animate()
                            .alpha(1f)
                            .translationX(0f)
                            .setDuration(SLIDE_DURATION_MS)
                            .start();
                })
                .start();
    }

    private void renderCard() {
        if (binding == null) {
            return;
        }
        if (cards.isEmpty()) {
            binding.cardFlashcard.setVisibility(View.GONE);
            binding.layoutEmptyFlashcards.setVisibility(View.VISIBLE);
            binding.layoutCardActions.setVisibility(View.GONE);
            binding.tvCardCounter.setText(R.string.flashcard_counter_empty);
            binding.progressFlashcards.setMax(1);
            binding.progressFlashcards.setProgressCompat(0, true);
            return;
        }

        binding.cardFlashcard.setVisibility(View.VISIBLE);
        binding.layoutEmptyFlashcards.setVisibility(View.GONE);
        binding.layoutCardActions.setVisibility(View.VISIBLE);

        CulturalCard card = cards.get(currentIndex);
        binding.tvCardCounter.setText(
                getString(R.string.flashcard_counter_format, currentIndex + 1, cards.size()));
        binding.progressFlashcards.setMax(cards.size());
        binding.progressFlashcards.setProgressCompat(currentIndex + 1, true);

        binding.chipFlashcardRegion.setText(card.getRegion() + " • " + card.getCategory());
        updateBookmarkIcon(card.getId());

        if (!card.getImageResName().isEmpty()) {
            int resId = requireContext().getResources().getIdentifier(
                    card.getImageResName(), "drawable", requireContext().getPackageName());
            if (resId != 0) {
                binding.ivFlashcardImage.setImageResource(resId);
            }
        }

        if (isFlipped) {
            binding.tvCardSideBadge.setText(R.string.label_answer_side);
            binding.tvFlashcardMain.setText(card.getMeaning());
            binding.tvFlashcardSub.setText(card.getTerm() + " (" + card.getPronunciation() + ")");
            binding.layoutExplanationBox.setVisibility(View.VISIBLE);
            binding.tvFlashcardExplanation.setText(card.getCulturalNote());
            binding.tvFlipHint.setText(R.string.tap_to_front);
        } else {
            binding.tvCardSideBadge.setText(R.string.label_question_side);
            binding.tvFlashcardMain.setText(card.getTerm());
            binding.tvFlashcardSub.setText(card.getPronunciation());
            binding.layoutExplanationBox.setVisibility(View.GONE);
            binding.tvFlipHint.setText(R.string.tap_to_reveal);
        }
    }

    private void updateBookmarkIcon(String cardId) {
        if (binding == null) {
            return;
        }
        boolean bookmarked = flashcardRepository.isBookmarked(cardId);
        binding.btnBookmarkCard.setImageResource(
                bookmarked ? R.drawable.ic_bookmark_filled : R.drawable.ic_bookmark_outline);
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(KEY_CATEGORY_ID, selectedCategoryId);
        outState.putString(KEY_SEARCH_QUERY, searchQuery);
        outState.putInt(KEY_CARD_INDEX, currentIndex);
        outState.putBoolean(KEY_IS_FLIPPED, isFlipped);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
