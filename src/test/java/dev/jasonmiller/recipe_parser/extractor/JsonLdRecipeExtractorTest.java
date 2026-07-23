package dev.jasonmiller.recipe_parser.extractor;

import dev.jasonmiller.recipe_parser.dto.RecipeResponse;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class JsonLdRecipeExtractorTest {

    private JsonLdRecipeExtractor extractor;

    @BeforeEach
    void setUp() {
        extractor = new JsonLdRecipeExtractor();
    }

    @Test
    void extract_flatRecipe_parsesAllFields() throws Exception {
        Document doc = loadFixture("flat-recipe.html");

        Optional<RecipeResponse> result = extractor.extract(doc, "https://example.com/flat");

        assertTrue(result.isPresent());
        RecipeResponse r = result.get();
        assertEquals("https://example.com/flat", r.getSourceUrl());
        assertEquals("Simple Pancakes", r.getName());
        assertEquals("John Chef", r.getAuthor());
        assertEquals("Fluffy homemade pancakes ready in 15 minutes.", r.getDescription());
        assertEquals(1, r.getImages().size());
        assertEquals("https://example.com/pancakes.jpg", r.getImages().get(0));
        assertEquals(10L, r.getPrepTimeMinutes());
        assertEquals(15L, r.getCookTimeMinutes());
        assertEquals(25L, r.getTotalTimeMinutes());
        assertEquals("4 servings", r.getServings());
        assertEquals("Breakfast", r.getCategory());
        assertEquals("American", r.getCuisine());
        assertEquals(4, r.getIngredients().size());
        assertEquals("1 cup flour", r.getIngredients().get(0));
        assertEquals(3, r.getInstructions().size());
        assertEquals(1, r.getInstructions().get(0).getStep());
        assertNull(r.getInstructions().get(0).getSection());
        assertEquals("Mix dry ingredients in a bowl.", r.getInstructions().get(0).getText());
        assertEquals("JSON_LD", r.getExtractionMethod());
        assertNotNull(r.getNutrition());
        assertEquals("350 calories", r.getNutrition().getCalories());
        assertNotNull(r.getNutrition().getRaw());
    }

    @Test
    void extract_graphWrappedRecipe_findsRecipeInsideGraph() throws Exception {
        Document doc = loadFixture("graph-recipe.html");

        Optional<RecipeResponse> result = extractor.extract(doc, "https://example.com/graph");

        assertTrue(result.isPresent());
        RecipeResponse r = result.get();
        assertEquals("Graph Wrapped Salad", r.getName());
        assertEquals("Jane Doe", r.getAuthor());
        assertEquals(2, r.getImages().size());
        assertEquals("https://example.com/salad1.jpg", r.getImages().get(0));
        assertEquals("https://example.com/salad2.jpg", r.getImages().get(1));
        assertEquals(5L, r.getPrepTimeMinutes());
        assertEquals(0L, r.getCookTimeMinutes());
        assertEquals(3, r.getInstructions().size());
        assertEquals("Chop all vegetables.", r.getInstructions().get(0).getText());
    }

    @Test
    void extract_sectionedInstructions_flattensWithSections() throws Exception {
        Document doc = loadFixture("sectioned-recipe.html");

        Optional<RecipeResponse> result = extractor.extract(doc, "https://example.com/sectioned");

        assertTrue(result.isPresent());
        RecipeResponse r = result.get();
        assertEquals("Layered Pasta", r.getName());
        assertEquals("Mario, Luigi", r.getAuthor());
        assertEquals(1, r.getImages().size());
        assertEquals("https://example.com/pasta.jpg", r.getImages().get(0));
        assertEquals(20L, r.getPrepTimeMinutes());
        assertEquals(90L, r.getCookTimeMinutes());
        assertEquals(110L, r.getTotalTimeMinutes());
        assertEquals("6 servings", r.getServings());
        assertEquals("Main Course, Italian", r.getCategory());
        assertEquals("Italian, Mediterranean", r.getCuisine());
        assertEquals(5, r.getInstructions().size());
        assertEquals("Prepare the sauce", r.getInstructions().get(0).getSection());
        assertEquals("Heat marinara in a saucepan.", r.getInstructions().get(0).getText());
        assertEquals(1, r.getInstructions().get(0).getStep());
        assertEquals("Assemble the dish", r.getInstructions().get(2).getSection());
        assertEquals(3, r.getInstructions().get(2).getStep());
        assertNull(r.getInstructions().get(4).getSection());
        assertEquals(5, r.getInstructions().get(4).getStep());
        assertEquals("Bake at 375F for 30 minutes.", r.getInstructions().get(4).getText());
    }

    @Test
    void extract_arrayTypeRecipe_detectsRecipeInTypeArray() throws Exception {
        Document doc = loadFixture("array-type-recipe.html");

        Optional<RecipeResponse> result = extractor.extract(doc, "https://example.com/array-type");

        assertTrue(result.isPresent());
        RecipeResponse r = result.get();
        assertEquals("Array Type Soup", r.getName());
        assertEquals("Soup Kitchen", r.getAuthor());
        assertEquals("Soup", r.getCategory());
        assertEquals("French", r.getCuisine());
        assertEquals(60L, r.getTotalTimeMinutes());
        assertEquals(2, r.getInstructions().size());
    }

    @Test
    void extract_noRecipe_returnsEmpty() throws Exception {
        Document doc = loadFixture("no-recipe.html");

        Optional<RecipeResponse> result = extractor.extract(doc, "https://example.com/no-recipe");

        assertFalse(result.isPresent());
    }

    private Document loadFixture(String name) throws IOException {
        try (InputStream is = getClass().getResourceAsStream("/fixtures/" + name)) {
            if (is == null) throw new IOException("Fixture not found: " + name);
            String html = new String(is.readAllBytes(), StandardCharsets.UTF_8);
            return Jsoup.parse(html);
        }
    }
}
