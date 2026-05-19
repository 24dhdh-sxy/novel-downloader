package com.novel.downloader.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.novel.downloader.R;
import com.novel.downloader.activity.BookDetailActivity;
import com.novel.downloader.adapter.BookAdapter;
import com.novel.downloader.api.ApiClient;
import com.novel.downloader.model.Book;
import java.util.ArrayList;
import java.util.List;

public class HomeFragment extends Fragment {
    private EditText searchInput;
    private ImageButton searchBtn;
    private ChipGroup chipGroup;
    private RecyclerView recyclerView;
    private BookAdapter bookAdapter;
    private ProgressBar progressBar;
    private SwipeRefreshLayout swipeRefresh;
    
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);
        initViews(view);
        setupRecyclerView();
        setupListeners();
        loadHotBooks();
        return view;
    }
    
    private void initViews(View view) {
        searchInput = view.findViewById(R.id.search_input);
        searchBtn = view.findViewById(R.id.search_btn);
        chipGroup = view.findViewById(R.id.chip_group);
        recyclerView = view.findViewById(R.id.recycler_view);
        progressBar = view.findViewById(R.id.progress_bar);
        swipeRefresh = view.findViewById(R.id.swipe_refresh);
    }
    
    private void setupRecyclerView() {
        bookAdapter = new BookAdapter(new ArrayList<>(), book -> {
            Intent intent = new Intent(getContext(), BookDetailActivity.class);
            intent.putExtra("book_id", book.getBookId());
            intent.putExtra("book_name", book.getBookName());
            startActivity(intent);
        });
        
        recyclerView.setLayoutManager(new GridLayoutManager(getContext(), 2));
        recyclerView.setAdapter(bookAdapter);
    }
    
    private void setupListeners() {
        // 搜索按钮
        searchBtn.setOnClickListener(v -> performSearch());
        
        // 回车搜索
        searchInput.setOnEditorActionListener((v, actionId, event) -> {
            performSearch();
            return true;
        });
        
        // 快捷标签
        chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (!checkedIds.isEmpty()) {
                Chip chip = group.findViewById(checkedIds.get(0));
                if (chip != null) {
                    searchInput.setText(chip.getText());
                    performSearch();
                }
            }
        });
        
        // 下拉刷新
        swipeRefresh.setOnRefreshListener(this::loadHotBooks);
    }
    
    private void performSearch() {
        String keyword = searchInput.getText().toString().trim();
        if (keyword.isEmpty()) {
            Toast.makeText(getContext(), "请输入搜索关键词", Toast.LENGTH_SHORT).show();
            return;
        }
        
        showLoading(true);
        ApiClient.searchBooks(keyword, new ApiClient.Callback<List<Book>>() {
            @Override
            public void onSuccess(List<Book> books) {
                getActivity().runOnUiThread(() -> {
                    showLoading(false);
                    bookAdapter.updateData(books);
                });
            }
            
            @Override
            public void onError(String error) {
                getActivity().runOnUiThread(() -> {
                    showLoading(false);
                    Toast.makeText(getContext(), "搜索失败: " + error, Toast.LENGTH_SHORT).show();
                });
            }
        });
    }
    
    private void loadHotBooks() {
        showLoading(true);
        ApiClient.getHotBooks(new ApiClient.Callback<List<Book>>() {
            @Override
            public void onSuccess(List<Book> books) {
                getActivity().runOnUiThread(() -> {
                    showLoading(false);
                    swipeRefresh.setRefreshing(false);
                    bookAdapter.updateData(books);
                });
            }
            
            @Override
            public void onError(String error) {
                getActivity().runOnUiThread(() -> {
                    showLoading(false);
                    swipeRefresh.setRefreshing(false);
                    Toast.makeText(getContext(), "加载失败: " + error, Toast.LENGTH_SHORT).show();
                });
            }
        });
    }
    
    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        recyclerView.setVisibility(show ? View.GONE : View.VISIBLE);
    }
}
