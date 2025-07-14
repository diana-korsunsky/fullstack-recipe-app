package hac.project.dto;

import lombok.*;

/**
 * Data Transfer Object (DTO) representing an entity with an ID and a name.
 * This class is often used for dropdown lists, selection menus, or simplified views of entities.
 */
@Getter
@Setter
@AllArgsConstructor
public class NamesDto {

    /**
     * The unique identifier of the entity.
     */
    private Long id;

    /**
     * The display name of the entity.
     */
    private String name;
}
