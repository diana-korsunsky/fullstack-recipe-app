package hac.project.controllers;


import hac.project.enums.OrderStatus;
import hac.project.model.Purchase;
import hac.project.service.PurchaseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/order/api")
public class AdminOrderRestController {

    @Autowired
    private PurchaseService purchaseService;

    @PostMapping("/{id}/status")
    public ResponseEntity<?> updateOrderStatus(@PathVariable("id") Long id,
                                               @RequestParam String status) {
        try {
            OrderStatus newStatus = OrderStatus.valueOf(status);
            purchaseService.updatePurchaseStatus(id, newStatus);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("סטטוס לא תקין: " + status);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("שגיאה כללית בשרת");
        }
    }



    @GetMapping({"/getOrders", "/getOrders/{userName}"})
    public ResponseEntity<?> getOrders(@PathVariable(required = false) String userName) {
        try {
            List<Purchase> orders;

            if (userName == null || userName.isBlank()) {
                orders = purchaseService.getAllPurchases(); // כל ההזמנות
            } else {
                orders = purchaseService.getPurchasesByUserName(userName); // לפי שם משתמש
            }

            return ResponseEntity.ok(orders);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("אירעה שגיאה בטעינת ההזמנות");
        }
    }
}
