package com.cardora.flashcards.ui.search;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.cardora.flashcards.databinding.ItemGlobalSearchResultBinding;
import com.cardora.flashcards.model.GlobalSearchResult;

import java.util.List;

/**
 * RecyclerView adapter for displaying unified Global Search results across
 * flashcards, categories, cultural facts, and learning articles.
 */
public class GlobalSearchAdapter
        extends RecyclerView.Adapter<GlobalSearchAdapter.ResultViewHolder> {

    public interface OnSearchResultClickListener {
        void onResultClick(GlobalSearchResult result);
    }

    private final List<GlobalSearchResult> results;
    private final OnSearchResultClickListener listener;

    public GlobalSearchAdapter(
            List<GlobalSearchResult> results,
            OnSearchResultClickListener listener) {
        this.results = results;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ResultViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemGlobalSearchResultBinding binding = ItemGlobalSearchResultBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ResultViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ResultViewHolder holder, int position) {
        holder.bind(results.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return results.size();
    }

    static class ResultViewHolder extends RecyclerView.ViewHolder {

        private final ItemGlobalSearchResultBinding binding;

        ResultViewHolder(ItemGlobalSearchResultBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(GlobalSearchResult result, OnSearchResultClickListener listener) {
            binding.chipResultType.setText(result.getBadgeLabel());
            binding.tvResultTitle.setText(result.getTitle());
            binding.tvResultSubtitle.setText(result.getSubtitle());
            binding.getRoot().setOnClickListener(v -> listener.onResultClick(result));
        }
    }
}
