package com.novel.downloader.model;

/**
 * 下载任务模型类
 */
public class DownloadTask {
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
