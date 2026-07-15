package id.adiputera.demo.pbac.service;

import id.adiputera.demo.pbac.dto.PermissionDTO;
import id.adiputera.demo.pbac.dto.RoleDTO;
import id.adiputera.demo.pbac.model.PermissionModel;
import id.adiputera.demo.pbac.model.RoleModel;
import id.adiputera.demo.pbac.repository.PermissionRepository;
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
 * Service class handling Role and assigned permissions management.
 *
 * @author Yusuf F. Adiputera
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class RoleService {

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final PermissionService permissionService;

    /**
     * Retrieves all roles.
     *
     * @return List of all RoleDTOs.
     */
    @Transactional(readOnly = true)
    public List<RoleDTO> getAllRoles() {
        return roleRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves a role by its ID.
     *
     * @param id The ID of the role.
     * @return The RoleDTO.
     */
    @Transactional(readOnly = true)
    public RoleDTO getRoleById(Long id) {
        RoleModel role = roleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Role not found with ID: " + id));
        return toDTO(role);
    }

    /**
     * Creates a new role along with permissions.
     *
     * @param dto The role data to create.
     * @return The created RoleDTO.
     */
    @Transactional
    public RoleDTO createRole(RoleDTO dto) {
        if (roleRepository.findByCode(dto.getCode()).isPresent()) {
            throw new IllegalArgumentException("Role code already exists: " + dto.getCode());
        }
        Set<PermissionModel> permissions = resolvePermissions(dto.getPermissionCodes());

        RoleModel role = RoleModel.builder()
                .code(dto.getCode())
                .name(dto.getName())
                .permissions(permissions)
                .build();
        return toDTO(roleRepository.save(role));
    }

    /**
     * Updates an existing role and its permissions.
     *
     * @param id The ID of the role to update.
     * @param dto The role update data.
     * @return The updated RoleDTO.
     */
    @Transactional
    public RoleDTO updateRole(Long id, RoleDTO dto) {
        RoleModel role = roleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Role not found with ID: " + id));
        role.setCode(dto.getCode());
        role.setName(dto.getName());
        if (dto.getPermissionCodes() != null) {
            role.setPermissions(resolvePermissions(dto.getPermissionCodes()));
        }
        return toDTO(roleRepository.save(role));
    }

    /**
     * Deletes a role by its ID.
     *
     * @param id The ID of the role to delete.
     */
    @Transactional
    public void deleteRole(Long id) {
        if (!roleRepository.existsById(id)) {
            throw new IllegalArgumentException("Role not found with ID: " + id);
        }
        roleRepository.deleteById(id);
    }

    /**
     * Converts a RoleModel entity to RoleDTO.
     *
     * @param model The role entity.
     * @return The converted RoleDTO.
     */
    public RoleDTO toDTO(RoleModel model) {
        List<PermissionDTO> permissionDTOs = model.getPermissions().stream()
                .map(permissionService::toDTO)
                .collect(Collectors.toList());

        List<String> permissionCodes = model.getPermissions().stream()
                .map(PermissionModel::getCode)
                .collect(Collectors.toList());

        return RoleDTO.builder()
                .id(model.getId())
                .code(model.getCode())
                .name(model.getName())
                .permissions(permissionDTOs)
                .permissionCodes(permissionCodes)
                .build();
    }

    /**
     * Resolves a collection of permission codes into entities.
     *
     * @param codes List of permission codes.
     * @return Set of resolved PermissionModel entities.
     */
    private Set<PermissionModel> resolvePermissions(List<String> codes) {
        Set<PermissionModel> permissions = new HashSet<>();
        if (codes != null) {
            for (String code : codes) {
                permissionRepository.findByCode(code).ifPresent(permissions::add);
            }
        }
        return permissions;
    }
}
