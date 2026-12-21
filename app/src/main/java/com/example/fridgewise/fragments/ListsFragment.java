package com.example.fridgewise.fragments;

import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.fridgewise.R;
import com.example.fridgewise.adapters.ShoppingAdapter;
import com.example.fridgewise.models.ShoppingItem;
import com.example.fridgewise.models.WasteItem;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.List;

public class ListsFragment extends Fragment {

    private static final String DB_URL = "https://fridgewise-922c8-default-rtdb.asia-southeast1.firebasedatabase.app/";
    public static boolean openWasteTabDirectly = false;

    private final List<ShoppingItem> shoppingList = new ArrayList<>();
    private final List<String> wasteDisplayList = new ArrayList<>();
    private ShoppingAdapter shoppingAdapter;
    private ArrayAdapter<String> wasteAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_lists, container, false);

        Button btnTabShop = view.findViewById(R.id.btnTabShopping);
        Button btnTabWaste = view.findViewById(R.id.btnTabWaste);
        LinearLayout layoutAddShop = view.findViewById(R.id.layoutAddShopping);
        EditText etShopItem = view.findViewById(R.id.etShoppingItem);
        Button btnAddShop = view.findViewById(R.id.btnAddShopping);

        RecyclerView rvShop = view.findViewById(R.id.rvShoppingList);
        rvShop.setLayoutManager(new LinearLayoutManager(getContext()));
        shoppingAdapter = new ShoppingAdapter(getContext(), shoppingList);
        rvShop.setAdapter(shoppingAdapter);

        ListView lvWaste = view.findViewById(R.id.lvWasteHistory);
        wasteAdapter = new ArrayAdapter<String>(requireContext(), android.R.layout.simple_list_item_1, wasteDisplayList) {
            @NonNull
            @Override
            public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
                View v = super.getView(position, convertView, parent);
                TextView tv = v.findViewById(android.R.id.text1);
                tv.setTextColor(Color.parseColor("#0C1E48"));
                tv.setTextSize(15f);
                return v;
            }
        };
        lvWaste.setAdapter(wasteAdapter);

        Runnable showShoppingTab = () -> {
            layoutAddShop.setVisibility(View.VISIBLE);
            rvShop.setVisibility(View.VISIBLE);
            lvWaste.setVisibility(View.GONE);
            btnTabShop.setBackgroundTintList(ContextCompat.getColorStateList(requireContext(), R.color.navy_primary));
            btnTabShop.setTextColor(ContextCompat.getColor(requireContext(), R.color.lemon_accent));
            btnTabWaste.setBackgroundTintList(ContextCompat.getColorStateList(requireContext(), R.color.glacier_blue));
            btnTabWaste.setTextColor(ContextCompat.getColor(requireContext(), R.color.navy_primary));
        };

        Runnable showWasteTab = () -> {
            layoutAddShop.setVisibility(View.GONE);
            rvShop.setVisibility(View.GONE);
            lvWaste.setVisibility(View.VISIBLE);
            btnTabWaste.setBackgroundTintList(ContextCompat.getColorStateList(requireContext(), R.color.navy_primary));
            btnTabWaste.setTextColor(ContextCompat.getColor(requireContext(), R.color.lemon_accent));
            btnTabShop.setBackgroundTintList(ContextCompat.getColorStateList(requireContext(), R.color.glacier_blue));
            btnTabShop.setTextColor(ContextCompat.getColor(requireContext(), R.color.navy_primary));
        };

        btnTabShop.setOnClickListener(v -> showShoppingTab.run());
        btnTabWaste.setOnClickListener(v -> showWasteTab.run());

        if (openWasteTabDirectly) {
            openWasteTabDirectly = false;
            showWasteTab.run();
        }

        String uid = FirebaseAuth.getInstance().getUid();
        if (uid == null) return view;
        DatabaseReference userRef = FirebaseDatabase.getInstance(DB_URL).getReference("Users").child(uid);

        // Add Shopping Item
        btnAddShop.setOnClickListener(v -> {
            String name = etShopItem.getText().toString().trim();
            if (TextUtils.isEmpty(name)) return;
            String id = userRef.child("ShoppingList").push().getKey();
            if (id != null) {
                userRef.child("ShoppingList").child(id).setValue(new ShoppingItem(id, name, false));
                etShopItem.setText("");
                Toast.makeText(getContext(), "Added to Shopping List", Toast.LENGTH_SHORT).show();
            }
        });

        // Fetch Shopping List
        userRef.child("ShoppingList").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                shoppingList.clear();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    ShoppingItem item = ds.getValue(ShoppingItem.class);
                    if (item != null) shoppingList.add(item);
                }
                shoppingAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) { }
        });

        // Fetch Waste History
        userRef.child("WasteHistory").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                wasteDisplayList.clear();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    WasteItem item = ds.getValue(WasteItem.class);
                    if (item != null) {
                        wasteDisplayList.add("🗑 " + item.getName() + " (" + item.getQuantity() + ") — Wasted on " + item.getWastedDate());
                    }
                }
                if (wasteDisplayList.isEmpty()) {
                    wasteDisplayList.add("Great job! No wasted food recorded yet.");
                }
                wasteAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) { }
        });

        return view;
    }
}