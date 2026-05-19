package com.novel.downloader.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.novel.downloader.R;
import com.novel.downloader.model.Chapter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 章节适配器
 * 用于RecyclerView列表显示章节
 */
public class ChapterAdapter extends RecyclerView.Adapter<ChapterAdapter.ChapterViewHolder> {

    private List<Chapter> chapters = new ArrayList<>();
    private OnChapterClickListener onChapterClickListener;
    private int currentReadingIndex = -1;
    private boolean showVipIcon = true;

    public interface OnChapterClickListener {
        void onChapterClick(Chapter chapter, int position);
    }

    public void setOnChapterClickListener(OnChapterClickListener listener) {
        this.onChapterClickListener = listener;
    }

    /**
     * 设置是否显示VIP图标
     */
    public void setShowVipIcon(boolean show) {
        this.showVipIcon = show;
        notifyDataSetChanged();
    }

    /**
     * 设置章节列表
     */
    public void setChapters(List<Chapter> chapters) {
        this.chapters = chapters != null ? chapters : new ArrayList<>();
        notifyDataSetChanged();
    }

    /**
     * 添加章节列表
     */
    public void addChapters(List<Chapter> newChapters) {
        if (newChapters == null || newChapters.isEmpty()) return;
        int startPosition = chapters.size();
        chapters.addAll(newChapters);
        notifyItemRangeInserted(startPosition, newChapters.size());
    }

    /**
     * 获取章节列表
     */
    public List<Chapter> getChapters() {
        return chapters;
    }

    /**
     * 清空章节列表
     */
    public void clear() {
        chapters.clear();
        notifyDataSetChanged();
    }

    /**
     * 设置当前阅读位置
     */
    public void setCurrentReadingIndex(int index) {
        int oldIndex = this.currentReadingIndex;
        this.currentReadingIndex = index;
        if (oldIndex >= 0 && oldIndex < chapters.size()) {
            notifyItemChanged(oldIndex);
        }
        if (index >= 0 && index < chapters.size()) {
            notifyItemChanged(index);
        }
    }

    /**
     * 获取当前阅读位置
     */
    public int getCurrentReadingIndex() {
        return currentReadingIndex;
    }

    /**
     * 获取指定位置的章节
     */
    public Chapter getChapterAt(int position) {
        if (position >= 0 && position < chapters.size()) {
            return chapters.get(position);
        }
        return null;
    }

    /**
     * 按章节索引排序
     */
    public void sortByIndex() {
        Collections.sort(chapters);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ChapterViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_chapter, parent, false);
        return new ChapterViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ChapterViewHolder holder, int position) {
        Chapter chapter = chapters.get(position);
        holder.bind(chapter, position == currentReadingIndex, showVipIcon);

        holder.itemView.setOnClickListener(v -> {
            if (onChapterClickListener != null) {
                onChapterClickListener.onChapterClick(chapter, position);
            }
        });
    }

    @Override
    public int getItemCount() {
        return chapters.size();
    }

    /**
     * 章节ViewHolder
     */
    static class ChapterViewHolder extends RecyclerView.ViewHolder {

        private final TextView tvChapterTitle;
        private final TextView tvChapterInfo;
        private final ImageView ivVip;
        private final View viewIndicator;

        public ChapterViewHolder(@NonNull View itemView) {
            super(itemView);
            tvChapterTitle = itemView.findViewById(R.id.tv_chapter_title);
            tvChapterInfo = itemView.findViewById(R.id.tv_chapter_info);
            ivVip = itemView.findViewById(R.id.iv_vip);
            viewIndicator = itemView.findViewById(R.id.view_reading_indicator);
        }

        public void bind(Chapter chapter, boolean isCurrentReading, boolean showVip) {
            tvChapterTitle.setText(chapter.getFormattedTitle());
            
            // 显示章节信息（字数）
            String info = String.format("%d字", chapter.getWordCount());
            tvChapterInfo.setText(info);

            // VIP图标显示
            if (showVip && chapter.isVip()) {
                ivVip.setVisibility(View.VISIBLE);
            } else {
                ivVip.setVisibility(View.GONE);
            }

            // 当前阅读指示器
            if (isCurrentReading) {
                viewIndicator.setVisibility(View.VISIBLE);
                tvChapterTitle.setTextColor(itemView.getContext().getColor(R.color.colorPrimary));
            } else {
                viewIndicator.setVisibility(View.GONE);
                tvChapterTitle.setTextColor(itemView.getContext().getColor(R.color.text_primary));
            }
        }
    }
}
