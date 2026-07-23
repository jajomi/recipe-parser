package dev.jasonmiller.recipe_parser.exception;

public class FetchException extends RuntimeException {

    private final String sourceUrl;

    public FetchException(String sourceUrl, String message, Throwable cause) {
        super(message, cause);
        this.sourceUrl = sourceUrl;
    }

    public String getSourceUrl() {
        return sourceUrl;
    }
}
