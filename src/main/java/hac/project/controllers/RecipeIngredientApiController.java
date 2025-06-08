package hac.project.controllers;

import hac.project.dto.RecipeIngredientDTO;
import hac.project.service.RecipeIngredientService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/recipes")
public class RecipeIngredientApiController {

    @Autowired
    private RecipeIngredientService recipeIngredientService;

    @PostMapping("/{recipeId}/ingredients")
    public ResponseEntity<?> saveIngredientsForRecipe(
            @PathVariable("recipeId") Long recipeId,
            @RequestBody @Valid List<RecipeIngredientDTO> ingredientDTOs) {

        if (ingredientDTOs == null || ingredientDTOs.isEmpty()) {
            throw new IllegalArgumentException("חייבים לבחור לפחות מצרך אחד");
        }

        recipeIngredientService.saveIngredientsFromDto(recipeId, ingredientDTOs);
        return ResponseEntity.ok(Map.of("message", "המצרכים נשמרו בהצלחה"));
    }
}
