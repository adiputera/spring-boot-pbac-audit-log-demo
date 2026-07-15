package id.adiputera.demo.pbac.repository;

import id.adiputera.demo.pbac.model.CustomerModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * JPA repository for CustomerModel entities.
 *
 * @author Yusuf F. Adiputera
 */
@Repository
public interface CustomerRepository extends JpaRepository<CustomerModel, Long> {

    /**
     * Finds a customer by email address.
     *
     * @param email The customer email.
     * @return An Optional containing the customer if found.
     */
    Optional<CustomerModel> findByEmail(String email);

    /**
     * Finds a customer by username.
     *
     * @param username The customer username.
     * @return An Optional containing the customer if found.
     */
    Optional<CustomerModel> findByUsername(String username);
}
