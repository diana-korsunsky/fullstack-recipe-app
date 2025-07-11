package hac.project.controllers;

import hac.project.dto.RecipeIngredientDto;
import hac.project.enums.RecipeMainCategory;
import hac.project.enums.Role;
import hac.project.model.Book;
import hac.project.model.Ingredient;
import hac.project.model.Recipe;
import hac.project.model.RecipeIngredient;
import hac.project.service.IngredientService;
import hac.project.service.RecipeRatingService;
import hac.project.service.RecipeService;
import hac.project.service.RecipeIngredientService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;


import java.io.IOException;
import java.security.Principal;
import java.util.*;
import java.util.stream.Collectors;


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
    public String menu(@RequestParam(value = "name", required = false) String name,
                       @RequestParam(value = "category", required = false) RecipeMainCategory category,
                       Model model) {

        List<Recipe> recipes;

        if (name != null && !name.isBlank()) {
            recipes = recipeService.findByNameContainingIgnoreCase(name);
            model.addAttribute("searchName", name);
        } else if (category != null) {
            recipes = recipeService.getRecipesByMainCategory(category);
        } else {
            recipes = recipeService.getAllRecipes();
        }

        // הוספת תצוגת הקטגוריה
        if (category != null) {
            model.addAttribute("selectedCategory", category);
            model.addAttribute("selectedCategoryDisplayName", category.getDisplayName());
        }

        Map<Long, String> images = new HashMap<>();
        for (Recipe recipe : recipes) {
            if (recipe.getImageFile() != null) {
                String base64 = Base64.getEncoder().encodeToString(recipe.getImageFile());
                images.put(recipe.getId(), base64);
            }
        }
        Map<Long, Double> averageRatings = computeAverageRatings(recipes);

        model.addAttribute("averageRatings", averageRatings);
        model.addAttribute("recipes", recipes);
        model.addAttribute("images", images);
        model.addAttribute("categories", RecipeMainCategory.values());

        return "admin/recipeMenu";
    }






    @GetMapping("/add")
    public String addRecipe(Model model) {
        model.addAttribute("recipe", new Recipe());
        return "admin/addRecipe";
    }



    @PostMapping("/add")
    public String addRecipe(@Valid  Recipe recipe, BindingResult result, Model model, Principal principal)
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
            model.addAttribute("recipe", recipe);
            return "admin/addRecipe";
        }

        String username = principal.getName();
        recipe.setCreatedBy(username);


        Recipe savedRecipe = recipeService.saveRecipe(recipe);
        return "redirect:/admin/recipe/" + savedRecipe.getId() + "/ingredients";

    }



    @GetMapping("/{id}/ingredients")
    public String addIngredientsToRecipe(@PathVariable("id") Long recipeId, Model model) {
        Recipe recipe = recipeService.getRecipeById(recipeId);
        List<Ingredient> allIngredients = ingredientService.getAllIngredients();
        List<RecipeIngredient> recipeIngredients = recipeIngredientService.getIngredientsByRecipeId(recipeId); // קשר בין מתכון לרכיבים

        // נבנה Map מ־ingredientId ל־quantity
        Map<Long, Double> selectedIngredients = recipeIngredients.stream()
                .collect(Collectors.toMap(
                        ri -> ri.getIngredient().getId(),
                        RecipeIngredient::getQuantity
                ));

        model.addAttribute("recipe", recipe);
        model.addAttribute("ingredients", allIngredients);
        model.addAttribute("selectedIngredients", selectedIngredients); // <--- החדש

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



    @GetMapping("{id}")
    public String getAdminRecipeView(@PathVariable Long id, Model model) {
        try {
            Recipe recipe = recipeService.getRecipeById(id);
            List<RecipeIngredientDto> ingredients = recipeIngredientService.findByRecipeId(id);

            String image = null;
            if (recipe.getImageFile() != null) {
                image = Base64.getEncoder().encodeToString(recipe.getImageFile());
            }

            model.addAttribute("recipe", recipe);
            model.addAttribute("ingredients", ingredients);
            model.addAttribute("image", image);
            model.addAttribute("categories", RecipeMainCategory.values());

            return "admin/RecipeView";

        } catch (Exception e) {
            e.printStackTrace();
            return "error";
        }
    }

    @Autowired private RecipeRatingService recipeRatingService;
    private Map<Long, Double> computeAverageRatings(Collection<Recipe> recipes) {
        Map<Long, Double> ratings = new HashMap<>();
        for (Recipe recipe : recipes) {
            double avg = recipeRatingService.getAverageRating(recipe);
            if (avg > 0.0) {
                ratings.put(recipe.getId(), avg);
            }
        }
        return ratings;
    }
}

