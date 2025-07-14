package hac.project.controllers.admin;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Controller responsible for handling requests related to order management page
 * in the admin panel.
 */

@Controller("AdminOrderController")
@RequestMapping("/admin/order")
public class OrderController {

    /**
     * Displays the order management page for the admin.
     *
     * @return the name of the Thymeleaf template for managing orders
     */
    @GetMapping("/management")
    public String management() {
        return "admin/orderManagement";
    }
}
