package hac.project.controllers;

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

@Controller
@RequestMapping("/user/recipes")
public class RecipesControllerUser {

    @Autowired private RecipeService recipeService;
    @Autowired private RecipeRatingService recipeRatingService;
    @Autowired private RecipeIngredientService recipeIngredientService;
    @Autowired private UserInfoService userService;

    // עמוד כללי של מתכונים
    @GetMapping
    public String menu(Model model) {
        List<Recipe> recipes = recipeService.getAllRecipes();
        Map<Long, String> images = convertImages(recipes);
        Map<Long, Double> averageRatings = computeAverageRatings(recipes); // ⭐️ דירוגים

        model.addAttribute("recipes", recipes);
        model.addAttribute("images", images);
        model.addAttribute("averageRatings", averageRatings); // ⭐️ דירוגים
        return "user/recipeMenu";
    }


    @GetMapping("/search")
    public String searchRecipes(@RequestParam("q") String query, Model model) {
        List<Recipe> allRecipes = recipeService.getAllRecipes();
        List<Recipe> filtered = allRecipes.stream()
                .filter(r -> r.getName().toLowerCase().matches(".*" + query.toLowerCase() + ".*"))
                .toList();

        Map<Long, String> images = convertImages(filtered);
        Map<Long, Double> averageRatings = computeAverageRatings(filtered);

        model.addAttribute("recipes", filtered);
        model.addAttribute("images", images);
        model.addAttribute("averageRatings", averageRatings);
        model.addAttribute("selectedCategory", "תוצאות חיפוש: \"" + query + "\"");
        model.addAttribute("categories", RecipeMainCategory.values());

        return "user/recipeMenu";
    }

    // דירוג SPA - מחזיר JSON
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

    // מתכונים לפי קטגוריה
    @GetMapping("/by-category/{cat}")
    public String menuSpecific(@PathVariable RecipeMainCategory cat, Model model) {
        List<Recipe> recipes = recipeService.getRecipesByMainCategory(cat);
        Map<Long, String> images = convertImages(recipes);
        Map<Long, Double> averageRatings = computeAverageRatings(recipes); // ⭐️ דירוגים

        model.addAttribute("recipes", recipes);
        model.addAttribute("images", images);
        model.addAttribute("averageRatings", averageRatings); // ⭐️ דירוגים
        model.addAttribute("categories", RecipeMainCategory.values());
        model.addAttribute("selectedCategory", cat.getDisplayName());

        return "user/recipeMenu";
    }

    // מועדפים
    @GetMapping("/favorites")
    public String favorites(Model model, Principal principal) {
        UserInfo currentUser = userService.getByUserName(principal.getName());
        Set<Recipe> favoriteRecipes = currentUser.getFavoriteRecipes();
        Map<Long, String> images = convertImages(favoriteRecipes);
        Map<Long, Double> averageRatings = computeAverageRatings(favoriteRecipes); // ⭐️ דירוגים

        model.addAttribute("recipes", favoriteRecipes);
        model.addAttribute("images", images);
        model.addAttribute("averageRatings", averageRatings); // ⭐️ דירוגים
        model.addAttribute("categories", RecipeMainCategory.values());
        model.addAttribute("selectedCategory", "המועדפים");

        return "user/recipeMenu";
    }

    // עמוד מתכון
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

    // מתודה עזר להמרת תמונות
    private Map<Long, String> convertImages(Collection<Recipe> recipes) {
        Map<Long, String> images = new HashMap<>();
        for (Recipe recipe : recipes) {
            if (recipe.getImageFile() != null) {
                images.put(recipe.getId(), Base64.getEncoder().encodeToString(recipe.getImageFile()));
            }
        }
        return images;
    }

    // מתודה עזר להוספת ממוצעי דירוגים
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
