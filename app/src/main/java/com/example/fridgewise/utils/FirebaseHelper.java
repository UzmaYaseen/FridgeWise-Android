package com.example.fridgewise.utils;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class FirebaseHelper {
    public static final String DB_URL = "https://fridgewise-922c8-default-rtdb.asia-southeast1.firebasedatabase.app/";

    public static DatabaseReference getUserRef(String uid) {
        return FirebaseDatabase.getInstance(DB_URL).getReference("Users").child(uid);
    }
}