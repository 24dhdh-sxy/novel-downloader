package com.novel.downloader.activity;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.GestureDetector;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GestureDetectorCompat;

import com.novel.downloader.R;
import com.novel.downloader.api.ApiClient;
import com.novel.downloader.model.Book;
import com.novel.downloader.model.Chapter;

import java.util.ArrayList;
import java.util.List;

/**
 * 阅读页面
 * 全屏阅读器，支持章节切换、字体调整、夜间模式等功能
 */
public class ReaderActivity extends AppCompatActivity {

    public static final String EXTRA_BOOK = "extra_book";
    public static final String EXTRA_CHAPTERS = "extra_chapters";
    public static final String EXTRA_CURRENT_INDEX = "extra_current_index";

    private static final String PREFS_NAME = "reader_prefs";
    private static final String KEY_FONT_SIZE = "font_size";
    private static final String KEY_NIGHT_MODE = "night_mode";
    private static final String KEY_BRIGHTNESS = "brightness";

    private TextView tvContent;
    private TextView tvChapterTitle;
    private TextView tvBookName;
    private TextView tvProgress;
    private ProgressBar progressBar;
    private LinearLayout layoutTopBar;
    private LinearLayout layoutBottomBar;
    private SeekBar seekBarProgress;
    private View layoutReader;

    private Book book;
    private ArrayList<Chapter> chapters;
    private int currentChapterIndex = 0;
    private ApiClient apiClient;

    private boolean isMenuVisible = false;
    private int fontSize = 18;
    private boolean isNightMode = false;
    private GestureDetectorCompat gestureDetector;

