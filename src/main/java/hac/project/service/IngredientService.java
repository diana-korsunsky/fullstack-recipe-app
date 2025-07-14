package hac.project.service;

import hac.project.dto.IngredientDto;
import hac.project.enums.IngredientCategory;
import hac.project.enums.Unit;
import hac.project.model.Ingredient;
import hac.project.repo.IngredientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

/**
 * Service class for managing ingredients and converting between entities and DTOs.
 */
@Service
public class IngredientService {

    @Autowired
    private IngredientRepository ingredientRepository;

    /**
     * Checks whether an ingredient can be safely deleted (i.e., it is not used in any recipe).
     *
     * @param id the ID of the ingredient to check
     * @return true if the ingredient has no associations with any recipes
     */
    public boolean canDeleteIngredient(Long id) {
        Ingredient ingredient = findById(id);
        return ingredient != null && (ingredient.getRecipeIngredients() == null || ingredient.getRecipeIngredients().isEmpty());
    }

    /**
     * Converts an Ingredient entity to a DTO representation.
     *
     * @param ingredient the ingredient entity
     * @return the corresponding IngredientDto
     */
    public IngredientDto toDto(Ingredient ingredient) {
        return new IngredientDto(
                ingredient.getId(),
                ingredient.getName(),
                ingredient.getUnit().getDisplayName(),       // Unit name in Hebrew
                ingredient.getCategory().getDisplayName()    // Category name in Hebrew
        );
    }

    /**
     * Converts a DTO to an Ingredient entity.
     *
     * @param dto the ingredient DTO
     * @return the corresponding Ingredient entity
     */
    public Ingredient fromDto(IngredientDto dto) {
        Ingredient ingredient = new Ingredient();
        ingredient.setId(dto.getId());
        ingredient.setName(dto.getName());
        ingredient.setUnit(getUnitFromDisplayName(dto.getUnit()));
        ingredient.setCategory(getCategoryFromDisplayName(dto.getCategory()));
        return ingredient;
    }

    /**
     * Finds a unit enum by its display name.
     *
     * @param displayName the Hebrew display name of the unit
     * @return the corresponding Unit enum value
     * @throws IllegalArgumentException if no matching unit is found
     */
    private Unit getUnitFromDisplayName(String displayName) {
        return Arrays.stream(Unit.values())
                .filter(u -> u.getDisplayName().equals(displayName))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("יחידה לא חוקית: " + displayName));
    }

    /**
     * Finds a category enum by its display name.
     *
     * @param displayName the Hebrew display name of the category
     * @return the corresponding IngredientCategory enum value
     * @throws IllegalArgumentException if no matching category is found
     */
    private IngredientCategory getCategoryFromDisplayName(String displayName) {
        return Arrays.stream(IngredientCategory.values())
                .filter(c -> c.getDisplayName().equals(displayName))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("קטגוריה לא חוקית: " + displayName));
    }

    /**
     * Returns all ingredients as a list of DTOs.
     *
     * @return list of all ingredients as IngredientDto
     */
    public List<IngredientDto> getAllIngredientsDto() {
        return ingredientRepository.findAll()
                .stream()
                .map(this::toDto)
                .toList();
    }

    /**
     * Returns all ingredients from the database.
     *
     * @return list of all Ingredient entities
     */
    public List<Ingredient> getAllIngredients() {
        return ingredientRepository.findAll();
    }

    /**
     * Deletes an ingredient by its ID.
     *
     * @param id the ID of the ingredient to delete
     */
    public void deleteById(long id) {
        ingredientRepository.deleteById(id);
    }

    /**
     * Checks whether an ingredient with the given name already exists.
     *
     * @param name the ingredient name to check
     * @return true if an ingredient with that name exists
     */
    public boolean existsByName(String name) {
        return ingredientRepository.existsByName(name);
    }

    /**
     * Saves an ingredient if its name does not already exist.
     *
     * @param ingredient the ingredient to save
     * @return true if saved successfully; false if name already exists
     */
    @Transactional
    public boolean saveIngredient(Ingredient ingredient) {
        if (ingredientRepository.existsByName(ingredient.getName())) {
            return false;
        }
        ingredientRepository.save(ingredient);
        return true;
    }

    /**
     * Finds an ingredient by its ID.
     *
     * @param id the ID of the ingredient
     * @return the found ingredient
     * @throws IllegalArgumentException if the ingredient is not found
     */
    public Ingredient findById(Long id) {
        return ingredientRepository.findById(id).orElseThrow(() ->
                new IllegalArgumentException("רכיב לא נמצא"));
    }



}
