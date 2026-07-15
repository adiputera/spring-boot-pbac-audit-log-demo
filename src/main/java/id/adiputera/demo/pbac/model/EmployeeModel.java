package id.adiputera.demo.pbac.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

/**
 * Employee account entity extending UserModel with an employee identification number.
 *
 * @author Yusuf F. Adiputera
 */
@Entity
@Table(name = "employees")
@PrimaryKeyJoinColumn(name = "id")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class EmployeeModel extends UserModel {

    @Column(name = "employee_id", nullable = false, unique = true)
    private String employeeId;

    /**
     * Gets the employee identification number.
     *
     * @return The employeeId string.
     */
    public String getEmployeeId() {
        return employeeId;
    }

    /**
     * Sets the employee identification number.
     *
     * @param employeeId The employeeId string to set.
     */
    public void setEmployeeId(String employeeId) {
        this.employeeId = employeeId;
    }
}
