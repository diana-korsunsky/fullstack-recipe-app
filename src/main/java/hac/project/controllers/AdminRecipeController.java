package hac.project.controllers;

import hac.project.dto.RecipeIngredientDto;
import hac.project.enums.Role;
import hac.project.model.Book;
import hac.project.model.Ingredient;
import hac.project.model.Recipe;
import hac.project.service.IngredientService;
import hac.project.service.RecipeService;
import hac.project.service.RecipeIngredientService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;


import java.io.IOException;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Controller
@RequestMapping("/admin/recipe")
public class AdminRecipeController {

    @Autowired
    private RecipeService recipeService;
    @Autowired
    private IngredientService ingredientService;

    @Autowired
    private RecipeIngredientService recipeIngredientService;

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

        return "admin/recipeMenu";
    }


    @GetMapping("/{id}/ingredients/fragment")
    public String getIngredientsFragment(@PathVariable Long id, Model model) {
        List<RecipeIngredientDto> ingredients = recipeIngredientService.findByRecipeId(id);
        model.addAttribute("ingredients", ingredients);
        model.addAttribute("recipeId", id);
        return "fragments/ingredientsFragment :: ingredientList";
    }


    @GetMapping("/add")
    public String addRecipe(Model model) {
        model.addAttribute("recipe", new Recipe());
        return "admin/addRecipe";
    }


    @PostMapping("/add")
    public String addRecipe(@Valid  Recipe recipe, BindingResult result, Model model)
    {

        if (!recipeService.validateRecipeNameNotExists(recipe.getName())) {
            result.rejectValue("name", null, "המתכון  כבר קיים במערכת");
        }

        if (result.hasErrors()) {
            model.addAttribute("recipe", recipe);
            return "admin/addRecipe";
        }

        try {
            if (recipe.getImageFileUpload() != null && !recipe.getImageFileUpload().isEmpty()) {
                recipe.setImageFile(recipe.getImageFileUpload().getBytes());
            }
        } catch (IOException e) {
            result.rejectValue("imageFileUpload", null, "שגיאה בהעלאת קובץ");
            return "admin/addRecipe";
        }

        Recipe savedRecipe = recipeService.saveRecipe(recipe);
        return "redirect:/admin/recipe/" + savedRecipe.getId() + "/ingredients";

    }



    @GetMapping("/{id}/ingredients")
    public String addIngredientsToRecipe(@PathVariable("id") Long recipeId, Model model) {
        Recipe recipe = recipeService.getRecipeById(recipeId);
        List<Ingredient> ingredients = ingredientService.getAllIngredients();

        model.addAttribute("recipe", recipe);
        model.addAttribute("ingredients", ingredients);
        return "admin/addIngredientsToRecipe";
    }



    @GetMapping("/fragment")
    public String fragment(Model model) {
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

        return "admin/recipeMenu :: recipesGrid";
    }

}

