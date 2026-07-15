package id.adiputera.demo.pbac.service;

import id.adiputera.demo.pbac.dto.CustomerDTO;
import id.adiputera.demo.pbac.dto.RoleDTO;
import id.adiputera.demo.pbac.model.CustomerModel;
import id.adiputera.demo.pbac.model.RoleModel;
import id.adiputera.demo.pbac.repository.CustomerRepository;
import id.adiputera.demo.pbac.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Service class handling Customer management operations.
 * Customer role is always enforced as ROLE_CUSTOMER.
 *
 * @author Yusuf F. Adiputera
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class CustomerService {

    private static final String ROLE_CUSTOMER_CODE = "ROLE_CUSTOMER";

    private final CustomerRepository customerRepository;
    private final RoleRepository roleRepository;
    private final RoleService roleService;

    /**
     * Retrieves all customer accounts.
     *
     * @return List of CustomerDTOs.
     */
    @Transactional(readOnly = true)
    public List<CustomerDTO> getAllCustomers() {
        return customerRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves a customer by ID.
     *
     * @param id The ID of the customer.
     * @return The CustomerDTO.
     */
    @Transactional(readOnly = true)
    public CustomerDTO getCustomerById(Long id) {
        CustomerModel customer = customerRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Customer not found with ID: " + id));
        return toDTO(customer);
    }

    /**
     * Creates a new customer account, enforcing ROLE_CUSTOMER role assignment.
     *
     * @param dto The customer payload.
     * @return The created CustomerDTO.
     */
    @Transactional
    public CustomerDTO createCustomer(CustomerDTO dto) {
        if (customerRepository.findByUsername(dto.getUsername()).isPresent()) {
            throw new IllegalArgumentException("Username already exists: " + dto.getUsername());
        }

        CustomerModel customer = CustomerModel.builder()
                .username(dto.getUsername())
                .name(dto.getName())
                .email(dto.getEmail())
                .phone(dto.getPhone())
                .roles(enforceCustomerRole())
                .build();

        return toDTO(customerRepository.save(customer));
    }

    /**
     * Updates an existing customer account, keeping ROLE_CUSTOMER role.
     *
     * @param id The ID of the customer to update.
     * @param dto The updated customer payload.
     * @return The updated CustomerDTO.
     */
    @Transactional
    public CustomerDTO updateCustomer(Long id, CustomerDTO dto) {
        CustomerModel customer = customerRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Customer not found with ID: " + id));

        customer.setUsername(dto.getUsername());
        customer.setName(dto.getName());
        customer.setEmail(dto.getEmail());
        customer.setPhone(dto.getPhone());
        customer.setRoles(enforceCustomerRole());

        return toDTO(customerRepository.save(customer));
    }

    /**
     * Deletes a customer account by ID.
     *
     * @param id The ID of the customer.
     */
    @Transactional
    public void deleteCustomer(Long id) {
        if (!customerRepository.existsById(id)) {
            throw new IllegalArgumentException("Customer not found with ID: " + id);
        }
        customerRepository.deleteById(id);
    }

    /**
     * Converts a CustomerModel entity to CustomerDTO.
     *
     * @param model The customer entity.
     * @return The converted CustomerDTO.
     */
    public CustomerDTO toDTO(CustomerModel model) {
        List<RoleDTO> roleDTOs = model.getRoles().stream()
                .map(roleService::toDTO)
                .collect(Collectors.toList());

        List<String> roleCodes = model.getRoles().stream()
                .map(RoleModel::getCode)
                .collect(Collectors.toList());

        return CustomerDTO.builder()
                .id(model.getId())
                .username(model.getUsername())
                .name(model.getName())
                .email(model.getEmail())
                .phone(model.getPhone())
                .roles(roleDTOs)
                .roleCodes(roleCodes)
                .build();
    }

    /**
     * Enforces that the customer always has ROLE_CUSTOMER assigned.
     *
     * @return Set containing ROLE_CUSTOMER role entity.
     */
    private Set<RoleModel> enforceCustomerRole() {
        Set<RoleModel> roles = new HashSet<>();
        roleRepository.findByCode(ROLE_CUSTOMER_CODE)
                .ifPresentOrElse(
                        roles::add,
                        () -> log.warn("ROLE_CUSTOMER role not found in repository")
                );
        return roles;
    }
}
