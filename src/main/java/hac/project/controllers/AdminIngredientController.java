package hac.project.controllers;

import hac.project.enums.Unit;
import hac.project.enums.IngredientCategory;
import hac.project.model.Ingredient;
import hac.project.service.IngredientService;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;



@Controller
@RequestMapping("/admin/ingredients")
public class AdminIngredientController {

    @Autowired
    private IngredientService ingredientService;


    @GetMapping
    public String listIngredients(Model model) {
        prepareFormModel(model, new Ingredient());
        return "admin/ingredients";
    }




    // שליפת חלקית של טבלת רכיבים
    @GetMapping("/fragment")
    public String getIngredientFragment(Model model) {
        model.addAttribute("ingredients", ingredientService.getAllIngredients());
        return "admin/ingredients :: ingredientTableRows";
    }

    // הוספת רכיב חדש
    @PostMapping("/add")
    public String addIngredient(@Valid @ModelAttribute Ingredient ingredient, BindingResult result, Model model) {

        if (result.hasErrors()) {
            prepareFormModel(model, ingredient);
            return "admin/ingredients";
        }

        if (!ingredientService.saveIngredient(ingredient)) {
            prepareFormModel(model, ingredient);
            result.rejectValue("name", null, "רכיב בשם הזה כבר קיים");
            return "admin/ingredients";
        }

        return "redirect:/admin/ingredients";
    }

    // עדכון רכיב קיים
    @PostMapping("/edit/{id}")
    public String updateIngredient(@PathVariable Long id, @Valid @ModelAttribute Ingredient updated,
                                   BindingResult result, Model model) {
        if (result.hasErrors()) {
            prepareFormModel(model, updated);
            return "admin/ingredients";
        }

       if (ingredientService.existsByName(updated.getName())) {
           prepareFormModel(model, updated);
           result.rejectValue("name", null, "רכיב בשם הזה כבר קיים");
           return "admin/ingredients";
       }
        Ingredient existing = ingredientService.findById(id);
        existing.setName(updated.getName());
        existing.setCategory(updated.getCategory());
        existing.setUnit(updated.getUnit());

       ingredientService.saveIngredient(existing);
        return "redirect:/admin/ingredients";
    }




    // מתודת עזר לשיתוף בין פעולות
    private void prepareFormModel(Model model, Ingredient ingredient) {
        model.addAttribute("ingredient", ingredient);
        model.addAttribute("ingredients", ingredientService.getAllIngredients());
        model.addAttribute("categories", IngredientCategory.values());
        model.addAttribute("units", Unit.values());
    }
}
