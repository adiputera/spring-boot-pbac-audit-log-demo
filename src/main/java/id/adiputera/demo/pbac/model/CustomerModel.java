package id.adiputera.demo.pbac.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

/**
 * Customer entity model extending UserModel with customer contact details.
 * Customer model role is always ROLE_CUSTOMER.
 *
 * @author Yusuf F. Adiputera
 */
@Entity
@Table(name = "customers")
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerModel extends UserModel {

    @Column(nullable = false)
    private String email;

    @Column
    private String phone;
}
