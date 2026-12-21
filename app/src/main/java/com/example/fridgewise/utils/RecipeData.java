package com.example.fridgewise.utils;

import com.example.fridgewise.models.Recipe;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class RecipeData {
    public static List<Recipe> getAllRecipes() {
        List<Recipe> recipes = new ArrayList<>();

        // --- Single-Ingredient Quick Recipes (Works even with 1 item in fridge) ---
        recipes.add(new Recipe("Soft Boiled or Poached Eggs", "7 Mins",
                Collections.singletonList("egg"),
                "1. Bring a small pot of water to a gentle boil.\n2. Carefully lower eggs into the water.\n3. Cook for 6–7 minutes for soft-boiled or 10 minutes for hard-boiled. Peel and season with salt & pepper."));

        recipes.add(new Recipe("Warm Spiced Milk", "5 Mins",
                Collections.singletonList("milk"),
                "1. Pour milk into a small saucepan.\n2. Heat on low flame until warm and frothy (do not boil over).\n3. Pour into a mug and enjoy warm."));

        recipes.add(new Recipe("Crispy Pan-Toasted Bread", "5 Mins",
                Collections.singletonList("bread"),
                "1. Heat a flat pan or skillet on medium flame.\n2. Place bread slices on the pan and toast for 2 minutes each side until golden and crisp.\n3. Serve warm."));

        recipes.add(new Recipe("Steamed Herb Chicken", "20 Mins",
                Collections.singletonList("chicken"),
                "1. Cut chicken into bite-sized pieces.\n2. Sear in a pan with a splash of water, salt, and pepper.\n3. Cover and cook for 12 minutes until tender."));

        recipes.add(new Recipe("Caramelized Pan-Seared Banana", "6 Mins",
                Collections.singletonList("banana"),
                "1. Slice bananas lengthwise.\n2. Heat a non-stick pan on medium heat and place banana slices flat-side down.\n3. Cook for 2–3 minutes per side until golden and sweet."));

        recipes.add(new Recipe("Warm Cinnamon Baked Apple", "15 Mins",
                Collections.singletonList("apple"),
                "1. Core and slice the apple into wedges.\n2. Place in a covered pan with a splash of water.\n3. Simmer on low heat for 10 minutes until soft and tender."));

        recipes.add(new Recipe("Roasted Garlic-Free Tomato Slices", "10 Mins",
                Collections.singletonList("tomato"),
                "1. Slice fresh tomatoes thickly.\n2. Sear on a hot non-stick pan for 2 minutes each side.\n3. Sprinkle with salt and black pepper and serve."));

        recipes.add(new Recipe("Crispy Pan Potato Wedges", "20 Mins",
                Collections.singletonList("potato"),
                "1. Wash and cut potatoes into thin wedges.\n2. Cook in a covered skillet with a splash of water and salt for 12 minutes.\n3. Uncover and crisp on medium-high heat for 5 minutes."));

        // --- Multi-Ingredient Recipes ---
        recipes.add(new Recipe("Classic Creamy Scrambled Eggs", "8 Mins",
                Arrays.asList("egg", "milk"),
                "1. Whisk eggs and milk together until smooth.\n2. Pour into a non-stick pan on low heat.\n3. Gently fold with a spatula until soft and creamy."));

        recipes.add(new Recipe("Creamy Chicken & Egg Skillet", "15 Mins",
                Arrays.asList("chicken", "egg", "milk"),
                "1. Pan-fry diced chicken pieces until fully cooked.\n2. Whisk eggs with a splash of milk.\n3. Pour egg mixture over chicken and cook on low heat until fluffy."));

        recipes.add(new Recipe("Egg & Toast Breakfast", "10 Mins",
                Arrays.asList("egg", "bread"),
                "1. Toast bread slices until golden.\n2. Fry or scramble eggs in a non-stick pan.\n3. Serve eggs over warm toast."));

        recipes.add(new Recipe("Banana Milkshake", "5 Mins",
                Arrays.asList("banana", "milk"),
                "1. Peel and slice ripe bananas.\n2. Blend with chilled milk for 45 seconds until smooth and creamy.\n3. Pour into a glass and serve cold."));

        recipes.add(new Recipe("Cheese Omelette", "10 Mins",
                Arrays.asList("egg", "milk", "cheese", "butter"),
                "1. Beat eggs with a splash of milk.\n2. Melt butter in a pan.\n3. Pour eggs, add grated cheese, fold and serve."));

        recipes.add(new Recipe("Chicken Vegetable Stir Fry", "20 Mins",
                Arrays.asList("chicken", "tomato", "onion", "capsicum"),
                "1. Cut chicken into strips and fry until golden.\n2. Toss in chopped vegetables and spices.\n3. Cook on high flame for 5 minutes."));

        recipes.add(new Recipe("French Toast", "15 Mins",
                Arrays.asList("bread", "egg", "milk", "sugar"),
                "1. Whisk egg, milk, and sugar.\n2. Dip bread slices in mixture.\n3. Toast on pan with butter until golden brown."));

        recipes.add(new Recipe("Fresh Fruit Smoothie", "5 Mins",
                Arrays.asList("milk", "banana", "apple", "yogurt"),
                "1. Chop fruits into small pieces.\n2. Blend with chilled milk and yogurt until smooth."));

        recipes.add(new Recipe("Tomato Pasta", "25 Mins",
                Arrays.asList("pasta", "tomato", "garlic", "cheese"),
                "1. Boil pasta until soft.\n2. Make sauce with crushed tomatoes and garlic.\n3. Mix pasta and top with cheese."));

        return recipes;
    }
}