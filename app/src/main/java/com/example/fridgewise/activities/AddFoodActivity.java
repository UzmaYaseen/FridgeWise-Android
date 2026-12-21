package com.example.fridgewise.activities;

import android.app.AlarmManager;
import android.app.DatePickerDialog;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.example.fridgewise.R;
import com.example.fridgewise.models.FoodItem;
import com.example.fridgewise.utils.DateUtils;
import com.example.fridgewise.utils.ExpiryAlarmReceiver;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import java.util.Calendar;

// Activity to Add a new grocery item (Create) or Edit an existing item (Update)
public class AddFoodActivity extends AppCompatActivity {

    // Regional Firebase Realtime Database URL (Asia-Southeast1 server) so Firebase connects to the exact project database
    private static final String DB_URL = "https://fridgewise-922c8-default-rtdb.asia-southeast1.firebasedatabase.app/";

    // Dropdown categories for food items
    private final String[] categories = {
            "Dairy", "Vegetables", "Fruits", "Meat", "Bakery", "Drinks", "Frozen", "Leftovers", "Condiments", "Others"
    };

    // Stores selected expiry date in milliseconds
    private long selectedExpiryTimestamp = 0;

    // Tracks whether screen opened for editing an existing item or adding a new one
    private boolean isEditMode = false;

    // Stores Firebase key of the item being edited
    private String editItemId = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Load XML layout for Add/Edit Food screen
        setContentView(R.layout.activity_add_food);

        // Link UI views from XML
        TextView tvHeader = findViewById(R.id.tvAddFoodHeader);
        EditText etName = findViewById(R.id.etFoodName);
        EditText etQty = findViewById(R.id.etFoodQty);
        Spinner spCat = findViewById(R.id.spinnerItemCategory);
        Button btnDate = findViewById(R.id.btnPickExpiryDate);
        Button btnSave = findViewById(R.id.btnSaveFood);

