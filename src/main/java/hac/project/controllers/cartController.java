package hac.project.controllers;

import hac.project.dto.CreditCardForm;
import jakarta.validation.Valid;
import org.springframework.ui.Model;
//import hac.project.dto.CurrentPurchase;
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
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("user/card")
public class cartController {

    @Autowired
    private PurchaseService purchaseService;//עסקה

    @Resource(name = "currentPurchase")
    private CurrentPurchase currentPurchase;

    @Autowired
    private UserInfoService userInfoService;


    @GetMapping("/order/review")
    public String orderReview(Principal principal, Model model) {

        String username = principal.getName();
        UserInfo user = userInfoService.findByUserName(username);

        // אם אין כבר cardForm מה-Flash, צור חדש
        if (!model.containsAttribute("cardForm")) {
            model.addAttribute("cardForm", new CreditCardForm());
        }

        // כנ"ל עבור שגיאות
        if (!model.containsAttribute("validationErrors")) {
            model.addAttribute("validationErrors", new HashMap<>());
        }

        model.addAttribute("userName", username);
        model.addAttribute("email", user.getEmail());
        model.addAttribute("totalPrice", currentPurchase.getTotalPrice());
        model.addAttribute("items", currentPurchase.getItems());

        return "user/order";
    }




    @GetMapping("/shoppingCart")
    public String shoppingCart()
    {
        return "user/shoppingCart";
    }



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
            UserInfo user = userInfoService.findByUserName(principal.getName());
            Purchase saved = purchaseService.savePurchase(currentPurchase, user, cardForm);
            currentPurchase.clear();
            redirectAttributes.addFlashAttribute("purchaseId", saved.getOrderNumber());
            return "redirect:/user/card/confirmation";

        } catch (IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            redirectAttributes.addFlashAttribute("cardForm", cardForm);
            return "redirect:/user/card/order/review";

        }
    }

    @GetMapping("/confirmation")
    public String showConfirmationPage(Model model) {

        if (!model.containsAttribute("purchaseId")) {
            return "redirect:/user/books/";
        }

        return "user/confirmation";
    }

}




