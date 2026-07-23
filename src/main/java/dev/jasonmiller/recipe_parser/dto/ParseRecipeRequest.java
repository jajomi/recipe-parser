package dev.jasonmiller.recipe_parser.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class ParseRecipeRequest {

    @NotBlank(message = "URL must not be blank")
    @Pattern(regexp = "^https?://.+", message = "URL must start with http:// or https://")
    private String url;

    public ParseRecipeRequest() {
    }

    public ParseRecipeRequest(String url) {
        this.url = url;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }
}
