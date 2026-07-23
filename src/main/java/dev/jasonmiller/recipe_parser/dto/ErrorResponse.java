package dev.jasonmiller.recipe_parser.dto;

public class ErrorResponse {

    private String sourceUrl;
    private String error;
    private String message;

    public ErrorResponse() {
    }

    public ErrorResponse(String sourceUrl, String error, String message) {
        this.sourceUrl = sourceUrl;
        this.error = error;
        this.message = message;
    }

    public String getSourceUrl() {
        return sourceUrl;
    }

    public void setSourceUrl(String sourceUrl) {
        this.sourceUrl = sourceUrl;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
