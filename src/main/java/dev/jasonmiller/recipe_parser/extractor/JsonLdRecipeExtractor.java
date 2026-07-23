package dev.jasonmiller.recipe_parser.extractor;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import dev.jasonmiller.recipe_parser.dto.NutritionInfo;
import dev.jasonmiller.recipe_parser.dto.RecipeInstruction;
import dev.jasonmiller.recipe_parser.dto.RecipeResponse;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.*;

@Component
@Order(1)
public class JsonLdRecipeExtractor implements RecipeExtractor {

    private static final Logger logger = LoggerFactory.getLogger(JsonLdRecipeExtractor.class);
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public Optional<RecipeResponse> extract(Document document, String sourceUrl) {
        Elements scriptTags = document.select("script[type=application/ld+json]");

        for (Element script : scriptTags) {
            try {
                String json = script.html();
                JsonNode root = objectMapper.readTree(json);
                JsonNode recipeNode = findRecipeNode(root);

                if (recipeNode != null) {
                    RecipeResponse response = mapRecipeNode(recipeNode, sourceUrl);
                    response.setExtractionMethod(getMethodName());
                    return Optional.of(response);
                }
            } catch (Exception e) {
                logger.warn("Failed to parse a JSON-LD script tag: {}", e.getMessage());
            }
        }

        return Optional.empty();
    }

    @Override
    public String getMethodName() {
        return "JSON_LD";
    }

    private JsonNode findRecipeNode(JsonNode node) {
        if (node == null || node.isNull()) {
            return null;
        }

        if (node.isArray()) {
            for (JsonNode element : node) {
                JsonNode found = findRecipeNode(element);
                if (found != null) return found;
            }
            return null;
        }

        if (node.isObject()) {
            if (isRecipeType(node)) {
                return node;
            }

            JsonNode graph = node.get("@graph");
            if (graph != null && graph.isArray()) {
                for (JsonNode element : graph) {
                    JsonNode found = findRecipeNode(element);
                    if (found != null) return found;
                }
            }
        }

        return null;
    }

    private boolean isRecipeType(JsonNode node) {
        JsonNode typeNode = node.get("@type");
        if (typeNode == null) return false;

        if (typeNode.isTextual()) {
            return "Recipe".equals(typeNode.asText());
        }

        if (typeNode.isArray()) {
            for (JsonNode t : typeNode) {
                if (t.isTextual() && "Recipe".equals(t.asText())) {
                    return true;
                }
            }
        }

        return false;
    }

    private RecipeResponse mapRecipeNode(JsonNode recipe, String sourceUrl) {
        RecipeResponse response = new RecipeResponse();
        response.setSourceUrl(sourceUrl);
        response.setName(getStringField(recipe, "name"));
        response.setAuthor(extractAuthor(recipe.get("author")));
        response.setDescription(getStringField(recipe, "description"));
        response.setImages(extractImages(recipe.get("image")));
        response.setPrepTimeMinutes(parseIsoDuration(recipe.get("prepTime")));
        response.setCookTimeMinutes(parseIsoDuration(recipe.get("cookTime")));
        response.setTotalTimeMinutes(parseIsoDuration(recipe.get("totalTime")));
        response.setServings(extractServings(recipe.get("recipeYield")));
        response.setCategory(extractStringOrArray(recipe.get("recipeCategory")));
        response.setCuisine(extractStringOrArray(recipe.get("recipeCuisine")));
        response.setIngredients(extractIngredients(recipe.get("recipeIngredient")));
        response.setInstructions(extractInstructions(recipe.get("recipeInstructions")));
        response.setNutrition(extractNutrition(recipe.get("nutrition")));
        return response;
    }

    private String getStringField(JsonNode node, String field) {
        JsonNode value = node.get(field);
        if (value == null || value.isNull()) return null;
        if (value.isTextual()) return value.asText();
        return value.toString();
    }

    private String extractAuthor(JsonNode authorNode) {
        if (authorNode == null || authorNode.isNull()) return null;

        if (authorNode.isTextual()) return authorNode.asText();

        if (authorNode.isArray()) {
            List<String> names = new ArrayList<>();
            for (JsonNode item : authorNode) {
                String name = resolveAuthorName(item);
                if (name != null) names.add(name);
            }
            return names.isEmpty() ? null : String.join(", ", names);
        }

        if (authorNode.isObject()) {
            return resolveAuthorName(authorNode);
        }

        return null;
    }

    private String resolveAuthorName(JsonNode node) {
        if (node == null || node.isNull()) return null;
        if (node.isTextual()) return node.asText();
        JsonNode name = node.get("name");
        if (name != null && name.isTextual()) return name.asText();
        return null;
    }

    private List<String> extractImages(JsonNode imageNode) {
        if (imageNode == null || imageNode.isNull()) return null;

        List<String> urls = new ArrayList<>();

        if (imageNode.isTextual()) {
            urls.add(imageNode.asText());
        } else if (imageNode.isArray()) {
            for (JsonNode item : imageNode) {
                String url = resolveImageUrl(item);
                if (url != null) urls.add(url);
            }
        } else if (imageNode.isObject()) {
            String url = resolveImageUrl(imageNode);
            if (url != null) urls.add(url);
        }

        return urls.isEmpty() ? null : urls;
    }

