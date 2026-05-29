package com.example.project1;

import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import java.util.Set;

public class HomeFragment extends Fragment {

    private TextView txtWifiState, txtWifiName;
    private Button btnSetHomeWifi, btnSimulateLeave;
    private LinearLayout checklistContainer;
    private SharedPreferences sharedPreferences, wifiPrefs;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        txtWifiState = view.findViewById(R.id.txtWifiState);
        txtWifiName = view.findViewById(R.id.txtWifiName);
        btnSetHomeWifi = view.findViewById(R.id.btnSetHomeWifi);
        btnSimulateLeave = view.findViewById(R.id.btnSimulateLeave);
        checklistContainer = view.findViewById(R.id.checklistContainer);

        sharedPreferences = getActivity().getSharedPreferences("ListPrefs", Context.MODE_PRIVATE);
        wifiPrefs = getActivity().getSharedPreferences("WifiPrefs", Context.MODE_PRIVATE);

        loadHomeData();

        btnSetHomeWifi.setOnClickListener(v -> {
            final EditText input = new EditText(getContext());
            input.setHint("กรอกชื่อ Wi-Fi ที่นี่");
            new AlertDialog.Builder(getContext())
                    .setTitle("ตั้งค่าสถานที่")
                    .setView(input)
                    .setPositiveButton("บันทึก", (dialog, which) -> {
                        String name = input.getText().toString();
                        txtWifiState.setText("เชื่อมต่อ Wi-Fi แล้ว");
                        txtWifiName.setText(name);
                        wifiPrefs.edit().putString("SavedWifiName", name).apply();
                    })
                    .show();
        });

        btnSimulateLeave.setOnClickListener(v -> {
            new AlertDialog.Builder(getContext()).setTitle("แจ้งเตือน").setMessage("สถานการณ์จำลองเรียบร้อย").show();
        });

        return view;
    }

    private void loadHomeData() {
        checklistContainer.removeAllViews();
        Set<String> savedItems = sharedPreferences.getStringSet("SavedListItems", null);
        String[] items = (savedItems != null) ? savedItems.toArray(new String[0]) : new String[]{"กุญแจ", "กระเป๋า"};
        for (String item : items) {
            CheckBox cb = new CheckBox(getContext());
            cb.setText(item);
            checklistContainer.addView(cb);
        }
        String savedWifi = wifiPrefs.getString("SavedWifiName", "ยังไม่ได้ตั้งค่า");
        txtWifiName.setText(savedWifi);
        if (!savedWifi.equals("ยังไม่ได้ตั้งค่า")) txtWifiState.setText("เชื่อมต่อ Wi-Fi แล้ว");
    }
}