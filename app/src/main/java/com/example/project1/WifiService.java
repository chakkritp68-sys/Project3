package com.example.project1;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.IBinder;
import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;

public class WifiService extends Service {
    private WifiReceiver wifiReceiver;
    private static final String CHANNEL_ID = "wifi_service_channel";

    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();
        
        // สร้างการแจ้งเตือนที่บอกว่าแอปกำลังทำงานอยู่เบื้องหลัง
        Notification notification = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("กำลังเฝ้าระวังทางออก")
                .setContentText("แอปจะแจ้งเตือนเมื่อคุณออกจากระยะ Wi-Fi")
                .setSmallIcon(android.R.drawable.ic_menu_mylocation)
                .build();

        // เริ่มต้นการทำงานแบบ Foreground
        startForeground(1, notification);

        // ลงทะเบียนตัวรับสัญญาณ Wi-Fi
        wifiReceiver = new WifiReceiver();
        IntentFilter filter = new IntentFilter();
        filter.addAction(ConnectivityManager.CONNECTIVITY_ACTION);
        filter.addAction(WifiManager.NETWORK_STATE_CHANGED_ACTION);
        filter.addAction(WifiManager.WIFI_STATE_CHANGED_ACTION);
        filter.addAction(WifiReceiver.ACTION_SIMULATED_CHANGE); 

        // สำหรับ Android 14+ ต้องระบุ FLAG_RECEIVER_EXPORTED หรือ NOT_EXPORTED
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(wifiReceiver, filter, Context.RECEIVER_EXPORTED);
        } else {
            registerReceiver(wifiReceiver, filter);
        }
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel serviceChannel = new NotificationChannel(
                    CHANNEL_ID,
                    "Wifi Monitoring Service",
                    NotificationManager.IMPORTANCE_LOW
            );
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(serviceChannel);
            }
        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        return START_STICKY; // สั่งให้ระบบเปิด Service ใหม่ถ้าถูกปิด
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (wifiReceiver != null) {
            unregisterReceiver(wifiReceiver);
        }
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
