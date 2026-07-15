package id.adiputera.demo.pbac.service;

import id.adiputera.demo.pbac.dto.RoleDTO;
import id.adiputera.demo.pbac.dto.UserDTO;
import id.adiputera.demo.pbac.model.RoleModel;
import id.adiputera.demo.pbac.model.UserModel;
import id.adiputera.demo.pbac.repository.RoleRepository;
import id.adiputera.demo.pbac.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Service class handling User account and role assignment operations.
 *
 * @author Yusuf F. Adiputera
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final RoleService roleService;

    /**
     * Retrieves all users.
     *
     * @return List of all UserDTOs.
     */
    @Transactional(readOnly = true)
    public List<UserDTO> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves a user by their ID.
     *
     * @param id The ID of the user.
     * @return The UserDTO.
     */
    @Transactional(readOnly = true)
    public UserDTO getUserById(Long id) {
        UserModel user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + id));
        return toDTO(user);
    }

    /**
     * Creates a new user.
     *
     * @param dto The user creation payload.
     * @return The created UserDTO.
     */
    @Transactional
    public UserDTO createUser(UserDTO dto) {
        if (userRepository.findByUsername(dto.getUsername()).isPresent()) {
            throw new IllegalArgumentException("Username already exists: " + dto.getUsername());
        }

        Set<RoleModel> roles = resolveRoles(dto.getRoleCodes());
        UserModel user = UserModel.builder()
                .username(dto.getUsername())
                .name(dto.getName())
                .roles(roles)
                .build();
        return toDTO(userRepository.save(user));
    }

    /**
     * Updates an existing user.
     *
     * @param id The ID of the user to update.
     * @param dto The updated user payload.
     * @return The updated UserDTO.
     */
    @Transactional
    public UserDTO updateUser(Long id, UserDTO dto) {
        UserModel user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + id));
        user.setUsername(dto.getUsername());
        user.setName(dto.getName());
        if (dto.getRoleCodes() != null) {
            user.setRoles(resolveRoles(dto.getRoleCodes()));
        }
        return toDTO(userRepository.save(user));
    }

    /**
     * Deletes a user by ID.
     *
     * @param id The ID of the user to delete.
     */
    @Transactional
    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new IllegalArgumentException("User not found with ID: " + id);
        }
        userRepository.deleteById(id);
    }

    /**
     * Converts a UserModel entity to UserDTO.
     *
     * @param model The user entity.
     * @return The converted UserDTO.
     */
    public UserDTO toDTO(UserModel model) {
        List<RoleDTO> roleDTOs = model.getRoles().stream()
                .map(roleService::toDTO)
                .collect(Collectors.toList());

        List<String> roleCodes = model.getRoles().stream()
                .map(RoleModel::getCode)
                .collect(Collectors.toList());

        return UserDTO.builder()
                .id(model.getId())
                .username(model.getUsername())
                .name(model.getName())
                .roles(roleDTOs)
                .roleCodes(roleCodes)
                .build();
    }

    /**
     * Resolves role codes to RoleModel entities.
     *
     * @param codes List of role codes.
     * @return Set of RoleModel entities.
     */
    private Set<RoleModel> resolveRoles(List<String> codes) {
        Set<RoleModel> roles = new HashSet<>();
        if (codes != null) {
            for (String code : codes) {
                roleRepository.findByCode(code).ifPresent(roles::add);
            }
        }
        return roles;
    }
}
