package com.cardora.flashcards.ui.profile;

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
import com.cardora.flashcards.databinding.FragmentProfileBinding;
import com.cardora.flashcards.ui.main.MainViewModel;

/**
 * Profile destination showing learner progress and cultural study statistics.
 */
public class ProfileFragment extends Fragment {

    private FragmentProfileBinding binding;
    private MainViewModel mainViewModel;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        mainViewModel = new ViewModelProvider(requireActivity()).get(MainViewModel.class);

        binding.profileHeader.tvSectionTitle.setText(R.string.profile_title);
        binding.profileHeader.tvSectionSubtitle.setText(R.string.profile_subtitle);

        binding.statCardsReviewed.tvStatLabel.setText(R.string.stat_cards_reviewed);
        binding.statQuizCorrect.tvStatLabel.setText(R.string.stat_quiz_score);
        binding.statDecksAvailable.tvStatLabel.setText(R.string.stat_decks_available);
        binding.statDailyStreak.tvStatLabel.setText(R.string.stat_daily_streak);

        FlashcardRepository repository =
                ((CardoraApplication) requireActivity().getApplication()).getFlashcardRepository();
        binding.statDecksAvailable.tvStatValue.setText(
                String.valueOf(repository.getAllDecks().size()));

        mainViewModel.getCardsReviewedCount().observe(getViewLifecycleOwner(),
                count -> binding.statCardsReviewed.tvStatValue.setText(String.valueOf(count)));
        mainViewModel.getQuizCorrectCount().observe(getViewLifecycleOwner(),
                count -> binding.statQuizCorrect.tvStatValue.setText(String.valueOf(count)));
        mainViewModel.getStreakDays().observe(getViewLifecycleOwner(),
                days -> binding.statDailyStreak.tvStatValue.setText(String.valueOf(days)));

        binding.btnManageBookmarks.setOnClickListener(
                v -> mainViewModel.openBookmarksScreen());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
