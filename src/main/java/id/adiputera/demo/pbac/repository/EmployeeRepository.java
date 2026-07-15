package id.adiputera.demo.pbac.repository;

import id.adiputera.demo.pbac.model.EmployeeModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * JPA Repository for EmployeeModel entity operations.
 *
 * @author Yusuf F. Adiputera
 */
@Repository
public interface EmployeeRepository extends JpaRepository<EmployeeModel, Long> {

    /**
     * Finds an employee account by username.
     *
     * @param username The username to search.
     * @return Optional containing EmployeeModel if found.
     */
    Optional<EmployeeModel> findByUsername(String username);

    /**
     * Finds an employee account by employee ID.
     *
     * @param employeeId The employee identification string.
     * @return Optional containing EmployeeModel if found.
     */
    Optional<EmployeeModel> findByEmployeeId(String employeeId);
}
