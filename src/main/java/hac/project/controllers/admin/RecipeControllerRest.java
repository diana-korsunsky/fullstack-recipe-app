package hac.project.controllers.admin;

import hac.project.dto.RecipeIngredientDto;
import hac.project.dto.SingleFieldUpdateDto;
import hac.project.enums.RecipeMainCategory;
import hac.project.model.Recipe;
import hac.project.service.RecipeIngredientService;
import hac.project.service.RecipeService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * REST controller for managing recipes in the admin interface.
 * Provides endpoints for updating recipe fields, uploading images,
 * and retrieving ingredients.
 */

@RestController("AdminRestRecipeController")
@RequestMapping("/admin/api/recipe")
public class RecipeControllerRest {

    @Autowired
    RecipeService recipeService;

    @Autowired
    private RecipeIngredientService recipeIngredientService;

    /**
     * Updates a single field of a specific recipe based on the field name.
     *
     * @param id    the ID of the recipe
     * @param field the name of the field to update (name, description, instructions, or category)
     * @param dto   the new value wrapped in a DTO
     * @return ResponseEntity indicating success or validation error
     */
    @PutMapping("/{id}/{field}")
    public ResponseEntity<?> updateRecipeField(@PathVariable Long id,
                                               @PathVariable String field,
                                               @Valid @RequestBody SingleFieldUpdateDto dto) {
        String value = dto.getValue().trim();
        Recipe recipe = recipeService.getRecipeById(id);

        switch (field) {
            case "name" -> {
                if (!value.matches("^[ א-ת]+$")) {
                    throw new IllegalArgumentException("יש להשתמש רק באותיות בעברית בשם המתכון");
                }
                recipe.setName(value);
            }
            case "description" -> {
                if (value.length() > 250) {
                    throw new IllegalArgumentException("התיאור צריך להיות באורך של עד 250 תווים");
                }
                recipe.setDescription(value);
            }
            case "instructions" -> recipe.setInstructions(value);
            case "category" -> {
                try {
                    recipe.setCategory(RecipeMainCategory.valueOf(value));
                } catch (IllegalArgumentException e) {
                    throw new IllegalArgumentException("קטגוריה לא תקפה");
                }
            }
            default -> throw new IllegalArgumentException("שדה לא נתמך");
        }

        recipeService.saveRecipe(recipe);
        return ResponseEntity.ok(Map.of("success", true));
    }

    /**
     * Uploads an image file and assigns it to the specified recipe.
     *
     * @param id    the ID of the recipe
     * @param image the image file to upload
     * @return ResponseEntity indicating success or error
     * @throws IOException if an error occurs while reading the image bytes
     */
    @PostMapping("/{id}/image")
    public ResponseEntity<?> uploadImage(@PathVariable Long id,
                                         @RequestParam("image") MultipartFile image) throws IOException {
        if (image.isEmpty() || !image.getContentType().startsWith("image/")) {
            throw new IllegalArgumentException("קובץ אינו תמונה תקפה");
        }

        Recipe recipe = recipeService.getRecipeById(id);
        recipe.setImageFile(image.getBytes());

        recipeService.saveRecipe(recipe);

        return ResponseEntity.ok(Map.of("success", true));
    }

    /**
     * Retrieves the list of ingredients for a specific recipe.
     *
     * @param id the ID of the recipe
     * @return list of RecipeIngredientDto objects
     */
    @GetMapping("/{id}/ingredients")
    public ResponseEntity<?> getRecipeIngredients(@PathVariable Long id) {
        List<RecipeIngredientDto> ingredients = recipeIngredientService.findByRecipeId(id);
        return ResponseEntity.ok(ingredients);
    }
}
