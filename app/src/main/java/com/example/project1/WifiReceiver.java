package com.example.project1;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Build;
import androidx.core.app.NotificationCompat;

public class WifiReceiver extends BroadcastReceiver {
    public static final String ACTION_SIMULATED_CHANGE = "com.example.project1.SIMULATED_WIFI_CHANGE";

    @Override
    public void onReceive(Context context, Intent intent) {
        SharedPreferences wifiPrefs = context.getSharedPreferences("WifiPrefs", Context.MODE_PRIVATE);
        String savedWifi = wifiPrefs.getString("SavedWifiName", "");

        if (savedWifi.isEmpty() || savedWifi.equals("ยังไม่ได้ตั้งค่า")) return;

        SharedPreferences simPrefs = context.getSharedPreferences("SimulatorPrefs", Context.MODE_PRIVATE);
        boolean isSimMode = simPrefs.getBoolean("IsSimMode", false);

        boolean isConnectedToHome = false;
        boolean ssidIsUnknown = false;

        if (isSimMode) {
            // โหมดจำลอง
            String simSsid = simPrefs.getString("SimCurrentSsid", "");
            if (!simSsid.isEmpty() && simSsid.equals(savedWifi)) {
                isConnectedToHome = true;
            }
        } else {
            // โหมดปกติ
            WifiManager wifiManager = (WifiManager) context.getApplicationContext().getSystemService(Context.WIFI_SERVICE);
            ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
            NetworkInfo ni = cm.getActiveNetworkInfo();

            if (wifiManager.isWifiEnabled() && ni != null && ni.isConnected() && ni.getType() == ConnectivityManager.TYPE_WIFI) {
                WifiInfo info = wifiManager.getConnectionInfo();
                if (info != null) {
                    String ssid = info.getSSID();
                    if (ssid != null) {
                        if (ssid.equals("<unknown ssid>") || ssid.equals("0x")) {
                            ssidIsUnknown = true;
                        } else {
                            if (ssid.startsWith("\"") && ssid.endsWith("\"")) {
                                ssid = ssid.substring(1, ssid.length() - 1);
                            }
                            if (ssid.equals(savedWifi)) {
                                isConnectedToHome = true;
                            }
                        }
                    }
                }
            }
        }

        SharedPreferences statsPrefs = context.getSharedPreferences("StatsPrefs", Context.MODE_PRIVATE);
        boolean wasHome = statsPrefs.getBoolean("WasConnectedToHome", false);

        if (ssidIsUnknown) return;

        if (wasHome && !isConnectedToHome) {
            sendNotification(context);
            statsPrefs.edit().putBoolean("WasConnectedToHome", false).apply();
        } else if (isConnectedToHome) {
            statsPrefs.edit().putBoolean("WasConnectedToHome", true).apply();
        }
    }

    private void sendNotification(Context context) {
        String channelId = "urgent_v5"; // เปลี่ยน ID ใหม่เพื่อให้ระบบเด้งแจ้งเตือนแน่นอน
        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(channelId, "Safety Alert", NotificationManager.IMPORTANCE_HIGH);
            channel.enableVibration(true);
            channel.setLockscreenVisibility(NotificationCompat.VISIBILITY_PUBLIC);
            manager.createNotificationChannel(channel);
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, channelId)
                .setSmallIcon(android.R.drawable.ic_dialog_alert)
                .setContentTitle("ลืมของหรือเปล่า?")
                .setContentText("คุณออกจาก Wi-Fi บ้านแล้ว อย่าลืมเช็กของที่ต้องพกไปนะ!")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setDefaults(NotificationCompat.DEFAULT_ALL)
                .setAutoCancel(true);

        manager.notify(101, builder.build());

        // บันทึกสถิติ
        SharedPreferences statsPrefs = context.getSharedPreferences("StatsPrefs", Context.MODE_PRIVATE);
        int total = statsPrefs.getInt("TotalForgotten", 0);
        statsPrefs.edit().putInt("TotalForgotten", total + 1).apply();
    }
}