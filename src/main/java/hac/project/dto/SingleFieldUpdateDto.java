package hac.project.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SingleFieldUpdateDto {

    @NotBlank(message = "ערך השדה לא יכול להיות ריק")
    private String value;
}
