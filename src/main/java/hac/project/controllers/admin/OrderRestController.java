package hac.project.controllers.admin;

import hac.project.enums.OrderStatus;
import hac.project.model.Purchase;
import hac.project.service.PurchaseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for managing purchase orders in the admin panel.
 * Provides endpoints for updating order status and retrieving orders.
 */
@RestController("AdminOrderRestController")
@RequestMapping("/admin/order/api")
public class OrderRestController {

    @Autowired
    private PurchaseService purchaseService;

    /**
     * Updates the status of a specific order.
     *
     * @param id     the ID of the order to update
     * @param status the new status value as a string (must match OrderStatus enum)
     * @return HTTP 200 OK if successful, 400 if status is invalid, 500 if server error
     */
    @PostMapping("/{id}/status")
    public ResponseEntity<?> updateOrderStatus(@PathVariable("id") Long id,
                                               @RequestParam String status) {
        try {
            OrderStatus newStatus = OrderStatus.valueOf(status);
            purchaseService.updatePurchaseStatus(id, newStatus);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("Invalid status: " + status);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Server error occurred while updating order");
        }
    }

    /**
     * Retrieves orders for all users or a specific user if a username is provided.
     *
     * @param userName optional username filter (if not provided, returns all orders)
     * @return list of purchases or appropriate error message
     */
    @GetMapping({"/getOrders", "/getOrders/{userName}"})
    public ResponseEntity<?> getOrders(@PathVariable(required = false) String userName) {
        try {
            List<Purchase> orders;

            if (userName == null || userName.isBlank()) {
                orders = purchaseService.getAllPurchases(); // Retrieve all orders
            } else {
                orders = purchaseService.getPurchasesByUserName(userName); // Filter by username
            }

            return ResponseEntity.ok(orders);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("An error occurred while retrieving orders");
        }
    }
}
