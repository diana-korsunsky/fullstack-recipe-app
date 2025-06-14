package hac.project.controllers;

import hac.project.enums.RecipeMainCategory;
import hac.project.model.Recipe;
import hac.project.service.RecipeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/user/recipes")
public class RecipesControllerUser {

    @Autowired
    private RecipeService recipeService;

    @GetMapping
    public String menu(Model model) {
        List<Recipe> recipes = recipeService.getAllRecipes();

        Map<Long, String> images = new HashMap<>();

        for (Recipe recipe : recipes) {
            if (recipe.getImageFile() != null) {
                String base64 = Base64.getEncoder().encodeToString(recipe.getImageFile());
                images.put(recipe.getId(), base64);
            }
        }

        model.addAttribute("recipes", recipes);
        model.addAttribute("images", images);

        return "user/recipeMenu";
    }



    @GetMapping("/by-category/{cat}")
    public String menuSpecific(@PathVariable RecipeMainCategory cat, Model model) {
        List<Recipe> recipes = recipeService.getRecipesByMainCategory(cat);

        Map<Long, String> images = new HashMap<>();
        for (Recipe recipe : recipes) {
            if (recipe.getImageFile() != null) {
                String base64 = Base64.getEncoder().encodeToString(recipe.getImageFile());
                images.put(recipe.getId(), base64);
            }
        }

        model.addAttribute("recipes", recipes);
        model.addAttribute("images", images);
        model.addAttribute("categories", RecipeMainCategory.values());
        model.addAttribute("selectedCategory", cat.getDisplayName()); // רשות

        return "user/recipeMenu";
    }





}
