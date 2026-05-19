package com.novel.downloader.model;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * 书籍模型类
 * 用于存储小说的基本信息
 */
public class Book implements Parcelable {

    private String bookId;
    private String bookName;
    private String author;
    private String coverUrl;
    private String bookAbstract;
    private int chapterCount;
    private long wordCount;
    private String category;
    private double score;
    private String status;

    public Book() {
    }

    public Book(String bookId, String bookName, String author, String coverUrl,
                String bookAbstract, int chapterCount, long wordCount,
                String category, double score, String status) {
        this.bookId = bookId;
        this.bookName = bookName;
        this.author = author;
        this.coverUrl = coverUrl;
        this.bookAbstract = bookAbstract;
        this.chapterCount = chapterCount;
        this.wordCount = wordCount;
        this.category = category;
        this.score = score;
        this.status = status;
    }

    protected Book(Parcel in) {
        bookId = in.readString();
        bookName = in.readString();
        author = in.readString();
        coverUrl = in.readString();
        bookAbstract = in.readString();
        chapterCount = in.readInt();
        wordCount = in.readLong();
        category = in.readString();
        score = in.readDouble();
        status = in.readString();
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(bookId);
        dest.writeString(bookName);
        dest.writeString(author);
        dest.writeString(coverUrl);
        dest.writeString(bookAbstract);
        dest.writeInt(chapterCount);
        dest.writeLong(wordCount);
        dest.writeString(category);
        dest.writeDouble(score);
        dest.writeString(status);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Creator<Book> CREATOR = new Creator<Book>() {
        @Override
        public Book createFromParcel(Parcel in) {
            return new Book(in);
        }

        @Override
        public Book[] newArray(int size) {
            return new Book[size];
        }
    };

    public String getBookId() {
        return bookId;
    }

    public void setBookId(String bookId) {
        this.bookId = bookId;
    }

    public String getBookName() {
        return bookName;
    }

    public void setBookName(String bookName) {
        this.bookName = bookName;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getCoverUrl() {
        return coverUrl;
    }

    public void setCoverUrl(String coverUrl) {
        this.coverUrl = coverUrl;
    }

    public String getBookAbstract() {
        return bookAbstract;
    }

    public void setBookAbstract(String bookAbstract) {
        this.bookAbstract = bookAbstract;
    }

    public int getChapterCount() {
        return chapterCount;
    }

    public void setChapterCount(int chapterCount) {
        this.chapterCount = chapterCount;
    }

    public long getWordCount() {
        return wordCount;
    }

    public void setWordCount(long wordCount) {
        this.wordCount = wordCount;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public double getScore() {
        return score;
    }

    public void setScore(double score) {
        this.score = score;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    /**
     * 获取格式化的字数显示
     */
    public String getFormattedWordCount() {
        if (wordCount >= 10000) {
            return String.format("%.1f万字", wordCount / 10000.0);
        } else {
            return wordCount + "字";
        }
    }

    /**
     * 获取格式化的评分显示
     */
    public String getFormattedScore() {
        return String.format("%.1f分", score);
    }

    @Override
    public String toString() {
        return "Book{" +
                "bookId='" + bookId + '\'' +
                ", bookName='" + bookName + '\'' +
                ", author='" + author + '\'' +
                ", chapterCount=" + chapterCount +
                ", wordCount=" + wordCount +
                ", category='" + category + '\'' +
                ", score=" + score +
                ", status='" + status + '\'' +
                '}';
    }
}
