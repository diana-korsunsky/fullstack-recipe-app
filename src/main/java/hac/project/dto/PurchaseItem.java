package hac.project.dto;

import hac.project.model.Book;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class PurchaseItem {
    private Book book;
    private int quantity;

    public double getTotalPrice() {
        return quantity * book.getPrice();
    }
}
