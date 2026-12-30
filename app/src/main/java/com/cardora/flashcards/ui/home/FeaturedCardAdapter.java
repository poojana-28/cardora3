package com.cardora.flashcards.ui.home;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.cardora.flashcards.databinding.ItemFeaturedCardBinding;
import com.cardora.flashcards.model.CulturalCard;

import java.util.List;

/**
 * Horizontal RecyclerView adapter for featured cultural cards on the Home dashboard.
 */
public class FeaturedCardAdapter extends RecyclerView.Adapter<FeaturedCardAdapter.FeaturedViewHolder> {

    public interface OnFeaturedCardClickListener {
        void onFeaturedCardClick(CulturalCard card);
    }

    private final List<CulturalCard> cards;
    private final OnFeaturedCardClickListener listener;

    public FeaturedCardAdapter(List<CulturalCard> cards, OnFeaturedCardClickListener listener) {
        this.cards = cards;
        this.listener = listener;
    }

    @NonNull
    @Override
    public FeaturedViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemFeaturedCardBinding binding = ItemFeaturedCardBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new FeaturedViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull FeaturedViewHolder holder, int position) {
        holder.bind(cards.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return cards.size();
    }

    static class FeaturedViewHolder extends RecyclerView.ViewHolder {

        private final ItemFeaturedCardBinding binding;

        FeaturedViewHolder(ItemFeaturedCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(CulturalCard card, OnFeaturedCardClickListener listener) {
            Context ctx = binding.getRoot().getContext();
            binding.chipFeaturedCardRegion.setText(card.getRegion() + " • " + card.getCategory());
            binding.tvFeaturedCardTerm.setText(card.getTerm());
            binding.tvFeaturedCardMeaning.setText(card.getMeaning());

            if (!card.getImageResName().isEmpty()) {
                int resId = ctx.getResources().getIdentifier(
                        card.getImageResName(), "drawable", ctx.getPackageName());
                if (resId != 0) {
                    binding.ivFeaturedCardImage.setImageResource(resId);
                }
            }

            binding.getRoot().setOnClickListener(v -> listener.onFeaturedCardClick(card));
        }
    }
}
