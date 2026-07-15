package id.adiputera.demo.pbac.service;

import jakarta.annotation.PostConstruct;
import jakarta.persistence.EntityManager;
import jakarta.persistence.metamodel.Attribute;
import jakarta.persistence.metamodel.EntityType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Registry scanning JPA EntityManager Metamodel to dynamically validate and resolve entity types by entity name.
 *
 * @author Yusuf F. Adiputera
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EntityMetadataRegistry {

    private final EntityManager entityManager;
    private final Map<String, Class<?>> entityNameMap = new ConcurrentHashMap<>();
    private final Map<String, Set<String>> auditableFieldsMap = new ConcurrentHashMap<>();

    /**
     * Scans the JPA metamodel at startup and maps entity names to Java classes and auditable fields.
     */
    @PostConstruct
    public void init() {
        for (EntityType<?> entityType : entityManager.getMetamodel().getEntities()) {
            Class<?> javaType = entityType.getJavaType();
            if (javaType != null) {
                String entityName = javaType.getSimpleName();
                entityNameMap.put(entityName, javaType);
                entityNameMap.put(entityName.toLowerCase(), javaType);

                Set<String> fields = new HashSet<>();
                for (Attribute<?, ?> attr : entityType.getAttributes()) {
                    String name = attr.getName();
                    if (!"id".equals(name) && !"password".equals(name) && !"parent".equals(name)
                            && !"children".equals(name) && !"entries".equals(name) && !"auditLog".equals(name)) {
                        fields.add(name);
                    }
                }
                auditableFieldsMap.put(entityName, Collections.unmodifiableSet(fields));
            }
        }
        log.info("EntityMetadataRegistry initialized with entity names: {}", entityNameMap.keySet());
    }

    /**
     * Validates and resolves an entity class by its exact or case-insensitive entity name.
     *
     * @param type The requested entity type string.
     * @return The resolved Java Class for the JPA entity.
     */
    public Class<?> validateAndResolveEntityClass(String type) {
        if (type == null || type.isBlank()) {
            throw new IllegalArgumentException("Entity type parameter must not be empty");
        }
        Class<?> clazz = entityNameMap.get(type);
        if (clazz == null) {
            clazz = entityNameMap.get(type.toLowerCase());
        }
        if (clazz == null) {
            throw new IllegalArgumentException("Entity type not registered in JPA metamodel: " + type);
        }
        return clazz;
    }

    /**
     * Resolves canonical entity simple name from input type string.
     *
     * @param type The requested entity type string.
     * @return The exact simple name of the JPA entity class.
     */
    public String resolveCanonicalEntityName(String type) {
        Class<?> clazz = validateAndResolveEntityClass(type);
        return clazz.getSimpleName();
    }

    /**
     * Retrieves all registered canonical entity names.
     *
     * @return Unmodifiable set of registered entity names.
     */
    public Set<String> getRegisteredEntityNames() {
        return Collections.unmodifiableSet(entityNameMap.keySet());
    }

    /**
     * Resolves the logical entity name from the canonical simple name by stripping the Model suffix.
     *
     * @param canonical The canonical entity class name.
     * @return The logical entity name.
     */
    public String getLogicalEntityName(String canonical) {
        if (canonical == null) {
            return "Unknown";
        }
        if (canonical.endsWith("Model")) {
            return canonical.substring(0, canonical.length() - 5);
        }
        return canonical;
    }

    /**
     * Retrieves the set of auditable field names for a given canonical entity class name.
     *
     * @param canonical The canonical entity class name.
     * @return Set of auditable field names.
     */
    public Set<String> getAuditableFields(String canonical) {
        Set<String> fields = auditableFieldsMap.get(canonical);
        if (fields == null) {
            return Collections.emptySet();
        }
        return fields;
    }
}
