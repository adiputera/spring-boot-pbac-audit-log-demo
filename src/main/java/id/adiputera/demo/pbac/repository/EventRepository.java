package id.adiputera.demo.pbac.repository;

import id.adiputera.demo.pbac.model.EventModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * JPA repository for EventModel entities.
 *
 * @author Yusuf F. Adiputera
 */
@Repository
public interface EventRepository extends JpaRepository<EventModel, Long> {
}
