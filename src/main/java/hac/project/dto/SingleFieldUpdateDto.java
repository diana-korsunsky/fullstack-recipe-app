package hac.project.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/**
 * Data Transfer Object (DTO) used for updating a single field value,
 * typically in user profile updates or inline editing scenarios.
 */
@Getter
@Setter
public class SingleFieldUpdateDto {

    /**
     * The new value to be updated.
     * This field must not be blank.
     */
    @NotBlank(message = "Field value must not be blank")
    private String value;
}
