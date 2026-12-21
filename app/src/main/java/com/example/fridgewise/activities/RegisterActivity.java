package com.example.fridgewise.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.fridgewise.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;
import com.google.firebase.database.FirebaseDatabase;
import java.util.HashMap;

// Activity to register a new user account via Firebase Auth and save their profile in Realtime Database (Lab 5 & Lab 11)
public class RegisterActivity extends AppCompatActivity {

    // Regional Firebase Realtime Database URL (Asia-Southeast1 server)
    private static final String DB_URL = "https://fridgewise-922c8-default-rtdb.asia-southeast1.firebasedatabase.app/";

    // Input fields for full name, email, and password
    private TextInputEditText etName, etEmail, etPassword;

    // Firebase Authentication instance
    private FirebaseAuth mAuth;

    // Register button reference (kept as a class field so it can be re-enabled on error)
    private MaterialButton btnRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Load XML layout for the Registration screen
        setContentView(R.layout.activity_register);

        // Initialize FirebaseAuth
        mAuth = FirebaseAuth.getInstance();

        // Bind XML views to Java variables using findViewById (Lab 3)
        etName = findViewById(R.id.etRegName);
        etEmail = findViewById(R.id.etRegEmail);
        etPassword = findViewById(R.id.etRegPassword);
        btnRegister = findViewById(R.id.btnRegister);

        // Run registerUser() when the Register button is tapped
        btnRegister.setOnClickListener(v -> registerUser());

        // Return back to LoginActivity when "Already have an account? Login" is tapped
        findViewById(R.id.tvGoToLogin).setOnClickListener(v -> finish());
    }

    // Validates user input, creates Firebase Auth account, and saves user profile data
    private void registerUser() {
        // Safely read and trim input strings (converting email to lowercase)
        String name = etName.getText() != null ? etName.getText().toString().trim() : "";
        String email = etEmail.getText() != null ? etEmail.getText().toString().trim().toLowerCase() : "";
        String pass = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";

        // Validate that full name is not empty (Lab 5)
        if (TextUtils.isEmpty(name)) {
            etName.setError("Enter your full name");
            return;
        }
        // Validate email format using Android's built-in email pattern matcher
        if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Enter a valid email address");
            return;
        }
        // Validate minimum password length required by Firebase Authentication (6+ chars)
        if (pass.length() < 6) {
            etPassword.setError("Password must be at least 6 characters");
            return;
        }

        // Ensure any previous session is signed out before creating a new account
        if (mAuth.getCurrentUser() != null) {
            mAuth.signOut();
        }

        // Disable button to prevent multiple registration clicks while request is in progress
        btnRegister.setEnabled(false);
        btnRegister.setText("CREATING ACCOUNT...");

        // Create new user account in Firebase Authentication (Lab 11)
        mAuth.createUserWithEmailAndPassword(email, pass)
                .addOnSuccessListener(authResult -> {
                    FirebaseUser user = mAuth.getCurrentUser();
                    if (user == null) {
                        resetButton();
                        return;
                    }

                    // Save user's full name inside Firebase Auth profile (used on Dashboard greeting)
                    UserProfileChangeRequest profileUpdates = new UserProfileChangeRequest.Builder()
                            .setDisplayName(name)
                            .build();
                    user.updateProfile(profileUpdates);

                    // Prepare user profile key-value pairs using HashMap (Lab 2)
                    String uid = user.getUid();
                    HashMap<String, String> profile = new HashMap<>();
                    profile.put("name", name);
                    profile.put("email", email);

                    // Store user profile under Users -> <uid> -> Profile in Firebase Realtime Database (Lab 9)
                    FirebaseDatabase.getInstance(DB_URL).getReference("Users")
                            .child(uid).child("Profile").setValue(profile)
                            .addOnSuccessListener(unused -> {
                                Toast.makeText(this, "Account created! Welcome " + name, Toast.LENGTH_SHORT).show();
                                // Open MainActivity (Dashboard) and clear all previous Auth screens from back stack
                                startActivity(new Intent(RegisterActivity.this, MainActivity.class));
                                finishAffinity();
                            })
                            .addOnFailureListener(e -> {
                                // Re-enable Register button if database write fails
                                resetButton();
                                Toast.makeText(this, "Profile Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                            });
                })
                .addOnFailureListener(e -> {
                    resetButton();
                    // Handle duplicate email error specifically if the email is already registered
                    if (e instanceof FirebaseAuthUserCollisionException) {
                        etEmail.setError("Email already registered!");
                        Toast.makeText(this, "This email is already registered! Please login instead.", Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(this, "Registration Failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }

    // Helper method to restore Register button state after an error
    private void resetButton() {
        btnRegister.setEnabled(true);
        btnRegister.setText("REGISTER");
    }
}