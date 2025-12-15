package com.example.orderapp;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class OrderPageFragment extends Fragment {

    public OrderPageFragment() {
        super(R.layout.fragment_orderpage);
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_orderpage, container, false);

        RecyclerView recyclerView = view.findViewById(R.id.rvMenu);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        DatabaseHelper dbHelper = new DatabaseHelper(getContext());
        dbHelper.importMenuFromCSV(getContext());

        List<FoodItem> foodList = dbHelper.getAllFoodItems(getContext());
        MenuAdapter adapter = new MenuAdapter(foodList);
        recyclerView.setAdapter(adapter);

        return view;
    }
}

