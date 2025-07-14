package hac.project.controllers.admin;

import hac.project.dto.IngredientDto;
import hac.project.enums.IngredientCategory;
import hac.project.enums.Unit;
import hac.project.model.Ingredient;
import hac.project.service.IngredientService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for managing ingredients in the admin panel.
 * Supports CRUD operations for ingredient entities.
 */

@RestController("AdminIngredientRestController")
@RequestMapping("admin/api/ingredients")
public class ingredientRestController {

    @Autowired
    private IngredientService ingredientService;

    /**
     * Retrieves all ingredients as DTOs.
     *
     * @return a list of {@link IngredientDto} representing all ingredients
     */
    @GetMapping
    public ResponseEntity<List<IngredientDto>> getAllIngredients() {
        return ResponseEntity.ok(ingredientService.getAllIngredientsDto());
    }

    /**
     * Adds a new ingredient based on the provided DTO.
     *
     * @param dto the ingredient DTO to be added
     * @return the saved {@link IngredientDto}
     * @throws IllegalArgumentException if an ingredient with the same name already exists
     */
    @PostMapping
    public ResponseEntity<IngredientDto> addIngredient(@RequestBody IngredientDto dto) {
        Ingredient ingredient = ingredientService.fromDto(dto);

        boolean saved = ingredientService.saveIngredient(ingredient);
        if (!saved) {
            throw new IllegalArgumentException("רכיב בשם הזה כבר קיים");
        }

        return ResponseEntity.ok(ingredientService.toDto(ingredient));
    }

    /**
     * Updates an existing ingredient with new data.
     *
     * @param id         the ID of the ingredient to update
     * @param updatedDto the updated data
     * @return the updated {@link IngredientDto}
     * @throws EntityNotFoundException if the ingredient is not found
     * @throws IllegalArgumentException if the new name already exists in another ingredient
     */
    @PutMapping("/{id}")
    public ResponseEntity<IngredientDto> updateIngredient(@PathVariable Long id, @RequestBody IngredientDto updatedDto) {
        Ingredient existing = ingredientService.findById(id);
        if (existing == null) {
            throw new EntityNotFoundException("הרכיב לא נמצא");
        }

        if (!existing.getName().equals(updatedDto.getName()) &&
                ingredientService.existsByName(updatedDto.getName())) {
            throw new IllegalArgumentException("רכיב בשם הזה כבר קיים");
        }

        existing.setName(updatedDto.getName());
        existing.setCategory(IngredientCategory.fromDisplayName(updatedDto.getCategory()));
        existing.setUnit(Unit.fromDisplayName(updatedDto.getUnit()));

        ingredientService.saveIngredient(existing);
        return ResponseEntity.ok(ingredientService.toDto(existing));
    }

    /**
     * Deletes an ingredient by its ID.
     *
     * @param id the ID of the ingredient to delete
     * @return a 200 OK response if deletion succeeded
     * @throws EntityNotFoundException if the ingredient does not exist
     * @throws IllegalStateException if the ingredient is used in active recipes
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteIngredient(@PathVariable Long id) {
        Ingredient ingredient = ingredientService.findById(id);
        if (ingredient == null) {
            throw new EntityNotFoundException("הרכיב כבר נמחק או אינו קיים");
        }

        if (!ingredientService.canDeleteIngredient(id)) {
            throw new IllegalStateException("לא ניתן למחוק רכיב שמופיע במתכונים פעילים");
        }

        ingredientService.deleteById(id);
        return ResponseEntity.ok().build();
    }
}
