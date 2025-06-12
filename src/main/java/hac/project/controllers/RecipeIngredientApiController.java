package hac.project.controllers;

import hac.project.dto.RecipeIngredientDto;
import hac.project.dto.RecipeIngredientFormDTO;
import hac.project.model.Book;
import hac.project.model.Recipe;
import hac.project.service.RecipeIngredientService;
import hac.project.service.RecipeService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("admin/api/recipe")
public class RecipeIngredientApiController {

    @Autowired
    private RecipeIngredientService recipeIngredientService;
    @Autowired
    private RecipeService recipeService;


    @PostMapping("/{recipeId}/ingredients")
    public ResponseEntity<?> saveIngredients(
            @PathVariable("recipeId") Long recipeId,
            @RequestBody @Valid List<RecipeIngredientFormDTO> ingredientDTOs) {

        if (ingredientDTOs == null || ingredientDTOs.isEmpty()) {
            throw new IllegalArgumentException("חייבים לבחור לפחות מצרך אחד");
        }

        recipeIngredientService.saveIngredientsFromDto(recipeId, ingredientDTOs);
        return ResponseEntity.ok(Map.of("message", "המצרכים נשמרו בהצלחה"));
    }



    @DeleteMapping("{id}")
    public ResponseEntity<?> deleteRecipe(@PathVariable Long id) {
        Recipe recipe = recipeService.getRecipeById(id);

        if (recipe == null) {
            throw new IllegalArgumentException("המתכון לא נמצא");
        }

        recipeService.deleteById(id);
        return ResponseEntity.ok().build();
    }







}
