package com.cardora.flashcards.ui.main;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.cardora.flashcards.CardoraApplication;
import com.cardora.flashcards.R;
import com.cardora.flashcards.data.repository.FlashcardRepository;
import com.cardora.flashcards.databinding.ActivityMainBinding;
import com.cardora.flashcards.model.CulturalCard;
import com.google.android.material.snackbar.Snackbar;

/**
 * Launcher activity for Cardora Cultural Flashcards.
 */
public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        bindFeaturedContent();
    }

    private void bindFeaturedContent() {
        FlashcardRepository repository =
                ((CardoraApplication) getApplication()).getFlashcardRepository();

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

        binding.btnStartLearning.setOnClickListener(v ->
                Snackbar.make(
                        binding.getRoot(),
                        getString(R.string.deck_count_format, deckCount),
                        Snackbar.LENGTH_SHORT
                ).show()
        );

        binding.btnBrowseDecks.setOnClickListener(v ->
                Snackbar.make(
                        binding.getRoot(),
                        getString(R.string.action_browse_decks) + ": " + deckCount,
                        Snackbar.LENGTH_SHORT
                ).show()
        );
    }
}
