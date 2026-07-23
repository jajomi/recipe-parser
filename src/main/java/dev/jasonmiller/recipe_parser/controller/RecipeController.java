package dev.jasonmiller.recipe_parser.controller;

import dev.jasonmiller.recipe_parser.dto.ParseRecipeRequest;
import dev.jasonmiller.recipe_parser.dto.RecipeResponse;
import dev.jasonmiller.recipe_parser.service.RecipeParsingService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/recipes")
public class RecipeController {

    private final RecipeParsingService recipeParsingService;
    public RecipeController(RecipeParsingService recipeParsingService) {

        this.recipeParsingService = recipeParsingService;
    }

    @PostMapping("/parse")
    public ResponseEntity<RecipeResponse> parseRecipe(@Valid @RequestBody ParseRecipeRequest request) {
        RecipeResponse response = recipeParsingService.parseRecipe(request.getUrl());
        return ResponseEntity.ok(response);
    }
}
