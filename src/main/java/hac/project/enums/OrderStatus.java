package hac.project.enums;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;

/**
 * Enum representing the status of a customer's order in the system.
 * Each status is associated with a Hebrew display name for UI rendering.
 *
 * The annotation {@code @JsonFormat(shape = JsonFormat.Shape.OBJECT)} ensures
 * that when serialized to JSON, each enum constant is represented as an object
 * with its fields (e.g., name and displayName) instead of a simple string.
 */
@JsonFormat(shape = JsonFormat.Shape.OBJECT)
@AllArgsConstructor
@Getter
public enum OrderStatus {

    /** Order has been placed but not yet processed (ממתינה) */
    PENDING("ממתינה"),

    /** Order is currently being processed (בטיפול) */
    PROCESSING("בטיפול"),

    /** Order has been shipped to the customer (נשלחה) */
    SHIPPED("נשלחה"),

    /** Order has been delivered to the customer (סופקה) */
    DELIVERED("סופקה"),

    /** Order has been canceled (בוטלה) */
    CANCELLED("בוטלה");

    /** Hebrew name to be shown in the UI */
    private final String displayName;
}
