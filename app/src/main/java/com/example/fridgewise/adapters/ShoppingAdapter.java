package com.example.fridgewise.adapters;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.fridgewise.R;
import com.example.fridgewise.models.ShoppingItem;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import java.util.List;

public class ShoppingAdapter extends RecyclerView.Adapter<ShoppingAdapter.ShopViewHolder> {

    private static final String DB_URL = "https://fridgewise-922c8-default-rtdb.asia-southeast1.firebasedatabase.app/";

    private final Context context;
    private final List<ShoppingItem> list;

    public ShoppingAdapter(Context context, List<ShoppingItem> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public ShopViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_shopping_row, parent, false);
        return new ShopViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ShopViewHolder holder, int position) {
        ShoppingItem item = list.get(position);
        holder.tvName.setText(item.getName());

        holder.cbBought.setOnCheckedChangeListener(null);
        holder.cbBought.setChecked(item.isBought());

        if (item.isBought()) {
            holder.tvName.setPaintFlags(holder.tvName.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        } else {
            holder.tvName.setPaintFlags(holder.tvName.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
        }

        String uid = FirebaseAuth.getInstance().getUid();
        if (uid == null || item.getId() == null) return;
        DatabaseReference ref = FirebaseDatabase.getInstance(DB_URL).getReference("Users").child(uid).child("ShoppingList").child(item.getId());

        holder.cbBought.setOnCheckedChangeListener((buttonView, isChecked) -> {
            ref.child("bought").setValue(isChecked);
        });

        holder.btnDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("Delete Item")
                    .setMessage("Remove '" + item.getName() + "' from your shopping list?")
                    .setPositiveButton("Delete", (dialog, which) -> {
                        ref.removeValue();
                        Toast.makeText(context, "Item deleted", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class ShopViewHolder extends RecyclerView.ViewHolder {
        CheckBox cbBought;
        TextView tvName;
        ImageButton btnDelete;

        public ShopViewHolder(@NonNull View itemView) {
            super(itemView);
            cbBought = itemView.findViewById(R.id.cbShoppingBought);
            tvName = itemView.findViewById(R.id.tvShoppingName);
            btnDelete = itemView.findViewById(R.id.btnDeleteShopping);
        }
    }
}