package ca.hccis.gradetracker.bo;

import ca.hccis.gradetracker.jpa.entity.Item;
import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Business-rule validation for a gradable {@link Item} that goes beyond what
 * the Jakarta Bean Validation annotations on the entity can express.
 *
 * @author TrenholmeC
 * @since 20261203
 */
public class ItemValidationBO {

    /**
     * Run every business rule and return the combined list of violations
     * (empty if the item is valid). Shared by the REST, GraphQL, and MVC
     * entry points so the rules are enforced consistently everywhere.
     *
     * @since 20261204
     * @author TrenholmeC
     */
    public static ArrayList<String> validateAll(Item item) {

        ArrayList<String> errors = validateDueDate(item);

        //The remaining rules depend on the due date actually being parseable,
        //so skip them if validateDueDate already flagged it - one clear error
        //beats a confusing pile of follow-on errors.
        if (errors.isEmpty()) {
            errors.addAll(validateGradeNotBeforeDueDate(item));
        }

        errors.addAll(validateActScoreWithinMax(item));

        return errors;
    }

    /**
     * The entity's {@code @Size(min = 10, max = 10)} constraint only guarantees
     * the due date is 10 characters long; this confirms it is actually a parseable
     * {@code yyyy-MM-dd} date.
     */
    public static ArrayList<String> validateDueDate(Item item) {

        ArrayList<String> errors = new ArrayList<>();

        try {
            LocalDate.parse(item.getDueDate());
        } catch (Exception e) {
            errors.add("Due date must be a valid yyyy-MM-dd date");
        }

        return errors;
    }

    /**
     * Business rule: a grade can't be recorded for an item before its due
     * date arrives (actScore of -1 is the sentinel for "not marked yet", so
     * that's always allowed).
     *
     * @since 20261204
     * @author TrenholmeC
     */
    public static ArrayList<String> validateGradeNotBeforeDueDate(Item item) {

        ArrayList<String> errors = new ArrayList<>();

        if (item.getActScore() == null || item.getActScore() < 0) {
            return errors;
        }

        try {
            LocalDate dueDate = LocalDate.parse(item.getDueDate());
            if (LocalDate.now().isBefore(dueDate)) {
                errors.add("Cannot enter a grade before the item's due date (" + item.getDueDate() + ")");
            }
        } catch (Exception e) {
            //Malformed due dates are already reported by validateDueDate.
        }

        return errors;
    }

    /**
     * Business rule: a marked item's actual score can't exceed the maximum
     * possible score for that item.
     *
     * @since 20261204
     * @author TrenholmeC
     */
    public static ArrayList<String> validateActScoreWithinMax(Item item) {

        ArrayList<String> errors = new ArrayList<>();

        if (item.getActScore() != null && item.getActScore() >= 0
                && item.getMaxScore() != null && item.getActScore() > item.getMaxScore()) {
            errors.add("Actual score (" + item.getActScore() + ") cannot exceed the max score (" + item.getMaxScore() + ")");
        }

        return errors;
    }
}
