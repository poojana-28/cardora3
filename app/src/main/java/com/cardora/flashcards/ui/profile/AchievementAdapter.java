package com.cardora.flashcards.ui.profile;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.cardora.flashcards.R;
import com.cardora.flashcards.databinding.ItemAchievementBinding;
import com.cardora.flashcards.model.Achievement;

import java.util.List;

/**
 * RecyclerView adapter displaying achievement badges, reward points, and progress bars.
 */
public class AchievementAdapter extends RecyclerView.Adapter<AchievementAdapter.BadgeViewHolder> {

    private final List<Achievement> achievements;

    public AchievementAdapter(List<Achievement> achievements) {
        this.achievements = achievements;
    }

    @NonNull
    @Override
    public BadgeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemAchievementBinding binding = ItemAchievementBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new BadgeViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull BadgeViewHolder holder, int position) {
        holder.bind(achievements.get(position));
    }

    @Override
    public int getItemCount() {
        return achievements.size();
    }

    static class BadgeViewHolder extends RecyclerView.ViewHolder {

        private final ItemAchievementBinding binding;

        BadgeViewHolder(ItemAchievementBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Achievement achievement) {
            Context ctx = binding.getRoot().getContext();
            binding.chipBadgeCategory.setText(achievement.getBadgeCategory());
            binding.tvAchievementTitle.setText(achievement.getTitle());
            binding.tvAchievementDescription.setText(achievement.getDescription());
            binding.progressAchievement.setMax(Math.max(1, achievement.getTargetCount()));
            binding.progressAchievement.setProgressCompat(
                    Math.min(achievement.getCurrentCount(), achievement.getTargetCount()), true);

            if (achievement.isUnlocked()) {
                binding.tvBadgeStatus.setText(ctx.getString(
                        R.string.achievement_unlocked_badge, achievement.getRewardPoints()));
                binding.tvBadgeStatus.setTextColor(
                        ContextCompat.getColor(ctx, R.color.cardora_success_onContainer));
            } else {
                binding.tvBadgeStatus.setText(ctx.getString(
                        R.string.achievement_locked_progress_format,
                        achievement.getCurrentCount(),
                        achievement.getTargetCount(),
                        achievement.getRewardPoints()));
                binding.tvBadgeStatus.setTextColor(
                        ContextCompat.getColor(ctx, R.color.md_theme_light_onTertiaryContainer));
            }
        }
    }
}
