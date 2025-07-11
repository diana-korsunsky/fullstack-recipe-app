package hac.project.controllers;

import hac.project.enums.RecipeMainCategory;
import hac.project.enums.Role;
import hac.project.model.Recipe;
import hac.project.model.UserInfo;
import hac.project.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.security.core.Authentication;

import java.security.Principal;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller

public class MyController {

    @GetMapping("/")
    public String index(Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()) {
            return "redirect:/main"; // או לכל דף שתרצה
        }
        return "index";
    }

    @Autowired
    private RecipeService recipeService;
    @Autowired
    private RecipeRatingService ratingService;
    @Autowired
    private CommentService commentService;
    @Autowired
    private PurchaseService purchaseService;

    @GetMapping("/main")
    public String main(Model model, Principal principal) {
        model.addAttribute("categories", RecipeMainCategory.values());

        if (isAdmin(principal)) {
            long pendingComments = commentService.countPendingComments();
            long pendingOrders = purchaseService.countPendingOrders();
            model.addAttribute("pendingComments", pendingComments);
            model.addAttribute("pendingOrders", pendingOrders);
            return "admin/main";
        }

        // למשתמש רגיל - מתכונים מומלצים
        List<Recipe> topRecipes = recipeService.getTopRatedRecipes(6);
        model.addAttribute("topRecipes", topRecipes);

        Map<Long, Double> averageRatings = topRecipes.stream()
                .collect(Collectors.toMap(Recipe::getId, ratingService::getAverageRating));
        model.addAttribute("averageRatings", averageRatings);

        Map<Long, String> images = topRecipes.stream()
                .collect(Collectors.toMap(
                        Recipe::getId,
                        recipe -> recipe.getImageFile() != null ? Base64.getEncoder().encodeToString(recipe.getImageFile()) : null
                ));
        model.addAttribute("images", images);

        return "user/main";
    }

    @GetMapping("/login")
    public String loginPage(Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()) {
            return "redirect:/"; // או לכל דף שתרצה
        }
        return "login"; // מחזיר את דף ה־login.html
    }
    @GetMapping("/register")
    public String register(Model model) {
        model.addAttribute("userInfo", new UserInfo()); // אובייקט ריק כדי לקשר לטופס
        return "register";
    }

    @GetMapping("/403")
    public String eeee() {
        return "403";
    }



@Autowired
    private UserInfoService userInfoService;

    private boolean isAdmin(Principal principal) {
        if (principal == null) return false;
        UserInfo user = userInfoService.findByUserName(principal.getName());
        return user != null && user.getRole() == Role.ADMIN;
    }
}