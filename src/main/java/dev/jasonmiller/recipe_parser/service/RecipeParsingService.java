package dev.jasonmiller.recipe_parser.service;

import dev.jasonmiller.recipe_parser.dto.RecipeResponse;
import dev.jasonmiller.recipe_parser.exception.NoRecipeFoundException;
import dev.jasonmiller.recipe_parser.extractor.RecipeExtractor;
import dev.jasonmiller.recipe_parser.fetcher.PageFetcher;
import org.jsoup.nodes.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class RecipeParsingService {

    private static final Logger logger = LoggerFactory.getLogger(RecipeParsingService.class);

    private final PageFetcher pageFetcher;
    private final List<RecipeExtractor> extractors;

    public RecipeParsingService(PageFetcher pageFetcher, List<RecipeExtractor> extractors) {
        this.pageFetcher = pageFetcher;
        this.extractors = extractors;
    }

    public RecipeResponse parseRecipe(String url) {
        Document document = pageFetcher.fetch(url);

        for (RecipeExtractor extractor : extractors) {
            try {
                Optional<RecipeResponse> result = extractor.extract(document, url);
                if (result.isPresent()) {
                    logger.info("Recipe extracted successfully using {} strategy from {}", extractor.getMethodName(), url);
                    return result.get();
                }
            } catch (Exception e) {
                logger.warn("Extractor {} failed for {}: {}", extractor.getMethodName(), url, e.getMessage());
            }
        }

        // Future extension: headless browser rendering for JS-heavy sites that don't
        // serve JSON-LD in the initial HTML response. Currently out of scope.
        throw new NoRecipeFoundException(url);
    }
}
