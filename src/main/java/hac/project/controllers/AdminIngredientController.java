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

import java.util.Map;

@Controller
@RequestMapping("/admin/ingredients")
public class AdminIngredientController {

    @Autowired
    private IngredientService ingredientService;

    // עמוד ניהול רכיבים - טופס + טבלה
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
            result.rejectValue("name", null, "רכיב בשם הזה כבר קיים");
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

        Ingredient existing = ingredientService.findById(id);
        existing.setName(updated.getName());
        existing.setCategory(updated.getCategory());
        existing.setUnit(updated.getUnit());

        ingredientService.saveIngredient(existing);
        return "redirect:/admin/ingredients";
    }

    // מחיקת רכיב לפי ID



    @DeleteMapping("{id}")
    public ResponseEntity<?> deleteIngredient(@PathVariable Long id) {
        Ingredient ingredient = ingredientService.findById(id);
        if (ingredient == null) {
            return ResponseEntity.status(404).body(Map.of("error", "הרכיב לא נמצא"));
        }
        ingredientService.deleteById(id);
        return ResponseEntity.ok().build();
    }

    // מתודת עזר לשיתוף בין פעולות
    private void prepareFormModel(Model model, Ingredient ingredient) {
        model.addAttribute("ingredient", ingredient);
        model.addAttribute("ingredients", ingredientService.getAllIngredients());
        model.addAttribute("categories", IngredientCategory.values());
        model.addAttribute("units", Unit.values());
    }
}
