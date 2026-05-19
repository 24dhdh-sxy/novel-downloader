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
    private static final String CHANNEL_ID = "novel_downloader";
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
                File binaryFile = new File(getFilesDir(), "tomato_downloader");
                if (!binaryFile.exists()) {
                    copyBinaryFromAssets(binaryFile);
                }
                
                binaryFile.setExecutable(true, false);
                
                File workDir = new File(getFilesDir(), "novel_data");
                workDir.mkdirs();
                
                ProcessBuilder pb = new ProcessBuilder(binaryFile.getAbsolutePath());
                pb.directory(workDir);
                pb.environment().put("TOMATO_WEB_ADDR", "127.0.0.1:8080");
                pb.environment().put("HOME", workDir.getAbsolutePath());
                pb.redirectErrorStream(true);
                
                Log.i(TAG, "Starting binary...");
                binaryProcess = pb.start();
                
                BufferedReader reader = new BufferedReader(
                    new InputStreamReader(binaryProcess.getInputStream()));
                String line;
                while ((line = reader.readLine()) != null) {
                    Log.d(TAG, "Binary: " + line);
                    // 检测 Web UI 启动
                    if (line.contains("Web UI") || line.contains("listening") || line.contains("Listening")) {
                        Log.i(TAG, "Web UI detected!");
                        notifyServiceReady();
                    }
                }
                
            } catch (Exception e) {
                Log.e(TAG, "Failed to start binary", e);
            }
        }).start();
        
        // 启动就绪检测线程
        startReadyCheckThread();
        startMonitorThread();
    }
    
    private void startReadyCheckThread() {
        new Thread(() -> {
            for (int i = 0; i < 30; i++) { // 最多等90秒
                try {
                    Thread.sleep(3000);
                    if (isHttpServerRunning()) {
                        Log.i(TAG, "HTTP server is ready!");
                        notifyServiceReady();
                        return;
                    }
                } catch (InterruptedException e) {
                    return;
                }
            }
            Log.w(TAG, "HTTP server did not start in time");
        }).start();
    }
    
    private boolean isHttpServerRunning() {
        try {
            URL url = new URL(WEB_URL);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(2000);
            conn.setReadTimeout(2000);
            conn.setRequestMethod("GET");
            int code = conn.getResponseCode();
            conn.disconnect();
            return code == 200;
        } catch (Exception e) {
            return false;
        }
    }
    
    private void notifyServiceReady() {
        Intent intent = new Intent("BINARY_SERVICE_READY");
        intent.putExtra("url", WEB_URL);
        sendBroadcast(intent);
        Log.i(TAG, "Broadcast BINARY_SERVICE_READY sent");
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
        destFile.setExecutable(true, false);
    }
    
    private void startMonitorThread() {
        monitorThread = new Thread(() -> {
            while (!Thread.currentThread().isInterrupted()) {
                try {
                    Thread.sleep(5000);
                    
                    if (binaryProcess != null) {
                        try {
                            binaryProcess.exitValue();
                            Log.w(TAG, "Binary process exited, restarting...");
                            startBinary();
                            break;
                        } catch (IllegalThreadStateException e) {
                            // Process still running
                        }
                    }
                    
                } catch (InterruptedException e) {
                    break;
                }
            }
        });
        monitorThread.start();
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
    
    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                "小说下载器",
                NotificationManager.IMPORTANCE_LOW
            );
            channel.setDescription("保持服务运行");
            NotificationManager nm = getSystemService(NotificationManager.class);
            nm.createNotificationChannel(channel);
        }
    }
    
    private Notification buildNotification() {
        Intent intent = new Intent(this, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(
            this, 0, intent, PendingIntent.FLAG_IMMUTABLE);
        
        return new Notification.Builder(this, CHANNEL_ID)
            .setContentTitle("番茄小说下载器")
            .setContentText("服务运行中")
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
}
