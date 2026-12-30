package com.cardora.flashcards.ui.bookmarks;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.cardora.flashcards.CardoraApplication;
import com.cardora.flashcards.R;
import com.cardora.flashcards.data.repository.FlashcardRepository;
import com.cardora.flashcards.databinding.FragmentBookmarksBinding;
import com.cardora.flashcards.model.CulturalCard;
import com.cardora.flashcards.ui.main.MainViewModel;

import java.util.List;

/**
 * Dedicated screen for viewing bookmarked flashcards, removing bookmarks,
 * and filtering flashcards by SQLite study status (Bookmarked, Mastered, In Progress).
 */
public class BookmarksFragment extends Fragment {

    private static final String KEY_STATUS_FILTER = "key_status_filter";
    private static final int FILTER_BOOKMARKED = 0;
    private static final int FILTER_MASTERED = 1;
    private static final int FILTER_IN_PROGRESS = 2;

    private FragmentBookmarksBinding binding;
    private MainViewModel mainViewModel;
    private FlashcardRepository flashcardRepository;
    private int currentFilter = FILTER_BOOKMARKED;
    private boolean suppressFilterCallback = false;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        binding = FragmentBookmarksBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        if (savedInstanceState != null) {
            currentFilter = savedInstanceState.getInt(KEY_STATUS_FILTER, FILTER_BOOKMARKED);
        }

        mainViewModel = new ViewModelProvider(requireActivity()).get(MainViewModel.class);
        flashcardRepository =
                ((CardoraApplication) requireActivity().getApplication()).getFlashcardRepository();

        binding.bookmarksHeader.tvSectionTitle.setText(R.string.bookmarks_title);
        binding.bookmarksHeader.tvSectionSubtitle.setText(R.string.bookmarks_subtitle);

        binding.rvBookmarkedCards.setLayoutManager(new LinearLayoutManager(requireContext()));

        binding.chipGroupStatusFilter.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (suppressFilterCallback || checkedIds.isEmpty()) {
                return;
            }
            int id = checkedIds.get(0);
            if (id == R.id.chipStatusMastered) {
                currentFilter = FILTER_MASTERED;
            } else if (id == R.id.chipStatusInProgress) {
                currentFilter = FILTER_IN_PROGRESS;
            } else {
                currentFilter = FILTER_BOOKMARKED;
            }
            refreshList();
        });

        suppressFilterCallback = true;
        if (currentFilter == FILTER_MASTERED) {
            binding.chipGroupStatusFilter.check(R.id.chipStatusMastered);
        } else if (currentFilter == FILTER_IN_PROGRESS) {
            binding.chipGroupStatusFilter.check(R.id.chipStatusInProgress);
        } else {
            binding.chipGroupStatusFilter.check(R.id.chipStatusBookmarked);
        }
        suppressFilterCallback = false;

        refreshList();
    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        if (!hidden && binding != null) {
            refreshList();
        }
    }

    private void refreshList() {
        if (binding == null) {
            return;
        }
        final List<CulturalCard> items;
        if (currentFilter == FILTER_MASTERED) {
            items = flashcardRepository.getFlashcardsByMasteryStatus(true);
        } else if (currentFilter == FILTER_IN_PROGRESS) {
            items = flashcardRepository.getFlashcardsByMasteryStatus(false);
        } else {
            items = flashcardRepository.getBookmarkedFlashcards();
        }

        binding.tvBookmarksEmpty.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
        binding.rvBookmarkedCards.setAdapter(new BookmarkCardAdapter(
                items,
                currentFilter == FILTER_BOOKMARKED,
                new BookmarkCardAdapter.OnBookmarkActionListener() {
                    @Override
                    public void onCardClick(CulturalCard card) {
                        mainViewModel.openDeckInFlashcards(card.getCategoryId());
                    }

                    @Override
                    public void onRemoveBookmark(CulturalCard card) {
                        flashcardRepository.removeBookmark(card.getId());
                        refreshList();
                    }
                }
        ));
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_STATUS_FILTER, currentFilter);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
