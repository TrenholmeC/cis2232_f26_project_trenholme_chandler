package ca.hccis.gradetracker.exception;

import java.util.List;

/**
 * Thrown when an {@link ca.hccis.gradetracker.jpa.entity.Item} violates one
 * or more of the Sprint 5 business rules in
 * {@link ca.hccis.gradetracker.bo.ItemValidationBO}.
 *
 * @author TrenholmeC
 * @since 20261204
 */
public class ItemValidationException extends RuntimeException {

    private final List<String> errors;

    public ItemValidationException(List<String> errors) {
        super(String.join("; ", errors));
        this.errors = errors;
    }

    public List<String> getErrors() {
        return errors;
    }
}
