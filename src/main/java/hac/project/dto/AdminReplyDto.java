package hac.project.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AdminReplyDto {
    private Long parentId;
    private String description;
}

