package dev.jasonmiller.recipe_parser.extractor;

import dev.jasonmiller.recipe_parser.dto.RecipeResponse;
import org.jsoup.nodes.Document;

import java.util.Optional;

public interface RecipeExtractor {

    Optional<RecipeResponse> extract(Document document, String sourceUrl);

    String getMethodName();
}
