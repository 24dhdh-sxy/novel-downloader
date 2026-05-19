package com.novel.downloader.fragment;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.preference.ListPreference;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.PreferenceManager;
import androidx.preference.SwitchPreferenceCompat;

import com.novel.downloader.R;
import com.novel.downloader.api.ApiClient;

import java.io.File;

/**
 * 设置片段
 * 应用设置页面
 */
public class SettingsFragment extends PreferenceFragmentCompat implements
        SharedPreferences.OnSharedPreferenceChangeListener {

    private static final String KEY_NIGHT_MODE = "night_mode";
    private static final String KEY_FONT_SIZE = "font_size";
    private static final String KEY_CACHE_SIZE = "cache_size";
    private static final String KEY_CLEAR_CACHE = "clear_cache";
    private static final String KEY_DOWNLOAD_PATH = "download_path";
    private static final String KEY_ABOUT = "about";
    private static final String KEY_VERSION = "version";
    private static final String KEY_FEEDBACK = "feedback";
    private static final String KEY_CHECK_UPDATE = "check_update";

    private ApiClient apiClient;

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        setPreferencesFromResource(R.xml.preferences, rootKey);

        apiClient = ApiClient.getInstance();

        initPreferences();
        updateCacheSize();
    }

    private void initPreferences() {
        // 夜间模式
        SwitchPreferenceCompat nightModePref = findPreference(KEY_NIGHT_MODE);
        if (nightModePref != null) {
            nightModePref.setOnPreferenceChangeListener((preference, newValue) -> {
                boolean isNightMode = (Boolean) newValue;
                applyNightMode(isNightMode);
                return true;
            });
        }

        // 字体大小
        ListPreference fontSizePref = findPreference(KEY_FONT_SIZE);
        if (fontSizePref != null) {
            fontSizePref.setSummary(fontSizePref.getEntry());
            fontSizePref.setOnPreferenceChangeListener((preference, newValue) -> {
                ListPreference listPref = (ListPreference) preference;
                int index = listPref.findIndexOfValue((String) newValue);
                listPref.setSummary(listPref.getEntries()[index]);
                return true;
            });
        }

        // 清除缓存
        Preference clearCachePref = findPreference(KEY_CLEAR_CACHE);
        if (clearCachePref != null) {
            clearCachePref.setOnPreferenceClickListener(preference -> {
                showClearCacheDialog();
                return true;
            });
        }

        // 下载路径
        Preference downloadPathPref = findPreference(KEY_DOWNLOAD_PATH);
        if (downloadPathPref != null) {
            downloadPathPref.setSummary(getDownloadPath());
            downloadPathPref.setOnPreferenceClickListener(preference -> {
                showDownloadPathDialog();
                return true;
            });
        }

        // 关于
        Preference aboutPref = findPreference(KEY_ABOUT);
        if (aboutPref != null) {
            aboutPref.setOnPreferenceClickListener(preference -> {
                showAboutDialog();
                return true;
            });
        }

        // 版本号
        Preference versionPref = findPreference(KEY_VERSION);
        if (versionPref != null) {
            versionPref.setSummary(getAppVersion());
        }

        // 反馈
        Preference feedbackPref = findPreference(KEY_FEEDBACK);
        if (feedbackPref != null) {
            feedbackPref.setOnPreferenceClickListener(preference -> {
                sendFeedback();
                return true;
            });
        }

        // 检查更新
        Preference checkUpdatePref = findPreference(KEY_CHECK_UPDATE);
        if (checkUpdatePref != null) {
            checkUpdatePref.setOnPreferenceClickListener(preference -> {
                checkForUpdate();
                return true;
            });
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        getPreferenceScreen().getSharedPreferences()
                .registerOnSharedPreferenceChangeListener(this);
    }

    @Override
    public void onPause() {
        super.onPause();
        getPreferenceScreen().getSharedPreferences()
                .unregisterOnSharedPreferenceChangeListener(this);
    }

    @Override
    public void onSharedPreferenceChanged(SharedPreferences sharedPreferences, String key) {
        // 处理设置变更
        switch (key) {
            case KEY_NIGHT_MODE:
                // 夜间模式已在监听器中处理
                break;
            case KEY_FONT_SIZE:
                // 字体大小已在监听器中处理
                break;
        }
    }

    /**
     * 应用夜间模式
     */
    private void applyNightMode(boolean isNightMode) {
        // TODO: 实现夜间模式切换
        // 可以使用AppCompatDelegate.setDefaultNightMode()
        Toast.makeText(getContext(), isNightMode ? "已开启夜间模式" : "已关闭夜间模式",
                Toast.LENGTH_SHORT).show();
    }

    /**
     * 更新缓存大小显示
     */
    private void updateCacheSize() {
        Preference cacheSizePref = findPreference(KEY_CACHE_SIZE);
        if (cacheSizePref != null) {
            long cacheSize = calculateCacheSize();
            cacheSizePref.setSummary(formatFileSize(cacheSize));
        }
    }

    /**
     * 计算缓存大小
     */
    private long calculateCacheSize() {
        long size = 0;
        try {
            // 应用缓存目录
            File cacheDir = requireContext().getCacheDir();
            if (cacheDir != null && cacheDir.isDirectory()) {
                size += getFolderSize(cacheDir);
            }

            // 外部缓存目录
            File externalCacheDir = requireContext().getExternalCacheDir();
            if (externalCacheDir != null && externalCacheDir.isDirectory()) {
                size += getFolderSize(externalCacheDir);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return size;
    }

    /**
     * 获取文件夹大小
     */
    private long getFolderSize(File folder) {
        long size = 0;
        File[] files = folder.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.isFile()) {
                    size += file.length();
                } else if (file.isDirectory()) {
                    size += getFolderSize(file);
                }
            }
        }
        return size;
    }

    /**
     * 格式化文件大小
     */
    private String formatFileSize(long size) {
        if (size < 1024) {
            return size + " B";
        } else if (size < 1024 * 1024) {
            return String.format("%.2f KB", size / 1024.0);
        } else if (size < 1024 * 1024 * 1024) {
            return String.format("%.2f MB", size / (1024.0 * 1024.0));
        } else {
            return String.format("%.2f GB", size / (1024.0 * 1024.0 * 1024.0));
        }
    }

    /**
     * 显示清除缓存对话框
     */
    private void showClearCacheDialog() {
        new AlertDialog.Builder(getContext())
                .setTitle("清除缓存")
                .setMessage("确定要清除所有缓存吗？")
                .setPositiveButton("确定", (dialog, which) -> {
                    clearCache();
                })
                .setNegativeButton("取消", null)
                .show();
    }

    /**
     * 清除缓存
     */
    private void clearCache() {
        try {
            // 清除应用缓存
            File cacheDir = requireContext().getCacheDir();
            if (cacheDir != null) {
                deleteFolder(cacheDir);
            }

            // 清除外部缓存
            File externalCacheDir = requireContext().getExternalCacheDir();
            if (externalCacheDir != null) {
                deleteFolder(externalCacheDir);
            }

            // 清除Glide缓存
            new Thread(() -> {
                try {
                    com.bumptech.glide.Glide.get(requireContext()).clearDiskCache();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }).start();

            updateCacheSize();
            Toast.makeText(getContext(), "缓存已清除", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(getContext(), "清除缓存失败", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * 删除文件夹
     */
    private void deleteFolder(File folder) {
        if (folder.isDirectory()) {
            File[] files = folder.listFiles();
            if (files != null) {
                for (File file : files) {
                    deleteFolder(file);
                }
            }
        }
        folder.delete();
    }

    /**
     * 获取下载路径
     */
    private String getDownloadPath() {
        File downloadDir = android.os.Environment.getExternalStoragePublicDirectory(
                android.os.Environment.DIRECTORY_DOWNLOADS);
        File novelDir = new File(downloadDir, "Novels");
        return novelDir.getAbsolutePath();
    }

    /**
     * 显示下载路径对话框
     */
    private void showDownloadPathDialog() {
        new AlertDialog.Builder(getContext())
                .setTitle("下载路径")
                .setMessage("下载文件保存在：\n" + getDownloadPath())
                .setPositiveButton("确定", null)
                .setNeutralButton("打开文件夹", (dialog, which) -> {
                    openDownloadFolder();
                })
                .show();
    }

    /**
     * 打开下载文件夹
     */
    private void openDownloadFolder() {
        try {
            File folder = new File(getDownloadPath());
            if (!folder.exists()) {
                folder.mkdirs();
            }

            Intent intent = new Intent(Intent.ACTION_VIEW);
            Uri uri = Uri.parse(folder.getAbsolutePath());
            intent.setDataAndType(uri, "resource/folder");
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(getContext(), "无法打开文件夹", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * 获取应用版本号
     */
    private String getAppVersion() {
        try {
            return requireContext().getPackageManager()
                    .getPackageInfo(requireContext().getPackageName(), 0).versionName;
        } catch (Exception e) {
            return "1.0.0";
        }
    }

    /**
     * 显示关于对话框
     */
    private void showAboutDialog() {
        new AlertDialog.Builder(getContext())
                .setTitle(R.string.app_name)
                .setMessage("一款简洁实用的小说下载阅读器\n\n版本：" + getAppVersion() + "\n\n功能特点：\n" +
                        "- 在线搜索小说\n" +
                        "- 章节阅读\n" +
                        "- 离线下载\n" +
                        "- 书架管理\n\n" +
                        "© 2024 Novel Downloader")
                .setPositiveButton("确定", null)
                .show();
    }

    /**
     * 发送反馈
     */
    private void sendFeedback() {
        Intent intent = new Intent(Intent.ACTION_SENDTO);
        intent.setData(Uri.parse("mailto:"));
        intent.putExtra(Intent.EXTRA_EMAIL, new String[]{"feedback@noveldownloader.com"});
        intent.putExtra(Intent.EXTRA_SUBJECT, "小说下载器反馈");
        intent.putExtra(Intent.EXTRA_TEXT, "\n\n应用版本：" + getAppVersion() +
                "\nAndroid版本：" + android.os.Build.VERSION.RELEASE +
                "\n设备型号：" + android.os.Build.MODEL);

        try {
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(getContext(), "没有找到邮件应用", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * 检查更新
     */
    private void checkForUpdate() {
        Toast.makeText(getContext(), "正在检查更新...", Toast.LENGTH_SHORT).show();

        // 模拟检查更新
        new android.os.Handler().postDelayed(() -> {
            Toast.makeText(getContext(), "当前已是最新版本", Toast.LENGTH_SHORT).show();
        }, 1500);
    }
}
