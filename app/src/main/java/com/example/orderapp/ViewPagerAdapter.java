package com.example.orderapp;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;
public class ViewPagerAdapter extends FragmentStateAdapter {

    public ViewPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0:
                return MenuFragment.newInstance("鍋燒");
            case 1:
                return MenuFragment.newInstance("飯食");
            case 2:
                return MenuFragment.newInstance("炸物飯盒");
            case 3:
                return MenuFragment.newInstance("炸物");
            case 4:
                return MenuFragment.newInstance("水煮餐");
            default:
                return MenuFragment.newInstance("鍋燒");
        }
    }

    @Override
    public int getItemCount() {
        return 5;
    }
}

