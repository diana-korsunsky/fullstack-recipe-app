package hac.project.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * A simple Data Transfer Object (DTO) used for sending or receiving
 * requests that contain only an ID field.
 *
 * Typically used for operations such as deletion, fetching by ID, or update requests.
 */
@Getter
@Setter
public class IdRequestDto {

    /**
     * The unique identifier of the entity.
     * This field is expected to be provided in the request payload.
     */
    private Long id;
}
