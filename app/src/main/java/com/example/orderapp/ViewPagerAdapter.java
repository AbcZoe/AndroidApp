package com.example.orderapp;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import java.util.ArrayList;
import java.util.List;

public class ViewPagerAdapter extends FragmentStateAdapter {

    private final List<MenuFragment> fragments = new ArrayList<>();

    public ViewPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);

        fragments.add(MenuFragment.newInstance("鍋燒"));
        fragments.add(MenuFragment.newInstance("飯食"));
        fragments.add(MenuFragment.newInstance("炸物飯盒"));
        fragments.add(MenuFragment.newInstance("炸物"));
        fragments.add(MenuFragment.newInstance("水煮餐"));
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        return fragments.get(position);
    }

    @Override
    public int getItemCount() {
        return fragments.size();
    }

    public List<MenuFragment> getFragments() {
        return fragments;
    }
}


