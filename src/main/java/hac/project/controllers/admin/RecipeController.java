package hac.project.controllers.admin;

import hac.project.dto.RecipeIngredientDto;
import hac.project.enums.RecipeMainCategory;
import hac.project.model.Ingredient;
import hac.project.model.Recipe;
import hac.project.model.RecipeIngredient;
import hac.project.service.IngredientService;
import hac.project.service.RecipeRatingService;
import hac.project.service.RecipeService;
import hac.project.service.RecipeIngredientService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.security.Principal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Admin controller for managing recipes and their ingredients.
 * Allows viewing, adding, filtering, and editing recipes.
 */
@Controller("AdminRecipeController")
@RequestMapping("/admin/recipe")
public class RecipeController {

    @Autowired
    private RecipeService recipeService;

    @Autowired
    private IngredientService ingredientService;

    @Autowired
    private RecipeIngredientService recipeIngredientService;

    @Autowired
    private RecipeRatingService recipeRatingService;

    /**
     * Displays a filtered or full list of recipes for the admin interface.
     *
     * @param name     optional name filter
     * @param category optional category filter
     * @param model    Spring Model for passing data to the view
     * @return view name for recipe menu
     */
    @GetMapping
    public String menu(@RequestParam(value = "name", required = false) String name,
                       @RequestParam(value = "category", required = false) RecipeMainCategory category,
                       Model model) {

        List<Recipe> recipes;

        if (name != null && !name.isBlank() && category != null) {
            recipes = recipeService.findByNameContainingIgnoreCaseAndCategory(name, category);
            model.addAttribute("searchName", name);
            model.addAttribute("selectedCategory", category);
            model.addAttribute("selectedCategoryDisplayName", category.getDisplayName());
        } else if (name != null && !name.isBlank()) {
            recipes = recipeService.findByNameContainingIgnoreCase(name);
            model.addAttribute("searchName", name);
        } else if (category != null) {
            recipes = recipeService.getRecipesByMainCategory(category);
            model.addAttribute("selectedCategory", category);
            model.addAttribute("selectedCategoryDisplayName", category.getDisplayName());
        } else {
            recipes = recipeService.getAllRecipes();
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

    /**
     * Displays the form for adding a new recipe.
     *
     * @param model Spring Model
     * @return view name for addRecipe
     */
    @GetMapping("/add")
    public String addRecipe(Model model) {
        model.addAttribute("recipe", new Recipe());
        return "admin/addRecipe";
    }

    /**
     * Handles submission of a new recipe, including image upload and validation.
     *
     * @param recipe             recipe entity from form
     * @param result             validation result
     * @param model              Spring Model
     * @param principal          current authenticated user
     * @param redirectAttributes redirect attributes for next request
     * @return redirect to add ingredients page if success, otherwise return to form
     */
    @PostMapping("/add")
    public String addRecipe(@Valid Recipe recipe, BindingResult result, Model model, Principal principal,
                            RedirectAttributes redirectAttributes) {

        if (!recipeService.validateRecipeNameNotExists(recipe.getName())) {
            result.rejectValue("name", null, "המתכון כבר קיים במערכת");
        }

        if (result.hasErrors()) {
            model.addAttribute("recipe", recipe);
            return "admin/addRecipe";
        }

        try {
            if (recipe.getImageFileUpload() != null && !recipe.getImageFileUpload().isEmpty() &&
                    isValidImageFile(recipe.getImageFileUpload(), result)) {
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
        redirectAttributes.addAttribute("toast", "added");
        return "redirect:/admin/recipe/" + savedRecipe.getId() + "/ingredients";
    }

    /**
     * Validates uploaded image file size and format (JPG or PNG, max 2MB).
     *
     * @param file   uploaded file
     * @param result binding result for error reporting
     * @return true if valid, false if invalid
     */
    private boolean isValidImageFile(MultipartFile file, BindingResult result) {
        long maxSize = 2 * 1024 * 1024;
        if (file.getSize() > maxSize) {
            result.rejectValue("imageFileUpload", null, "גודל הקובץ חורג מהמותר,נא לצרף קובץ בגודל עד 2MB");
            return false;
        }

        if (file.getContentType() == null ||
                !(file.getContentType().equals("image/jpeg") || file.getContentType().equals("image/png"))) {
            result.rejectValue("imageFileUpload", null, "רק קבצי PNG או JPG מותרים");
            return false;
        }

        return true;
    }

    /**
     * Displays the form for assigning ingredients and quantities to a recipe.
     *
     * @param recipeId recipe ID
     * @param model    Spring Model
     * @return view name for ingredients assignment
     */
    @GetMapping("/{id}/ingredients")
    public String addIngredientsToRecipe(@PathVariable("id") Long recipeId, Model model) {
        Recipe recipe = recipeService.getRecipeById(recipeId);
        List<Ingredient> allIngredients = ingredientService.getAllIngredients();
        List<RecipeIngredient> recipeIngredients = recipeIngredientService.getIngredientsByRecipeId(recipeId);

        Map<Long, Double> selectedIngredients = recipeIngredients.stream()
                .collect(Collectors.toMap(
                        ri -> ri.getIngredient().getId(),
                        RecipeIngredient::getQuantity
                ));

        model.addAttribute("recipe", recipe);
        model.addAttribute("ingredients", allIngredients);
        model.addAttribute("selectedIngredients", selectedIngredients);

        return "admin/addIngredientsToRecipe";
    }

    /**
     * Renders only the recipe grid fragment for AJAX updates.
     *
     * @param model Spring Model
     * @return view fragment for recipe grid
     */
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

    /**
     * Displays the detailed admin view of a single recipe, including ingredients and image.
     *
     * @param id    recipe ID
     * @param model Spring Model
     * @return view name for recipe detail or error page
     */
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

    /**
     * Computes average ratings for a collection of recipes.
     *
     * @param recipes list of Recipe objects
     * @return map of recipe ID to average rating
     */
    private Map<Long, Double> computeAverageRatings(Collection<Recipe> recipes) {
        return recipeRatingService.getAverageRatingsForRecipes(recipes);
    }
}
