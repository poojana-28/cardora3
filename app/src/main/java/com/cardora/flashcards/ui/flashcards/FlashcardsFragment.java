package com.cardora.flashcards.ui.flashcards;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.cardora.flashcards.CardoraApplication;
import com.cardora.flashcards.R;
import com.cardora.flashcards.data.repository.FlashcardRepository;
import com.cardora.flashcards.databinding.FragmentFlashcardsBinding;
import com.cardora.flashcards.model.CulturalCard;
import com.cardora.flashcards.model.CultureDeck;
import com.cardora.flashcards.ui.main.MainViewModel;

import java.util.ArrayList;
import java.util.List;

/**
 * Interactive cultural flashcards viewer with flip toggle and state preservation.
 */
public class FlashcardsFragment extends Fragment {

    private static final String KEY_CARD_INDEX = "key_card_index";
    private static final String KEY_IS_FLIPPED = "key_is_flipped";

    private FragmentFlashcardsBinding binding;
    private MainViewModel mainViewModel;
    private final List<CulturalCard> cards = new ArrayList<>();
    private int currentIndex = 0;
    private boolean isFlipped = false;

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
            currentIndex = savedInstanceState.getInt(KEY_CARD_INDEX, 0);
            isFlipped = savedInstanceState.getBoolean(KEY_IS_FLIPPED, false);
        }

        mainViewModel = new ViewModelProvider(requireActivity()).get(MainViewModel.class);
        binding.flashcardsHeader.tvSectionTitle.setText(R.string.flashcards_title);
        binding.flashcardsHeader.tvSectionSubtitle.setText(R.string.flashcards_subtitle);

        loadCards(null);

        mainViewModel.getSelectedDeckId().observe(getViewLifecycleOwner(), deckId -> {
            if (deckId != null) {
                loadCards(deckId);
                currentIndex = 0;
                isFlipped = false;
                renderCard();
            }
        });

        View.OnClickListener flipListener = v -> {
            isFlipped = !isFlipped;
            if (isFlipped && !cards.isEmpty()) {
                mainViewModel.recordCardReviewed(cards.get(currentIndex).getId());
            }
            renderCard();
        };
        binding.cardFlashcard.setOnClickListener(flipListener);
        binding.btnFlipCard.setOnClickListener(flipListener);

        binding.btnPrevCard.setOnClickListener(v -> {
            if (!cards.isEmpty()) {
                currentIndex = (currentIndex - 1 + cards.size()) % cards.size();
                isFlipped = false;
                renderCard();
            }
        });

        binding.btnNextCard.setOnClickListener(v -> {
            if (!cards.isEmpty()) {
                currentIndex = (currentIndex + 1) % cards.size();
                isFlipped = false;
                renderCard();
            }
        });

        renderCard();
    }

    private void loadCards(@Nullable String deckId) {
        cards.clear();
        FlashcardRepository repository =
                ((CardoraApplication) requireActivity().getApplication()).getFlashcardRepository();
        for (CultureDeck deck : repository.getAllDecks()) {
            if (deckId == null || deckId.equals(deck.getId())) {
                cards.addAll(deck.getCards());
            }
        }
        if (cards.isEmpty()) {
            for (CultureDeck deck : repository.getAllDecks()) {
                cards.addAll(deck.getCards());
            }
        }
        if (currentIndex >= cards.size()) {
            currentIndex = 0;
        }
    }

    private void renderCard() {
        if (binding == null || cards.isEmpty()) {
            return;
        }
        CulturalCard card = cards.get(currentIndex);
        binding.tvCardCounter.setText(
                getString(R.string.flashcard_counter_format, currentIndex + 1, cards.size()));
        binding.chipFlashcardRegion.setText(card.getRegion() + " • " + card.getCategory());

        if (!card.getImageResName().isEmpty()) {
            int resId = requireContext().getResources().getIdentifier(
                    card.getImageResName(), "drawable", requireContext().getPackageName());
            if (resId != 0) {
                binding.ivFlashcardImage.setImageResource(resId);
            }
        }

        if (isFlipped) {
            binding.tvFlashcardMain.setText(card.getMeaning());
            binding.tvFlashcardSub.setText(card.getCulturalNote());
            binding.tvFlipHint.setText(R.string.tap_to_front);
        } else {
            binding.tvFlashcardMain.setText(card.getTerm());
            binding.tvFlashcardSub.setText(card.getPronunciation());
            binding.tvFlipHint.setText(R.string.tap_to_reveal);
        }
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_CARD_INDEX, currentIndex);
        outState.putBoolean(KEY_IS_FLIPPED, isFlipped);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
