package id.adiputera.demo.pbac.service;

import id.adiputera.demo.pbac.dto.PermissionDTO;
import id.adiputera.demo.pbac.model.PermissionModel;
import id.adiputera.demo.pbac.repository.PermissionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service class handling Permission management operations.
 *
 * @author Yusuf F. Adiputera
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PermissionService {

    private final PermissionRepository permissionRepository;

    /**
     * Retrieves all registered permissions.
     *
     * @return List of all permission DTOs.
     */
    @Transactional(readOnly = true)
    public List<PermissionDTO> getAllPermissions() {
        return permissionRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves a permission by its ID.
     *
     * @param id The ID of the permission.
     * @return The matching PermissionDTO.
     */
    @Transactional(readOnly = true)
    public PermissionDTO getPermissionById(Long id) {
        PermissionModel model = permissionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Permission not found with ID: " + id));
        return toDTO(model);
    }

    /**
     * Creates a new permission.
     *
     * @param dto The permission DTO data.
     * @return The created PermissionDTO.
     */
    @Transactional
    public PermissionDTO createPermission(PermissionDTO dto) {
        if (permissionRepository.findByCode(dto.getCode()).isPresent()) {
            throw new IllegalArgumentException("Permission code already exists: " + dto.getCode());
        }
        PermissionModel model = PermissionModel.builder()
                .code(dto.getCode())
                .description(dto.getDescription())
                .build();
        return toDTO(permissionRepository.save(model));
    }

    /**
     * Updates an existing permission.
     *
     * @param id The ID of the permission to update.
     * @param dto The updated permission DTO data.
     * @return The updated PermissionDTO.
     */
    @Transactional
    public PermissionDTO updatePermission(Long id, PermissionDTO dto) {
        PermissionModel model = permissionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Permission not found with ID: " + id));
        model.setCode(dto.getCode());
        model.setDescription(dto.getDescription());
        return toDTO(permissionRepository.save(model));
    }

    /**
     * Deletes a permission by its ID.
     *
     * @param id The ID of the permission to delete.
     */
    @Transactional
    public void deletePermission(Long id) {
        if (!permissionRepository.existsById(id)) {
            throw new IllegalArgumentException("Permission not found with ID: " + id);
        }
        permissionRepository.deleteById(id);
    }

    /**
     * Converts a PermissionModel entity to a PermissionDTO.
     *
     * @param model The entity.
     * @return The converted DTO.
     */
    public PermissionDTO toDTO(PermissionModel model) {
        return PermissionDTO.builder()
                .id(model.getId())
                .code(model.getCode())
                .description(model.getDescription())
                .build();
    }
}
