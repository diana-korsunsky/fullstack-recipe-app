package hac.project.dto;

import hac.project.model.Book;
import hac.project.model.Purchase;
import hac.project.model.PurchasedBook;

import java.util.ArrayList;
import java.util.List;

public class CurrentPurchase {

    private List<PurchaseItem> items = new ArrayList<>();

    public void addBook(Book book, int quantity) {
        for (PurchaseItem item : items) {
            if (item.getBook().getId() == book.getId()) {
                item.setQuantity(item.getQuantity() + quantity);
                return;
            }
        }
        items.add(new PurchaseItem(book, quantity));
    }


    public List<PurchaseItem> getItems() {
        return items;
    }

    public List<Book> getBooks() {
        List<Book> books = new ArrayList<>();
        for (PurchaseItem item : items) {
            books.add(item.getBook());
        }
        return books;
    }


    public double getTotalPrice() {
        return items.stream().mapToDouble(PurchaseItem::getTotalPrice).sum();
    }

    public void clear() {
        items.clear();
    }

    public int getTotalQuantity() {
        return items.stream().mapToInt(PurchaseItem::getQuantity).sum();
    }


    public boolean deleteBookById(long bookId) {
        return items.removeIf(item -> item.getBook().getId() == bookId);
    }

    public Purchase toEntity() {
        Purchase purchase = new Purchase();
        for (PurchaseItem item : items) {
            PurchasedBook purchasedBook= new PurchasedBook();
            purchasedBook.setBook(item.getBook());
            purchasedBook.setQuantity(item.getQuantity());
            purchasedBook.setPurchase(purchase);
            purchasedBook.setBookNameSnapshot(item.getBook().getName());
            purchasedBook.setPriceSnapshot(item.getBook().getPrice());
            purchase.addItem(purchasedBook);
        }
        return purchase;
    }
}
