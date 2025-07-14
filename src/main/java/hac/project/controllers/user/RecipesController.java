package hac.project.controllers.user;

import hac.project.dto.RecipeIngredientDto;
import hac.project.enums.RecipeMainCategory;
import hac.project.model.Comment;
import hac.project.model.Recipe;
import hac.project.model.UserInfo;
import hac.project.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Controller for managing user interaction with recipes.
 * Includes endpoints for viewing, searching, rating, filtering, and displaying recipe details.
 */

@Controller("UserRecipesController")
@RequestMapping("/user/recipes")
public class RecipesController {

    @Autowired private RecipeService recipeService;
    @Autowired private RecipeRatingService recipeRatingService;
    @Autowired private RecipeIngredientService recipeIngredientService;
    @Autowired private UserInfoService userService;

    /**
     * Displays the main recipe menu with all recipes sorted by rating.
     *
     * @param model the model to pass data to the view
     * @return the view name "user/recipeMenu"
     */
    @GetMapping
    public String menu(Model model) {
        List<Recipe> recipes = recipeService.getAllRecipes();
        Map<Long, String> images = convertImages(recipes);
        Map<Long, Double> averageRatings = computeAverageRatings(recipes);
        recipes = sortRecipesByRating(recipes, averageRatings);

        model.addAttribute("recipes", recipes);
        model.addAttribute("images", images);
        model.addAttribute("averageRatings", averageRatings);
        return "user/recipeMenu";
    }

    /**
     * Searches for recipes by name and displays the results.
     *
     * @param query the search string
     * @param model the model to pass data to the view
     * @return the view name "user/recipeMenu" with filtered results
     */
    @GetMapping("/search")
    public String searchRecipes(@RequestParam("q") String query, Model model) {
        List<Recipe> allRecipes = recipeService.getAllRecipes();
        List<Recipe> filtered = allRecipes.stream()
                .filter(r -> r.getName().toLowerCase().contains(query.toLowerCase()))
                .toList();

        Map<Long, String> images = convertImages(filtered);
        Map<Long, Double> averageRatings = computeAverageRatings(filtered);
        filtered = sortRecipesByRating(filtered, averageRatings);

        model.addAttribute("recipes", filtered);
        model.addAttribute("images", images);
        model.addAttribute("averageRatings", averageRatings);
        model.addAttribute("selectedCategory", "תוצאות חיפוש: \"" + query + "\"");
        model.addAttribute("categories", RecipeMainCategory.values());

        return "user/recipeMenu";
    }

    /**
     * Rates a recipe via AJAX (SPA).
     *
     * @param id        the ID of the recipe
     * @param body      a map containing the "rating" value
     * @param principal the authenticated user
     * @return a response map with success and average rating
     */
    @PostMapping("/{id}/rate")
    @ResponseBody
    public Map<String, Object> rateRecipeSPA(@PathVariable Long id,
                                             @RequestBody Map<String, Integer> body,
                                             Principal principal) {
        int rating = body.get("rating");
        Recipe recipe = recipeService.getRecipeById(id);
        UserInfo user = userService.getByUserName(principal.getName());

        recipeRatingService.addOrUpdateRating(user, recipe, rating);
        double avgRating = recipeRatingService.getAverageRating(recipe);

        Map<String, Object> res = new HashMap<>();
        res.put("success", true);
        res.put("averageRating", avgRating);
        return res;
    }

    /**
     * Filters recipes by main category.
     *
     * @param cat   the selected main category
     * @param model the model to pass data to the view
     * @return the view name "user/recipeMenu" with filtered recipes
     */
    @GetMapping("/by-category/{cat}")
    public String menuSpecific(@PathVariable RecipeMainCategory cat, Model model) {
        List<Recipe> recipes = recipeService.getRecipesByMainCategory(cat);
        Map<Long, String> images = convertImages(recipes);
        Map<Long, Double> averageRatings = computeAverageRatings(recipes);
        recipes = sortRecipesByRating(recipes, averageRatings);

        model.addAttribute("recipes", recipes);
        model.addAttribute("images", images);
        model.addAttribute("averageRatings", averageRatings);
        model.addAttribute("categories", RecipeMainCategory.values());
        model.addAttribute("selectedCategory", cat.getDisplayName());

        return "user/recipeMenu";
    }