    private String resolveImageUrl(JsonNode node) {
        if (node == null || node.isNull()) return null;
        if (node.isTextual()) return node.asText();
        if (node.isObject()) {
            JsonNode url = node.get("url");
            if (url != null && url.isTextual()) return url.asText();
        }
        return null;
    }

    private Long parseIsoDuration(JsonNode node) {
        if (node == null || node.isNull()) return null;
        try {
            Duration duration = Duration.parse(node.asText());
            return duration.toMinutes();
        } catch (Exception e) {
            logger.warn("Failed to parse ISO 8601 duration '{}': {}", node.asText(), e.getMessage());
            return null;
        }
    }

    private String extractServings(JsonNode yieldNode) {
        if (yieldNode == null || yieldNode.isNull()) return null;
        if (yieldNode.isTextual()) return yieldNode.asText();
        if (yieldNode.isNumber()) return yieldNode.asText();
        if (yieldNode.isArray() && yieldNode.size() > 0) {
            JsonNode first = yieldNode.get(0);
            if (first.isTextual()) return first.asText();
            if (first.isNumber()) return first.asText();
        }
        return yieldNode.asText();
    }

    private String extractStringOrArray(JsonNode node) {
        if (node == null || node.isNull()) return null;
        if (node.isTextual()) return node.asText();
        if (node.isArray()) {
            List<String> values = new ArrayList<>();
            for (JsonNode item : node) {
                if (item.isTextual()) values.add(item.asText());
            }
            return values.isEmpty() ? null : String.join(", ", values);
        }
        return node.asText();
    }

    private List<String> extractIngredients(JsonNode ingredientNode) {
        if (ingredientNode == null || ingredientNode.isNull()) return null;
        if (!ingredientNode.isArray()) return null;

        List<String> ingredients = new ArrayList<>();
        for (JsonNode item : ingredientNode) {
            if (item.isTextual()) ingredients.add(item.asText());
        }
        return ingredients.isEmpty() ? null : ingredients;
    }

    private List<RecipeInstruction> extractInstructions(JsonNode instructionsNode) {
        if (instructionsNode == null || instructionsNode.isNull()) return null;

        if (instructionsNode.isTextual()) {
            return splitInstructionText(instructionsNode.asText());
        }

        if (!instructionsNode.isArray()) return null;

        List<RecipeInstruction> instructions = new ArrayList<>();
        int stepCounter = 1;

        for (JsonNode item : instructionsNode) {
            if (item.isTextual()) {
                instructions.add(new RecipeInstruction(stepCounter++, null, item.asText()));
            } else if (item.isObject()) {
                String type = item.has("@type") ? item.get("@type").asText() : "";

                if ("HowToSection".equals(type)) {
                    String sectionName = item.has("name") ? item.get("name").asText() : null;
                    JsonNode subItems = item.get("itemListElement");
                    if (subItems != null && subItems.isArray()) {
                        for (JsonNode subItem : subItems) {
                            String text = extractStepText(subItem);
                            if (text != null) {
                                instructions.add(new RecipeInstruction(stepCounter++, sectionName, text));
                            }
                        }
                    }
                } else {
                    String text = extractStepText(item);
                    if (text != null) {
                        instructions.add(new RecipeInstruction(stepCounter++, null, text));
                    }
                }
            }
        }

        return instructions.isEmpty() ? null : instructions;
    }

    private String extractStepText(JsonNode node) {
        if (node == null || node.isNull()) return null;
        if (node.isTextual()) return node.asText();

        JsonNode text = node.get("text");
        if (text != null && text.isTextual()) return text.asText();

        return null;
    }

    private List<RecipeInstruction> splitInstructionText(String text) {
        if (text == null || text.isBlank()) return null;
        String[] lines = text.split("\\r?\\n");
        List<RecipeInstruction> instructions = new ArrayList<>();
        int step = 1;
        for (String line : lines) {
            String trimmed = line.trim();
            if (!trimmed.isEmpty()) {
                instructions.add(new RecipeInstruction(step++, null, trimmed));
            }
        }
        return instructions.isEmpty() ? null : instructions;
    }

    private NutritionInfo extractNutrition(JsonNode nutritionNode) {
        if (nutritionNode == null || nutritionNode.isNull() || !nutritionNode.isObject()) return null;

        try {
            Map<String, Object> raw = objectMapper.convertValue(nutritionNode, new TypeReference<Map<String, Object>>() {});

            String calories = null;
            JsonNode caloriesNode = nutritionNode.get("calories");
            if (caloriesNode != null) {
                if (caloriesNode.isTextual()) {
                    calories = caloriesNode.asText();
                } else if (caloriesNode.isNumber()) {
                    calories = caloriesNode.asText();
                }
            }

            return new NutritionInfo(calories, raw);
        } catch (Exception e) {
            logger.warn("Failed to parse nutrition data: {}", e.getMessage());
            return null;
        }
    }
}
