package com.example.project1;

import android.app.AlertDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import java.util.Set;

public class HomeFragment extends Fragment {

    private TextView txtWifiState;
    private View btnSetHomeWifi;
    private LinearLayout checklistContainer;
    private SharedPreferences sharedPreferences, wifiPrefs;

    private final BroadcastReceiver wifiStatusReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            loadHomeData();
        }
    };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);
        txtWifiState = view.findViewById(R.id.txtWifiState);
        btnSetHomeWifi = view.findViewById(R.id.btnSetHomeWifi);
        checklistContainer = view.findViewById(R.id.checklistContainer);
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Context context = getContext();
        if (context != null) {
            sharedPreferences = context.getSharedPreferences("ListPrefs", Context.MODE_PRIVATE);
            wifiPrefs = context.getSharedPreferences("WifiPrefs", Context.MODE_PRIVATE);
        }
        loadHomeData();
        if (btnSetHomeWifi != null) {
            btnSetHomeWifi.setOnClickListener(v -> handleWifiButtonClick());
        }
    }

    private void handleWifiButtonClick() {
        Context context = getContext();
        if (context == null || wifiPrefs == null) return;

        SharedPreferences simPrefs = context.getSharedPreferences("SimulatorPrefs", Context.MODE_PRIVATE);
        boolean isSimMode = simPrefs.getBoolean("IsSimMode", false);

        if (isSimMode) {
            String[] mockWifis = {"🏠 Home_WiFi_5G", "🏢 Office_Secure", "☕ Starbucks_Free_WiFi", "📱 My_Hotspot"};
            new AlertDialog.Builder(context)
                    .setTitle("Select Mock WiFi (Simulator)")
                    .setItems(mockWifis, (dialog, which) -> {
                        String selectedSsid = mockWifis[which];
                        String savedHome = wifiPrefs.getString("SavedWifiName", "");

                        if (savedHome.isEmpty()) {
                            // ถ้ายังไม่มีบ้าน ให้บันทึกอันนี้เป็นบ้านถาวร
                            saveWifiLocation(selectedSsid);
                        }
                        
                        // อัปเดต "สถานะปัจจุบันที่กำลังต่ออยู่" ในโหมดจำลอง
                        simPrefs.edit().putString("SimCurrentSsid", selectedSsid).apply();
                        
                        // ส่งสัญญาณแจ้งให้ Receiver ตรวจสอบ
                        Intent intent = new Intent(context, WifiReceiver.class);
                        intent.setAction(WifiReceiver.ACTION_SIMULATED_CHANGE);
                        context.sendBroadcast(intent);
                        
                        loadHomeData();
                        Toast.makeText(context, "Simulator: " + selectedSsid, Toast.LENGTH_SHORT).show();
                    })
                    .show();
        } else {
            // โหมดปกติ
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                startActivityForResult(new Intent(android.provider.Settings.Panel.ACTION_INTERNET_CONNECTIVITY), 999);
            } else {
                startActivity(new Intent(android.provider.Settings.ACTION_WIFI_SETTINGS));
            }
        }
    }

    private void saveWifiLocation(String ssid) {
        if (wifiPrefs != null) {
            wifiPrefs.edit().putString("SavedWifiName", ssid).apply();
        }
        Context context = getContext();
        if (context != null) {
            // ตั้งค่าให้แอปเริ่มเฝ้าระวังทันที
            context.getSharedPreferences("StatsPrefs", Context.MODE_PRIVATE)
                    .edit().putBoolean("WasConnectedToHome", true).apply();
        }
    }

    @Override
    public void onStart() {
        super.onStart();
        Context context = getContext();
        if (context != null) {
            IntentFilter filter = new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION);
            context.registerReceiver(wifiStatusReceiver, filter);
        }
    }

    @Override
    public void onStop() {
        super.onStop();
        try { requireContext().unregisterReceiver(wifiStatusReceiver); } catch (Exception ignored) {}
    }

    private String getCurrentSsid(Context context) {
        WifiManager wm = (WifiManager) context.getApplicationContext().getSystemService(Context.WIFI_SERVICE);
        WifiInfo info = wm.getConnectionInfo();
        if (info != null) {
            String ssid = info.getSSID();
            if (ssid != null && ssid.startsWith("\"") && ssid.endsWith("\"")) {
                ssid = ssid.substring(1, ssid.length() - 1);
            }
            return ssid != null ? ssid : "";
        }
        return "";
    }

    private void loadHomeData() {
        Context context = getContext();
        if (context == null || checklistContainer == null || sharedPreferences == null || wifiPrefs == null) return;

        // 1. Checklist
        checklistContainer.removeAllViews();
        Set<String> savedItems = sharedPreferences.getStringSet("SavedListItems", null);
        String[] items = (savedItems != null) ? savedItems.toArray(new String[0]) : new String[]{"กุญแจ", "กระเป๋า"};
        Set<String> checkedItems = sharedPreferences.getStringSet("CheckedItems", new java.util.HashSet<>());

        for (String item : items) {
            com.google.android.material.card.MaterialCardView card = new com.google.android.material.card.MaterialCardView(context);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
            params.setMargins(0, 0, 0, 12);
            card.setLayoutParams(params);
            card.setRadius(24f);
            card.setCardElevation(2f);
            CheckBox cb = new CheckBox(context);
            cb.setText(item);
            cb.setPadding(24, 32, 24, 32);
            cb.setChecked(checkedItems.contains(item));
            cb.setOnCheckedChangeListener((bv, isChecked) -> {
                Set<String> currentChecked = new java.util.HashSet<>(sharedPreferences.getStringSet("CheckedItems", new java.util.HashSet<>()));
                if (isChecked) currentChecked.add(item); else currentChecked.remove(item);
                sharedPreferences.edit().putStringSet("CheckedItems", currentChecked).apply();
            });
            card.addView(cb);
            checklistContainer.addView(card);
        }

        // 2. WiFi Status
        SharedPreferences simPrefs = context.getSharedPreferences("SimulatorPrefs", Context.MODE_PRIVATE);
        boolean isSimMode = simPrefs.getBoolean("IsSimMode", false);
        String savedHome = wifiPrefs.getString("SavedWifiName", "");
        String currentSsid = isSimMode ? simPrefs.getString("SimCurrentSsid", "") : getCurrentSsid(context);
        View indicator = getView() != null ? getView().findViewById(R.id.statusIndicator) : null;

        if (currentSsid.isEmpty() || currentSsid.equals("<unknown ssid>")) {
            txtWifiState.setText(getString(R.string.status_not_connected));
            txtWifiState.setTextColor(android.graphics.Color.parseColor("#F43F5E"));
            if (indicator != null) indicator.setBackgroundTintList(android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#FFF1F2")));
        } else if (currentSsid.equals(savedHome)) {
            txtWifiState.setText(getString(R.string.status_connected));
            txtWifiState.setTextColor(android.graphics.Color.parseColor("#10B981"));
            if (indicator != null) indicator.setBackgroundTintList(android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#ECFDF5")));
        } else {
            // กรณีเชื่อมไวไฟอื่น (หรือสลับใน Simulator)
            txtWifiState.setText("Connected to " + currentSsid);
            txtWifiState.setTextColor(android.graphics.Color.parseColor("#6366F1"));
            if (indicator != null) indicator.setBackgroundTintList(android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#EEF2FF")));
        }
    }
}
