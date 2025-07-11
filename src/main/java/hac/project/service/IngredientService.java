package hac.project.service;

import hac.project.enums.IngredientCategory;
import hac.project.model.Ingredient;
import hac.project.repo.IngredientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class IngredientService {

    @Autowired
    private IngredientRepository ingredientRepository;

    public List<Ingredient> getAllIngredients() {
        return ingredientRepository.findAll();
    }

    public void deleteById(long id ) {
        ingredientRepository.deleteById(id);
    }

    public boolean existsByName (String name) {
        return ingredientRepository.existsByName(name);
    }


    public boolean saveIngredient(Ingredient ingredient) {
        if (ingredientRepository.existsByName(ingredient.getName())) {
            return false;
        }
        ingredientRepository.save(ingredient);
        return true;
    }

    public Ingredient findById(Long id) {
        return ingredientRepository.findById(id).orElseThrow(() ->
                new IllegalArgumentException("רכיב לא נמצא"));
    }

    public List<Ingredient> findByCategory(String category) {
        try {
            IngredientCategory enumCategory = IngredientCategory.valueOf(category.toUpperCase());
            List<Ingredient> list = ingredientRepository.findByCategory(enumCategory);

            if (list.isEmpty()) {
                throw new IllegalArgumentException("לא נמצא שום פריט מהקטגוריה");
            }
            return list;

        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("קטגוריה לא חוקית: " + category);
        }
    }

}
