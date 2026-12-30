package com.cardora.flashcards.ui.home;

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
import com.cardora.flashcards.data.repository.FlashcardRepository;
import com.cardora.flashcards.databinding.FragmentHomeBinding;
import com.cardora.flashcards.model.CulturalCard;
import com.cardora.flashcards.model.CultureDeck;
import com.cardora.flashcards.ui.main.MainViewModel;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

/**
 * Home dashboard connecting daily cultural facts, learning statistics, category access,
 * featured cards, and navigation shortcuts to Cardora's SQLite repositories.
 */
public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;
    private MainViewModel mainViewModel;
    private FlashcardRepository flashcardRepository;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        mainViewModel = new ViewModelProvider(requireActivity()).get(MainViewModel.class);
        flashcardRepository =
                ((CardoraApplication) requireActivity().getApplication()).getFlashcardRepository();

        binding.homeHeader.tvSectionTitle.setText(R.string.welcome_title);
        binding.homeHeader.tvSectionSubtitle.setText(R.string.welcome_description);

        bindDailyCulturalFact();
        bindLearningStats();
        bindCategoriesAndFeaturedCards();
        bindNavigationShortcuts();
    }

    private void bindDailyCulturalFact() {
        List<CulturalCard> allCards = flashcardRepository.getAllFlashcards();
        if (allCards.isEmpty()) {
            binding.cardDailyFact.setVisibility(View.GONE);
            return;
        }
        binding.cardDailyFact.setVisibility(View.VISIBLE);
        int dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR);
        CulturalCard dailyCard = allCards.get(dayOfYear % allCards.size());

        binding.chipDailyFactRegion.setText(
                dailyCard.getRegion() + " • " + dailyCard.getCategory());
        binding.tvDailyFactTitle.setText(dailyCard.getTerm());
        binding.tvDailyFactBody.setText(dailyCard.getCulturalNote());

        binding.cardDailyFact.setOnClickListener(
                v -> mainViewModel.openDeckInFlashcards(dailyCard.getCategoryId()));
    }

    private void bindLearningStats() {
        binding.statHomeReviewed.tvStatLabel.setText(R.string.stat_cards_reviewed);
        binding.statHomeQuiz.tvStatLabel.setText(R.string.stat_quiz_score);
        binding.statHomeTotalCards.tvStatLabel.setText(R.string.stat_total_cards);

        int totalCards = flashcardRepository.getAllFlashcards().size();
        binding.statHomeTotalCards.tvStatValue.setText(String.valueOf(totalCards));

        mainViewModel.getCardsReviewedCount().observe(getViewLifecycleOwner(),
                count -> binding.statHomeReviewed.tvStatValue.setText(String.valueOf(count)));
        mainViewModel.getQuizCorrectCount().observe(getViewLifecycleOwner(),
                count -> binding.statHomeQuiz.tvStatValue.setText(String.valueOf(count)));
    }

    private void bindCategoriesAndFeaturedCards() {
        List<CultureDeck> decks = flashcardRepository.getAllDecks();

        binding.rvHomeCategories.setLayoutManager(
                new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        binding.rvHomeCategories.setAdapter(new HomeCategoryAdapter(
                decks,
                deck -> mainViewModel.openDeckInFlashcards(deck.getId())
        ));

        List<CulturalCard> featured = new ArrayList<>();
        for (CultureDeck deck : decks) {
            if (!deck.getCards().isEmpty()) {
                featured.add(deck.getCards().get(0));
            }
        }

        binding.rvFeaturedCards.setLayoutManager(
                new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        binding.rvFeaturedCards.setAdapter(new FeaturedCardAdapter(
                featured,
                card -> mainViewModel.openDeckInFlashcards(card.getCategoryId())
        ));
    }

    private void bindNavigationShortcuts() {
        binding.btnShortcutFlashcards.setOnClickListener(
                v -> mainViewModel.navigateToTab(R.id.nav_flashcards));
        binding.btnShortcutQuiz.setOnClickListener(
                v -> mainViewModel.navigateToTab(R.id.nav_quiz));
        binding.btnShortcutLearn.setOnClickListener(
                v -> mainViewModel.navigateToTab(R.id.nav_learn));
        binding.btnShortcutProfile.setOnClickListener(
                v -> mainViewModel.navigateToTab(R.id.nav_profile));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
