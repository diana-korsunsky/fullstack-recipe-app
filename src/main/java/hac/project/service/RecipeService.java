package hac.project.service;

import hac.project.enums.RecipeMainCategory;
import hac.project.enums.RecipeSubCategory;
import hac.project.model.Recipe;
import hac.project.repo.RecipeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RecipeService {
    @Autowired
    private RecipeRepository recipeRepository;

    public List<Recipe> getAllRecipes() {
        return recipeRepository.findAll();
    }

    public Recipe getRecipeById(long id) {
        return recipeRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("המתכון לא נמצא"));
    }

    public List<Recipe> getRecipesByMainCategory(RecipeMainCategory mainCategory) {
        List<RecipeSubCategory> subCategories = Arrays.stream(RecipeSubCategory.values())
                .filter(sub -> sub.getMainCategory() == mainCategory)
                .collect(Collectors.toList());
        return recipeRepository.findByCategoryIn(subCategories);
    }



    public void  deleteById(long id) {
         recipeRepository.deleteById(id);
    }


    public boolean validateRecipeNameNotExists(String name) {
        return !recipeRepository.existsByName(name);
    }

    public Recipe saveRecipe(Recipe recipe) {
        try {
            Recipe saved = recipeRepository.save(recipe);
            if (saved != null && saved.getId() > 0) {
                return saved;
            } else {
                throw new IllegalStateException("המתכון לא נשמר כראוי במערכת.");
            }
        } catch (Exception e) {
            throw new RuntimeException("אירעה שגיאה בעת שמירת המתכון: " + e.getMessage(), e);
        }
    }

}
