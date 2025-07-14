package hac.project.controllers.user;

import hac.project.enums.RecipeMainCategory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller("UserContactUsController")
public class ContactUsController {

    @GetMapping("/user/contact")
    public String contactUs(Model model) {
        model.addAttribute("categories", RecipeMainCategory.values());
        return "user/contact";
    }
}
