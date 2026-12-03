package ca.hccis.gradetracker.repositories;

import ca.hccis.gradetracker.jpa.entity.Item;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA repository providing CRUD operations for gradable items.
 *
 * @author TrenholmeC
 * @since 20261119
 */
@Repository
public interface ItemRepository extends CrudRepository<Item, Integer> {
    List<Item> findByClassNameContaining(String className);
}
