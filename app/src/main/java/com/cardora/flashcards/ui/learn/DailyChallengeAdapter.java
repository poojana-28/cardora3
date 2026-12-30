package com.cardora.flashcards.ui.learn;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.cardora.flashcards.R;
import com.cardora.flashcards.databinding.ItemDailyChallengeBinding;
import com.cardora.flashcards.model.DailyChallenge;

import java.util.List;

/**
 * RecyclerView adapter for Daily Cultural Challenges (Easy, Medium, Hard).
 */
public class DailyChallengeAdapter
        extends RecyclerView.Adapter<DailyChallengeAdapter.ChallengeViewHolder> {

    public interface OnChallengeClickListener {
        void onChallengeClick(DailyChallenge challenge);
    }

    private final List<DailyChallenge> challenges;
    private final OnChallengeClickListener listener;

    public DailyChallengeAdapter(
            List<DailyChallenge> challenges,
            OnChallengeClickListener listener) {
        this.challenges = challenges;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ChallengeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemDailyChallengeBinding binding = ItemDailyChallengeBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ChallengeViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ChallengeViewHolder holder, int position) {
        holder.bind(challenges.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return challenges.size();
    }

    static class ChallengeViewHolder extends RecyclerView.ViewHolder {

        private final ItemDailyChallengeBinding binding;

        ChallengeViewHolder(ItemDailyChallengeBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(DailyChallenge challenge, OnChallengeClickListener listener) {
            Context ctx = binding.getRoot().getContext();
            binding.tvChallengeDifficulty.setText(challenge.getDifficulty());
            binding.tvChallengeSubtitle.setText(
                    ctx.getString(R.string.challenge_tap_to_play, challenge.getDifficulty()));

            if (challenge.isCompleted()) {
                binding.tvChallengeStatus.setText(ctx.getString(
                        R.string.challenge_completed_format, challenge.getPointsReward()));
            } else {
                binding.tvChallengeStatus.setText(ctx.getString(
                        R.string.challenge_reward_format, challenge.getPointsReward()));
            }

            binding.getRoot().setOnClickListener(v -> listener.onChallengeClick(challenge));
        }
    }
}
