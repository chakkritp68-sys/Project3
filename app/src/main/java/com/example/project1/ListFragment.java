package com.example.project1;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import java.util.HashSet;
import java.util.Set;

public class ListFragment extends Fragment {

    private LinearLayout listChecklistContainer;
    private Button btnListAddMore;
    private SharedPreferences sharedPreferences;
    private static final String PREF_NAME = "ListPrefs";
    private static final String KEY_LIST_ITEMS = "SavedListItems";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_list, container, false);

        listChecklistContainer = view.findViewById(R.id.listChecklistContainer);
        btnListAddMore = view.findViewById(R.id.btnListAddMore);

        sharedPreferences = getActivity().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);

        loadListFromDevice();

        btnListAddMore.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final EditText inputField = new EditText(getContext());
                inputField.setHint("ตัวอย่าง: ร่ม, หูฟัง, ยาประจำตัว");

                new AlertDialog.Builder(getContext())
                        .setTitle("➕ เพิ่มสิ่งของใหม่")
                        .setMessage("กรุณากรอกชื่อสิ่งของที่ต้องการตรวจเช็กก่อนออกจากบ้าน")
                        .setView(inputField)
                        .setPositiveButton("บันทึก", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                String itemText = inputField.getText().toString().trim();
                                if (!itemText.isEmpty()) {
                                    addChecklistItem(itemText);
                                    saveListToDevice();
                                    Toast.makeText(getContext(), "เพิ่มสำเร็จ: " + itemText, Toast.LENGTH_SHORT).show();
                                } else {
                                    Toast.makeText(getContext(), "กรุณากรอกชื่อสิ่งของก่อนครับ", Toast.LENGTH_SHORT).show();
                                }
                            }
                        })
                        .setNegativeButton("ยกเลิก", null)
                        .show();
            }
        });

        return view;
    }

    private void addChecklistItem(String text) {
        final CheckBox newBox = new CheckBox(getContext());
        newBox.setText(text);
        newBox.setTextSize(16);
        newBox.setTextColor(Color.parseColor("#1E293B"));
        newBox.setPadding(10, 20, 10, 20);

        // 🌟 ลูกเล่นเพิ่มเติม: เมื่อผู้ใช้กดติ๊กถูก ช่องจะเปลี่ยนเป็นไฮไลต์สีจางๆ ทันทีตามมิติของแบบดีไซน์
        newBox.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) {
                    newBox.setBackgroundColor(Color.parseColor("#F1F5F9")); // เปลี่ยนพื้นหลังเมื่อเลือก
                } else {
                    newBox.setBackgroundColor(Color.TRANSPARENT); // คืนค่าสีใสเมื่อยกเลิก
                }
            }
        });

        listChecklistContainer.addView(newBox);
    }

    private void saveListToDevice() {
        Set<String> itemSet = new HashSet<>();
        int childCount = listChecklistContainer.getChildCount();
        for (int i = 0; i < childCount; i++) {
            View child = listChecklistContainer.getChildAt(i);
            if (child instanceof CheckBox) {
                itemSet.add(((CheckBox) child).getText().toString());
            }
        }
        sharedPreferences.edit().putStringSet(KEY_LIST_ITEMS, itemSet).apply();
    }

    private void loadListFromDevice() {
        Set<String> savedItems = sharedPreferences.getStringSet(KEY_LIST_ITEMS, null);
        if (savedItems != null && !savedItems.isEmpty()) {
            for (String item : savedItems) {
                addChecklistItem(item);
            }
        } else {
            // ค่าเริ่มต้นตรงตามแบบ Prototype เป๊ะๆ
            addChecklistItem("กุญแจ");
            addChecklistItem("กระเป๋า");
            addChecklistItem("งานส่ง");
        }
    }
}