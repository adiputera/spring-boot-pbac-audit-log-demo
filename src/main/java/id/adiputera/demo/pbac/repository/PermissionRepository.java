package id.adiputera.demo.pbac.repository;

import id.adiputera.demo.pbac.model.PermissionModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * JPA repository for PermissionModel entities.
 *
 * @author Yusuf F. Adiputera
 */
@Repository
public interface PermissionRepository extends JpaRepository<PermissionModel, Long> {

    /**
     * Finds a permission by its unique code.
     *
     * @param code The permission code.
     * @return An Optional containing the permission if found.
     */
    Optional<PermissionModel> findByCode(String code);
}
