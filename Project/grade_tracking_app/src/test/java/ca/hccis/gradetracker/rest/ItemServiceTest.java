package ca.hccis.gradetracker.rest;

import ca.hccis.gradetracker.jpa.entity.Item;
import ca.hccis.gradetracker.repositories.ItemRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ItemServiceTest {

    @Mock
    private ItemRepository repo;

    @InjectMocks
    private ItemService service;

    @Test
    void create_withValidItem_returnsOkAndSaves() {
        Item input = new Item();
        input.setDueDate("2026-11-30");
        input.setMaxScore(100f);
        input.setActScore(85f);
        input.setWeight(0.2f);
        input.setName("Midterm Exam");
        input.setClassName("CIS-2232 Capstone");
        input.setPriority("HIGH");
        input.setType("EXAM");
        input.setPercent(0.85f);

        when(repo.save(any(Item.class))).thenAnswer(invocation -> {
            Item saved = invocation.getArgument(0);
            saved.setId(1);
            return saved;
        });

        ResponseEntity<Object> response = service.create(input);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        Item saved = (Item) response.getBody();
        assertEquals(1, saved.getId());
        assertEquals("Midterm Exam", saved.getName());

        ArgumentCaptor<Item> captor = ArgumentCaptor.forClass(Item.class);
        verify(repo).save(captor.capture());
        assertEquals("CIS-2232 Capstone", captor.getValue().getClassName());
    }

    @Test
    void create_withMalformedDueDate_returnsBadRequestAndDoesNotSave() {
        Item input = new Item();
        input.setDueDate("not-a-date");
        input.setMaxScore(100f);
        input.setActScore(85f);
        input.setWeight(0.2f);
        input.setName("Midterm Exam");
        input.setClassName("CIS-2232 Capstone");
        input.setPriority("HIGH");
        input.setType("EXAM");
        input.setPercent(0.85f);

        ResponseEntity<Object> response = service.create(input);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        @SuppressWarnings("unchecked")
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertTrue(body.containsKey("errors"));
        assertFalse(((List<?>) body.get("errors")).isEmpty());

        verify(repo, never()).save(any());
    }

    @Test
    void create_withGradeBeforeDueDate_returnsBadRequestAndDoesNotSave() {
        Item input = new Item();
        input.setDueDate(LocalDate.now().plusDays(5).toString());
        input.setMaxScore(100f);
        input.setActScore(85f);
        input.setWeight(0.2f);
        input.setName("Final Exam");
        input.setClassName("CIS-2232 Capstone");
        input.setPriority("HIGH");
        input.setType("EXAM");
        input.setPercent(0.85f);

        ResponseEntity<Object> response = service.create(input);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        @SuppressWarnings("unchecked")
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertTrue(body.containsKey("errors"));
        assertFalse(((List<?>) body.get("errors")).isEmpty());

        verify(repo, never()).save(any());
    }
}
