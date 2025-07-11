package hac.project.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class CreditCardForm {

    @NotBlank(message = "יש להזין שם של בעל הכרטיס")
    @Pattern(regexp = "^[A-Za-z ]+$", message = "יש להזין שם בעל כרטיס באנגלית בלבד")
    private String cardName;

    @Pattern(regexp = "\\d{13,19}", message = "מספר כרטיס צריך להכיל בין 13 ל־19 ספרות")
    private String cardNumber;

    @Pattern(regexp = "(0[1-9]|1[0-2])/\\d{2}", message = "יש להזין תוקף בפורמט MM/YY")
    private String expiry;

    @Pattern(regexp = "\\d{3}", message = "CVV צריך להכיל 3 ספרות")
    private String cvv;

}