        // Custom ArrayAdapter to style category dropdown text colors
        ArrayAdapter<String> catAdapter = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_dropdown_item, categories) {
            @NonNull
            @Override
            public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
                // Style selected item view
                TextView tv = (TextView) super.getView(position, convertView, parent);
                tv.setTextColor(Color.parseColor("#0C1E48"));
                tv.setTextSize(15f);
                return tv;
            }

            @Override
            public View getDropDownView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
                // Style dropdown list items
                TextView tv = (TextView) super.getDropDownView(position, convertView, parent);
                tv.setTextColor(Color.parseColor("#0C1E48"));
                tv.setBackgroundColor(Color.WHITE);
                return tv;
            }
        };
        // Attach category adapter to Spinner
        spCat.setAdapter(catAdapter);

        // Lab 8: Read Intent extras to check if screen opened in Edit Mode
        isEditMode = getIntent().getBooleanExtra("isEditMode", false);
        if (isEditMode) {
            // Retrieve existing item data sent from FoodAdapter
            editItemId = getIntent().getStringExtra("itemId");
            String existingName = getIntent().getStringExtra("name");
            String existingCat = getIntent().getStringExtra("category");
            String existingQty = getIntent().getStringExtra("quantity");
            selectedExpiryTimestamp = getIntent().getLongExtra("expiryTimestamp", 0);

            // Update header and button text for Update operation
            tvHeader.setText("Edit Grocery Item");
            btnSave.setText("UPDATE ITEM");

            // Pre-fill existing values in input fields
            if (existingName != null) etName.setText(existingName);
            if (existingQty != null) etQty.setText(existingQty);
            if (selectedExpiryTimestamp > 0) {
                btnDate.setText("📅 Expiry: " + DateUtils.formatDate(selectedExpiryTimestamp));
            }
            // Select existing category in Spinner
            if (existingCat != null) {
                for (int i = 0; i < categories.length; i++) {
                    if (categories[i].equalsIgnoreCase(existingCat)) {
                        spCat.setSelection(i);
                        break;
                    }
                }
            }
        }

        // Back button closes current screen and returns to previous screen
        findViewById(R.id.btnBackAddFood).setOnClickListener(v -> finish());

        // Open DatePickerDialog when user taps expiry date button
        btnDate.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            // If editing, start calendar on item's saved expiry date
            if (selectedExpiryTimestamp > 0) cal.setTimeInMillis(selectedExpiryTimestamp);

            new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
                // Set expiry time to 11:59 PM of chosen date
                Calendar picked = Calendar.getInstance();
                picked.set(year, month, dayOfMonth, 23, 59);
                selectedExpiryTimestamp = picked.getTimeInMillis();
                // Show formatted date on button
                btnDate.setText("📅 Expiry: " + DateUtils.formatDate(selectedExpiryTimestamp));
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
        });

        // Save or Update button click listener
        btnSave.setOnClickListener(v -> {
            // Read and trim user inputs
            String name = etName.getText().toString().trim();
            String qty = etQty.getText().toString().trim();
            String cat = spCat.getSelectedItem().toString();

            // Input validation: ensure no field is empty and date is picked
            if (TextUtils.isEmpty(name) || TextUtils.isEmpty(qty) || selectedExpiryTimestamp == 0) {
                Toast.makeText(this, "Fill all fields & select expiry date", Toast.LENGTH_SHORT).show();
                return;
            }

            // Ensure a user is logged in via Firebase Auth
            if (FirebaseAuth.getInstance().getCurrentUser() == null) {
                Toast.makeText(this, "Please login first!", Toast.LENGTH_SHORT).show();
                return;
            }

            // Disable button to prevent duplicate clicks while saving
            btnSave.setEnabled(false);
            btnSave.setText(isEditMode ? "UPDATING..." : "SAVING...");

            // Get current user's unique ID (UID)
            String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
            // Point to Users -> <uid> -> FridgeItems node in Realtime Database
            DatabaseReference ref = FirebaseDatabase.getInstance(DB_URL).getReference("Users").child(uid).child("FridgeItems");
            // Reuse existing ID in Edit Mode, or generate a new unique key with push()
            String itemId = (isEditMode && editItemId != null) ? editItemId : ref.push().getKey();

            if (itemId != null) {
                // Create FoodItem OOP model object
                FoodItem itemObj = new FoodItem(itemId, name, cat, qty, selectedExpiryTimestamp);
                // Save or overwrite item in Firebase Realtime Database
                ref.child(itemId).setValue(itemObj)
                        .addOnSuccessListener(unused -> {
                            // Schedule background expiry notifications
                            scheduleExpiryAlarms(itemId, name, qty, selectedExpiryTimestamp);
                            Toast.makeText(this, isEditMode ? "Item Updated!" : "Saved to Fridge!", Toast.LENGTH_SHORT).show();
                            finish();
                        })
                        .addOnFailureListener(e -> {
                            // Re-enable button and show error if database write fails
                            btnSave.setEnabled(true);
                            btnSave.setText(isEditMode ? "UPDATE ITEM" : "SAVE TO FRIDGE");
                            Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        });
            }
        });
    }

    // Schedules two alarms: one 24h before expiry (Expiring Soon) and one at exact expiry (Expired)
    private void scheduleExpiryAlarms(String itemId, String name, String qty, long expiryTimestamp) {
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) return;

        long now = System.currentTimeMillis();
        // Calculate timestamp 24 hours before expiry
        long oneDayBefore = expiryTimestamp - (24 * 60 * 60 * 1000L);

        // If item expires within 24 hours, trigger warning notification after 5 seconds
        long triggerSoonTime = (oneDayBefore > now) ? oneDayBefore : (now + 5000L);
        setSingleAlarm(alarmManager, itemId, name, qty, triggerSoonTime, false, (itemId + "_soon").hashCode());

        // Trigger final Expired notification & auto-move to Waste at exact expiry time
        long triggerExpiryTime = Math.max(expiryTimestamp, now + 15000L);
        setSingleAlarm(alarmManager, itemId, name, qty, triggerExpiryTime, true, (itemId + "_exp").hashCode());
    }

    // Helper method to register a single PendingIntent alarm with ExpiryAlarmReceiver
    private void setSingleAlarm(AlarmManager alarmManager, String itemId, String name, String qty,
                                long triggerAtMillis, boolean isExpired, int requestCode) {
        // Create Intent targeting ExpiryAlarmReceiver and attach item details
        Intent intent = new Intent(this, ExpiryAlarmReceiver.class);
        intent.putExtra("itemId", itemId);
        intent.putExtra("itemName", name);
        intent.putExtra("qty", qty);
        intent.putExtra("isExpired", isExpired);

        // Wrap Intent in an immutable PendingIntent for background execution
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this, requestCode, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        // Schedule alarm safely based on Android OS version permissions
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent);
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent);
        } else {
            alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent);
        }
    }
}