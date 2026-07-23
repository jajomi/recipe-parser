package dev.jasonmiller.recipe_parser.dto;

import java.util.List;

public class RecipeInstruction {

    private int step;
    private String section;
    private String text;

    public RecipeInstruction() {
    }

    public RecipeInstruction(int step, String section, String text) {
        this.step = step;
        this.section = section;
        this.text = text;
    }

    public int getStep() {
        return step;
    }

    public void setStep(int step) {
        this.step = step;
    }

    public String getSection() {
        return section;
    }

    public void setSection(String section) {
        this.section = section;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }
}
