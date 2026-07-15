package id.adiputera.demo.pbac.controller;

import id.adiputera.demo.pbac.dto.ApiResponse;
import id.adiputera.demo.pbac.security.RequirePermission;
import id.adiputera.demo.pbac.service.GenericEntityService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * Single CRUD Controller class providing dynamic administrative APIs across all registered JPA entity types.
 *
 * @author Yusuf F. Adiputera
 */
@RestController
@RequestMapping("/api/items")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class ItemCrudController {

    private final GenericEntityService genericEntityService;

    /**
     * Retrieves all items of a given entity type name.
     *
     * @param type The JPA entity name.
     * @return ApiResponse containing list of items.
     */
    @GetMapping("/{type}")
    @RequirePermission("read_list_")
    public ResponseEntity<ApiResponse<List<?>>> listItems(@PathVariable("type") String type) {
        log.info("GET /api/items/{}", type);
        List<?> items = genericEntityService.getAll(type);
        return ResponseEntity.ok(ApiResponse.success(items));
    }

    /**
     * Retrieves a single item of a given entity type name by database ID.
     *
     * @param type The JPA entity name.
     * @param id The entity primary identifier.
     * @return ApiResponse containing the detailed item.
     */
    @GetMapping("/{type}/{id}")
    @RequirePermission("read_detailed_")
    public ResponseEntity<ApiResponse<Object>> getItemById(
            @PathVariable("type") String type,
            @PathVariable("id") Long id) {
        log.info("GET /api/items/{}/{}", type, id);
        Object item = genericEntityService.getById(type, id);
        return ResponseEntity.ok(ApiResponse.success(item));
    }

    /**
     * Creates a new item of a given entity type name from a JSON payload.
     *
     * @param type The JPA entity name.
     * @param payload The raw field data map.
     * @return ApiResponse containing the created item.
     */
    @PostMapping("/{type}")
    @RequirePermission("create_")
    public ResponseEntity<ApiResponse<Object>> createItem(
            @PathVariable("type") String type,
            @RequestBody Map<String, Object> payload) {
        log.info("POST /api/items/{} with payload: {}", type, payload);
        Object created = genericEntityService.create(type, payload);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Item created successfully", created));
    }

    /**
     * Updates an existing item of a given entity type name by database ID.
     *
     * @param type The JPA entity name.
     * @param id The entity primary identifier.
     * @param payload The raw field update map.
     * @return ApiResponse containing the updated item.
     */
    @PutMapping("/{type}/{id}")
    @RequirePermission("update_")
    public ResponseEntity<ApiResponse<Object>> updateItem(
            @PathVariable("type") String type,
            @PathVariable("id") Long id,
            @RequestBody Map<String, Object> payload) {
        log.info("PUT /api/items/{}/{} with payload: {}", type, id, payload);
        Object updated = genericEntityService.update(type, id, payload);
        return ResponseEntity.ok(ApiResponse.success("Item updated successfully", updated));
    }

    /**
     * Deletes an item of a given entity type name by database ID.
     *
     * @param type The JPA entity name.
     * @param id The entity primary identifier.
     * @return ApiResponse confirming deletion.
     */
    @DeleteMapping("/{type}/{id}")
    @RequirePermission("delete_")
    public ResponseEntity<ApiResponse<Void>> deleteItem(
            @PathVariable("type") String type,
            @PathVariable("id") Long id) {
        log.info("DELETE /api/items/{}/{}", type, id);
        genericEntityService.delete(type, id);
        return ResponseEntity.ok(ApiResponse.success("Item deleted successfully", null));
    }
}
