package hac.project.controllers;

import hac.project.enums.Role;
import hac.project.model.Book;
import hac.project.model.Ingredient;
import hac.project.model.Recipe;
import hac.project.model.UserInfo;
import hac.project.service.BookService;
import hac.project.service.IngredientService;
import hac.project.service.RecipeService;
import hac.project.service.UserInfoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.util.List;


@Controller
@RequestMapping("/admin/Recipe")
public class AdminRecipeController {


    @Autowired
    private RecipeService recipeService;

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

    @Autowired
    private IngredientService ingredientService;

    @GetMapping("/{id}/ingredients")
    public String addIngredientsToRecipe(@PathVariable("id") Long recipeId, Model model) {
        Recipe recipe = recipeService.getRecipeById(recipeId);
        List<Ingredient> ingredients = ingredientService.getAllIngredients();

        model.addAttribute("recipe", recipe);
        model.addAttribute("ingredients", ingredients);
        return "admin/addIngredientsToRecipe";
    }
}
