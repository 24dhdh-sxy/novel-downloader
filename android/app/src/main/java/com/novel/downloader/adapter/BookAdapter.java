package com.novel.downloader.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.request.RequestOptions;
import com.novel.downloader.R;
import com.novel.downloader.model.Book;

import java.util.ArrayList;
import java.util.List;

/**
 * 书籍适配器
 * 用于RecyclerView网格显示书籍列表
 */
public class BookAdapter extends RecyclerView.Adapter<BookAdapter.BookViewHolder> {

    private List<Book> books = new ArrayList<>();
    private OnBookClickListener onBookClickListener;
    private OnBookLongClickListener onBookLongClickListener;

    public interface OnBookClickListener {
        void onBookClick(Book book, int position);
    }

    public interface OnBookLongClickListener {
        boolean onBookLongClick(Book book, int position);
    }

    public void setOnBookClickListener(OnBookClickListener listener) {
        this.onBookClickListener = listener;
    }

    public void setOnBookLongClickListener(OnBookLongClickListener listener) {
        this.onBookLongClickListener = listener;
    }

    /**
     * 设置书籍列表
     */
    public void setBooks(List<Book> books) {
        this.books = books != null ? books : new ArrayList<>();
        notifyDataSetChanged();
    }

    /**
     * 添加书籍列表
     */
    public void addBooks(List<Book> newBooks) {
        if (newBooks == null || newBooks.isEmpty()) return;
        int startPosition = books.size();
        books.addAll(newBooks);
        notifyItemRangeInserted(startPosition, newBooks.size());
    }

    /**
     * 获取书籍列表
     */
    public List<Book> getBooks() {
        return books;
    }

    /**
     * 清空书籍列表
     */
    public void clear() {
        books.clear();
        notifyDataSetChanged();
    }

    /**
     * 获取指定位置的书籍
     */
    public Book getBookAt(int position) {
        if (position >= 0 && position < books.size()) {
            return books.get(position);
        }
        return null;
    }

    /**
     * 移除指定位置的书籍
     */
    public void removeBook(int position) {
        if (position >= 0 && position < books.size()) {
            books.remove(position);
            notifyItemRemoved(position);
            notifyItemRangeChanged(position, books.size() - position);
        }
    }

    @NonNull
    @Override
    public BookViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_book, parent, false);
        return new BookViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BookViewHolder holder, int position) {
        Book book = books.get(position);
        holder.bind(book);

        holder.itemView.setOnClickListener(v -> {
            if (onBookClickListener != null) {
                onBookClickListener.onBookClick(book, position);
            }
        });

        holder.itemView.setOnLongClickListener(v -> {
            if (onBookLongClickListener != null) {
                return onBookLongClickListener.onBookLongClick(book, position);
            }
            return false;
        });
    }

    @Override
    public int getItemCount() {
        return books.size();
    }

    /**
     * 书籍ViewHolder
     */
    static class BookViewHolder extends RecyclerView.ViewHolder {

        private final ImageView ivCover;
        private final TextView tvTitle;
        private final TextView tvAuthor;
        private final TextView tvCategory;
        private final TextView tvScore;

        public BookViewHolder(@NonNull View itemView) {
            super(itemView);
            ivCover = itemView.findViewById(R.id.iv_book_cover);
            tvTitle = itemView.findViewById(R.id.tv_book_title);
            tvAuthor = itemView.findViewById(R.id.tv_book_author);
            tvCategory = itemView.findViewById(R.id.tv_book_category);
            tvScore = itemView.findViewById(R.id.tv_book_score);
        }

        public void bind(Book book) {
            tvTitle.setText(book.getBookName());
            tvAuthor.setText(book.getAuthor());
            tvCategory.setText(book.getCategory());
            tvScore.setText(book.getFormattedScore());

            // 使用Glide加载封面图片
            RequestOptions options = new RequestOptions()
                    .placeholder(R.drawable.ic_book_placeholder)
                    .error(R.drawable.ic_book_error)
                    .diskCacheStrategy(DiskCacheStrategy.ALL);

            Glide.with(itemView.getContext())
                    .load(book.getCoverUrl())
                    .apply(options)
                    .into(ivCover);
        }
    }
}
