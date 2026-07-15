package id.adiputera.demo.pbac.repository;

import id.adiputera.demo.pbac.model.RoleModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * JPA repository for RoleModel entities.
 *
 * @author Yusuf F. Adiputera
 */
@Repository
public interface RoleRepository extends JpaRepository<RoleModel, Long> {

    /**
     * Finds a role by its unique code.
     *
     * @param code The role code.
     * @return An Optional containing the role if found.
     */
    Optional<RoleModel> findByCode(String code);
}
