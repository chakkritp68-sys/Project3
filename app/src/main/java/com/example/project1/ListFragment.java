package com.example.project1;

import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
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

        sharedPreferences = requireActivity().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);

        loadListFromDevice();

        btnListAddMore.setOnClickListener(v -> showAddDialog());

        return view;
    }

    private void showAddDialog() {
        final EditText inputField = new EditText(requireContext());
        inputField.setHint(getString(R.string.add_item_hint));

        new AlertDialog.Builder(requireContext())
                .setTitle(getString(R.string.add_item_title))
                .setMessage(getString(R.string.add_item_msg))
                .setView(inputField)
                .setPositiveButton(getString(R.string.save), (dialog, which) -> {
                    String itemText = inputField.getText().toString().trim();
                    if (!itemText.isEmpty()) {
                        addChecklistItem(itemText);
                        saveListToDevice();
                    }
                })
                .setNegativeButton(getString(R.string.cancel), null)
                .show();
    }

    private void addChecklistItem(String text) {
        com.google.android.material.card.MaterialCardView card = new com.google.android.material.card.MaterialCardView(requireContext());
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 
                LinearLayout.LayoutParams.WRAP_CONTENT);
        cardParams.setMargins(0, 0, 0, 20);
        card.setLayoutParams(cardParams);
        card.setRadius(32f);
        card.setCardElevation(4f);
        card.setStrokeWidth(0);
        card.setCardBackgroundColor(Color.WHITE);

        final CheckBox newBox = new CheckBox(requireContext());
        newBox.setText(text);
        newBox.setTextSize(17);
        newBox.setTypeface(null, android.graphics.Typeface.BOLD);
        newBox.setTextColor(Color.parseColor("#1E293B"));
        newBox.setPadding(32, 40, 32, 40);
        newBox.setButtonTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#6366F1")));

        newBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            card.setAlpha(isChecked ? 0.5f : 1.0f);
        });

        newBox.setOnLongClickListener(v -> {
            new AlertDialog.Builder(requireContext())
                    .setTitle(getString(R.string.delete_item_title))
                    .setMessage(getString(R.string.delete_item_msg, text))
                    .setPositiveButton(getString(R.string.delete), (dialog, which) -> {
                        listChecklistContainer.removeView(card);
                        saveListToDevice();
                    })
                    .setNegativeButton(getString(R.string.cancel), null)
                    .show();
            return true;
        });

        card.addView(newBox);
        listChecklistContainer.addView(card);
    }

    private void saveListToDevice() {
        Set<String> itemSet = new HashSet<>();
        for (int i = 0; i < listChecklistContainer.getChildCount(); i++) {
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
            addChecklistItem("กุญแจ");
            addChecklistItem("กระเป๋า");
            addChecklistItem("งานส่ง");
        }
    }
}