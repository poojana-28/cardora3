package com.cardora.flashcards.ui.learn;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.cardora.flashcards.R;
import com.cardora.flashcards.databinding.ItemCulturalArticleBinding;
import com.cardora.flashcards.model.CulturalArticle;
import com.cardora.flashcards.util.CulturalAssetUtils;

import java.util.List;

/**
 * RecyclerView adapter displaying cultural articles, interesting facts, and read times.
 */
public class CulturalArticleAdapter
        extends RecyclerView.Adapter<CulturalArticleAdapter.ArticleViewHolder> {

    public interface OnArticleClickListener {
        void onArticleClick(CulturalArticle article);
    }

    private final List<CulturalArticle> articles;
    private final OnArticleClickListener listener;

    public CulturalArticleAdapter(
            List<CulturalArticle> articles,
            OnArticleClickListener listener) {
        this.articles = articles;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ArticleViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCulturalArticleBinding binding = ItemCulturalArticleBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ArticleViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ArticleViewHolder holder, int position) {
        holder.bind(articles.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return articles.size();
    }

    static class ArticleViewHolder extends RecyclerView.ViewHolder {

        private final ItemCulturalArticleBinding binding;

        ArticleViewHolder(ItemCulturalArticleBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(CulturalArticle article, OnArticleClickListener listener) {
            Context ctx = binding.getRoot().getContext();
            binding.chipArticleCountryTopic.setText(
                    article.getCountry() + " • " + article.getTopic());
            binding.chipArticleCountryTopic.setChipIconResource(
                    CulturalAssetUtils.resolveTopicIcon(article.getTopic()));
            binding.tvArticleReadTime.setText(
                    ctx.getString(R.string.article_read_time_format, article.getReadTimeMinutes()));
            binding.tvArticleTitle.setText(article.getTitle());
            binding.tvArticleSummary.setText(article.getSummary());
            binding.tvArticleFactPreview.setText(article.getInterestingFact());

            binding.ivArticleImage.setImageResource(
                    CulturalAssetUtils.resolveCulturalDrawable(ctx, article.getImageResName()));

            binding.getRoot().setOnClickListener(v -> listener.onArticleClick(article));
        }
    }
}
