package com.example.project1;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import android.os.Build;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import com.google.android.material.switchmaterial.SwitchMaterial;
import java.util.Locale;
import android.content.res.Configuration;
import android.content.res.Resources;

public class SettingsFragment extends Fragment {

    public SettingsFragment() {}

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_settings, container, false);

        // 0. ระบบเปลี่ยนภาษา
        View btnChangeLanguage = view.findViewById(R.id.btnChangeLanguage);
        TextView txtCurrentLanguage = view.findViewById(R.id.txtCurrentLanguage);
        
        SharedPreferences langPrefs = requireActivity().getSharedPreferences("LangPrefs", Context.MODE_PRIVATE);
        String currentLang = langPrefs.getString("Language", "en");
        txtCurrentLanguage.setText(currentLang.equals("th") ? "ภาษาไทย" : "English");

        btnChangeLanguage.setOnClickListener(v -> {
            String[] languages = {"English", "ภาษาไทย"};
            new AlertDialog.Builder(requireContext())
                    .setTitle("Select Language")
                    .setItems(languages, (dialog, which) -> {
                        String langCode = (which == 1) ? "th" : "en";
                        langPrefs.edit().putString("Language", langCode).apply();
                        setLocale(langCode);
                        
                        // แสดง Toast แจ้งเตือน และรีสตาร์ทหน้าจอ
                        Toast.makeText(getContext(), "Language changed to " + languages[which], Toast.LENGTH_SHORT).show();
                        requireActivity().recreate();
                    })
                    .show();
        });

        // 1. Switch สำหรับเปิด/ปิด Service
        SwitchMaterial switchMonitoring = view.findViewById(R.id.switchMonitoring);
        SharedPreferences servicePrefs = requireActivity().getSharedPreferences("ServicePrefs", Context.MODE_PRIVATE);
        boolean isServiceActive = servicePrefs.getBoolean("IsActive", true);
        switchMonitoring.setChecked(isServiceActive);

        switchMonitoring.setOnCheckedChangeListener((buttonView, isChecked) -> {
            servicePrefs.edit().putBoolean("IsActive", isChecked).apply();
            Intent intent = new Intent(requireContext(), WifiService.class);
            if (isChecked) {
                requireActivity().startService(intent);
                Toast.makeText(getContext(), getString(R.string.monitoring_enabled), Toast.LENGTH_SHORT).show();
            } else {
                requireActivity().stopService(intent);
                Toast.makeText(getContext(), getString(R.string.monitoring_disabled), Toast.LENGTH_SHORT).show();
            }
        });

        // 2. ปุ่ม Reset Statistics
        view.findViewById(R.id.btnResetStats).setOnClickListener(v -> showConfirmDialog(
                getString(R.string.clear_stats), 
                getString(R.string.confirm) + "?", 
                this::resetStatistics));

        // 3. ปุ่ม Factory Reset App
        view.findViewById(R.id.btnResetAll).setOnClickListener(v -> showConfirmDialog(
                getString(R.string.factory_reset), 
                getString(R.string.confirm) + "?",
                this::factoryReset));

        // 4. ระบบจำลองไวไฟ (Simulator Mode)
        SwitchMaterial switchSimulator = view.findViewById(R.id.switchSimulator);
        SharedPreferences simPrefs = requireActivity().getSharedPreferences("SimulatorPrefs", Context.MODE_PRIVATE);
        switchSimulator.setChecked(simPrefs.getBoolean("IsSimMode", false));
        
        switchSimulator.setOnCheckedChangeListener((buttonView, isChecked) -> {
            simPrefs.edit().putBoolean("IsSimMode", isChecked).apply();
            if (isChecked) {
                Toast.makeText(getContext(), "Simulator Mode: ON", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(getContext(), "Simulator Mode: OFF", Toast.LENGTH_SHORT).show();
            }
        });

        return view;
    }

    private void setLocale(String langCode) {
        Locale locale = new Locale(langCode);
        Locale.setDefault(locale);
        Resources resources = getResources();
        Configuration config = resources.getConfiguration();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
            config.setLocale(locale);
        } else {
            config.locale = locale;
        }
        resources.updateConfiguration(config, resources.getDisplayMetrics());
    }

    private void showConfirmDialog(String title, String message, Runnable onConfirm) {
        new AlertDialog.Builder(requireContext())
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("Confirm", (dialog, which) -> onConfirm.run())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void resetStatistics() {
        SharedPreferences statsPrefs = requireActivity().getSharedPreferences("StatsPrefs", Context.MODE_PRIVATE);
        statsPrefs.edit().clear().apply();
        Toast.makeText(requireContext(), "Statistics cleared!", Toast.LENGTH_SHORT).show();
    }

    private void factoryReset() {
        // ล้างทุกไฟล์ Prefs
        requireActivity().getSharedPreferences("StatsPrefs", Context.MODE_PRIVATE).edit().clear().apply();
        requireActivity().getSharedPreferences("ListPrefs", Context.MODE_PRIVATE).edit().clear().apply();
        requireActivity().getSharedPreferences("WifiPrefs", Context.MODE_PRIVATE).edit().clear().apply();
        
        Toast.makeText(requireContext(), "App has been reset to factory settings", Toast.LENGTH_LONG).show();
    }
}
