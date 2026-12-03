package ca.hccis.gradetracker.rest;

import ca.hccis.gradetracker.bo.ItemValidationBO;
import ca.hccis.gradetracker.jpa.entity.Item;
import ca.hccis.gradetracker.repositories.ItemRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * REST API for gradable items (assignments, quizzes, exams, etc.).
 *
 * @author TrenholmeC
 * @since 20261203
 */
@RestController
@RequestMapping("/api/ItemService/v1/items")
public class ItemService {

    private final ItemRepository repo;

    @Autowired
    public ItemService(ItemRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public ResponseEntity<List<Item>> getAll() {

        Iterable<Item> itemsIterable = repo.findAll();
        List<Item> items = new ArrayList<>();
        itemsIterable.forEach(items::add);

        if (items.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(items);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Item> getById(@PathVariable Integer id) {

        return repo.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.noContent().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {

        return repo.findById(id)
                .map(entity -> {
                    repo.delete(entity);
                    return ResponseEntity.ok().<Void>build();
                })
                .orElse(ResponseEntity.noContent().build());
    }

    @PostMapping
    public ResponseEntity<Object> create(@Valid @RequestBody Item obj) {

        List<String> errors = ItemValidationBO.validateAll(obj);
        if (!errors.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("errors", errors));
        }

        Item saved = repo.save(obj);

        return ResponseEntity.ok(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Object> update(@PathVariable Integer id, @Valid @RequestBody Item obj) {

        obj.setId(id);

        List<String> errors = ItemValidationBO.validateAll(obj);
        if (!errors.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("errors", errors));
        }

        return ResponseEntity.ok(repo.save(obj));
    }
}
