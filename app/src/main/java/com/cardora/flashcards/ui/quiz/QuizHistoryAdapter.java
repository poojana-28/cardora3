package com.cardora.flashcards.ui.quiz;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.cardora.flashcards.R;
import com.cardora.flashcards.databinding.ItemQuizHistoryBinding;
import com.cardora.flashcards.model.QuizScore;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * RecyclerView adapter displaying past completed quiz sessions stored in SQLite.
 */
public class QuizHistoryAdapter extends RecyclerView.Adapter<QuizHistoryAdapter.HistoryViewHolder> {

    private final List<QuizScore> scores;

    public QuizHistoryAdapter(List<QuizScore> scores) {
        this.scores = scores;
    }

    @NonNull
    @Override
    public HistoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemQuizHistoryBinding binding = ItemQuizHistoryBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new HistoryViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull HistoryViewHolder holder, int position) {
        holder.bind(scores.get(position));
    }

    @Override
    public int getItemCount() {
        return scores.size();
    }

    static class HistoryViewHolder extends RecyclerView.ViewHolder {

        private final ItemQuizHistoryBinding binding;
        private final SimpleDateFormat dateFormat =
                new SimpleDateFormat("MMM d, HH:mm", Locale.getDefault());

        HistoryViewHolder(ItemQuizHistoryBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(QuizScore score) {
            int accuracy = score.getTotalCount() > 0
                    ? Math.round((score.getCorrectCount() * 100f) / score.getTotalCount())
                    : 0;
            String scopeLabel = "ALL".equals(score.getCategoryId())
                    ? binding.getRoot().getContext().getString(R.string.category_all)
                    : score.getCategoryId();

            binding.tvHistoryScope.setText(scopeLabel);
            binding.tvHistoryDate.setText(dateFormat.format(new Date(score.getRecordedAt())));
            binding.tvHistoryScore.setText(binding.getRoot().getContext().getString(
                    R.string.quiz_history_item_format,
                    score.getCorrectCount(),
                    score.getTotalCount(),
                    accuracy));
        }
    }
}
