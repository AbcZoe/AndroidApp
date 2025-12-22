package com.example.orderapp;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class MenuFragment extends Fragment {

    private String category;
    private List<FoodItem> foodList;
    private MenuAdapter adapter;
    public MenuFragment() {
        super(R.layout.fragment_menu);
    }

    public static MenuFragment newInstance(String category) {
        MenuFragment fragment = new MenuFragment();
        Bundle bundle = new Bundle();
        bundle.putString("category", category);
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            category = getArguments().getString("category");
        }
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_menu, container, false);

        RecyclerView recyclerView = view.findViewById(R.id.rvMenu);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        DatabaseHelper dbHelper = new DatabaseHelper(getContext());

        MainActivity activity = (MainActivity) getActivity();
        List<FoodItem> shoppingCart = activity.getShoppingCart();
        foodList = dbHelper.getFoodItemsByCategory(getContext(), category);
        adapter = new MenuAdapter(foodList, shoppingCart);

        recyclerView.setAdapter(adapter);

        return view;

    }

    public void resetUI() {
        for (FoodItem item : foodList) {
            item.count = 0;
            item.selected = false;
        }
        adapter.notifyDataSetChanged();
    }

}

