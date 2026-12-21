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
import com.example.fridgewise.adapters.RecipeAdapter;
import com.example.fridgewise.models.FoodItem;
import com.example.fridgewise.models.Recipe;
import com.example.fridgewise.utils.DateUtils;
import com.example.fridgewise.utils.RecipeData;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class RecipesFragment extends Fragment {

    private static final String DB_URL = "https://fridgewise-922c8-default-rtdb.asia-southeast1.firebasedatabase.app/";

    private final List<Recipe> suggestedRecipes = new ArrayList<>();
    private RecipeAdapter adapter;
    private TextView tvSubtitle;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_recipes, container, false);

        tvSubtitle = view.findViewById(R.id.tvRecipeSubtitle);
        RecyclerView rv = view.findViewById(R.id.rvRecipes);
        rv.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new RecipeAdapter(getContext(), suggestedRecipes);
        rv.setAdapter(adapter);

        matchRecipesWithFridge();
        return view;
    }

    private boolean isSameIngredient(String fridgeItem, String recipeIng) {
        String f = fridgeItem.toLowerCase().trim();
        String r = recipeIng.toLowerCase().trim();
        return f.equals(r)
                || f.equals(r + "s")
                || r.equals(f + "s")
                || f.equals(r + "es")
                || r.equals(f + "es");
    }

    // Generates a tailored single-item recipe for ANY item in the fridge based on its category
    private Recipe buildDynamicSingleItemRecipe(FoodItem item) {
        String rawName = item.getName() != null ? item.getName().trim() : "Item";
        String displayName = rawName.substring(0, 1).toUpperCase() + rawName.substring(1);
        String cat = item.getCategory() != null ? item.getCategory() : "Others";
        List<String> singleIng = Collections.singletonList(rawName.toLowerCase());

        if ("Vegetables".equalsIgnoreCase(cat)) {
            return new Recipe(
                    "Sautéed & Seasoned " + displayName,
                    "10 Mins",
                    singleIng,
                    "1. Wash and chop " + displayName + " into bite-sized pieces.\n"
                            + "2. Heat a non-stick skillet on medium flame and toss in the " + displayName + ".\n"
                            + "3. Season lightly with salt & black pepper, sauté for 6–8 minutes until tender-crisp, and serve warm."
            );
        } else if ("Fruits".equalsIgnoreCase(cat)) {
            return new Recipe(
                    "Chilled Fresh " + displayName + " Bowl",
                    "5 Mins",
                    singleIng,
                    "1. Rinse " + displayName + " thoroughly with cold water.\n"
                            + "2. Peel (if needed) and slice into neat, bite-sized cubes.\n"
                            + "3. Serve chilled in a bowl as a refreshing healthy snack."
            );
        } else if ("Meat".equalsIgnoreCase(cat)) {
            return new Recipe(
                    "Pan-Seared Herb " + displayName,
                    "20 Mins",
                    singleIng,
                    "1. Clean and cut " + displayName + " into even portions and season with salt and pepper.\n"
                            + "2. Sear in a covered pan over medium heat with a splash of water.\n"
                            + "3. Cook for 15–18 minutes until fully cooked through and tender."
            );
        } else if ("Dairy".equalsIgnoreCase(cat)) {
            return new Recipe(
                    "Simple Warm / Chilled " + displayName + " Serving",
                    "5 Mins",
                    singleIng,
                    "1. Check freshness and portion out " + displayName + ".\n"
                            + "2. If liquid, warm gently on low heat without boiling; if solid, slice or whisk smooth.\n"
                            + "3. Serve immediately while fresh."
            );
        } else if ("Bakery".equalsIgnoreCase(cat)) {
            return new Recipe(
                    "Warm Pan-Toasted " + displayName,
                    "5 Mins",
                    singleIng,
                    "1. Preheat a flat skillet or toaster on medium heat.\n"
                            + "2. Warm or toast " + displayName + " for 2 minutes on each side until crisp and aromatic.\n"
                            + "3. Serve warm right away."
            );
        } else if ("Drinks".equalsIgnoreCase(cat)) {
            return new Recipe(
                    "Chilled Frothy " + displayName + " Refresher",
                    "3 Mins",
                    singleIng,
                    "1. Shake or stir " + displayName + " well before pouring.\n"
                            + "2. Pour over ice cubes or blend briefly for a frothy texture.\n"
                            + "3. Serve cold immediately."
            );
        } else if ("Frozen".equalsIgnoreCase(cat) || "Leftovers".equalsIgnoreCase(cat)) {
            return new Recipe(
                    "Quick Skillet-Reheated " + displayName,
                    "10 Mins",
                    singleIng,
                    "1. Place " + displayName + " in a covered pan over medium-low heat with a tablespoon of water.\n"
                            + "2. Stir occasionally for 7–10 minutes until heated evenly all the way through.\n"
                            + "3. Serve hot."
            );
        } else {
            return new Recipe(
                    "Quick Prepared " + displayName,
                    "10 Mins",
                    singleIng,
                    "1. Prepare and portion " + displayName + " cleanly.\n"
                            + "2. Warm or toss in a pan over medium heat for 5–8 minutes as needed.\n"
                            + "3. Season to taste and serve fresh."
            );
        }
    }

    private void matchRecipesWithFridge() {
        String uid = FirebaseAuth.getInstance().getUid();
        if (uid == null) return;

        FirebaseDatabase.getInstance(DB_URL).getReference("Users").child(uid).child("FridgeItems")
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        List<FoodItem> fridgeItems = new ArrayList<>();
                        List<String> availableNames = new ArrayList<>();
                        List<String> expiringNames = new ArrayList<>();

                        for (DataSnapshot ds : snapshot.getChildren()) {
                            FoodItem item = ds.getValue(FoodItem.class);
                            if (item != null && item.getName() != null && !item.getName().trim().isEmpty()) {
                                fridgeItems.add(item);
                                String cleanName = item.getName().toLowerCase().trim();
                                availableNames.add(cleanName);
                                if (DateUtils.getRemainingDays(item.getExpiryTimestamp()) <= 2) {
                                    expiringNames.add(cleanName);
                                }
                            }
                        }

                        suggestedRecipes.clear();

                        if (fridgeItems.isEmpty()) {
                            tvSubtitle.setText("Your fridge is empty! Add items to get instant recipes.");
                            adapter.notifyDataSetChanged();
                            return;
                        }

                        List<Recipe> allRecipes = RecipeData.getAllRecipes();
                        List<Recipe> expiringPriorityRecipes = new ArrayList<>();
                        List<Recipe> otherMatchedRecipes = new ArrayList<>();

                        // 1. Match pre-defined recipes whose ALL ingredients are in the fridge
                        for (Recipe recipe : allRecipes) {
                            boolean allIngredientsInFridge = true;
                            boolean usesExpiringItem = false;

                            for (String ing : recipe.getIngredients()) {
                                boolean foundInFridge = false;
                                for (String fridgeItem : availableNames) {
                                    if (isSameIngredient(fridgeItem, ing)) {
                                        foundInFridge = true;
                                        break;
                                    }
                                }
                                if (!foundInFridge) {
                                    allIngredientsInFridge = false;
                                    break;
                                }

                                for (String expItem : expiringNames) {
                                    if (isSameIngredient(expItem, ing)) {
                                        usesExpiringItem = true;
                                        break;
                                    }
                                }
                            }

                            if (allIngredientsInFridge) {
                                if (usesExpiringItem) {
                                    expiringPriorityRecipes.add(recipe);
                                } else {
                                    otherMatchedRecipes.add(recipe);
                                }
                            }
                        }

                        suggestedRecipes.addAll(expiringPriorityRecipes);
                        suggestedRecipes.addAll(otherMatchedRecipes);

                        // 2. Also generate a single-item recipe for ANY fridge item that doesn't already have a 1-item recipe
                        for (FoodItem item : fridgeItems) {
                            String cleanName = item.getName().toLowerCase().trim();
                            boolean alreadyHasSingleRecipe = false;
                            for (Recipe existing : suggestedRecipes) {
                                if (existing.getIngredients().size() == 1
                                        && isSameIngredient(cleanName, existing.getIngredients().get(0))) {
                                    alreadyHasSingleRecipe = true;
                                    break;
                                }
                            }
                            if (!alreadyHasSingleRecipe) {
                                Recipe dynamicSingle = buildDynamicSingleItemRecipe(item);
                                if (DateUtils.getRemainingDays(item.getExpiryTimestamp()) <= 2) {
                                    suggestedRecipes.add(0, dynamicSingle); // Expiring items at top
                                } else {
                                    suggestedRecipes.add(dynamicSingle);
                                }
                            }
                        }

                        tvSubtitle.setText("🍳 Found " + suggestedRecipes.size() + " recipes using only your fridge items!");
                        adapter.notifyDataSetChanged();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) { }
                });
    }
}