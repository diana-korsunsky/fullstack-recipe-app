package hac.project.controllers;

import hac.project.enums.RecipeMainCategory;
import hac.project.enums.Role;
import hac.project.model.Recipe;
import hac.project.model.UserInfo;
import hac.project.service.*;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;

import java.security.Principal;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Controller responsible for handling general site endpoints,
 * including home page, login, registration, and the main dashboard
 * that redirects users based on their role.
 */
@Controller
public class SiteController {

    @Autowired
    private RecipeService recipeService;

    @Autowired
    private RecipeRatingService ratingService;

    @Autowired
    private CommentService commentService;

    @Autowired
    private PurchaseService purchaseService;

    @Autowired
    private UserInfoService userInfoService;

    /**
     * Displays the index page or redirects authenticated users to the main page.
     *
     * @param authentication the current authentication object
     * @return "index" or redirect to "/main"
     */
    @GetMapping("/")
    public String index(Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()) {
            return "redirect:/main";
        }
        return "index";
    }

    /**
     * Displays the main page. Admins are redirected to the admin dashboard,
     * while regular users are shown top-rated recipes.
     *
     * @param model the Spring model to pass attributes to the view
     * @param principal the currently logged-in user
     * @return view name depending on the user's role
     */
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

        List<Recipe> topRecipes = recipeService.getTopRatedRecipes(6);
        model.addAttribute("topRecipes", topRecipes);

        Map<Long, Double> averageRatings = ratingService.getAverageRatingsForRecipes(topRecipes);
        model.addAttribute("averageRatings", averageRatings);

        Map<Long, String> images = topRecipes.stream()
                .collect(Collectors.toMap(
                        Recipe::getId,
                        recipe -> recipe.getImageFile() != null ? Base64.getEncoder().encodeToString(recipe.getImageFile()) : null
                ));
        model.addAttribute("images", images);

        return "user/main";
    }

    /**
     * Displays the login page or redirects already authenticated users to the home page.
     *
     * @param authentication the current authentication object
     * @return view name for login or redirect
     */
    @GetMapping("/login")
    public String loginPage(Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()) {
            return "redirect:/";
        }
        return "login";
    }

    /**
     * Displays the registration page with an empty user info object,
     * or redirects already authenticated users to the home page.
     *
     * @param model the model to hold the form object
     * @param authentication the current authentication object
     * @return view name for registration or redirect
     */
    @GetMapping("/register")
    public String register(Model model, Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()) {
            return "redirect:/";
        }
        model.addAttribute("userInfo", new UserInfo());
        return "register";
    }

    /**
     * Displays the 403 (Access Denied) error page.
     *
     * @return the name of the 403 error view
     */
    @GetMapping("/403")
    public String eeee() {
        return "403";
    }

    /**
     * Handles user registration logic including validation and persistence.
     *
     * @param userInfo the form-bound UserInfo object
     * @param result   binding result for validation
     * @param model    the model to send back to the view
     * @return redirect or registration form with errors
     */
    @PostMapping("/adduser")
    public String addUser(@Valid UserInfo userInfo, BindingResult result, Model model) {

        if (userInfoService.existsByUserName(userInfo.getUserName())) {
            result.rejectValue("userName", null, "שם המשתמש כבר קיים במערכת");
        }

        if (userInfoService.existsByEmail(userInfo.getEmail())) {
            result.rejectValue("email", null, "כתובת המייל כבר רשומה במערכת");
        }

        if (result.hasErrors()) {
            model.addAttribute("userInfo", userInfo);
            return "register";
        }

        userInfo.setRole(Role.USER);

        if (userInfoService.registerNewUser(userInfo)) {
            return "redirect:/?success";
        } else {
            model.addAttribute("error", "שגיאה בשמירה");
            return "register";
        }
    }

    /**
     * Checks whether the currently authenticated user is an admin.
     *
     * @param principal the authenticated principal
     * @return true if user is admin, false otherwise
     */
    private boolean isAdmin(Principal principal) {
        if (principal == null) return false;
        UserInfo user = userInfoService.findByUserName(principal.getName());
        return user != null && user.getRole() == Role.ADMIN;
    }
}
