package com.novel.downloader;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import android.util.Log;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;

public class BinaryService extends Service {
    private static final String TAG = "BinaryService";
    private Process binaryProcess;
    private String webUrl = "http://127.0.0.1:8080";
    
    @Override
    public void onCreate() {
        super.onCreate();
        startBinary();
    }
    
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        return START_STICKY;
    }
    
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
    
    @Override
    public void onDestroy() {
        super.onDestroy();
        if (binaryProcess != null) {
            binaryProcess.destroy();
        }
    }
    
    private void startBinary() {
        new Thread(() -> {
            try {
                // 复制二进制文件到可执行目录
                File binaryFile = new File(getFilesDir(), "tomato_downloader");
                if (!binaryFile.exists()) {
                    copyBinaryFromAssets(binaryFile);
                }
                
                // 设置可执行权限
                binaryFile.setExecutable(true);
                
                // 启动二进制文件
                ProcessBuilder pb = new ProcessBuilder(binaryFile.getAbsolutePath());
                pb.environment().put("TOMATO_WEB_ADDR", "127.0.0.1:8080");
                pb.redirectErrorStream(true);
                
                binaryProcess = pb.start();
                
                // 等待 Web UI 启动
                Thread.sleep(2000);
                
                // 检查服务是否启动
                if (isServerRunning()) {
                    Log.i(TAG, "Web UI started at " + webUrl);
                    notifyWebUIReady();
                }
                
                // 读取输出日志
                BufferedReader reader = new BufferedReader(
                    new InputStreamReader(binaryProcess.getInputStream()));
                String line;
                while ((line = reader.readLine()) != null) {
                    Log.i(TAG, line);
                }
                
            } catch (Exception e) {
                Log.e(TAG, "Failed to start binary: " + e.getMessage());
            }
        }).start();
    }
    
    private void copyBinaryFromAssets(File destFile) throws IOException {
        InputStream is = getAssets().open("tomato_downloader");
        FileOutputStream os = new FileOutputStream(destFile);
        byte[] buffer = new byte[8192];
        int len;
        while ((len = is.read(buffer)) != -1) {
            os.write(buffer, 0, len);
        }
        os.close();
        is.close();
    }
    
    private boolean isServerRunning() {
        for (int i = 0; i < 10; i++) {
            try {
                URL url = new URL(webUrl);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setConnectTimeout(1000);
                conn.connect();
                conn.disconnect();
                return true;
            } catch (Exception e) {
                try { Thread.sleep(1000); } catch (InterruptedException ie) {}
            }
        }
        return false;
    }
    
    private void notifyWebUIReady() {
        Intent intent = new Intent("WEB_UI_READY");
        intent.putExtra("url", webUrl);
        sendBroadcast(intent);
    }
    
    public static String getWebUrl() {
        return "http://127.0.0.1:8080";
    }
}
