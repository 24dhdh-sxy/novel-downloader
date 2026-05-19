package com.novel.downloader.model;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * 章节模型类
 * 用于存储小说的章节信息
 */
public class Chapter implements Parcelable, Comparable<Chapter> {

    private String chapterId;
    private String chapterName;
    private int chapterIndex;
    private boolean isVip;
    private int wordCount;
    private String content;
    private String bookId;
    private long createTime;
    private long updateTime;

    public Chapter() {
    }

    public Chapter(String chapterId, String chapterName, int chapterIndex,
                   boolean isVip, int wordCount, String content) {
        this.chapterId = chapterId;
        this.chapterName = chapterName;
        this.chapterIndex = chapterIndex;
        this.isVip = isVip;
        this.wordCount = wordCount;
        this.content = content;
    }

    protected Chapter(Parcel in) {
        chapterId = in.readString();
        chapterName = in.readString();
        chapterIndex = in.readInt();
        isVip = in.readByte() != 0;
        wordCount = in.readInt();
        content = in.readString();
        bookId = in.readString();
        createTime = in.readLong();
        updateTime = in.readLong();
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(chapterId);
        dest.writeString(chapterName);
        dest.writeInt(chapterIndex);
        dest.writeByte((byte) (isVip ? 1 : 0));
        dest.writeInt(wordCount);
        dest.writeString(content);
        dest.writeString(bookId);
        dest.writeLong(createTime);
        dest.writeLong(updateTime);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Creator<Chapter> CREATOR = new Creator<Chapter>() {
        @Override
        public Chapter createFromParcel(Parcel in) {
            return new Chapter(in);
        }

        @Override
        public Chapter[] newArray(int size) {
            return new Chapter[size];
        }
    };

    public String getChapterId() {
        return chapterId;
    }

    public void setChapterId(String chapterId) {
        this.chapterId = chapterId;
    }

    public String getChapterName() {
        return chapterName;
    }

    public void setChapterName(String chapterName) {
        this.chapterName = chapterName;
    }

    public int getChapterIndex() {
        return chapterIndex;
    }

    public void setChapterIndex(int chapterIndex) {
        this.chapterIndex = chapterIndex;
    }

    public boolean isVip() {
        return isVip;
    }

    public void setVip(boolean vip) {
        isVip = vip;
    }

    public int getWordCount() {
        return wordCount;
    }

    public void setWordCount(int wordCount) {
        this.wordCount = wordCount;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getBookId() {
        return bookId;
    }

    public void setBookId(String bookId) {
        this.bookId = bookId;
    }

    public long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }

    public long getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(long updateTime) {
        this.updateTime = updateTime;
    }

    /**
     * 获取格式化的章节标题
     */
    public String getFormattedTitle() {
        return String.format("第%d章 %s", chapterIndex, chapterName);
    }

    /**
     * 获取内容预览（前100字）
     */
    public String getContentPreview() {
        if (content == null || content.isEmpty()) {
            return "";
        }
        int previewLength = Math.min(content.length(), 100);
        return content.substring(0, previewLength) + (content.length() > 100 ? "..." : "");
    }

    @Override
    public int compareTo(Chapter other) {
        return Integer.compare(this.chapterIndex, other.chapterIndex);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Chapter chapter = (Chapter) o;
        return chapterId != null && chapterId.equals(chapter.chapterId);
    }

    @Override
    public int hashCode() {
        return chapterId != null ? chapterId.hashCode() : 0;
    }

    @Override
    public String toString() {
        return "Chapter{" +
                "chapterId='" + chapterId + '\'' +
                ", chapterName='" + chapterName + '\'' +
                ", chapterIndex=" + chapterIndex +
                ", isVip=" + isVip +
                ", wordCount=" + wordCount +
                ", bookId='" + bookId + '\'' +
                '}';
    }
}
