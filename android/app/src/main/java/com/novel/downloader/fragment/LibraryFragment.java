package com.novel.downloader.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.novel.downloader.R;
import com.novel.downloader.activity.BookDetailActivity;
import com.novel.downloader.adapter.BookAdapter;
import com.novel.downloader.api.ApiClient;
import com.novel.downloader.model.Book;

import java.util.ArrayList;
import java.util.List;

/**
 * 书架/图书馆片段
 * 显示用户保存的书籍列表
 */
public class LibraryFragment extends Fragment {

    private RecyclerView recyclerView;
    private SwipeRefreshLayout swipeRefreshLayout;
    private LinearLayout layoutEmpty;
    private TextView tvEmptyMessage;
    private ProgressBar progressBar;

    private BookAdapter bookAdapter;
    private ApiClient apiClient;
    private List<Book> libraryBooks = new ArrayList<>();

    public LibraryFragment() {
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        apiClient = ApiClient.getInstance();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_library, container, false);
        initViews(view);
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        initRecyclerView();
        loadLibraryBooks();
    }

    private void initViews(View view) {
        recyclerView = view.findViewById(R.id.recycler_view);
        swipeRefreshLayout = view.findViewById(R.id.swipe_refresh);
        layoutEmpty = view.findViewById(R.id.layout_empty);
        tvEmptyMessage = view.findViewById(R.id.tv_empty_message);
        progressBar = view.findViewById(R.id.progress_bar);

        // 设置下拉刷新
        swipeRefreshLayout.setOnRefreshListener(this::loadLibraryBooks);
        swipeRefreshLayout.setColorSchemeResources(R.color.colorPrimary);
    }

    private void initRecyclerView() {
        bookAdapter = new BookAdapter();

        // 网格布局，每行3本书
        GridLayoutManager layoutManager = new GridLayoutManager(getContext(), 3);
        recyclerView.setLayoutManager(layoutManager);
        recyclerView.setAdapter(bookAdapter);

        // 点击书籍进入详情
        bookAdapter.setOnBookClickListener((book, position) -> {
            Intent intent = new Intent(getContext(), BookDetailActivity.class);
            intent.putExtra(BookDetailActivity.EXTRA_BOOK, book);
            startActivity(intent);
        });

        // 长按删除
        bookAdapter.setOnBookLongClickListener((book, position) -> {
            showDeleteDialog(book, position);
            return true;
        });
    }

    /**
     * 加载书架书籍
     */
    private void loadLibraryBooks() {
        showLoading(true);

        // 从本地数据库或SharedPreferences加载书架数据
        // 这里模拟从本地加载
        List<Book> books = loadBooksFromLocal();

        showLoading(false);
        swipeRefreshLayout.setRefreshing(false);

        if (books.isEmpty()) {
            showEmptyView(true);
        } else {
            showEmptyView(false);
            libraryBooks = books;
            bookAdapter.setBooks(books);
        }
    }

    /**
     * 从本地加载书籍（模拟）
     */
    private List<Book> loadBooksFromLocal() {
        List<Book> books = new ArrayList<>();
        // TODO: 从本地数据库加载书架数据
        // 这里返回空列表，实际应该从数据库读取
        return books;
    }

    /**
     * 添加书籍到书架
     */
    public void addBookToLibrary(Book book) {
        if (book == null) return;

        // 检查是否已存在
        for (Book b : libraryBooks) {
            if (b.getBookId().equals(book.getBookId())) {
                Toast.makeText(getContext(), "该书已在书架中", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        libraryBooks.add(0, book);
        bookAdapter.setBooks(libraryBooks);
        showEmptyView(false);

        // 保存到本地
        saveBooksToLocal();

        Toast.makeText(getContext(), "已添加到书架", Toast.LENGTH_SHORT).show();
    }

    /**
     * 从书架删除书籍
     */
    private void removeBookFromLibrary(int position) {
        if (position >= 0 && position < libraryBooks.size()) {
            libraryBooks.remove(position);
            bookAdapter.removeBook(position);

            if (libraryBooks.isEmpty()) {
                showEmptyView(true);
            }

            // 保存到本地
            saveBooksToLocal();
        }
    }

    /**
     * 保存书籍到本地（模拟）
     */
    private void saveBooksToLocal() {
        // TODO: 保存到本地数据库
    }

    /**
     * 显示删除对话框
     */
    private void showDeleteDialog(Book book, int position) {
        new AlertDialog.Builder(requireContext())
                .setTitle("删除书籍")
                .setMessage("确定要从书架删除《" + book.getBookName() + "》吗？")
                .setPositiveButton("删除", (dialog, which) -> {
                    removeBookFromLibrary(position);
                    Toast.makeText(getContext(), "已删除", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("取消", null)
                .show();
    }

    /**
     * 显示/隐藏空视图
     */
    private void showEmptyView(boolean show) {
        layoutEmpty.setVisibility(show ? View.VISIBLE : View.GONE);
        recyclerView.setVisibility(show ? View.GONE : View.VISIBLE);
        if (show) {
            tvEmptyMessage.setText("书架空空如也\n快去添加喜欢的书籍吧");
        }
    }

    /**
     * 显示/隐藏加载状态
     */
    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onResume() {
        super.onResume();
        // 刷新书架数据
        loadLibraryBooks();
    }
}