    /**
     * Displays the user's favorite recipes.
     *
     * @param model     the model to pass data to the view
     * @param principal the authenticated user
     * @return the view name "user/recipeMenu" with favorite recipes
     */
    @GetMapping("/favorites")
    public String favorites(Model model, Principal principal) {
        UserInfo currentUser = userService.getByUserName(principal.getName());
        Set<Long> ids = currentUser.getFavoriteRecipes()
                .stream()
                .map(Recipe::getId)
                .collect(Collectors.toSet());

        List<Recipe> favoriteRecipes = ids.isEmpty()
                ? List.of()
                : recipeService.getByIdsWithRatings(ids);

        Map<Long, String> images = convertImages(favoriteRecipes);
        Map<Long, Double> averageRatings = computeAverageRatings(favoriteRecipes);
        favoriteRecipes = sortRecipesByRating(favoriteRecipes, averageRatings);

        model.addAttribute("recipes", favoriteRecipes);
        model.addAttribute("images", images);
        model.addAttribute("averageRatings", averageRatings);
        model.addAttribute("categories", RecipeMainCategory.values());
        model.addAttribute("selectedCategory", "המועדפים");

        return "user/recipeMenu";
    }

    /**
     * Displays the detailed page for a specific recipe.
     *
     * @param id        the recipe ID
     * @param model     the model to pass data to the view
     * @param principal the authenticated user
     * @return the view name "user/recipePage" or "error" if something goes wrong
     */
    @GetMapping("{id}")
    public String getRecipePage(@PathVariable Long id, Model model, Principal principal) {
        try {
            Recipe recipe = recipeService.getRecipeById(id);
            String image = (recipe.getImageFile() != null) ? Base64.getEncoder().encodeToString(recipe.getImageFile()) : null;
            List<RecipeIngredientDto> ingredients = recipeIngredientService.findByRecipeId(id);
            UserInfo currentUser = userService.getByUserName(principal.getName());

            Comment newComment = new Comment();
            newComment.setUser(currentUser);
            newComment.setRecipe(recipe);

            double avgRating = recipeRatingService.getAverageRating(recipe);
            Integer userRating = recipeRatingService.getUserRatingForRecipe(currentUser, recipe);

            model.addAttribute("recipe", recipe);
            model.addAttribute("image", image);
            model.addAttribute("ingredients", ingredients);
            model.addAttribute("categories", RecipeMainCategory.values());
            model.addAttribute("newComment", newComment);
            model.addAttribute("currentUser", currentUser);
            model.addAttribute("averageRating", String.format("%.1f", avgRating));
            model.addAttribute("userRating", userRating);

            return "user/recipePage";
        } catch (Exception e) {
            e.printStackTrace();
            return "error";
        }
    }

    /**
     * Converts images in recipes to base64 format and maps them by recipe ID.
     *
     * @param recipes the recipes collection
     * @return a map of recipe ID to base64 image string
     */
    private Map<Long, String> convertImages(Collection<Recipe> recipes) {
        return recipes.stream()
                .filter(r -> r.getImageFile() != null)
                .collect(Collectors.toMap(Recipe::getId, r -> Base64.getEncoder().encodeToString(r.getImageFile())));
    }

    /**
     * Computes average ratings for a collection of recipes.
     *
     * @param recipes the collection of recipes
     * @return a map of recipe ID to average rating
     */
    private Map<Long, Double> computeAverageRatings(Collection<Recipe> recipes) {
        return recipeRatingService.getAverageRatingsForRecipes(recipes);
    }

    /**
     * Sorts a list of recipes by their average ratings in descending order.
     *
     * @param recipes the list of recipes
     * @param ratings the map of recipe ID to average rating
     * @return a sorted list of recipes
     */
    private List<Recipe> sortRecipesByRating(List<Recipe> recipes, Map<Long, Double> ratings) {
        return recipes.stream()
                .sorted(Comparator.<Recipe>comparingDouble(r -> ratings.getOrDefault(r.getId(), 0.0)).reversed())
                .collect(Collectors.toList());
    }
}
