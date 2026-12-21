package com.example.fridgewise.activities;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.bumptech.glide.Glide;
import com.example.fridgewise.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class SettingsActivity extends AppCompatActivity {

    private FirebaseFirestore firestore;
    private String uid;
    private EditText etFirestoreNote;
    private TextView tvFirestoreLiveStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        findViewById(R.id.btnBackSettings).setOnClickListener(v -> finish());

        // Lab 4: Load Online Image using Glide
        ImageView ivGlideBanner = findViewById(R.id.ivGlideBanner);
        Glide.with(this)
                .load("https://cdn-icons-png.flaticon.com/512/4140/4140048.png")
                .placeholder(R.mipmap.ic_launcher_round)
                .circleCrop()
                .into(ivGlideBanner);

        // Lab 8: Save & Load User Preferences via SharedPreferences
        SharedPreferences prefs = getSharedPreferences("FridgeWisePrefs", MODE_PRIVATE);
        Switch switchNotifications = findViewById(R.id.switchNotifications);
        switchNotifications.setChecked(prefs.getBoolean("notifications_enabled", true));
        switchNotifications.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean("notifications_enabled", isChecked).apply();
            Toast.makeText(this, isChecked ? "Alerts Enabled" : "Alerts Muted", Toast.LENGTH_SHORT).show();
        });

        // Lab 10, 11 & 12: Cloud Firestore Setup, CRUD & Live Snapshot Listener
        firestore = FirebaseFirestore.getInstance();
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        uid = currentUser != null ? currentUser.getUid() : "guest_user";

        etFirestoreNote = findViewById(R.id.etFirestoreNote);
        tvFirestoreLiveStatus = findViewById(R.id.tvFirestoreLiveStatus);
        Button btnSaveFirestore = findViewById(R.id.btnSaveFirestore);
        Button btnDeleteFirestore = findViewById(R.id.btnDeleteFirestore);

        // Live Updates with addSnapshotListener() (Lab 10)
        firestore.collection("UserProfiles").document(uid)
                .addSnapshotListener((snapshot, error) -> {
                    if (error != null) {
                        tvFirestoreLiveStatus.setText("Firestore Error: " + error.getMessage());
                        return;
                    }
                    if (snapshot != null && snapshot.exists()) {
                        String savedNote = snapshot.getString("kitchenNote");
                        String email = snapshot.getString("email");
                        tvFirestoreLiveStatus.setText("Live Cloud Profile (" + email + "):\n" + savedNote);
                    } else {
                        tvFirestoreLiveStatus.setText("Live Firestore Sync: No profile note saved yet.");
                    }
                });

        // Create / Update in Firestore (Lab 10 & 12)
        btnSaveFirestore.setOnClickListener(v -> {
            String note = etFirestoreNote.getText().toString().trim();
            if (note.isEmpty()) {
                etFirestoreNote.setError("Please enter a note or feedback");
                return;
            }
            Map<String, Object> profileData = new HashMap<>();
            profileData.put("uid", uid);
            profileData.put("email", currentUser != null ? currentUser.getEmail() : "user@fridgewise.com");
            profileData.put("kitchenNote", note);
            profileData.put("updatedAt", System.currentTimeMillis());

            firestore.collection("UserProfiles").document(uid)
                    .set(profileData)
                    .addOnSuccessListener(unused -> {
                        Toast.makeText(this, "Saved to Cloud Firestore!", Toast.LENGTH_SHORT).show();
                        etFirestoreNote.setText("");
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
        });

        // Delete from Firestore with AlertDialog Confirmation (Lab 12)
        btnDeleteFirestore.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle("Delete Cloud Note")
                .setMessage("Are you sure you want to delete your Firestore profile note?")
                .setPositiveButton("Delete", (dialog, which) ->
                        firestore.collection("UserProfiles").document(uid)
                                .delete()
                                .addOnSuccessListener(unused ->
                                        Toast.makeText(this, "Deleted from Firestore!", Toast.LENGTH_SHORT).show()))
                .setNegativeButton("Cancel", null)
                .show());
    }
}