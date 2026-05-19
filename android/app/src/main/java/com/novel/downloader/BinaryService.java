package com.novel.downloader;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;
import android.os.PowerManager;
import android.util.Log;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;

public class BinaryService extends Service {
    private static final String TAG = "BinaryService";
    private static final String CHANNEL_ID = "novel_downloader_service";
    private static final int NOTIFICATION_ID = 1;
    private static final String WEB_URL = "http://127.0.0.1:8080";
    
    private Process binaryProcess;
    private PowerManager.WakeLock wakeLock;
    private Thread monitorThread;
    
    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();
        acquireWakeLock();
    }
    
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        startForeground(NOTIFICATION_ID, buildNotification());
        
        if (binaryProcess == null) {
            startBinary();
        }
        
        return START_STICKY;
    }
    
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
    
    @Override
    public void onDestroy() {
        super.onDestroy();
        releaseWakeLock();
        stopBinary();
    }
    
    private void startBinary() {
        new Thread(() -> {
            try {
                // 复制二进制文件
                File binaryFile = new File(getFilesDir(), "tomato_downloader");
                if (!binaryFile.exists()) {
                    copyBinaryFromAssets(binaryFile);
                }
                
                // 设置可执行权限
                binaryFile.setExecutable(true, false);
                
                // 创建工作目录
                File workDir = new File(getFilesDir(), "novel_data");
                workDir.mkdirs();
                
                // 启动进程
                ProcessBuilder pb = new ProcessBuilder(binaryFile.getAbsolutePath());
                pb.directory(workDir);
                pb.environment().put("TOMATO_WEB_ADDR", "127.0.0.1:8080");
                pb.environment().put("HOME", workDir.getAbsolutePath());
                pb.redirectErrorStream(true);
                
                Log.i(TAG, "Starting binary...");
                binaryProcess = pb.start();
                
                // 读取输出
                BufferedReader reader = new BufferedReader(
                    new InputStreamReader(binaryProcess.getInputStream()));
                String line;
                while ((line = reader.readLine()) != null) {
                    Log.d(TAG, "Binary: " + line);
                    if (line.contains("Web UI listening")) {
                        notifyServiceReady();
                    }
                }
                
            } catch (Exception e) {
                Log.e(TAG, "Failed to start binary", e);
            }
        }).start();
        
        // 启动监控线程
        startMonitorThread();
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
        
        // 设置权限
        destFile.setReadable(true, false);
        destFile.setExecutable(true, false);
    }
    
    private void startMonitorThread() {
        monitorThread = new Thread(() -> {
            while (!Thread.isInterrupted()) {
                try {
                    Thread.sleep(5000);
                    
                    // 检查进程是否存活
                    if (binaryProcess != null) {
                        try {
                            binaryProcess.exitValue();
                            // 进程已退出，重启
                            Log.w(TAG, "Binary process exited, restarting...");
                            startBinary();
                            break;
                        } catch (IllegalThreadStateException e) {
                            // 进程仍在运行
                        }
                    }
                    
                    // 检查HTTP服务
                    if (!isServiceRunning()) {
                        Log.w(TAG, "HTTP service not responding");
                    }
                    
                } catch (InterruptedException e) {
                    break;
                }
            }
        });
        monitorThread.start();
    }
    
    private boolean isServiceRunning() {
        try {
            URL url = new URL(WEB_URL + "/api/config/full");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(3000);
            conn.setReadTimeout(3000);
            int responseCode = conn.getResponseCode();
            conn.disconnect();
            return responseCode == 200;
        } catch (Exception e) {
            return false;
        }
    }
    
    private void stopBinary() {
        if (monitorThread != null) {
            monitorThread.interrupt();
        }
        
        if (binaryProcess != null) {
            binaryProcess.destroy();
            try {
                binaryProcess.waitFor(5, java.util.concurrent.TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                binaryProcess.destroyForcibly();
            }
            binaryProcess = null;
        }
    }
    
    private void notifyServiceReady() {
        Intent intent = new Intent("BINARY_SERVICE_READY");
        intent.putExtra("url", WEB_URL);
        sendBroadcast(intent);
        
        // 更新通知
        NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        nm.notify(NOTIFICATION_ID, buildNotification());
    }
    
    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                "小说下载器服务",
                NotificationManager.IMPORTANCE_LOW
            );
            channel.setDescription("保持小说下载服务运行");
            NotificationManager nm = getSystemService(NotificationManager.class);
            nm.createNotificationChannel(channel);
        }
    }
    
    private Notification buildNotification() {
        Intent intent = new Intent(this, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(
            this, 0, intent, PendingIntent.FLAG_IMMUTABLE);
        
        String content = binaryProcess != null && isServiceRunning() 
            ? "服务运行中 - 点击打开" 
            : "正在启动服务...";
        
        return new Notification.Builder(this, CHANNEL_ID)
            .setContentTitle("番茄小说下载器")
            .setContentText(content)
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .build();
    }
    
    private void acquireWakeLock() {
        PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
        wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, TAG);
        wakeLock.acquire();
    }
    
    private void releaseWakeLock() {
        if (wakeLock != null && wakeLock.isHeld()) {
            wakeLock.release();
        }
    }
    
    public static boolean isRunning(Context context) {
        // 检查服务是否运行
        return false; // 简化实现
    }
}
