package ca.hccis.gradetracker.graphql;

import ca.hccis.gradetracker.bo.ItemValidationBO;
import ca.hccis.gradetracker.exception.ItemValidationException;
import ca.hccis.gradetracker.jpa.entity.Item;
import ca.hccis.gradetracker.repositories.ItemRepository;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * GraphQL API for gradable items.
 *
 * @author TrenholmeC
 * @since 20261203
 */
@Controller
public class ItemGraphQLController {

    private final ItemRepository repo;

    public ItemGraphQLController(ItemRepository repo) {
        this.repo = repo;
    }

    @QueryMapping
    public List<Item> items() {
        List<Item> all = new ArrayList<>();
        repo.findAll().forEach(all::add);
        return all;
    }

    @QueryMapping
    public Item itemById(@Argument Integer id) {
        Optional<Item> opt = repo.findById(id);
        return opt.orElse(null);
    }

    @QueryMapping
    public List<Item> findByClassName(@Argument String className) {
        return repo.findByClassNameContaining(className);
    }

    @MutationMapping
    public Item createItem(@Argument ItemInput input) {
        Item entity = input.toEntity();
        validate(entity);
        return repo.save(entity);
    }

    @MutationMapping
    public Item updateItem(@Argument Integer id, @Argument ItemInput input) {
        Item entity = input.toEntity();
        entity.setId(id);
        validate(entity);
        return repo.save(entity);
    }

    private void validate(Item entity) {
        List<String> errors = ItemValidationBO.validateAll(entity);
        if (!errors.isEmpty()) {
            throw new ItemValidationException(errors);
        }
    }

    @MutationMapping
    public Boolean deleteItem(@Argument Integer id) {
        if (!repo.existsById(id)) {
            return false;
        }
        repo.deleteById(id);
        return true;
    }
}
