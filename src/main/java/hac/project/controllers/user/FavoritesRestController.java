package hac.project.controllers.user;

import hac.project.model.Recipe;
import hac.project.model.UserInfo;
import hac.project.service.RecipeService;
import hac.project.service.UserInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.HashMap;
import java.util.Map;

/**
 * REST controller that handles the user's favorite recipes functionality.
 * Allows toggling a recipe as favorite and checking if a recipe is marked as favorite.
 */
@RestController("UserFavoritesRestController")
@RequestMapping("/user/api/favorites")
public class FavoritesRestController {

    @Autowired
    private UserInfoService userInfoService;

    @Autowired
    private RecipeService recipeService;

    /**
     * Toggles a recipe's favorite status for the currently authenticated user.
     * If the recipe is already marked as favorite, it will be removed. Otherwise, it will be added.
     *
     * @param payload    a JSON map containing "recipeId" (Long)
     * @param principal  the currently authenticated user
     * @return a map with a boolean value "isFavorite" indicating the new state
     * @throws IllegalArgumentException if recipeId or user is missing
     */
    @PostMapping("/toggle")
    public Map<String, Object> toggleFavorite(@RequestBody Map<String, Long> payload, Principal principal) {
        Long recipeId = payload.get("recipeId");
        if (recipeId == null || principal == null) {
            throw new IllegalArgumentException("Invalid request");
        }

        UserInfo user = userInfoService.findByUserName(principal.getName());
        Recipe recipe = recipeService.getRecipeById(recipeId);

        boolean isFavorite = user.getFavoriteRecipes().stream()
                .anyMatch(r -> r.getId() == recipeId);

        if (isFavorite) {
            user.getFavoriteRecipes().removeIf(r -> r.getId() == recipeId);
        } else {
            user.getFavoriteRecipes().add(recipe);
        }

        userInfoService.saveUser(user);

        Map<String, Object> response = new HashMap<>();
        response.put("isFavorite", !isFavorite);
        return response;
    }

    /**
     * Checks if a given recipe is marked as favorite by the currently authenticated user.
     *
     * @param recipeId   the ID of the recipe
     * @param principal  the currently authenticated user
     * @return true if the recipe is a favorite, false otherwise
     */
    @GetMapping("/isFavorite")
    @ResponseBody
    public boolean isFavorite(@RequestParam Long recipeId, Principal principal) {
        if (principal == null) return false;

        UserInfo user = userInfoService.findByUserName(principal.getName());

        return user.getFavoriteRecipes().stream()
                .anyMatch(r -> r.getId() == recipeId);
    }
}
