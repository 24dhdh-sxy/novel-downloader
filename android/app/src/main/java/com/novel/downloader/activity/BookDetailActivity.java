package com.novel.downloader.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.request.RequestOptions;
import com.novel.downloader.R;
import com.novel.downloader.adapter.ChapterAdapter;
import com.novel.downloader.api.ApiClient;
import com.novel.downloader.model.Book;
import com.novel.downloader.model.Chapter;

import java.util.List;

/**
 * 书籍详情页面
 * 显示书籍详细信息和章节列表
 */
public class BookDetailActivity extends AppCompatActivity {

    public static final String EXTRA_BOOK = "extra_book";
    public static final String EXTRA_BOOK_ID = "extra_book_id";

    private ImageView ivCover;
    private TextView tvTitle;
    private TextView tvAuthor;
    private TextView tvCategory;
    private TextView tvStatus;
    private TextView tvScore;
    private TextView tvWordCount;
    private TextView tvChapterCount;
    private TextView tvAbstract;
    private RecyclerView rvChapters;
    private ProgressBar progressBar;
    private Button btnRead;
    private Button btnDownload;
    private View layoutContent;

    private ChapterAdapter chapterAdapter;
    private Book book;
    private String bookId;
    private ApiClient apiClient;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_book_detail);

        apiClient = ApiClient.getInstance();

        initViews();
        initToolbar();
        initRecyclerView();

        // 获取传入的书籍信息
        book = getIntent().getParcelableExtra(EXTRA_BOOK);
        bookId = getIntent().getStringExtra(EXTRA_BOOK_ID);

        if (book != null) {
            displayBookInfo(book);
            loadChapters(book.getBookId());
        } else if (bookId != null) {
            loadBookDetail(bookId);
        } else {
            Toast.makeText(this, "书籍信息不存在", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void initViews() {
        ivCover = findViewById(R.id.iv_book_cover);
        tvTitle = findViewById(R.id.tv_book_title);
        tvAuthor = findViewById(R.id.tv_book_author);
        tvCategory = findViewById(R.id.tv_book_category);
        tvStatus = findViewById(R.id.tv_book_status);
        tvScore = findViewById(R.id.tv_book_score);
        tvWordCount = findViewById(R.id.tv_word_count);
        tvChapterCount = findViewById(R.id.tv_chapter_count);
        tvAbstract = findViewById(R.id.tv_book_abstract);
        rvChapters = findViewById(R.id.rv_chapters);
        progressBar = findViewById(R.id.progress_bar);
        btnRead = findViewById(R.id.btn_read);
        btnDownload = findViewById(R.id.btn_download);
        layoutContent = findViewById(R.id.layout_content);

        btnRead.setOnClickListener(v -> startReading());
        btnDownload.setOnClickListener(v -> downloadBook());
    }

    private void initToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("书籍详情");
        }
    }

    private void initRecyclerView() {
        chapterAdapter = new ChapterAdapter();
        chapterAdapter.setOnChapterClickListener((chapter, position) -> {
            openReader(chapter, position);
        });

        rvChapters.setLayoutManager(new LinearLayoutManager(this));
        rvChapters.setAdapter(chapterAdapter);
        rvChapters.setNestedScrollingEnabled(false);
    }

    /**
     * 显示书籍信息
     */
    private void displayBookInfo(Book book) {
        this.book = book;

        tvTitle.setText(book.getBookName());
        tvAuthor.setText("作者：" + book.getAuthor());
        tvCategory.setText(book.getCategory());
        tvStatus.setText(book.getStatus());
        tvScore.setText(book.getFormattedScore());
        tvWordCount.setText(book.getFormattedWordCount());
        tvChapterCount.setText(book.getChapterCount() + "章");
        tvAbstract.setText(book.getBookAbstract());

        // 加载封面
        RequestOptions options = new RequestOptions()
                .placeholder(R.drawable.ic_book_placeholder)
                .error(R.drawable.ic_book_error)
                .diskCacheStrategy(DiskCacheStrategy.ALL);

        Glide.with(this)
                .load(book.getCoverUrl())
                .apply(options)
                .into(ivCover);

        // 更新标题
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(book.getBookName());
        }
    }

    /**
     * 加载书籍详情
     */
    private void loadBookDetail(String bookId) {
        showLoading(true);
        apiClient.getBookDetail(bookId, new ApiClient.ApiCallback<Book>() {
            @Override
            public void onSuccess(Book result) {
                showLoading(false);
                if (result != null) {
                    displayBookInfo(result);
                    loadChapters(result.getBookId());
                }
            }

            @Override
            public void onError(String error) {
                showLoading(false);
                Toast.makeText(BookDetailActivity.this, "加载失败：" + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * 加载章节列表
     */
    private void loadChapters(String bookId) {
        apiClient.getChapters(bookId, new ApiClient.ApiCallback<List<Chapter>>() {
            @Override
            public void onSuccess(List<Chapter> result) {
                chapterAdapter.setChapters(result);
                if (result != null && !result.isEmpty()) {
                    tvChapterCount.setText(result.size() + "章");
                }
            }

            @Override
            public void onError(String error) {
                Toast.makeText(BookDetailActivity.this, "加载章节失败：" + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * 开始阅读
     */
    private void startReading() {
        List<Chapter> chapters = chapterAdapter.getChapters();
        if (chapters != null && !chapters.isEmpty()) {
            openReader(chapters.get(0), 0);
        } else {
            Toast.makeText(this, "暂无章节", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * 打开阅读器
     */
    private void openReader(Chapter chapter, int position) {
        Intent intent = new Intent(this, ReaderActivity.class);
        intent.putExtra(ReaderActivity.EXTRA_BOOK, book);
        intent.putExtra(ReaderActivity.EXTRA_CHAPTERS, new java.util.ArrayList<>(chapterAdapter.getChapters()));
        intent.putExtra(ReaderActivity.EXTRA_CURRENT_INDEX, position);
        startActivity(intent);
    }

    /**
     * 下载书籍
     */
    private void downloadBook() {
        if (book == null) return;

        btnDownload.setEnabled(false);
        btnDownload.setText("下载中...");

        apiClient.downloadBook(book.getBookId(), "txt", new ApiClient.ApiCallback<String>() {
            @Override
            public void onSuccess(String downloadUrl) {
                btnDownload.setEnabled(true);
                btnDownload.setText("下载");
                Toast.makeText(BookDetailActivity.this, "下载链接已获取", Toast.LENGTH_SHORT).show();
                // TODO: 启动下载服务
            }

            @Override
            public void onError(String error) {
                btnDownload.setEnabled(true);
                btnDownload.setText("下载");
                Toast.makeText(BookDetailActivity.this, "下载失败：" + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * 显示/隐藏加载状态
     */
    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        layoutContent.setVisibility(show ? View.GONE : View.VISIBLE);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_book_detail, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == android.R.id.home) {
            finish();
            return true;
        } else if (id == R.id.action_share) {
            shareBook();
            return true;
        } else if (id == R.id.action_add_bookshelf) {
            addToBookshelf();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /**
     * 分享书籍
     */
    private void shareBook() {
        if (book == null) return;

        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, book.getBookName());
        shareIntent.putExtra(Intent.EXTRA_TEXT, String.format("推荐一本好书：《%s》作者：%s", 
                book.getBookName(), book.getAuthor()));
        startActivity(Intent.createChooser(shareIntent, "分享"));
    }

    /**
     * 添加到书架
     */
    private void addToBookshelf() {
        // TODO: 实现添加到书架功能
        Toast.makeText(this, "已添加到书架", Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
    }
}
