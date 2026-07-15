package id.adiputera.demo.pbac.repository;

import id.adiputera.demo.pbac.model.UserModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * JPA repository for UserModel entities.
 *
 * @author Yusuf F. Adiputera
 */
@Repository
public interface UserRepository extends JpaRepository<UserModel, Long> {

    /**
     * Finds a user by their username.
     *
     * @param username The username.
     * @return An Optional containing the user if found.
     */
    Optional<UserModel> findByUsername(String username);
}
