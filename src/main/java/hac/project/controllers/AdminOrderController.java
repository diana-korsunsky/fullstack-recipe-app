package hac.project.controllers;

import hac.project.service.PurchaseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin/order")
public class AdminOrderController {

    @Autowired
    private PurchaseService purchaseService;

    @GetMapping("/management")
    public String management(Model model) {
        return "admin/orderManagement";
    }
}
