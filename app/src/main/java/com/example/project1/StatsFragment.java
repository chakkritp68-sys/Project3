package com.example.project1;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.Typeface;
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

        SharedPreferences statsPrefs = getActivity().getSharedPreferences("StatsPrefs", Context.MODE_PRIVATE);
        int totalForgotten = statsPrefs.getInt("TotalForgotten", 0);

        txtCenterCount.setText(String.valueOf(totalForgotten));
        txtTotalForgotten.setText("รวมลืมทั้งหมด " + totalForgotten + " ครั้ง");

        float sweepAngle = Math.min((totalForgotten * 36f), 360f);
        statsProgressBar.setIndeterminate(false);
        statsProgressBar.setBackground(new DonutDrawable(sweepAngle));

        SharedPreferences listPrefs = getActivity().getSharedPreferences("ListPrefs", Context.MODE_PRIVATE);
        java.util.Set<String> savedItems = listPrefs.getStringSet("SavedListItems", null);

        if (savedItems != null && !savedItems.isEmpty() && totalForgotten > 0) {
            int index = 0;
            for (String item : savedItems) {
                if (index == 0) {
                    addStatItem("🔑 " + item, "ลืมบ่อยที่สุด", (totalForgotten - (totalForgotten / 3)) + " ครั้ง");
                } else if (index == 1) {
                    addStatItem("📦 " + item, "ลืมบางครั้ง", (totalForgotten / 3) + " ครั้ง");
                } else {
                    addStatItem("• " + item, "ระมัดระวังดี", "0 ครั้ง");
                }
                index++;
            }
        } else {
            addStatItem("🔑 กุญแจห้อง", "ไม่มีประวัติการลืม", "0 ครั้ง");
            addStatItem("💵 กระเป๋าสตางค์", "ไม่มีประวัติการลืม", "0 ครั้ง");
        }
    }

    private void addStatItem(String title, String subtitle, String count) {
        LinearLayout row = new LinearLayout(getContext());
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(16, 24, 16, 24);
        row.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));

        LinearLayout leftContainer = new LinearLayout(getContext());
        leftContainer.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams leftParams = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f);
        leftContainer.setLayoutParams(leftParams);

        TextView txtTitle = new TextView(getContext());
        txtTitle.setText(title);
        txtTitle.setTextSize(16);
        txtTitle.setTextColor(Color.parseColor("#1E293B"));
        txtTitle.setTypeface(null, Typeface.BOLD);

        TextView txtSub = new TextView(getContext());
        txtSub.setText(subtitle);
        txtSub.setTextSize(12);
        txtSub.setTextColor(Color.parseColor("#94A3B8"));
        txtSub.setPadding(0, 4, 0, 0);

        leftContainer.addView(txtTitle);
        leftContainer.addView(txtSub);

        TextView txtCount = new TextView(getContext());
        txtCount.setText(count);
        txtCount.setTextSize(15);
        txtCount.setTextColor(Color.parseColor("#EF4444"));
        txtCount.setTypeface(null, Typeface.BOLD);

        row.addView(leftContainer);
        row.addView(txtCount);

        statsListContainer.addView(row);
    }

    private static class DonutDrawable extends Drawable {
        private final Paint paint;
        private final float sweepAngle;
        private final RectF rectF;

        public DonutDrawable(float sweepAngle) {
            this.sweepAngle = sweepAngle;
            this.paint = new Paint();
            this.paint.setAntiAlias(true);
            this.paint.setStyle(Paint.Style.STROKE);
            this.paint.setStrokeWidth(30f);
            this.rectF = new RectF();
        }

        @Override
        public void draw(@NonNull Canvas canvas) {
            float size = Math.min(canvas.getWidth(), canvas.getHeight());
            float margin = 20f;
            rectF.set(margin, margin, size - margin, size - margin);

            paint.setColor(Color.parseColor("#E2E8F0"));
            canvas.drawArc(rectF, 0, 360, false, paint);

            if (sweepAngle > 0) {
                paint.setColor(Color.parseColor("#EF4444"));
                canvas.drawArc(rectF, -90, sweepAngle, false, paint);
            }
        }

        @Override
        public void setAlpha(int alpha) { paint.setAlpha(alpha); }
        @Override
        public void setColorFilter(@Nullable ColorFilter colorFilter) { paint.setColorFilter(colorFilter); }
        @Override
        public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
}