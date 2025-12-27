package com.krishna.unitconverter;

import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

public class MainActivity extends AppCompatActivity {

    private ViewPager2 viewPager;
    private TabLayout tabLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        viewPager = findViewById(R.id.viewPager);
        tabLayout = findViewById(R.id.tabLayout);

        // Disable swipe between pages
        viewPager.setUserInputEnabled(false);

        // Set up ViewPager2
        ViewPagerAdapter adapter = new ViewPagerAdapter(this);
        viewPager.setAdapter(adapter);

        // Connect TabLayout with ViewPager2
        new TabLayoutMediator(tabLayout, viewPager,
                (tab, position) -> {
                    if (position == 0) {
                        tab.setText("Unit Converter");
                    } else if (position == 1) {
                        tab.setText("Currency Converter");
                    } else {
                        tab.setText("Image & Text");
                    }
                }
        ).attach();
        
        // Handle Info FAB
        findViewById(R.id.fabInfo).setOnClickListener(v -> showAppInfo());
    }
    
    private void showAppInfo() {
        androidx.appcompat.app.AlertDialog dialog = new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Unit Converter App")
                .setMessage("Developed by: KRISHNA PATIL RAJPUT\n\n" +
                        "Features:\n" +
                        "• Convert between multiple unit categories\n" +
                        "• Real-time conversion\n" +
                        "• Unit swapping\n" +
                        "• Conversion history\n" +
                        "• Dedicated Currency Converter\n" +
                        "• Advanced Image to Text & Text to Image")
                .setPositiveButton("OK", null)
                .setIcon(R.drawable.ic_info)
                .create();
        dialog.show();
    }

    class ViewPagerAdapter extends FragmentStateAdapter {

        public ViewPagerAdapter(@NonNull AppCompatActivity fragmentActivity) {
            super(fragmentActivity);
        }

        @NonNull
        @Override
        public Fragment createFragment(int position) {
            if (position == 0) {
                return new UnitConverterFragment();
            } else if (position == 1) {
                return new CurrencyConverterFragment();
            } else {
                return new ImageTextConverterFragment();
            }
        }

        @Override
        public int getItemCount() {
            return 3;
        }
    }
}