package ca.hccis.squash.repositories;

import ca.hccis.squash.jpa.entity.Item;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository providing CRUD operations for gradable items.
 *
 * @author TrenholmeC
 * @since 20261119
 */
@Repository
public interface ItemRepository extends CrudRepository<Item, Integer> {
}
