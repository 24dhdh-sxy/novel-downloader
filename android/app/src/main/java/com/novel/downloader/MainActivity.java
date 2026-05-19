package com.novel.downloader;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        
        // 启动二进制服务
        startService(new Intent(this, BinaryService.class));
        
        EditText searchInput = findViewById(R.id.search_input);
        Button searchBtn = findViewById(R.id.search_btn);
        
        searchBtn.setOnClickListener(v -> {
            String keyword = searchInput.getText().toString().trim();
            if (keyword.isEmpty()) {
                Toast.makeText(this, "请输入搜索关键词", Toast.LENGTH_SHORT).show();
                return;
            }
            Toast.makeText(this, "搜索: " + keyword, Toast.LENGTH_SHORT).show();
        });
    }
}
