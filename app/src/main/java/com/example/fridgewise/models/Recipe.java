package com.example.fridgewise.models;

import java.util.List;

public class Recipe {
    private String title;
    private String prepTime;
    private List<String> ingredients;
    private String instructions;

    public Recipe(String title, String prepTime, List<String> ingredients, String instructions) {
        this.title = title;
        this.prepTime = prepTime;
        this.ingredients = ingredients;
        this.instructions = instructions;
    }

    public String getTitle() { return title; }
    public String getPrepTime() { return prepTime; }
    public List<String> getIngredients() { return ingredients; }
    public String getInstructions() { return instructions; }
}