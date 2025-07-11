package hac.project.controllers;

import hac.project.enums.RecipeMainCategory;
import hac.project.model.UserInfo;

import hac.project.service.UserInfoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import hac.project.enums.Role;

import java.security.Principal;

@Controller
public class UserController {

    @Autowired
    private UserInfoService userInfoService;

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


        if (userInfoService.saveUser(userInfo)) {
            return "redirect:/?success";
        } else {
            model.addAttribute("error", "שגיאה בשמירה");
            return "register";
        }
    }


    @GetMapping("/user/profile")
    public String showUserProfile(Model model) {
        model.addAttribute("categories", RecipeMainCategory.values());
        return "user/profile";
    }

    }








