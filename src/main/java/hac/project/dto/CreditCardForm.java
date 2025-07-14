package hac.project.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.*;

/**
 * Data Transfer Object (DTO) representing credit card form input.
 * Used for validating credit card details during checkout or payment processes.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class CreditCardForm {

    /**
     * The full name of the card holder.
     * Must not be blank and must consist of English letters and spaces only.
     *
     * Validation:
     * - @NotBlank: Ensures the field is not null or empty.
     * - @Pattern: Accepts only English letters and spaces (A–Z, a–z, space).
     *
     * Message: "יש להזין שם של בעל הכרטיס" = "Cardholder name is required"
     * Message: "יש להזין שם בעל כרטיס באנגלית בלבד" = "Cardholder name must be in English only"
     */
    @NotBlank(message = "יש להזין שם של בעל הכרטיס")
    @Pattern(regexp = "^[A-Za-z ]+$", message = "יש להזין שם בעל כרטיס באנגלית בלבד")
    private String cardName;

    /**
     * The credit card number.
     * Must consist of 13 to 19 digits only.
     *
     * Validation:
     * - @Pattern: Accepts only digits, with length between 13 and 19.
     *
     * Message: "מספר כרטיס צריך להכיל בין 13 ל־19 ספרות" = "Card number must be 13–19 digits long"
     */
    @Pattern(regexp = "\\d{13,19}", message = "מספר כרטיס צריך להכיל בין 13 ל־19 ספרות")
    private String cardNumber;

    /**
     * The card expiration date in MM/YY format.
     *
     * Validation:
     * - @Pattern: Accepts values from 01/yy to 12/yy.
     *
     * Message: "יש להזין תוקף בפורמט MM/YY" = "Expiration date must be in MM/YY format"
     */
    @Pattern(regexp = "(0[1-9]|1[0-2])/\\d{2}", message = "יש להזין תוקף בפורמט MM/YY")
    private String expiry;

    /**
     * The 3-digit CVV security code from the back of the card.
     *
     * Validation:
     * - @Pattern: Must be exactly 3 digits.
     *
     * Message: "CVV צריך להכיל 3 ספרות" = "CVV must contain 3 digits"
     */
    @Pattern(regexp = "\\d{3}", message = "CVV צריך להכיל 3 ספרות")
    private String cvv;
}
