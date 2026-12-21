package com.example.fridgewise.adapters;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.example.fridgewise.R;
import com.example.fridgewise.activities.AddFoodActivity;
import com.example.fridgewise.models.FoodItem;
import com.example.fridgewise.models.WasteItem;
import com.example.fridgewise.utils.DateUtils;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import java.util.List;

public class FoodAdapter extends RecyclerView.Adapter<FoodAdapter.FoodViewHolder> {

    private static final String DB_URL = "https://fridgewise-922c8-default-rtdb.asia-southeast1.firebasedatabase.app/";

    private final Context context;
    private final List<FoodItem> foodList;

    public FoodAdapter(Context context, List<FoodItem> foodList) {
        this.context = context;
        this.foodList = foodList;
    }

    @NonNull
    @Override
    public FoodViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_food_row, parent, false);
        return new FoodViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FoodViewHolder holder, int position) {
        FoodItem item = foodList.get(position);

        String cat = item.getCategory() != null ? item.getCategory() : "Others";
        String icon = getFoodEmoji(item.getName(), cat);

        holder.tvName.setText(icon + " " + item.getName());
        holder.tvDetails.setText(cat + " • " + item.getQuantity() + " • Exp: " + DateUtils.formatDate(item.getExpiryTimestamp()));

        long daysLeft = DateUtils.getRemainingDays(item.getExpiryTimestamp());

        if (daysLeft < 0) {
            holder.tvBadge.setText("Expired!");
            holder.tvBadge.setBackgroundColor(ContextCompat.getColor(context, R.color.status_expired));
            holder.tvBadge.setTextColor(ContextCompat.getColor(context, R.color.white));
        } else if (daysLeft <= 2) {
            holder.tvBadge.setText(daysLeft == 0 ? "Expires Today!" : "Expiring in " + daysLeft + "d");
            holder.tvBadge.setBackgroundColor(ContextCompat.getColor(context, R.color.lemon_accent));
            holder.tvBadge.setTextColor(ContextCompat.getColor(context, R.color.navy_primary));
        } else {
            holder.tvBadge.setText("Fresh (" + daysLeft + "d left)");
            holder.tvBadge.setBackgroundColor(ContextCompat.getColor(context, R.color.glacier_blue));
            holder.tvBadge.setTextColor(ContextCompat.getColor(context, R.color.navy_primary));
        }

        String uid = FirebaseAuth.getInstance().getUid();
        if (uid == null || item.getItemId() == null) return;
        DatabaseReference userRef = FirebaseDatabase.getInstance(DB_URL).getReference("Users").child(uid);

        // Tap on Item Card -> Open Edit Screen with Pre-filled Intent Data
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, AddFoodActivity.class);
            intent.putExtra("isEditMode", true);
            intent.putExtra("itemId", item.getItemId());
            intent.putExtra("name", item.getName());
            intent.putExtra("category", item.getCategory());
            intent.putExtra("quantity", item.getQuantity());
            intent.putExtra("expiryTimestamp", item.getExpiryTimestamp());
            context.startActivity(intent);
        });

        // Mark as Consumed (Remove from Fridge)
        holder.btnConsumed.setOnClickListener(v -> {
            userRef.child("FridgeItems").child(item.getItemId()).removeValue();
            Toast.makeText(context, item.getName() + " marked as consumed!", Toast.LENGTH_SHORT).show();
        });

        // Delete / Mark as Wasted with AlertDialog Confirmation
        holder.btnWasted.setOnClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("Delete / Waste Item")
                    .setMessage("Are you sure you want to remove '" + item.getName() + "' from your fridge?")
                    .setPositiveButton("Move to Waste", (dialog, which) -> {
                        String wasteId = userRef.child("WasteHistory").push().getKey();
                        if (wasteId != null) {
                            WasteItem waste = new WasteItem(wasteId, item.getName(), item.getQuantity(), DateUtils.getTodayFormatted());
                            userRef.child("WasteHistory").child(wasteId).setValue(waste);
                        }
                        userRef.child("FridgeItems").child(item.getItemId()).removeValue();
                        Toast.makeText(context, item.getName() + " moved to Waste History", Toast.LENGTH_SHORT).show();
                    })
                    .setNeutralButton("Delete Only", (dialog, which) -> {
                        userRef.child("FridgeItems").child(item.getItemId()).removeValue();
                        Toast.makeText(context, item.getName() + " deleted", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });
    }

    // Smart Item-Specific Emoji Matcher (Falls back to Category only if item name is unknown)
    private String getFoodEmoji(String name, String category) {
        String n = name != null ? name.toLowerCase().trim() : "";

        // Fruits
        if (n.contains("apple")) return "🍎";
        if (n.contains("mango")) return "🥭";
        if (n.contains("kiwi")) return "🥝";
        if (n.contains("banana")) return "🍌";
        if (n.contains("orange") || n.contains("mandarin") || n.contains("kinnow")) return "🍊";
        if (n.contains("grape")) return "🍇";
        if (n.contains("watermelon")) return "🍉";
        if (n.contains("melon")) return "🍈";
        if (n.contains("strawberry") || n.contains("berry")) return "🍓";
        if (n.contains("peach")) return "🍑";
        if (n.contains("pear")) return "🍐";
        if (n.contains("pineapple")) return "🍍";
        if (n.contains("cherry") || n.contains("cherries")) return "🍒";
        if (n.contains("lemon") || n.contains("lime")) return "🍋";
        if (n.contains("avocado")) return "🥑";
        if (n.contains("coconut")) return "🥥";

        // Vegetables
        if (n.contains("tomato")) return "🍅";
        if (n.contains("potato")) return "🥔";
        if (n.contains("carrot")) return "🥕";
        if (n.contains("onion")) return "🧅";
        if (n.contains("garlic")) return "🧄";
        if (n.contains("cucumber")) return "🥒";
        if (n.contains("capsicum") || n.contains("pepper") || n.contains("bell")) return "🫑";
        if (n.contains("chili") || n.contains("chilli")) return "🌶️";
        if (n.contains("broccoli")) return "🥦";
        if (n.contains("cabbage") || n.contains("lettuce") || n.contains("spinach") || n.contains("salad") || n.contains("saag")) return "🥬";
        if (n.contains("corn")) return "🌽";
        if (n.contains("eggplant") || n.contains("brinjal")) return "🍆";
        if (n.contains("mushroom")) return "🍄";
        if (n.contains("pea")) return "🫛";

        // Dairy & Eggs
        if (n.contains("egg")) return "🥚";
        if (n.contains("milk")) return "🥛";
        if (n.contains("cheese")) return "🧀";
        if (n.contains("butter") || n.contains("margarine")) return "🧈";
        if (n.contains("yogurt") || n.contains("yoghurt") || n.contains("curd") || n.contains("dahi")) return "🥣";
        if (n.contains("ice cream") || n.contains("icecream")) return "🍨";

        // Meat & Seafood
        if (n.contains("chicken")) return "🍗";
        if (n.contains("beef") || n.contains("mutton") || n.contains("steak") || n.contains("meat") || n.contains("mince") || n.contains("keema")) return "🥩";
        if (n.contains("fish") || n.contains("salmon") || n.contains("tuna")) return "🐟";
        if (n.contains("shrimp") || n.contains("prawn")) return "🦐";
        if (n.contains("sausage") || n.contains("hotdog")) return "🌭";

        // Bakery & Grains
        if (n.contains("bread") || n.contains("toast") || n.contains("loaf")) return "🍞";
        if (n.contains("cake") || n.contains("pastry")) return "🍰";
        if (n.contains("croissant")) return "🥐";
        if (n.contains("bun") || n.contains("burger")) return "🍔";
        if (n.contains("pizza")) return "🍕";
        if (n.contains("cookie") || n.contains("biscuit")) return "🍪";
        if (n.contains("donut") || n.contains("doughnut")) return "🍩";
        if (n.contains("rice") || n.contains("biryani") || n.contains("pulao")) return "🍚";
        if (n.contains("pasta") || n.contains("noodle") || n.contains("spaghetti")) return "🍝";

        // Drinks
        if (n.contains("juice")) return "🧃";
        if (n.contains("water")) return "💧";
        if (n.contains("coffee")) return "☕";
        if (n.contains("tea") || n.contains("chai")) return "🫖";
        if (n.contains("soda") || n.contains("cola") || n.contains("pepsi") || n.contains("coke") || n.contains("drink")) return "🥤";

        // Condiments & Leftovers
        if (n.contains("honey")) return "🍯";
        if (n.contains("sauce") || n.contains("ketchup") || n.contains("mayo") || n.contains("jam")) return "🫙";
        if (n.contains("soup") || n.contains("curry") || n.contains("dal") || n.contains("stew")) return "🍲";

        // Fallback to Category Icon if item name isn't in the list above
        if ("Dairy".equalsIgnoreCase(category)) return "🥛";
        if ("Vegetables".equalsIgnoreCase(category)) return "🥬";
        if ("Fruits".equalsIgnoreCase(category)) return "🍇";
        if ("Meat".equalsIgnoreCase(category)) return "🍗";
        if ("Bakery".equalsIgnoreCase(category)) return "🍞";
        if ("Drinks".equalsIgnoreCase(category)) return "🧃";
        if ("Frozen".equalsIgnoreCase(category)) return "❄️";
        if ("Leftovers".equalsIgnoreCase(category)) return "🍲";
        if ("Condiments".equalsIgnoreCase(category)) return "🧂";

        return "📦";
    }

    @Override
    public int getItemCount() {
        return foodList.size();
    }

    static class FoodViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvDetails, tvBadge;
        ImageButton btnConsumed, btnWasted;

        public FoodViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvFoodName);
            tvDetails = itemView.findViewById(R.id.tvFoodDetails);
            tvBadge = itemView.findViewById(R.id.tvExpiryBadge);
            btnConsumed = itemView.findViewById(R.id.btnConsumed);
            btnWasted = itemView.findViewById(R.id.btnWasted);
        }
    }
}