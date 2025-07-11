package hac.project.enums;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;

@JsonFormat(shape = JsonFormat.Shape.OBJECT)
@AllArgsConstructor
@Getter
public enum OrderStatus {

    PENDING("ממתינה"),
    PROCESSING("בטיפול"),
    SHIPPED("נשלחה"),
    DELIVERED("סופקה"),
    CANCELLED("בוטלה");

    private final String displayName;
}
