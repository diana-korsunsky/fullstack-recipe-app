package hac.project.controllers.admin;

import hac.project.enums.Unit;
import hac.project.enums.IngredientCategory;
import hac.project.model.Ingredient;
import hac.project.service.IngredientService;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

/**
 * Controller for managing ingredients in the admin panel.
 * Provides functionality to list, add, and edit ingredients.
 */
@Controller("AdminIngredientController")
@RequestMapping("/admin/ingredients")
public class IngredientController {

    @Autowired
    private IngredientService ingredientService;

    /**
     * Displays the ingredient management page with the list of ingredients and an empty form.
     *
     * @param model the Spring model to populate with data
     * @return the name of the view template for ingredients
     */
    @GetMapping
    public String listIngredients(Model model) {
        prepareFormModel(model, new Ingredient());
        return "admin/ingredients";
    }

    /**
     * Handles adding a new ingredient from the form.
     *
     * @param ingredient the ingredient object bound from the form
     * @param result     the binding result for validation errors
     * @param model      the Spring model to populate in case of errors
     * @return redirect to ingredient page on success or back to form with errors
     */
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

    /**
     * Handles updating an existing ingredient.
     *
     * @param id       the ID of the ingredient to update
     * @param updated  the updated ingredient object bound from the form
     * @param result   the binding result for validation errors
     * @param model    the Spring model to populate in case of errors
     * @return redirect to ingredient page on success or back to form with errors
     */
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

    /**
     * Populates the model with form-related attributes including ingredient object,
     * ingredient list, available categories, and units.
     *
     * @param model      the Spring model to populate
     * @param ingredient the current ingredient object (either new or being edited)
     */
    private void prepareFormModel(Model model, Ingredient ingredient) {
        model.addAttribute("ingredient", ingredient);
        model.addAttribute("ingredients", ingredientService.getAllIngredients());
        model.addAttribute("categories", IngredientCategory.values());
        model.addAttribute("units", Unit.values());
    }

    /**
     * Returns only the ingredient table rows as an HTML fragment (for AJAX refresh).
     *
     * @param model the Spring model to populate with ingredients
     * @return the Thymeleaf fragment name for the table rows
     */
    @GetMapping("/fragment")
    public String getIngredientFragment(Model model) {
        model.addAttribute("ingredients", ingredientService.getAllIngredients());
        return "admin/ingredients :: ingredientTableRows";
    }
}
