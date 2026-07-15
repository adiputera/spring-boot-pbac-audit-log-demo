package id.adiputera.demo.pbac.security;

import id.adiputera.demo.pbac.model.PermissionModel;
import id.adiputera.demo.pbac.model.UserModel;
import id.adiputera.demo.pbac.repository.UserRepository;
import id.adiputera.demo.pbac.service.EntityMetadataRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.stream.Collectors;

/**
 * AOP aspect checking static and dynamic PBAC permissions before method execution.
 *
 * @author Yusuf F. Adiputera
 */
@Aspect
@Component
@RequiredArgsConstructor
@Slf4j
public class PbacAspect {

    private final UserRepository userRepository;
    private final EntityMetadataRegistry entityMetadataRegistry;

    /**
     * Intercepts methods annotated with RequirePermission and evaluates access.
     *
     * @param joinPoint The execution join point.
     * @param requirePermission The RequirePermission annotation instance.
     */
    @Before("@annotation(requirePermission)")
    public void checkPermission(JoinPoint joinPoint, RequirePermission requirePermission) {
        String username = UserContextHolder.getCurrentUser();
        if (username == null || username.trim().isEmpty()) {
            throw new PbacException("No authenticated user context found for PBAC authorization");
        }

        UserModel user = userRepository.findByUsername(username)
                .orElseThrow(() -> new PbacException("User '" + username + "' not found in system"));

        Set<String> userPermissions = user.getRoles().stream()
                .flatMap(role -> role.getPermissions().stream())
                .map(PermissionModel::getCode)
                .collect(Collectors.toSet());

        for (String permConfig : requirePermission.value()) {
            String requiredPerm = resolveRequiredPermission(permConfig, joinPoint);
            if (!userPermissions.contains(requiredPerm)) {
                log.warn("PBAC Access Denied: User '{}' lacks permission '{}' required for method '{}'",
                        username, requiredPerm, joinPoint.getSignature().getName());
                throw new PbacException("Access Denied: Missing required permission '" + requiredPerm + "'");
            }
        }

        log.debug("PBAC Access Granted for user '{}' on method '{}'", username, joinPoint.getSignature().getName());
    }

    /**
     * Resolves dynamic permission strings combining action prefix with entity name.
     *
     * @param permConfig The permission string specified in RequirePermission.
     * @param joinPoint The execution join point.
     * @return Fully resolved permission code string.
     */
    private String resolveRequiredPermission(String permConfig, JoinPoint joinPoint) {
        if (permConfig.endsWith("_") && joinPoint.getArgs() != null && joinPoint.getArgs().length > 0) {
            Object firstArg = joinPoint.getArgs()[0];
            if (firstArg instanceof String typeString) {
                String canonicalEntityName = entityMetadataRegistry.resolveCanonicalEntityName(typeString);
                return permConfig + canonicalEntityName;
            }
        }
        return permConfig;
    }
}
