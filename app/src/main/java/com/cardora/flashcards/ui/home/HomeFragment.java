package com.cardora.flashcards.ui.home;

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
import com.cardora.flashcards.databinding.FragmentHomeBinding;
import com.cardora.flashcards.model.CulturalCard;
import com.cardora.flashcards.ui.main.MainViewModel;

/**
 * Home destination showcasing a featured cultural flashcard and quick-start actions.
 */
public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;
    private MainViewModel mainViewModel;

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

        binding.homeHeader.tvSectionTitle.setText(R.string.welcome_title);
        binding.homeHeader.tvSectionSubtitle.setText(R.string.welcome_description);

        FlashcardRepository repository =
                ((CardoraApplication) requireActivity().getApplication()).getFlashcardRepository();

        CulturalCard featured = repository.getFeaturedCard();
        if (featured != null) {
            binding.chipCardRegion.setText(
                    featured.getRegion() + " • " + featured.getCategory());
            binding.tvCardTerm.setText(featured.getTerm());
            binding.tvCardPronunciation.setText(featured.getPronunciation());
            binding.tvCardMeaning.setText(featured.getMeaning());
            binding.tvCardCulturalNote.setText(featured.getCulturalNote());
        }

        int deckCount = repository.getAllDecks().size();
        binding.tvDeckCount.setText(getString(R.string.deck_count_format, deckCount));

        binding.btnStartLearning.setOnClickListener(
                v -> mainViewModel.navigateToTab(R.id.nav_flashcards));
        binding.btnBrowseDecks.setOnClickListener(
                v -> mainViewModel.navigateToTab(R.id.nav_learn));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
