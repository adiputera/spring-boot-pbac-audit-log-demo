package id.adiputera.demo.pbac.controller;

import id.adiputera.demo.pbac.dto.ApiResponse;
import id.adiputera.demo.pbac.model.PermissionModel;
import id.adiputera.demo.pbac.model.UserModel;
import id.adiputera.demo.pbac.repository.UserRepository;
import id.adiputera.demo.pbac.security.UserContextHolder;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Set;
import java.util.stream.Collectors;

/**
 * Controller providing endpoints to inspect active PBAC user context and permissions.
 *
 * @author Yusuf F. Adiputera
 */
@RestController
@RequestMapping("/api/pbac")
@RequiredArgsConstructor
@Slf4j
public class PbacCheckController {

    private final UserRepository userRepository;

    /**
     * DTO containing current PBAC session info.
     *
     * @author Yusuf F. Adiputera
     */
    @Data
    @Builder
    public static class PbacSessionInfo {
        private String username;
        private Set<String> roles;
        private Set<String> permissions;
    }

    /**
     * Retrieves the current authenticated user's PBAC session info.
     *
     * @return ApiResponse containing current user permissions.
     */
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<PbacSessionInfo>> getCurrentUserContext() {
        String username = UserContextHolder.getCurrentUser();
        UserModel user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Active user not found: " + username));

        Set<String> roles = user.getRoles().stream()
                .map(role -> role.getCode())
                .collect(Collectors.toSet());

        Set<String> permissions = user.getRoles().stream()
                .flatMap(role -> role.getPermissions().stream())
                .map(PermissionModel::getCode)
                .collect(Collectors.toSet());

        PbacSessionInfo info = PbacSessionInfo.builder()
                .username(username)
                .roles(roles)
                .permissions(permissions)
                .build();

        return ResponseEntity.ok(ApiResponse.success(info));
    }

    /**
     * Checks if the current authenticated user has a specific permission code.
     *
     * @param permission The permission code to verify.
     * @return ApiResponse containing boolean result.
     */
    @GetMapping("/check")
    public ResponseEntity<ApiResponse<Boolean>> checkPermission(@RequestParam("permission") String permission) {
        String username = UserContextHolder.getCurrentUser();
        UserModel user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Active user not found: " + username));

        boolean hasPerm = user.getRoles().stream()
                .flatMap(role -> role.getPermissions().stream())
                .anyMatch(p -> p.getCode().equals(permission));

        return ResponseEntity.ok(ApiResponse.success("Permission check for " + permission, hasPerm));
    }
}
