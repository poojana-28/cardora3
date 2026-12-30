package com.cardora.flashcards.ui.home;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.cardora.flashcards.R;
import com.cardora.flashcards.databinding.ItemHomeCategoryBinding;
import com.cardora.flashcards.model.CultureDeck;

import java.util.List;

/**
 * Horizontal RecyclerView adapter for quick category access on the Home dashboard.
 */
public class HomeCategoryAdapter extends RecyclerView.Adapter<HomeCategoryAdapter.CategoryViewHolder> {

    public interface OnCategoryClickListener {
        void onCategoryClick(CultureDeck deck);
    }

    private final List<CultureDeck> decks;
    private final OnCategoryClickListener listener;

    public HomeCategoryAdapter(List<CultureDeck> decks, OnCategoryClickListener listener) {
        this.decks = decks;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemHomeCategoryBinding binding = ItemHomeCategoryBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new CategoryViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {
        holder.bind(decks.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return decks.size();
    }

    static class CategoryViewHolder extends RecyclerView.ViewHolder {

        private final ItemHomeCategoryBinding binding;

        CategoryViewHolder(ItemHomeCategoryBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(CultureDeck deck, OnCategoryClickListener listener) {
            Context ctx = binding.getRoot().getContext();
            binding.tvCategoryTitle.setText(deck.getRegion());
            binding.tvCategoryCount.setText(
                    ctx.getString(R.string.deck_cards_count_format, deck.getCards().size()));

            if (!deck.getCards().isEmpty()) {
                String imgName = deck.getCards().get(0).getImageResName();
                int resId = ctx.getResources().getIdentifier(
                        imgName, "drawable", ctx.getPackageName());
                if (resId != 0) {
                    binding.ivCategoryImage.setImageResource(resId);
                }
            }

            binding.getRoot().setOnClickListener(v -> listener.onCategoryClick(deck));
        }
    }
}
