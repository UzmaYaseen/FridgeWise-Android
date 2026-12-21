package com.example.fridgewise.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.fridgewise.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;

// Activity for existing users to log into FridgeWise using Firebase Authentication (Lab 5 & Lab 11)
public class LoginActivity extends AppCompatActivity {

    // Input fields for user's email and password
    private TextInputEditText etEmail, etPassword;

    // Firebase Authentication instance to verify user credentials
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Load the XML layout for the Login screen
        setContentView(R.layout.activity_login);

        // Initialize FirebaseAuth instance
        mAuth = FirebaseAuth.getInstance();

        // Connect Java variables with XML views using findViewById (Lab 3)
        etEmail = findViewById(R.id.etLoginEmail);
        etPassword = findViewById(R.id.etLoginPassword);
        MaterialButton btnLogin = findViewById(R.id.btnLogin);
        TextView tvRegister = findViewById(R.id.tvGoToRegister);

        // Trigger loginUser() when the Login button is clicked
        btnLogin.setOnClickListener(v -> loginUser());

        // Navigate to RegisterActivity if the user does not have an account yet (Lab 4 Intent)
        tvRegister.setOnClickListener(v -> startActivity(new Intent(this, RegisterActivity.class)));
    }

    // Validates input fields and authenticates the user with Firebase
    private void loginUser() {
        // Read and trim extra spaces from email and password fields
        String email = etEmail.getText().toString().trim();
        String pass = etPassword.getText().toString().trim();

        // Input validation: prevent empty login submission (Lab 5)
        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(pass)) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        // Authenticate user with email and password on Firebase servers (Lab 11)
        mAuth.signInWithEmailAndPassword(email, pass)
                .addOnSuccessListener(authResult -> {
                    // On successful login, open MainActivity (Dashboard)
                    startActivity(new Intent(LoginActivity.this, MainActivity.class));
                    // Close LoginActivity so pressing Back does not return to login screen
                    finish();
                })
                .addOnFailureListener(e ->
                        // Show error message (e.g., wrong password or network issue) via Toast
                        Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }
}