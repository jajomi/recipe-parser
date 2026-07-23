package dev.jasonmiller.recipe_parser.dto;

import java.util.List;

public class RecipeResponse {

    private String sourceUrl;
    private String name;
    private String author;
    private String description;
    private List<String> images;
    private Long prepTimeMinutes;
    private Long cookTimeMinutes;
    private Long totalTimeMinutes;
    private String servings;
    private String category;
    private String cuisine;
    private List<String> ingredients;
    private List<RecipeInstruction> instructions;
    private NutritionInfo nutrition;
    private String extractionMethod;

    public String getSourceUrl() {
        return sourceUrl;
    }

    public void setSourceUrl(String sourceUrl) {
        this.sourceUrl = sourceUrl;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<String> getImages() {
        return images;
    }

    public void setImages(List<String> images) {
        this.images = images;
    }

    public Long getPrepTimeMinutes() {
        return prepTimeMinutes;
    }

    public void setPrepTimeMinutes(Long prepTimeMinutes) {
        this.prepTimeMinutes = prepTimeMinutes;
    }

    public Long getCookTimeMinutes() {
        return cookTimeMinutes;
    }

    public void setCookTimeMinutes(Long cookTimeMinutes) {
        this.cookTimeMinutes = cookTimeMinutes;
    }

    public Long getTotalTimeMinutes() {
        return totalTimeMinutes;
    }

    public void setTotalTimeMinutes(Long totalTimeMinutes) {
        this.totalTimeMinutes = totalTimeMinutes;
    }

    public String getServings() {
        return servings;
    }

    public void setServings(String servings) {
        this.servings = servings;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getCuisine() {
        return cuisine;
    }

    public void setCuisine(String cuisine) {
        this.cuisine = cuisine;
    }

    public List<String> getIngredients() {
        return ingredients;
    }

    public void setIngredients(List<String> ingredients) {
        this.ingredients = ingredients;
    }

    public List<RecipeInstruction> getInstructions() {
        return instructions;
    }

    public void setInstructions(List<RecipeInstruction> instructions) {
        this.instructions = instructions;
    }

    public NutritionInfo getNutrition() {
        return nutrition;
    }

    public void setNutrition(NutritionInfo nutrition) {
        this.nutrition = nutrition;
    }

    public String getExtractionMethod() {
        return extractionMethod;
    }

    public void setExtractionMethod(String extractionMethod) {
        this.extractionMethod = extractionMethod;
    }
}
