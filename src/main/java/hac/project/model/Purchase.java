package hac.project.model;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import hac.project.enums.OrderStatus;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.*;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class Purchase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, updatable = false)
    private Long orderNumber;

    private LocalDateTime purchaseTime = LocalDateTime.now();


    @ManyToOne(fetch = FetchType.EAGER) // ← חשוב! נפתור את בעיית ה־null
    @JsonIgnoreProperties({"purchases", "email", "password", "role", "createdAt", "enabled", "ratings", "favoriteRecipes"})
    private UserInfo userInfo;

    @OneToMany(mappedBy = "purchase", cascade = CascadeType.ALL)
    private List<PurchasedBook> items = new ArrayList<>();

    @NotBlank(message = "יש להזין שם של בעל הכרטיס")
    private String cardName;

    @Enumerated(EnumType.STRING)
    private OrderStatus status = OrderStatus.PENDING;

    @Pattern(regexp = "\\d{13,19}", message = "מספר כרטיס צריך להכיל בין 13 ל־19 ספרות")
    private String cardNumber;

    @Pattern(regexp = "(0[1-9]|1[0-2])/\\d{2}", message = "יש להזין תוקף בפורמט MM/YY")
    private String expiry;

    @Pattern(regexp = "\\d{3}", message = "CVV צריך להכיל 3 ספרות")
    private String cvv;

    public void addItem(PurchasedBook item) {
        items.add(item);
    }

    public double getTotalPrice() {
        return items.stream()
                .mapToDouble(i -> i.getPriceSnapshot() * i.getQuantity())
                .sum();
    }

}
