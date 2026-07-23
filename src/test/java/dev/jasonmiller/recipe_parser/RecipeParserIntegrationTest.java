package dev.jasonmiller.recipe_parser;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import dev.jasonmiller.recipe_parser.dto.RecipeResponse;
import dev.jasonmiller.recipe_parser.service.RecipeParsingService;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class RecipeParserIntegrationTest {

    @Autowired
    private RecipeParsingService service;

    @Test
    @Disabled("Requires network access — enable manually for live verification")
    void parseRecipe_allrecipes_parsesSuccessfully() {
        RecipeResponse response = service.parseRecipe(
                "https://www.allrecipes.com/dirty-cabbage-recipe-11952912");

        assertNotNull(response);
        assertNotNull(response.getName());
        assertNotNull(response.getIngredients());
        assertFalse(response.getIngredients().isEmpty());
        assertEquals("JSON_LD", response.getExtractionMethod());
    }

    @Test
    @Disabled("Requires network access — enable manually for live verification")
    void parseRecipe_delish_parsesSuccessfully() {
        RecipeResponse response = service.parseRecipe(
                "https://www.delish.com/cooking/recipe-ideas/a46330/skillet-sicilian-chicken-recipe/");

        assertNotNull(response);
        assertNotNull(response.getName());
        assertEquals("JSON_LD", response.getExtractionMethod());
    }

    @Test
    @Disabled("Requires network access — enable manually for live verification")
    void parseRecipe_foodnetwork_parsesSuccessfully() {
        RecipeResponse response = service.parseRecipe(
                "https://www.foodnetwork.com/recipes/food-network-kitchen/bell-pepper-keto-nachos-5224931");

        assertNotNull(response);
        assertNotNull(response.getName());
        assertEquals("JSON_LD", response.getExtractionMethod());
    }

    @Test
    @Disabled("Requires network access and GEMINI_API_KEY env var — enable manually for live verification")
    void parseRecipe_nonJsonLdPage_usesGeminiFallback() {
        RecipeResponse response = service.parseRecipe(
                "https://www.simplyrecipes.com/recipes/homemade_pizza/");

        assertNotNull(response);
        assertNotNull(response.getName());
        assertNotNull(response.getIngredients());
        assertFalse(response.getIngredients().isEmpty());
        assertEquals("LLM_GEMINI", response.getExtractionMethod());
    }
}
