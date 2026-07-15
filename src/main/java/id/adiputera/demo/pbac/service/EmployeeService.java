package id.adiputera.demo.pbac.service;

import id.adiputera.demo.pbac.dto.EmployeeDTO;
import id.adiputera.demo.pbac.model.EmployeeModel;
import id.adiputera.demo.pbac.model.RoleModel;
import id.adiputera.demo.pbac.repository.EmployeeRepository;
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
 * Service managing CRUD operations for Employee accounts with explicit role assignment.
 *
 * @author Yusuf F. Adiputera
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final RoleRepository roleRepository;

    /**
     * Retrieves all employees.
     *
     * @return List of EmployeeDTO objects.
     */
    @Transactional(readOnly = true)
    public List<EmployeeDTO> getAllEmployees() {
        return employeeRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves an employee by ID.
     *
     * @param id The employee ID.
     * @return The matching EmployeeDTO.
     */
    @Transactional(readOnly = true)
    public EmployeeDTO getEmployeeById(Long id) {
        EmployeeModel employee = employeeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Employee not found with ID: " + id));
        return toDTO(employee);
    }

    /**
     * Creates a new employee with explicitly assigned roles.
     *
     * @param dto The employee creation request payload.
     * @return The created EmployeeDTO.
     */
    @Transactional
    public EmployeeDTO createEmployee(EmployeeDTO dto) {
        Set<RoleModel> roles = resolveRoles(dto.getRoleCodes());

        EmployeeModel employee = EmployeeModel.builder()
                .username(dto.getUsername())
                .name(dto.getName())
                .employeeId(dto.getEmployeeId())
                .roles(roles)
                .build();

        EmployeeModel saved = employeeRepository.save(employee);
        log.info("Created Employee: {} (ID: {})", saved.getUsername(), saved.getId());
        return toDTO(saved);
    }

    /**
     * Updates an existing employee account.
     *
     * @param id The employee database ID.
     * @param dto The employee update request payload.
     * @return The updated EmployeeDTO.
     */
    @Transactional
    public EmployeeDTO updateEmployee(Long id, EmployeeDTO dto) {
        EmployeeModel employee = employeeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Employee not found with ID: " + id));

        employee.setUsername(dto.getUsername());
        employee.setName(dto.getName());
        employee.setEmployeeId(dto.getEmployeeId());

        if (dto.getRoleCodes() != null) {
            employee.setRoles(resolveRoles(dto.getRoleCodes()));
        }

        EmployeeModel updated = employeeRepository.save(employee);
        log.info("Updated Employee: {} (ID: {})", updated.getUsername(), updated.getId());
        return toDTO(updated);
    }

    /**
     * Deletes an employee account by ID.
     *
     * @param id The employee database ID.
     */
    @Transactional
    public void deleteEmployee(Long id) {
        if (!employeeRepository.existsById(id)) {
            throw new IllegalArgumentException("Employee not found with ID: " + id);
        }
        employeeRepository.deleteById(id);
        log.info("Deleted Employee ID: {}", id);
    }

    /**
     * Resolves role codes to RoleModel database entities.
     *
     * @param roleCodes Set of role code strings.
     * @return Set of RoleModel entities.
     */
    private Set<RoleModel> resolveRoles(Set<String> roleCodes) {
        if (roleCodes == null || roleCodes.isEmpty()) {
            return new HashSet<>();
        }
        return roleCodes.stream()
                .map(code -> roleRepository.findByCode(code)
                        .orElseThrow(() -> new IllegalArgumentException("Role code not found: " + code)))
                .collect(Collectors.toSet());
    }

    /**
     * Converts an EmployeeModel to EmployeeDTO.
     *
     * @param model The entity model.
     * @return The converted DTO.
     */
    private EmployeeDTO toDTO(EmployeeModel model) {
        Set<String> roleCodes = model.getRoles().stream()
                .map(RoleModel::getCode)
                .collect(Collectors.toSet());

        return EmployeeDTO.builder()
                .id(model.getId())
                .username(model.getUsername())
                .name(model.getName())
                .employeeId(model.getEmployeeId())
                .roleCodes(roleCodes)
                .build();
    }
}
