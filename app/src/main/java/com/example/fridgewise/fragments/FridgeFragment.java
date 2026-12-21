package com.example.fridgewise.fragments;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.fridgewise.R;
import com.example.fridgewise.activities.AddFoodActivity;
import com.example.fridgewise.adapters.FoodAdapter;
import com.example.fridgewise.models.FoodItem;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class FridgeFragment extends Fragment {

    private static final String DB_URL = "https://fridgewise-922c8-default-rtdb.asia-southeast1.firebasedatabase.app/";

    private final List<FoodItem> fullList = new ArrayList<>();
    private final List<FoodItem> filteredList = new ArrayList<>();
    private FoodAdapter adapter;
    private TextView tvEmptyFridge;
    private String selectedFilter = "All Categories";

    private final String[] categories = {
            "Dairy", "Vegetables", "Fruits", "Meat", "Bakery", "Drinks", "Frozen", "Leftovers", "Condiments", "Others"
    };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_fridge, container, false);

        tvEmptyFridge = view.findViewById(R.id.tvEmptyFridge);
        Spinner filterSpinner = view.findViewById(R.id.spinnerCategoryFilter);

        List<String> filterOptions = new ArrayList<>();
        filterOptions.add("All Categories");
        filterOptions.addAll(Arrays.asList(categories));

        ArrayAdapter<String> filterAdapter = new ArrayAdapter<String>(requireContext(), android.R.layout.simple_spinner_dropdown_item, filterOptions) {
            @NonNull
            @Override
            public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
                TextView tv = (TextView) super.getView(position, convertView, parent);
                tv.setTextColor(Color.parseColor("#0C1E48"));
                tv.setTextSize(15f);
                return tv;
            }

            @Override
            public View getDropDownView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
                TextView tv = (TextView) super.getDropDownView(position, convertView, parent);
                tv.setTextColor(Color.parseColor("#0C1E48"));
                tv.setBackgroundColor(Color.WHITE);
                return tv;
            }
        };
        filterSpinner.setAdapter(filterAdapter);

        filterSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View v, int position, long id) {
                selectedFilter = filterOptions.get(position);
                applyFilter();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });

        RecyclerView rv = view.findViewById(R.id.rvAllFridgeItems);
        rv.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new FoodAdapter(getContext(), filteredList);
        rv.setAdapter(adapter);

        view.findViewById(R.id.fabAddFood).setOnClickListener(v ->
                startActivity(new Intent(getContext(), AddFoodActivity.class)));

        fetchFridgeItems();
        return view;
    }

    private void fetchFridgeItems() {
        if (FirebaseAuth.getInstance().getCurrentUser() == null) return;
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        FirebaseDatabase.getInstance(DB_URL).getReference("Users").child(uid).child("FridgeItems")
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        fullList.clear();
                        for (DataSnapshot ds : snapshot.getChildren()) {
                            FoodItem item = ds.getValue(FoodItem.class);
                            if (item != null) {
                                fullList.add(item);
                            }
                        }
                        applyFilter();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        if (getContext() != null) {
                            Toast.makeText(getContext(), "DB Error: " + error.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    }
                });
    }

    private void applyFilter() {
        filteredList.clear();
        for (FoodItem item : fullList) {
            String cat = item.getCategory() != null ? item.getCategory() : "";
            if (selectedFilter.equals("All Categories") || cat.equalsIgnoreCase(selectedFilter)) {
                filteredList.add(item);
            }
        }
        adapter.notifyDataSetChanged();
        if (tvEmptyFridge != null) {
            tvEmptyFridge.setVisibility(filteredList.isEmpty() ? View.VISIBLE : View.GONE);
        }
    }
}