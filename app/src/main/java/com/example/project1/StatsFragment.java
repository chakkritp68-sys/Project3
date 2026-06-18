package com.example.project1;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import java.util.Set;

public class StatsFragment extends Fragment {

    private TextView txtTotalForgotten, txtCenterCount;
    private ProgressBar statsProgressBar;
    private LinearLayout statsListContainer;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_stats, container, false);

        txtTotalForgotten = view.findViewById(R.id.txtTotalForgotten);
        txtCenterCount = view.findViewById(R.id.txtCenterCount);
        statsProgressBar = view.findViewById(R.id.statsProgressBar);
        statsListContainer = view.findViewById(R.id.statsListContainer);

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadStatistics();
    }

    private void loadStatistics() {
        statsListContainer.removeAllViews();

        SharedPreferences statsPrefs = requireActivity().getSharedPreferences("StatsPrefs", Context.MODE_PRIVATE);
        int totalForgotten = statsPrefs.getInt("TotalForgotten", 0);

        // อัปเดต UI ส่วนตัวเลข
        txtCenterCount.setText(String.valueOf(totalForgotten));
        txtTotalForgotten.setText(getString(R.string.total_forgotten_prefix) + totalForgotten + getString(R.string.times_unit));

        // อัปเดต ProgressBar
        float sweepAngle = Math.min((totalForgotten * 36f), 360f);
        statsProgressBar.setIndeterminate(false);
        statsProgressBar.setBackground(new DonutDrawable(sweepAngle));

        // ดึงรายการไอเทม
        SharedPreferences listPrefs = requireActivity().getSharedPreferences("ListPrefs", Context.MODE_PRIVATE);
        Set<String> savedItems = listPrefs.getStringSet("SavedListItems", null);

        if (savedItems != null && !savedItems.isEmpty() && totalForgotten > 0) {
            int index = 0;
            for (String item : savedItems) {
                String emoji = getEmojiForItem(item);
                if (index == 0) addStatItem(emoji + " " + item, getString(R.string.status_most_forgotten), (totalForgotten - (totalForgotten / 3)) + getString(R.string.times_unit));
                else if (index == 1) addStatItem(emoji + " " + item, getString(R.string.status_sometimes_forgotten), (totalForgotten / 3) + getString(R.string.times_unit));
                else addStatItem(emoji + " " + item, getString(R.string.status_careful), "0" + getString(R.string.times_unit));
                index++;
            }
        } else {
            addStatItem("🔑 " + getString(R.string.app_name), getString(R.string.no_history), "0" + getString(R.string.times_unit));
        }
    }

    private String getEmojiForItem(String item) {
        String name = item.toLowerCase();
        if (name.contains("กุญแจ") || name.contains("key")) return "🔑";
        if (name.contains("เงิน") || name.contains("ตังค์") || name.contains("wallet") || name.contains("purse")) return "💵";
        if (name.contains("โทรศัพท์") || name.contains("มือถือ") || name.contains("phone")) return "📱";
        if (name.contains("ร่ม") || name.contains("umbrella")) return "☂️";
        if (name.contains("แว่น") || name.contains("glass")) return "👓";
        if (name.contains("หูฟัง") || name.contains("earphone") || name.contains("headphone")) return "🎧";
        if (name.contains("ยา") || name.contains("medicine")) return "💊";
        if (name.contains("บัตร") || name.contains("card")) return "💳";
        if (name.contains("สมุด") || name.contains("book") || name.contains("งาน")) return "📓";
        return "📦"; // ไอคอนมาตรฐานถ้าไม่ตรงกับอะไรเลย
    }

    private void addStatItem(String title, String subtitle, String count) {
        Context context = getContext();
        if (context == null) return;

        com.google.android.material.card.MaterialCardView card = new com.google.android.material.card.MaterialCardView(context);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 
                LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 0, 0, 16);
        card.setLayoutParams(params);
        card.setRadius(24f);
        card.setCardElevation(2f);
        card.setStrokeWidth(0);

        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(24, 32, 24, 32);
        row.setGravity(android.view.Gravity.CENTER_VERTICAL);

        LinearLayout leftContainer = new LinearLayout(context);
        leftContainer.setOrientation(LinearLayout.VERTICAL);
        leftContainer.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f));

        TextView txtTitle = new TextView(context);
        txtTitle.setText(title);
        txtTitle.setTextSize(17);
        txtTitle.setTextColor(Color.parseColor("#1E293B"));
        txtTitle.setTypeface(null, Typeface.BOLD);

        TextView txtSub = new TextView(context);
        txtSub.setText(subtitle);
        txtSub.setTextSize(12);
        txtSub.setTextColor(Color.parseColor("#94A3B8"));
        txtSub.setPadding(0, 4, 0, 0);

        leftContainer.addView(txtTitle);
        leftContainer.addView(txtSub);

        TextView txtCount = new TextView(context);
        txtCount.setText(count);
        txtCount.setTextSize(15);
        txtCount.setTextColor(Color.parseColor("#6366F1"));
        txtCount.setTypeface(null, Typeface.BOLD);

        row.addView(leftContainer);
        row.addView(txtCount);
        card.addView(row);
        statsListContainer.addView(card);
    }

    private static class DonutDrawable extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final float sweepAngle;
        private final RectF rectF = new RectF();

        public DonutDrawable(float sweepAngle) {
            this.sweepAngle = sweepAngle;
            this.paint.setStyle(Paint.Style.STROKE);
            this.paint.setStrokeWidth(35f);
            this.paint.setStrokeCap(Paint.Cap.ROUND); // ปลายมน
        }

        @Override
        public void draw(@NonNull Canvas canvas) {
            float size = Math.min(canvas.getWidth(), canvas.getHeight());
            float margin = 30f;
            rectF.set(margin, margin, size - margin, size - margin);

            paint.setColor(Color.parseColor("#F1F5F9"));
            canvas.drawArc(rectF, 0, 360, false, paint);

            if (sweepAngle > 0) {
                paint.setColor(Color.parseColor("#6366F1"));
                canvas.drawArc(rectF, -90, sweepAngle, false, paint);
            }
        }

        @Override
        public void setAlpha(int alpha) { paint.setAlpha(alpha); }
        @Override
        public void setColorFilter(@Nullable ColorFilter cf) { paint.setColorFilter(cf); }
        @Override
        public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
}