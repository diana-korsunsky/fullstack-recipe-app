package hac.project.controllers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import hac.project.service.IngredientService;
import hac.project.model.Ingredient;
import java.util.Map;


@RestController
@RequestMapping("/admin/ingredients")
public class AdminIngredientRestController {

    @Autowired
    private IngredientService ingredientService;

    @DeleteMapping("{id}")
    public ResponseEntity<?> deleteIngredient(@PathVariable Long id) {
        Ingredient ingredient = ingredientService.findById(id);
        if (ingredient == null) {
            throw new IllegalArgumentException("הרכיב לא נמצא");
        }
        ingredientService.deleteById(id);
        return ResponseEntity.ok().build();
    }
}
