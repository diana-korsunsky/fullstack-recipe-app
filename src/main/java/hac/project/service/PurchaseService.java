    package hac.project.service;
    import hac.project.dto.CreditCardForm;
    import hac.project.dto.CurrentPurchase;
    import hac.project.dto.PurchaseItem;
    import hac.project.enums.OrderStatus;
    import hac.project.model.Book;
    import hac.project.model.Purchase;
    import hac.project.model.PurchasedBook;
    import hac.project.model.UserInfo;
    import hac.project.repo.PurchaseRepository;
    import jakarta.transaction.Transactional;
    import org.springframework.beans.factory.annotation.Autowired;
    import org.springframework.http.HttpStatus;
    import org.springframework.http.ResponseEntity;
    import org.springframework.stereotype.Service;

    import java.util.List;

    @Service
    public class PurchaseService {

        @Autowired
        private PurchaseRepository purchaseRepository;
        @Autowired
        private BookService bookService;
        @Transactional
        public Purchase savePurchase(CurrentPurchase currentPurchase, UserInfo user, CreditCardForm cardForm) {

            for (PurchaseItem item : currentPurchase.getItems()) {
                Book book = bookService.getBookById(item.getBook().getId());
                int stockLeft = book.getStock() - item.getQuantity();

                if (stockLeft < 0) {
                    throw new IllegalStateException("לא נשאר מספיק מלאי עבור הספר: " + book.getName());
                }
            }

            Purchase purchase = currentPurchase.toEntity();
            purchase.setUserInfo(user);
            purchase.setCardName(cardForm.getCardName());
            purchase.setCardNumber(cardForm.getCardNumber());
            purchase.setExpiry(cardForm.getExpiry());
            purchase.setCvv(cardForm.getCvv());

            purchase.setOrderNumber(purchaseRepository.findMaxOrderNumber() + 1);

            for (PurchasedBook item : purchase.getItems()) {
                Book book = bookService.getBookById(item.getBook().getId());
                int stockLeft = book.getStock() - item.getQuantity();

                book.setStock(stockLeft);
                bookService.saveBook(book);
            }

            return purchaseRepository.save(purchase);
        }

        public List<Purchase> findAllByUser(UserInfo userInfo) {
            return purchaseRepository.findAllByUserInfo(userInfo);
        }

        public List<Purchase> getAllPurchases() {
            return purchaseRepository.findAll();
        }

        public List<Purchase> getPurchasesByUserName(String userName) {
            return purchaseRepository.findAllByUserInfo_UserName(userName);
        }




        public ResponseEntity<String> updatePurchaseStatus(Long id, OrderStatus newStatus) {
                try {
                    Purchase purchase = purchaseRepository.findById(id).orElse(null);
                    if (purchase == null) {
                        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("ההזמנה לא נמצאה");
                    }

                    purchase.setStatus(newStatus);
                    purchaseRepository.save(purchase);

                    return ResponseEntity.ok("הסטטוס עודכן בהצלחה");

                } catch (Exception e) {
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                            .body("אירעה שגיאה בעת עדכון הסטטוס");
                }
            }


        public long countPendingOrders() {
            return purchaseRepository.countByStatus(OrderStatus.PENDING);
        }

        }
