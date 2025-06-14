package hac.project.controllers;

import hac.project.enums.RecipeMainCategory;
import hac.project.model.UserInfo;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.security.core.Authentication;
@Controller

public class MyController {

    @GetMapping("/")
    public String index(Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()) {
            return "redirect:/main"; // או לכל דף שתרצה
        }
        return "index";
    }


    @GetMapping("/main")

    public String main(Model model) {

        model.addAttribute("categories", RecipeMainCategory.values());

        return "main";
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

}