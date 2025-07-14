package hac.project.controllers.user;

import hac.project.enums.RecipeMainCategory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Controller responsible for displaying the user profile page.
 */
@Controller("UserProfileController")
public class ProfileController {

    /**
     * Displays the user profile page.
     * Adds all recipe main categories to the model for use in navigation or UI elements.
     *
     * @param model the Spring model to populate with data
     * @return the view name "user/profile"
     */
    @GetMapping("/user/profile")
    public String showUserProfile(Model model) {
        model.addAttribute("categories", RecipeMainCategory.values());
        return "user/profile";
    }
}
