package com.example.fridgewise.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.fridgewise.R;
import com.example.fridgewise.adapters.FoodAdapter;
import com.example.fridgewise.models.FoodItem;
import com.example.fridgewise.utils.DateUtils;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.card.MaterialCardView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class DashboardFragment extends Fragment {

    private static final String DB_URL = "https://fridgewise-922c8-default-rtdb.asia-southeast1.firebasedatabase.app/";

    private TextView tvTotal, tvExpiring, tvWasted, tvWelcome, tvTodayDate;
    private MaterialCardView cardEmpty;
    private FoodAdapter adapter;
    private final List<FoodItem> allFridgeList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_dashboard, container, false);

        tvWelcome = view.findViewById(R.id.tvWelcomeUser);
        tvTodayDate = view.findViewById(R.id.tvTodayDate);
        tvTotal = view.findViewById(R.id.tvTotalCount);
        tvExpiring = view.findViewById(R.id.tvExpiringCount);
        tvWasted = view.findViewById(R.id.tvWastedCount);
        cardEmpty = view.findViewById(R.id.cardEmptyDashboard);

        tvTodayDate.setText("Today: " + DateUtils.getTodayFormatted() + " • Keep food fresh!");

        RecyclerView rv = view.findViewById(R.id.rvExpiringSoon);
        rv.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new FoodAdapter(getContext(), allFridgeList);
        rv.setAdapter(adapter);

        // 3 Clickable Summary Cards
        view.findViewById(R.id.cardTotalFridge).setOnClickListener(v -> openNavTab(R.id.nav_fridge));
        view.findViewById(R.id.cardExpiringSoon).setOnClickListener(v -> openNavTab(R.id.nav_fridge));
        view.findViewById(R.id.cardWastedItems).setOnClickListener(v -> {
            ListsFragment.openWasteTabDirectly = true;
            openNavTab(R.id.nav_lists);
        });

        // Quick Navigation Buttons
        view.findViewById(R.id.btnQuickFridge).setOnClickListener(v -> openNavTab(R.id.nav_fridge));
        view.findViewById(R.id.btnQuickRecipes).setOnClickListener(v -> openNavTab(R.id.nav_recipes));

        loadDashboardData();
        return view;
    }

    private void openNavTab(int tabId) {
        if (getActivity() != null) {
            BottomNavigationView nav = getActivity().findViewById(R.id.bottomNav);
            nav.setSelectedItemId(tabId);
        }
    }

    private void loadDashboardData() {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) return;
        String uid = currentUser.getUid();

        // Check Firebase Auth DisplayName first
        if (currentUser.getDisplayName() != null && !currentUser.getDisplayName().trim().isEmpty()) {
            tvWelcome.setText("Hello, " + currentUser.getDisplayName().trim() + "! 👋");
        }

        DatabaseReference userRef = FirebaseDatabase.getInstance(DB_URL).getReference("Users").child(uid);

        // Fetch User Registered Name from Database Profile
        userRef.child("Profile").child("name").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                String name = snapshot.getValue(String.class);
                if (name != null && !name.trim().isEmpty()) {
                    tvWelcome.setText("Hello, " + name.trim() + "! 👋");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) { }
        });

        // Fetch ALL Fridge Items & Sort by Nearest Expiry Date First
        userRef.child("FridgeItems").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                allFridgeList.clear();
                long totalCount = snapshot.getChildrenCount();
                int expiringCount = 0;

                for (DataSnapshot ds : snapshot.getChildren()) {
                    FoodItem item = ds.getValue(FoodItem.class);
                    if (item != null) {
                        allFridgeList.add(item);
                        long days = DateUtils.getRemainingDays(item.getExpiryTimestamp());
                        if (days <= 2) {
                            expiringCount++;
                        }
                    }
                }

                Collections.sort(allFridgeList, Comparator.comparingLong(FoodItem::getExpiryTimestamp));

                tvTotal.setText(String.valueOf(totalCount));
                tvExpiring.setText(String.valueOf(expiringCount));
                cardEmpty.setVisibility(allFridgeList.isEmpty() ? View.VISIBLE : View.GONE);
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) { }
        });

        userRef.child("WasteHistory").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                tvWasted.setText(String.valueOf(snapshot.getChildrenCount()));
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) { }
        });
    }
}