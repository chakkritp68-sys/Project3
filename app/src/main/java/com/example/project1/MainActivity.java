package com.example.project1;

import android.os.Bundle;
import android.view.MenuItem;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);

        // 1. ตั้งค่าให้แอปโหลดหน้า HomeFragment ขึ้นมาโชว์เป็นหน้าแรกสุดทันทีที่เปิดแอป
        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, new HomeFragment())
                    .commit();
        }

        // 2. ระบบดักฟังการคลิกเมนูด้านล่างเพื่อสลับหน้าจอ (Fragments)
        bottomNav.setOnItemSelectedListener(new NavigationBarView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                Fragment selectedFragment = null;
                int itemId = item.getItemId();

                // เช็กว่าผู้ใช้กดปุ่มไหน แล้วเลือก Fragment ของหน้านั้นๆ มาเปลี่ยน
                if (itemId == R.id.nav_home) {
                    selectedFragment = new HomeFragment();
                } else if (itemId == R.id.nav_list) {
                    selectedFragment = new ListFragment();
                } else if (itemId == R.id.nav_stats) {
                    selectedFragment = new StatsFragment();
                } else if (itemId == R.id.nav_settings) {
                    selectedFragment = new SettingsFragment();
                }

                // สั่งการให้ระบบเอา Fragment ที่เลือกไปแสดงผลแทนที่ตรงกลางจอ
                if (selectedFragment != null) {
                    getSupportFragmentManager().beginTransaction()
                            .replace(R.id.fragment_container, selectedFragment)
                            .commit();
                }
                return true;
            }
        });
    }
}