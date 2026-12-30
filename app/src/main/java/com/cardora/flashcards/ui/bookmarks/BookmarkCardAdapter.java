package com.cardora.flashcards.ui.bookmarks;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.cardora.flashcards.databinding.ItemBookmarkedCardBinding;
import com.cardora.flashcards.model.CulturalCard;

import java.util.List;

/**
 * RecyclerView adapter for the Bookmarks & Status filter screen.
 */
public class BookmarkCardAdapter extends RecyclerView.Adapter<BookmarkCardAdapter.SavedViewHolder> {

    public interface OnBookmarkActionListener {
        void onCardClick(CulturalCard card);
        void onRemoveBookmark(CulturalCard card);
    }

    private final List<CulturalCard> cards;
    private final boolean showRemoveButton;
    private final OnBookmarkActionListener listener;

    public BookmarkCardAdapter(
            List<CulturalCard> cards,
            boolean showRemoveButton,
            OnBookmarkActionListener listener) {
        this.cards = cards;
        this.showRemoveButton = showRemoveButton;
        this.listener = listener;
    }

    @NonNull
    @Override
    public SavedViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemBookmarkedCardBinding binding = ItemBookmarkedCardBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new SavedViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull SavedViewHolder holder, int position) {
        holder.bind(cards.get(position), showRemoveButton, listener);
    }

    @Override
    public int getItemCount() {
        return cards.size();
    }

    static class SavedViewHolder extends RecyclerView.ViewHolder {

        private final ItemBookmarkedCardBinding binding;

        SavedViewHolder(ItemBookmarkedCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(
                CulturalCard card,
                boolean showRemoveButton,
                OnBookmarkActionListener listener) {
            Context ctx = binding.getRoot().getContext();
            binding.chipSavedCardRegion.setText(card.getRegion() + " • " + card.getCategory());
            binding.tvSavedCardTerm.setText(card.getTerm());
            binding.tvSavedCardMeaning.setText(card.getMeaning());

            if (!card.getImageResName().isEmpty()) {
                int resId = ctx.getResources().getIdentifier(
                        card.getImageResName(), "drawable", ctx.getPackageName());
                if (resId != 0) {
                    binding.ivSavedCardImage.setImageResource(resId);
                }
            }

            binding.btnRemoveBookmark.setVisibility(showRemoveButton ? View.VISIBLE : View.GONE);
            binding.btnRemoveBookmark.setOnClickListener(v -> listener.onRemoveBookmark(card));
            binding.getRoot().setOnClickListener(v -> listener.onCardClick(card));
        }
    }
}
