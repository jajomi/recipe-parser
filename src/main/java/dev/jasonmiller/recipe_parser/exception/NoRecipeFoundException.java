package dev.jasonmiller.recipe_parser.exception;

public class NoRecipeFoundException extends RuntimeException {

    private final String sourceUrl;

    public NoRecipeFoundException(String sourceUrl) {
        super("Could not locate structured recipe data on this page.");
        this.sourceUrl = sourceUrl;
    }

    public String getSourceUrl() {
        return sourceUrl;
    }
}
