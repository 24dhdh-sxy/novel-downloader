package com.novel.downloader.fragment;

import android.app.DownloadManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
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
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.novel.downloader.R;
import com.novel.downloader.model.Book;
import com.novel.downloader.model.DownloadTask;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * 下载管理片段
 * 显示和管理下载任务
 */
public class DownloadFragment extends Fragment {

    private RecyclerView recyclerView;
    private SwipeRefreshLayout swipeRefreshLayout;
    private LinearLayout layoutEmpty;
    private TextView tvEmptyMessage;
    private ProgressBar progressBar;

    private DownloadAdapter downloadAdapter;
    private List<DownloadTask> downloadTasks = new ArrayList<>();
    private DownloadManager downloadManager;

    public DownloadFragment() {
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        downloadManager = (DownloadManager) requireContext().getSystemService(Context.DOWNLOAD_SERVICE);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_download, container, false);
        initViews(view);
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        initRecyclerView();
        loadDownloadTasks();
    }

    private void initViews(View view) {
        recyclerView = view.findViewById(R.id.recycler_view);
        swipeRefreshLayout = view.findViewById(R.id.swipe_refresh);
        layoutEmpty = view.findViewById(R.id.layout_empty);
        tvEmptyMessage = view.findViewById(R.id.tv_empty_message);
        progressBar = view.findViewById(R.id.progress_bar);

        swipeRefreshLayout.setOnRefreshListener(this::loadDownloadTasks);
        swipeRefreshLayout.setColorSchemeResources(R.color.colorPrimary);
    }

    private void initRecyclerView() {
        downloadAdapter = new DownloadAdapter();
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(downloadAdapter);

        downloadAdapter.setOnItemClickListener((task, position) -> {
            // 打开已下载的文件
            if (task.getStatus() == DownloadTask.STATUS_COMPLETED) {
                openDownloadedFile(task);
            }
        });

        downloadAdapter.setOnItemLongClickListener((task, position) -> {
            showTaskOptionsDialog(task, position);
            return true;
        });
    }

    /**
     * 加载下载任务列表
     */
    private void loadDownloadTasks() {
        showLoading(true);

        // 从本地加载下载任务
        List<DownloadTask> tasks = loadTasksFromLocal();

        showLoading(false);
        swipeRefreshLayout.setRefreshing(false);

        if (tasks.isEmpty()) {
            showEmptyView(true);
        } else {
            showEmptyView(false);
            downloadTasks = tasks;
            downloadAdapter.setTasks(tasks);
        }
    }

    /**
     * 从本地加载下载任务（模拟）
     */
    private List<DownloadTask> loadTasksFromLocal() {
        List<DownloadTask> tasks = new ArrayList<>();
        // TODO: 从本地数据库加载下载任务
        return tasks;
    }

    /**
     * 开始下载书籍
     */
    public void startDownload(Book book, String downloadUrl) {
        if (book == null || downloadUrl == null || downloadUrl.isEmpty()) {
            Toast.makeText(getContext(), "下载链接无效", Toast.LENGTH_SHORT).show();
            return;
        }

        // 检查是否已在下载列表中
        for (DownloadTask task : downloadTasks) {
            if (task.getBookId().equals(book.getBookId())) {
                Toast.makeText(getContext(), "该书籍已在下载列表中", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        // 创建下载任务
        DownloadManager.Request request = new DownloadManager.Request(Uri.parse(downloadUrl));
        request.setTitle(book.getBookName());
        request.setDescription("正在下载...");
        request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
        request.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS,
                "Novels/" + book.getBookName() + ".txt");
        request.setAllowedOverMetered(true);
        request.setAllowedOverRoaming(true);

        long downloadId = downloadManager.enqueue(request);

        // 创建本地任务记录
        DownloadTask task = new DownloadTask();
        task.setDownloadId(downloadId);
        task.setBookId(book.getBookId());
        task.setBookName(book.getBookName());
        task.setAuthor(book.getAuthor());
        task.setDownloadUrl(downloadUrl);
        task.setStatus(DownloadTask.STATUS_DOWNLOADING);
        task.setProgress(0);

        downloadTasks.add(0, task);
        downloadAdapter.setTasks(downloadTasks);
        showEmptyView(false);

        // 保存到本地
        saveTasksToLocal();

        Toast.makeText(getContext(), "开始下载《" + book.getBookName() + "》", Toast.LENGTH_SHORT).show();

        // 注册下载完成广播
        registerDownloadReceiver();
    }

    /**
     * 删除下载任务
     */
    private void removeDownloadTask(int position) {
        if (position >= 0 && position < downloadTasks.size()) {
            DownloadTask task = downloadTasks.get(position);

            // 如果正在下载，取消下载
            if (task.getStatus() == DownloadTask.STATUS_DOWNLOADING) {
                downloadManager.remove(task.getDownloadId());
            }

            downloadTasks.remove(position);
            downloadAdapter.removeTask(position);

            if (downloadTasks.isEmpty()) {
                showEmptyView(true);
            }

            saveTasksToLocal();
        }
    }

    /**
     * 打开已下载的文件
     */
    private void openDownloadedFile(DownloadTask task) {
        File file = new File(task.getFilePath());
        if (!file.exists()) {
            Toast.makeText(getContext(), "文件不存在", Toast.LENGTH_SHORT).show();
            return;
        }

        Uri uri = Uri.fromFile(file);
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setDataAndType(uri, "text/plain");
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

        try {
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(getContext(), "无法打开文件", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * 显示任务选项对话框
     */
    private void showTaskOptionsDialog(DownloadTask task, int position) {
        String[] options;
        if (task.getStatus() == DownloadTask.STATUS_COMPLETED) {
            options = new String[]{"打开", "删除任务", "删除任务和文件"};
        } else {
            options = new String[]{"删除任务"};
        }

        new AlertDialog.Builder(requireContext())
                .setTitle(task.getBookName())
                .setItems(options, (dialog, which) -> {
                    switch (which) {
                        case 0:
                            if (task.getStatus() == DownloadTask.STATUS_COMPLETED) {
                                openDownloadedFile(task);
                            } else {
                                removeDownloadTask(position);
                            }
                            break;
                        case 1:
                            removeDownloadTask(position);
                            break;
                        case 2:
                            removeTaskAndFile(position);
                            break;
                    }
                })
                .show();
    }

    /**
     * 删除任务和文件
     */
    private void removeTaskAndFile(int position) {
        if (position >= 0 && position < downloadTasks.size()) {
            DownloadTask task = downloadTasks.get(position);

            // 删除文件
            if (task.getFilePath() != null) {
                File file = new File(task.getFilePath());
                if (file.exists()) {
                    file.delete();
                }
            }

            // 取消下载
            if (task.getStatus() == DownloadTask.STATUS_DOWNLOADING) {
                downloadManager.remove(task.getDownloadId());
            }

            downloadTasks.remove(position);
            downloadAdapter.removeTask(position);

            if (downloadTasks.isEmpty()) {
                showEmptyView(true);
            }

            saveTasksToLocal();
            Toast.makeText(getContext(), "已删除", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * 保存任务到本地
     */
    private void saveTasksToLocal() {
        // TODO: 保存到本地数据库
    }

    /**
     * 注册下载完成广播接收器
     */
    private void registerDownloadReceiver() {
        requireContext().registerReceiver(downloadReceiver,
                new IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE));
    }

    /**
     * 下载完成广播接收器
     */
    private final BroadcastReceiver downloadReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            long downloadId = intent.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1);

            for (DownloadTask task : downloadTasks) {
                if (task.getDownloadId() == downloadId) {
                    // 查询下载状态
                    DownloadManager.Query query = new DownloadManager.Query();
                    query.setFilterById(downloadId);
                    Cursor cursor = downloadManager.query(query);

                    if (cursor != null && cursor.moveToFirst()) {
                        int statusIndex = cursor.getColumnIndex(DownloadManager.COLUMN_STATUS);
                        int status = cursor.getInt(statusIndex);

                        if (status == DownloadManager.STATUS_SUCCESSFUL) {
                            task.setStatus(DownloadTask.STATUS_COMPLETED);
                            task.setProgress(100);

                            int uriIndex = cursor.getColumnIndex(DownloadManager.COLUMN_LOCAL_URI);
                            String fileUri = cursor.getString(uriIndex);
                            task.setFilePath(Uri.parse(fileUri).getPath());

                            Toast.makeText(context, "《" + task.getBookName() + "》下载完成",
                                    Toast.LENGTH_SHORT).show();
                        } else if (status == DownloadManager.STATUS_FAILED) {
                            task.setStatus(DownloadTask.STATUS_FAILED);
                            Toast.makeText(context, "《" + task.getBookName() + "》下载失败",
                                    Toast.LENGTH_SHORT).show();
                        }

                        downloadAdapter.notifyDataSetChanged();
                        saveTasksToLocal();
                        cursor.close();
                    }
                    break;
                }
            }
        }
    };

    /**
     * 显示/隐藏空视图
     */
    private void showEmptyView(boolean show) {
        layoutEmpty.setVisibility(show ? View.VISIBLE : View.GONE);
        recyclerView.setVisibility(show ? View.GONE : View.VISIBLE);
        if (show) {
            tvEmptyMessage.setText("暂无下载任务\n去下载喜欢的书籍吧");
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
        loadDownloadTasks();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        try {
            requireContext().unregisterReceiver(downloadReceiver);
        } catch (Exception e) {
            // 忽略未注册的错误
        }
    }

    /**
     * 下载任务模型类
     */
    public static class DownloadTask {
        public static final int STATUS_PENDING = 0;
        public static final int STATUS_DOWNLOADING = 1;
        public static final int STATUS_COMPLETED = 2;
        public static final int STATUS_FAILED = 3;
        public static final int STATUS_PAUSED = 4;

        private long downloadId;
        private String bookId;
        private String bookName;
        private String author;
        private String downloadUrl;
        private String filePath;
        private int status;
        private int progress;
        private long totalSize;
        private long downloadedSize;
        private long createTime;

        public long getDownloadId() { return downloadId; }
        public void setDownloadId(long downloadId) { this.downloadId = downloadId; }
        public String getBookId() { return bookId; }
        public void setBookId(String bookId) { this.bookId = bookId; }
        public String getBookName() { return bookName; }
        public void setBookName(String bookName) { this.bookName = bookName; }
        public String getAuthor() { return author; }
        public void setAuthor(String author) { this.author = author; }
        public String getDownloadUrl() { return downloadUrl; }
        public void setDownloadUrl(String downloadUrl) { this.downloadUrl = downloadUrl; }
        public String getFilePath() { return filePath; }
        public void setFilePath(String filePath) { this.filePath = filePath; }
        public int getStatus() { return status; }
        public void setStatus(int status) { this.status = status; }
        public int getProgress() { return progress; }
        public void setProgress(int progress) { this.progress = progress; }
        public long getTotalSize() { return totalSize; }
        public void setTotalSize(long totalSize) { this.totalSize = totalSize; }
        public long getDownloadedSize() { return downloadedSize; }
        public void setDownloadedSize(long downloadedSize) { this.downloadedSize = downloadedSize; }
        public long getCreateTime() { return createTime; }
        public void setCreateTime(long createTime) { this.createTime = createTime; }

        public String getStatusText() {
            switch (status) {
                case STATUS_PENDING: return "等待中";
                case STATUS_DOWNLOADING: return "下载中";
                case STATUS_COMPLETED: return "已完成";
                case STATUS_FAILED: return "下载失败";
                case STATUS_PAUSED: return "已暂停";
                default: return "未知";
            }
        }
    }

    /**
     * 下载任务适配器
     */
    public static class DownloadAdapter extends RecyclerView.Adapter<DownloadAdapter.ViewHolder> {

        private List<DownloadTask> tasks = new ArrayList<>();
        private OnItemClickListener onItemClickListener;
        private OnItemLongClickListener onItemLongClickListener;

        public interface OnItemClickListener {
            void onItemClick(DownloadTask task, int position);
        }

        public interface OnItemLongClickListener {
            boolean onItemLongClick(DownloadTask task, int position);
        }

        public void setOnItemClickListener(OnItemClickListener listener) {
            this.onItemClickListener = listener;
        }

        public void setOnItemLongClickListener(OnItemLongClickListener listener) {
            this.onItemLongClickListener = listener;
        }

        public void setTasks(List<DownloadTask> tasks) {
            this.tasks = tasks != null ? tasks : new ArrayList<>();
            notifyDataSetChanged();
        }

        public void removeTask(int position) {
            if (position >= 0 && position < tasks.size()) {
                tasks.remove(position);
                notifyItemRemoved(position);
            }
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_download, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            DownloadTask task = tasks.get(position);
            holder.bind(task);

            holder.itemView.setOnClickListener(v -> {
                if (onItemClickListener != null) {
                    onItemClickListener.onItemClick(task, position);
                }
            });

            holder.itemView.setOnLongClickListener(v -> {
                if (onItemLongClickListener != null) {
                    return onItemLongClickListener.onItemLongClick(task, position);
                }
                return false;
            });
        }

        @Override
        public int getItemCount() {
            return tasks.size();
        }

        static class ViewHolder extends RecyclerView.ViewHolder {
            private final TextView tvBookName;
            private final TextView tvAuthor;
            private final TextView tvStatus;
            private final TextView tvProgress;
            private final ProgressBar progressBar;

            public ViewHolder(@NonNull View itemView) {
                super(itemView);
                tvBookName = itemView.findViewById(R.id.tv_book_name);
                tvAuthor = itemView.findViewById(R.id.tv_author);
                tvStatus = itemView.findViewById(R.id.tv_status);
                tvProgress = itemView.findViewById(R.id.tv_progress);
                progressBar = itemView.findViewById(R.id.progress_bar);
            }

            public void bind(DownloadTask task) {
                tvBookName.setText(task.getBookName());
                tvAuthor.setText(task.getAuthor());
                tvStatus.setText(task.getStatusText());
                tvProgress.setText(task.getProgress() + "%");
                progressBar.setProgress(task.getProgress());

                // 根据状态设置颜色
                int statusColor;
                switch (task.getStatus()) {
                    case DownloadTask.STATUS_COMPLETED:
                        statusColor = itemView.getContext().getColor(R.color.colorSuccess);
                        break;
                    case DownloadTask.STATUS_FAILED:
                        statusColor = itemView.getContext().getColor(R.color.colorError);
                        break;
                    case DownloadTask.STATUS_DOWNLOADING:
                        statusColor = itemView.getContext().getColor(R.color.colorPrimary);
                        break;
                    default:
                        statusColor = itemView.getContext().getColor(R.color.text_secondary);
                }
                tvStatus.setTextColor(statusColor);
            }
        }
    }
}
