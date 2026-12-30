package com.cardora.flashcards.ui.search;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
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
import com.cardora.flashcards.data.repository.GlobalSearchRepository;
import com.cardora.flashcards.databinding.FragmentGlobalSearchBinding;
import com.cardora.flashcards.model.GlobalSearchResult;
import com.cardora.flashcards.ui.main.MainViewModel;

import java.util.List;

/**
 * Global Search screen querying flashcards, categories, cultural facts, and learning articles,
 * handling empty queries/results, and navigating directly to each result's destination screen.
 */
public class GlobalSearchFragment extends Fragment {

    private static final String KEY_GLOBAL_QUERY = "key_global_query";

    private FragmentGlobalSearchBinding binding;
    private MainViewModel mainViewModel;
    private GlobalSearchRepository searchRepository;
    private String currentQuery = "";

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        binding = FragmentGlobalSearchBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        if (savedInstanceState != null) {
            currentQuery = savedInstanceState.getString(KEY_GLOBAL_QUERY, "");
        }

        mainViewModel = new ViewModelProvider(requireActivity()).get(MainViewModel.class);
        searchRepository =
                ((CardoraApplication) requireActivity().getApplication()).getGlobalSearchRepository();

        binding.globalSearchHeader.tvSectionTitle.setText(R.string.global_search_title);
        binding.globalSearchHeader.tvSectionSubtitle.setText(R.string.global_search_subtitle);
        binding.rvGlobalSearchResults.setLayoutManager(new LinearLayoutManager(requireContext()));

        if (!currentQuery.isEmpty()) {
            binding.etGlobalSearch.setText(currentQuery);
        }

        binding.etGlobalSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentQuery = s != null ? s.toString() : "";
                executeSearch();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        binding.btnClearGlobalSearch.setOnClickListener(v -> {
            currentQuery = "";
            binding.etGlobalSearch.setText("");
            executeSearch();
        });

        executeSearch();
    }

    private void executeSearch() {
        if (binding == null) {
            return;
        }
        String trimmed = currentQuery.trim();
        if (trimmed.isEmpty()) {
            binding.tvGlobalSearchCount.setVisibility(View.GONE);
            binding.rvGlobalSearchResults.setVisibility(View.GONE);
            binding.layoutGlobalSearchEmpty.setVisibility(View.VISIBLE);
            binding.tvGlobalSearchEmptyMessage.setText(R.string.global_search_prompt);
            binding.btnClearGlobalSearch.setVisibility(View.GONE);
            return;
        }

        List<GlobalSearchResult> results = searchRepository.searchAll(trimmed);
        if (results.isEmpty()) {
            binding.tvGlobalSearchCount.setVisibility(View.GONE);
            binding.rvGlobalSearchResults.setVisibility(View.GONE);
            binding.layoutGlobalSearchEmpty.setVisibility(View.VISIBLE);
            binding.tvGlobalSearchEmptyMessage.setText(R.string.global_search_no_results);
            binding.btnClearGlobalSearch.setVisibility(View.VISIBLE);
            return;
        }

        binding.layoutGlobalSearchEmpty.setVisibility(View.GONE);
        binding.tvGlobalSearchCount.setVisibility(View.VISIBLE);
        binding.tvGlobalSearchCount.setText(
                getString(R.string.global_search_count_format, results.size()));
        binding.rvGlobalSearchResults.setVisibility(View.VISIBLE);
        binding.rvGlobalSearchResults.setAdapter(
                new GlobalSearchAdapter(results, this::navigateToResult));
    }

    private void navigateToResult(GlobalSearchResult result) {
        switch (result.getType()) {
            case CATEGORY:
            case FLASHCARD:
                mainViewModel.openDeckInFlashcards(result.getCategoryId());
                break;
            case CULTURAL_FACT:
                if (result.getItemId().startsWith("art-")) {
                    mainViewModel.navigateToTab(R.id.nav_learn);
                } else {
                    mainViewModel.openDeckInFlashcards(result.getCategoryId());
                }
                break;
            case ARTICLE:
                mainViewModel.navigateToTab(R.id.nav_learn);
                break;
        }
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(KEY_GLOBAL_QUERY, currentQuery);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
