package id.adiputera.demo.pbac.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

/**
 * DTO representing Employee account data.
 *
 * @author Yusuf F. Adiputera
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeDTO {

    private Long id;
    private String username;
    private String name;
    private String employeeId;
    private Set<String> roleCodes;

    /**
     * Gets the employee database identifier.
     *
     * @return The ID value.
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the employee database identifier.
     *
     * @param id The ID value.
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Gets the employee username.
     *
     * @return The username.
     */
    public String getUsername() {
        return username;
    }

    /**
     * Sets the employee username.
     *
     * @param username The username.
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * Gets the employee display name.
     *
     * @return The name.
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the employee display name.
     *
     * @param name The name.
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Gets the employee identification code.
     *
     * @return The employeeId value.
     */
    public String getEmployeeId() {
        return employeeId;
    }

    /**
     * Sets the employee identification code.
     *
     * @param employeeId The employeeId value.
     */
    public void setEmployeeId(String employeeId) {
        this.employeeId = employeeId;
    }

    /**
     * Gets the assigned role codes.
     *
     * @return Set of role code strings.
     */
    public Set<String> getRoleCodes() {
        return roleCodes;
    }

    /**
     * Sets the assigned role codes.
     *
     * @param roleCodes Set of role code strings.
     */
    public void setRoleCodes(Set<String> roleCodes) {
        this.roleCodes = roleCodes;
    }
}
