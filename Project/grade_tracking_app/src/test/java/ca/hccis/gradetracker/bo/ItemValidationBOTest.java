package ca.hccis.gradetracker.bo;

import ca.hccis.gradetracker.jpa.entity.Item;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ItemValidationBOTest {

    @Test
    void validateDueDate_validDate_returnsNoErrors() {
        Item item = new Item();
        item.setDueDate("2026-11-30");

        ArrayList<String> errors = ItemValidationBO.validateDueDate(item);

        assertTrue(errors.isEmpty());
    }

    @Test
    void validateDueDate_malformedDate_returnsOneError() {
        Item item = new Item();
        item.setDueDate("not-a-date");

        ArrayList<String> errors = ItemValidationBO.validateDueDate(item);

        assertEquals(1, errors.size());
    }

    @Test
    void validateGradeNotBeforeDueDate_gradedBeforeDueDate_returnsOneError() {
        Item item = new Item();
        item.setDueDate(LocalDate.now().plusDays(5).toString());
        item.setActScore(80f);

        ArrayList<String> errors = ItemValidationBO.validateGradeNotBeforeDueDate(item);

        assertEquals(1, errors.size());
    }

    @Test
    void validateGradeNotBeforeDueDate_notYetMarked_returnsNoErrors() {
        Item item = new Item();
        item.setDueDate(LocalDate.now().plusDays(5).toString());
        item.setActScore(-1f);

        ArrayList<String> errors = ItemValidationBO.validateGradeNotBeforeDueDate(item);

        assertTrue(errors.isEmpty());
    }

    @Test
    void validateGradeNotBeforeDueDate_gradedOnOrAfterDueDate_returnsNoErrors() {
        Item item = new Item();
        item.setDueDate(LocalDate.now().minusDays(1).toString());
        item.setActScore(80f);

        ArrayList<String> errors = ItemValidationBO.validateGradeNotBeforeDueDate(item);

        assertTrue(errors.isEmpty());
    }

    @Test
    void validateActScoreWithinMax_actScoreExceedsMax_returnsOneError() {
        Item item = new Item();
        item.setMaxScore(50f);
        item.setActScore(75f);

        ArrayList<String> errors = ItemValidationBO.validateActScoreWithinMax(item);

        assertEquals(1, errors.size());
    }

    @Test
    void validateActScoreWithinMax_actScoreWithinMax_returnsNoErrors() {
        Item item = new Item();
        item.setMaxScore(50f);
        item.setActScore(45f);

        ArrayList<String> errors = ItemValidationBO.validateActScoreWithinMax(item);

        assertTrue(errors.isEmpty());
    }
}
