package hac.project.controllers.user;

import hac.project.dto.CreditCardForm;
import hac.project.enums.RecipeMainCategory;
import jakarta.validation.Valid;
import org.springframework.ui.Model;
import hac.project.dto.CurrentPurchase;
import hac.project.model.Purchase;
import hac.project.model.UserInfo;
import hac.project.service.PurchaseService;
import hac.project.service.UserInfoService;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Controller responsible for managing the shopping cart flow:
 * reviewing the order, handling checkout, and displaying confirmation.
 */

@Controller("UserCardController")
@RequestMapping("user/card")
public class CardController {

    @Autowired
    private PurchaseService purchaseService;

    @Resource(name = "currentPurchase")
    private CurrentPurchase currentPurchase;

    @Autowired
    private UserInfoService userInfoService;

    /**
     * Displays the order review page.
     * If the cart is empty, redirects to the book store with an error message.
     *
     * @param principal the authenticated user
     * @param model the model to populate the view
     * @param redirectAttributes attributes for redirection (flash scope)
     * @param errorMessage optional error message from previous redirect
     * @return the order review view or redirect to books
     */
    @GetMapping("/order/review")
    public String orderReview(Principal principal, Model model,
                              RedirectAttributes redirectAttributes,
                              @ModelAttribute(value = "errorMessageInput") String errorMessage) {

        if (currentPurchase.getItems().isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessageInput", "העגלה שלך ריקה אנא מלא את עגלת הקניות שלך מחדש");
            return "redirect:/user/books/";
        }

        String username = principal.getName();
        UserInfo user = userInfoService.findByUserName(username);

        if (!model.containsAttribute("cardForm")) {
            model.addAttribute("cardForm", new CreditCardForm());
        }

        if (!model.containsAttribute("validationErrors")) {
            model.addAttribute("validationErrors", new HashMap<>());
        }

        if (errorMessage != null && !errorMessage.isEmpty()) {
            model.addAttribute("errorMessage", errorMessage);
        }

        model.addAttribute("firstName", user.getFirstName());
        model.addAttribute("lastName", user.getLastName());
        model.addAttribute("address", user.getAddress());
        model.addAttribute("email", user.getEmail());
        model.addAttribute("totalPrice", currentPurchase.getTotalPrice());
        model.addAttribute("items", currentPurchase.getItems());
        model.addAttribute("categories", RecipeMainCategory.values());

        return "user/order";
    }

    /**
     * Displays the shopping cart.
     * If the cart is empty, redirects to the book store with an error message.
     *
     * @param model the model to populate
     * @param redirectAttributes redirect attributes for error messages
     * @return the shopping cart view or redirect
     */
    @GetMapping("/shoppingCart")
    public String shoppingCart(Model model, RedirectAttributes redirectAttributes) {
        if (currentPurchase.getItems().isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessageInput", "העגלה שלך ריקה אנא מלא את עגלת הקניות שלך מחדש");
            return "redirect:/user/books/";
        }
        model.addAttribute("categories", RecipeMainCategory.values());
        return "user/shoppingCart";
    }

    /**
     * Processes the order submission and payment validation.
     * If validation fails or cart is empty, redirects back with error messages.
     *
     * @param cardForm the credit card form with validation
     * @param bindingResult result of validation
     * @param principal the authenticated user
     * @param model the model
     * @param redirectAttributes used to pass form and errors on redirect
     * @return redirect to confirmation or back to review
     */
    @PostMapping("/order/review")
    public String checkout(@Valid CreditCardForm cardForm,
                           BindingResult bindingResult,
                           Principal principal,
                           Model model,
                           RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            Map<String, String> errors = bindingResult.getFieldErrors().stream()
                    .collect(Collectors.toMap(FieldError::getField, FieldError::getDefaultMessage));
            redirectAttributes.addFlashAttribute("validationErrors", errors);
            redirectAttributes.addFlashAttribute("cardForm", cardForm); // שומרת ערכים שהוזנו
            return "redirect:/user/card/order/review";
        }

        try {
            if (currentPurchase.getItems().isEmpty()) {
                redirectAttributes.addFlashAttribute("errorMessageInput", "העגלה שלך ריקה אנא מלא את עגלת הקניות שלך מחדש");
                return "redirect:/user/books/";
            }

            UserInfo user = userInfoService.findByUserName(principal.getName());
            Purchase saved = purchaseService.savePurchase(currentPurchase, user, cardForm);
            currentPurchase.clear();

            redirectAttributes.addFlashAttribute("purchaseId", saved.getOrderNumber());
            return "redirect:/user/card/confirmation";

        } catch (IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("errorMessageInput", ex.getMessage());
            redirectAttributes.addFlashAttribute("cardForm", cardForm);
            return "redirect:/user/card/order/review";
        }
    }

    /**
     * Displays the confirmation page after successful purchase.
     * If no purchaseId is found (e.g. direct access), redirects to the book store.
     *
     * @param model the model used to retrieve flash attributes
     * @return confirmation view or redirect
     */
    @GetMapping("/confirmation")
    public String showConfirmationPage(Model model) {
        if (!model.containsAttribute("purchaseId")) {
            return "redirect:/user/books/";
        }
        model.addAttribute("categories", RecipeMainCategory.values());
        return "user/confirmation";
    }
}
