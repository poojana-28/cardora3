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
import com.cardora.flashcards.data.repository.FlashcardRepository;
import com.cardora.flashcards.databinding.FragmentLearnBinding;
import com.cardora.flashcards.ui.main.MainViewModel;

/**
 * Learn destination listing cultural decks for guided study.
 */
public class LearnFragment extends Fragment {

    private FragmentLearnBinding binding;
    private MainViewModel mainViewModel;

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
        mainViewModel = new ViewModelProvider(requireActivity()).get(MainViewModel.class);

        binding.learnHeader.tvSectionTitle.setText(R.string.learn_title);
        binding.learnHeader.tvSectionSubtitle.setText(R.string.learn_subtitle);

        FlashcardRepository repository =
                ((CardoraApplication) requireActivity().getApplication()).getFlashcardRepository();

        binding.rvDecks.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvDecks.setAdapter(new CultureDeckAdapter(
                repository.getAllDecks(),
                deck -> mainViewModel.openDeckInFlashcards(deck.getId())
        ));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
