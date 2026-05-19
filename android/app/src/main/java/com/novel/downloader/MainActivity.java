package com.novel.downloader;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.view.View;
import android.widget.FrameLayout;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.novel.downloader.fragment.HomeFragment;
import com.novel.downloader.fragment.LibraryFragment;
import com.novel.downloader.fragment.DownloadFragment;
import com.novel.downloader.fragment.SettingsFragment;

public class MainActivity extends AppCompatActivity {
    private FrameLayout container;
    private BottomNavigationView bottomNav;
    private BroadcastReceiver serviceReceiver;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        
        initViews();
        setupBottomNav();
        startBinaryService();
        
        // 默认显示首页
        if (savedInstanceState == null) {
            switchFragment(new HomeFragment());
        }
    }
    
    private void initViews() {
        container = findViewById(R.id.container);
        bottomNav = findViewById(R.id.bottom_nav);
    }
    
    private void setupBottomNav() {
        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                switchFragment(new HomeFragment());
                return true;
            } else if (itemId == R.id.nav_library) {
                switchFragment(new LibraryFragment());
                return true;
            } else if (itemId == R.id.nav_download) {
                switchFragment(new DownloadFragment());
                return true;
            } else if (itemId == R.id.nav_settings) {
                switchFragment(new SettingsFragment());
                return true;
            }
            return false;
        });
    }
    
    private void switchFragment(Fragment fragment) {
        getSupportFragmentManager()
            .beginTransaction()
            .replace(R.id.container, fragment)
            .commit();
    }
    
    private void startBinaryService() {
        Intent serviceIntent = new Intent(this, BinaryService.class);
        startForegroundService(serviceIntent);
        
        // 监听服务启动完成
        serviceReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                if ("BINARY_SERVICE_READY".equals(intent.getAction())) {
                    // 服务已就绪，可以开始调用 API
                }
            }
        };
        registerReceiver(serviceReceiver, new IntentFilter("BINARY_SERVICE_READY"));
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (serviceReceiver != null) {
            unregisterReceiver(serviceReceiver);
        }
    }
}
