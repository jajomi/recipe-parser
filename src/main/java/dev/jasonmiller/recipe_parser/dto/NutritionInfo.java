package dev.jasonmiller.recipe_parser.dto;

import java.util.Map;

public class NutritionInfo {

    private String calories;
    private Map<String, Object> raw;

    public NutritionInfo() {
    }

    public NutritionInfo(String calories, Map<String, Object> raw) {
        this.calories = calories;
        this.raw = raw;
    }

    public String getCalories() {
        return calories;
    }

    public void setCalories(String calories) {
        this.calories = calories;
    }

    public Map<String, Object> getRaw() {
        return raw;
    }

    public void setRaw(Map<String, Object> raw) {
        this.raw = raw;
    }
}
