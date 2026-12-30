package com.cardora.flashcards.ui.learn;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.cardora.flashcards.R;
import com.cardora.flashcards.databinding.ItemCultureDeckBinding;
import com.cardora.flashcards.model.CultureDeck;
import com.cardora.flashcards.util.CulturalAssetUtils;

import java.util.List;

/**
 * Reusable RecyclerView adapter for displaying cultural flashcard decks.
 */
public class CultureDeckAdapter extends RecyclerView.Adapter<CultureDeckAdapter.DeckViewHolder> {

    public interface OnDeckClickListener {
        void onDeckClick(CultureDeck deck);
    }

    private final List<CultureDeck> decks;
    private final OnDeckClickListener listener;

    public CultureDeckAdapter(List<CultureDeck> decks, OnDeckClickListener listener) {
        this.decks = decks;
        this.listener = listener;
    }

    @NonNull
    @Override
    public DeckViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCultureDeckBinding binding = ItemCultureDeckBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new DeckViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull DeckViewHolder holder, int position) {
        holder.bind(decks.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return decks.size();
    }

    static class DeckViewHolder extends RecyclerView.ViewHolder {

        private final ItemCultureDeckBinding binding;

        DeckViewHolder(ItemCultureDeckBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(CultureDeck deck, OnDeckClickListener listener) {
            if (!deck.getCards().isEmpty()) {
                binding.ivDeckIcon.setImageResource(
                        CulturalAssetUtils.resolveCulturalDrawable(
                                binding.getRoot().getContext(),
                                deck.getCards().get(0).getImageResName()));
            }
            binding.chipDeckRegion.setText(deck.getRegion());
            binding.tvDeckTitle.setText(deck.getTitle());
            binding.tvDeckDescription.setText(deck.getDescription());
            binding.tvDeckCardCount.setText(binding.getRoot().getContext().getString(
                    R.string.deck_cards_count_format, deck.getCards().size()));
            binding.getRoot().setOnClickListener(v -> listener.onDeckClick(deck));
        }
    }
}