    private final Handler hideMenuHandler = new Handler(Looper.getMainLooper());
    private final Runnable hideMenuRunnable = this::hideMenu;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reader);

        apiClient = ApiClient.getInstance();

        // 获取传入的数据
        book = getIntent().getParcelableExtra(EXTRA_BOOK);
        chapters = getIntent().getParcelableArrayListExtra(EXTRA_CHAPTERS);
        currentChapterIndex = getIntent().getIntExtra(EXTRA_CURRENT_INDEX, 0);

        if (chapters == null || chapters.isEmpty()) {
            Toast.makeText(this, "章节数据错误", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadSettings();
        initViews();
        initGestureDetector();
        applySettings();

        // 加载当前章节
        loadChapter(currentChapterIndex);
    }

    private void initViews() {
        tvContent = findViewById(R.id.tv_content);
        tvChapterTitle = findViewById(R.id.tv_chapter_title);
        tvBookName = findViewById(R.id.tv_book_name);
        tvProgress = findViewById(R.id.tv_progress);
        progressBar = findViewById(R.id.progress_bar);
        layoutTopBar = findViewById(R.id.layout_top_bar);
        layoutBottomBar = findViewById(R.id.layout_bottom_bar);
        seekBarProgress = findViewById(R.id.seek_bar_progress);
        layoutReader = findViewById(R.id.layout_reader);

        // 设置工具栏
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("");
        }

        // 设置书名
        if (book != null) {
            tvBookName.setText(book.getBookName());
        }

        // 设置进度条
        seekBarProgress.setMax(chapters.size() - 1);
        seekBarProgress.setProgress(currentChapterIndex);
        seekBarProgress.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) {
                    currentChapterIndex = progress;
                    loadChapter(currentChapterIndex);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });

        // 点击内容区域切换菜单
        tvContent.setOnClickListener(v -> toggleMenu());
    }

    private void initGestureDetector() {
        gestureDetector = new GestureDetectorCompat(this, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onFling(MotionEvent e1, MotionEvent e2, float velocityX, float velocityY) {
                if (e1 == null || e2 == null) return false;

                float diffX = e2.getX() - e1.getX();
                float diffY = e2.getY() - e1.getY();

                // 水平滑动切换章节
                if (Math.abs(diffX) > Math.abs(diffY) && Math.abs(diffX) > 100) {
                    if (diffX > 0) {
                        // 向右滑动 - 上一章
                        previousChapter();
                    } else {
                        // 向左滑动 - 下一章
                        nextChapter();
                    }
                    return true;
                }
                return false;
            }

            @Override
            public boolean onSingleTapConfirmed(MotionEvent e) {
                // 点击中间区域切换菜单
                float x = e.getX();
                float y = e.getY();
                float width = tvContent.getWidth();
                float height = tvContent.getHeight();

                // 中间区域
                if (x > width * 0.3 && x < width * 0.7 && y > height * 0.3 && y < height * 0.7) {
                    toggleMenu();
                    return true;
                }
                return false;
            }
        });
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        return gestureDetector.onTouchEvent(event) || super.onTouchEvent(event);
    }

    /**
     * 加载章节内容
     */
    private void loadChapter(int index) {
        if (index < 0 || index >= chapters.size()) return;

        currentChapterIndex = index;
        Chapter chapter = chapters.get(index);

        tvChapterTitle.setText(chapter.getFormattedTitle());
        updateProgress();
        seekBarProgress.setProgress(index);

        // 如果内容已存在，直接显示
        if (chapter.getContent() != null && !chapter.getContent().isEmpty()) {
            displayContent(chapter.getContent());
        } else {
            // 从网络加载章节内容
            fetchChapterContent(chapter);
        }
    }

    /**
     * 从网络获取章节内容
     */
    private void fetchChapterContent(Chapter chapter) {
        showLoading(true);
        apiClient.getChapterContent(chapter.getBookId(), chapter.getChapterId(),
                new ApiClient.ApiCallback<Chapter>() {
                    @Override
                    public void onSuccess(Chapter result) {
                        showLoading(false);
                        if (result != null && result.getContent() != null) {
                            chapter.setContent(result.getContent());
                            displayContent(result.getContent());
                        } else {
                            displayContent("章节内容加载失败");
                        }
                    }

                    @Override
                    public void onError(String error) {
                        showLoading(false);
                        displayContent("章节内容加载失败：" + error);
                    }
                });
    }

    /**
     * 显示内容
     */
    private void displayContent(String content) {
        tvContent.setText(content);
        // 滚动到顶部
        tvContent.scrollTo(0, 0);
    }

    /**
     * 上一章
     */
    private void previousChapter() {
        if (currentChapterIndex > 0) {
            loadChapter(currentChapterIndex - 1);
        } else {
            Toast.makeText(this, "已经是第一章", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * 下一章
     */
    private void nextChapter() {
        if (currentChapterIndex < chapters.size() - 1) {
            loadChapter(currentChapterIndex + 1);
        } else {
            Toast.makeText(this, "已经是最后一章", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * 更新进度显示
     */
    private void updateProgress() {
        String progress = String.format("%d/%d", currentChapterIndex + 1, chapters.size());
        tvProgress.setText(progress);
    }

    /**
     * 显示/隐藏菜单
     */
    private void toggleMenu() {
        if (isMenuVisible) {
            hideMenu();
        } else {
            showMenu();
        }
    }

    /**
     * 显示菜单
     */
    private void showMenu() {
        isMenuVisible = true;
        layoutTopBar.setVisibility(View.VISIBLE);
        layoutBottomBar.setVisibility(View.VISIBLE);

        // 取消之前的隐藏任务
        hideMenuHandler.removeCallbacks(hideMenuRunnable);
        // 5秒后自动隐藏
        hideMenuHandler.postDelayed(hideMenuRunnable, 5000);
    }

    /**
     * 隐藏菜单
     */
    private void hideMenu() {
        isMenuVisible = false;
        layoutTopBar.setVisibility(View.GONE);
        layoutBottomBar.setVisibility(View.GONE);
    }

    /**
     * 显示/隐藏加载状态
     */
    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
    }

    /**
     * 加载设置
     */
    private void loadSettings() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        fontSize = prefs.getInt(KEY_FONT_SIZE, 18);
        isNightMode = prefs.getBoolean(KEY_NIGHT_MODE, false);
    }

    /**
     * 保存设置
     */
    private void saveSettings() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putInt(KEY_FONT_SIZE, fontSize);
        editor.putBoolean(KEY_NIGHT_MODE, isNightMode);
        editor.apply();
    }

    /**
     * 应用设置
     */
    private void applySettings() {
        tvContent.setTextSize(fontSize);

        if (isNightMode) {
            layoutReader.setBackgroundColor(getColor(R.color.night_background));
            tvContent.setTextColor(getColor(R.color.night_text));
        } else {
            layoutReader.setBackgroundColor(getColor(R.color.day_background));
            tvContent.setTextColor(getColor(R.color.day_text));
        }
    }

    /**
     * 增大字体
     */
    private void increaseFontSize() {
        if (fontSize < 30) {
            fontSize += 2;
            tvContent.setTextSize(fontSize);
            saveSettings();
        }
    }

    /**
     * 减小字体
     */
    private void decreaseFontSize() {
        if (fontSize > 12) {
            fontSize -= 2;
            tvContent.setTextSize(fontSize);
            saveSettings();
        }
    }

    /**
     * 切换夜间模式
     */
    private void toggleNightMode() {
        isNightMode = !isNightMode;
        applySettings();
        saveSettings();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_reader, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == android.R.id.home) {
            finish();
            return true;
        } else if (id == R.id.action_previous) {
            previousChapter();
            return true;
        } else if (id == R.id.action_next) {
            nextChapter();
            return true;
        } else if (id == R.id.action_font_increase) {
            increaseFontSize();
            return true;
        } else if (id == R.id.action_font_decrease) {
            decreaseFontSize();
            return true;
        } else if (id == R.id.action_night_mode) {
            toggleNightMode();
            return true;
        } else if (id == R.id.action_chapter_list) {
            showChapterList();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /**
     * 显示章节列表
     */
    private void showChapterList() {
        // TODO: 显示章节列表对话框
        Toast.makeText(this, "章节列表功能待实现", Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onPause() {
        super.onPause();
        // 保存阅读进度
        if (book != null) {
            SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
            prefs.edit().putInt("progress_" + book.getBookId(), currentChapterIndex).apply();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        hideMenuHandler.removeCallbacks(hideMenuRunnable);
    }
}
