package hac.project.controllers;

import hac.project.model.Recipe;
import hac.project.model.UserInfo;
import hac.project.service.RecipeService;
import hac.project.service.UserInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/user/api/favorites")
public class UserFavoritesControllerRest {

    @Autowired
    private UserInfoService userInfoService;

    @Autowired
    private RecipeService recipeService;

    @PostMapping("/toggle")
    public Map<String, Object> toggleFavorite(@RequestBody Map<String, Long> payload, Principal principal) {
        Long recipeId = payload.get("recipeId");
        if (recipeId == null || principal == null) {
            throw new IllegalArgumentException("Invalid request");
        }

        UserInfo user = userInfoService.findByUsername(principal.getName());
        Recipe recipe = recipeService.getRecipeById(recipeId);

        boolean isFavorite;
        if (user.getFavoriteRecipes().contains(recipe)) {
            user.getFavoriteRecipes().remove(recipe);
            isFavorite = false;
        } else {
            user.getFavoriteRecipes().add(recipe);
            isFavorite = true;
        }

        userInfoService.saveUser(user); // חשוב לשמור את השינוי

        Map<String, Object> response = new HashMap<>();
        response.put("isFavorite", isFavorite);
        return response;
    }


    @GetMapping("/is-favorite")
    @ResponseBody
    public boolean isFavorite(@RequestParam Long recipeId, Principal principal) {
        if (principal == null) return false;
        UserInfo user = userInfoService.findByUsername(principal.getName());
        Recipe recipe = recipeService.getRecipeById(recipeId);
        return user.getFavoriteRecipes().contains(recipe);
    }
}
