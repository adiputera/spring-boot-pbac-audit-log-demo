package id.adiputera.demo.pbac.config;

import id.adiputera.demo.pbac.model.ArticleModel;
import id.adiputera.demo.pbac.model.CustomerModel;
import id.adiputera.demo.pbac.model.EmployeeModel;
import id.adiputera.demo.pbac.model.EventModel;
import id.adiputera.demo.pbac.model.PermissionModel;
import id.adiputera.demo.pbac.model.ProductModel;
import id.adiputera.demo.pbac.model.RoleModel;
import id.adiputera.demo.pbac.model.UserModel;
import id.adiputera.demo.pbac.repository.ArticleRepository;
import id.adiputera.demo.pbac.repository.CustomerRepository;
import id.adiputera.demo.pbac.repository.EmployeeRepository;
import id.adiputera.demo.pbac.repository.EventRepository;
import id.adiputera.demo.pbac.model.PasswordType;
import id.adiputera.demo.pbac.repository.PermissionRepository;
import id.adiputera.demo.pbac.repository.ProductRepository;
import id.adiputera.demo.pbac.repository.RoleRepository;
import id.adiputera.demo.pbac.repository.UserRepository;
import id.adiputera.demo.pbac.security.PasswordHelper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Component responsible for seeding initial dynamic PBAC permissions, roles, users, and demo catalog data.
 *
 * @author Yusuf F. Adiputera
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final PermissionRepository permissionRepository;
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final EmployeeRepository employeeRepository;
    private final PasswordHelper passwordHelper;
    private final ProductRepository productRepository;
    private final ArticleRepository articleRepository;
    private final EventRepository eventRepository;

    private static final List<String> ENTITY_NAMES = List.of(
            "ProductModel",
            "ArticleModel",
            "EventModel",
            "UserModel",
            "CustomerModel",
            "EmployeeModel",
            "RoleModel",
            "PermissionModel",
            "AuditLogModel"
    );

    /**
     * Executes seeding logic on application startup.
     *
     * @param args Command line arguments.
     */
    @Override
    public void run(String... args) {
        if (permissionRepository.count() > 0) {
            log.info("Data already seeded, skipping initialization.");
            return;
        }

        log.info("Seeding dynamic PBAC permissions across all JPA entities...");
        Set<PermissionModel> allPermissions = new HashSet<>();
        Set<PermissionModel> customerPermissions = new HashSet<>();
        Set<PermissionModel> employeePermissions = new HashSet<>();
        Set<PermissionModel> productManagerPermissions = new HashSet<>();
        Set<PermissionModel> productViewerPermissions = new HashSet<>();

        for (String entityName : ENTITY_NAMES) {
            PermissionModel readList = savePermission("read_list_" + entityName, "Allowed to view list of " + entityName);
            PermissionModel readDetail = savePermission("read_detailed_" + entityName, "Allowed to view detail of " + entityName);
            PermissionModel create = savePermission("create_" + entityName, "Allowed to create " + entityName);
            PermissionModel update = savePermission("update_" + entityName, "Allowed to update " + entityName);
            PermissionModel delete = savePermission("delete_" + entityName, "Allowed to delete " + entityName);

            allPermissions.add(readList);
            allPermissions.add(readDetail);
            allPermissions.add(create);
            allPermissions.add(update);
            allPermissions.add(delete);

            if (entityName.equals("ProductModel")) {
                productManagerPermissions.add(readList);
                productManagerPermissions.add(readDetail);
                productManagerPermissions.add(create);
                productManagerPermissions.add(update);
                productManagerPermissions.add(delete);

                productViewerPermissions.add(readList);
                productViewerPermissions.add(readDetail);
            }

            if (entityName.equals("ProductModel") || entityName.equals("ArticleModel") || entityName.equals("EventModel")) {
                customerPermissions.add(readList);
                customerPermissions.add(readDetail);

                employeePermissions.add(readList);
                employeePermissions.add(readDetail);
                employeePermissions.add(create);
                employeePermissions.add(update);
            }
        }

        log.info("Seeding roles...");
        RoleModel roleCms = RoleModel.builder()
                .code("ROLE_CMS")
                .name("Role CMS")
                .permissions(allPermissions)
                .build();
        roleRepository.save(roleCms);

        RoleModel roleCustomer = RoleModel.builder()
                .code("ROLE_CUSTOMER")
                .name("Role Customer")
                .permissions(customerPermissions)
                .build();
        roleRepository.save(roleCustomer);

        RoleModel roleEmployee = RoleModel.builder()
                .code("ROLE_EMPLOYEE")
                .name("Role Employee")
                .permissions(employeePermissions)
                .build();
        roleRepository.save(roleEmployee);

        RoleModel roleProductManager = RoleModel.builder()
                .code("ROLE_PRODUCT_MANAGER")
                .name("Product Manager")
                .permissions(productManagerPermissions)
                .build();
        roleRepository.save(roleProductManager);

        RoleModel roleProductViewer = RoleModel.builder()
                .code("ROLE_PRODUCT_VIEWER")
                .name("Product Viewer")
                .permissions(productViewerPermissions)
                .build();
        roleRepository.save(roleProductViewer);

        log.info("Seeding users...");
        UserModel cmsUser = UserModel.builder()
                .username("cms_user")
                .name("CMS Administrator")
                .passwordType(PasswordType.PBKDF2)
                .password(passwordHelper.encode("password123", PasswordType.PBKDF2))
                .roles(Set.of(roleCms))
                .build();
        userRepository.save(cmsUser);

        CustomerModel customerUser = CustomerModel.builder()
                .username("customer_john")
                .name("John Doe")
                .email("john.doe@example.com")
                .phone("08123456789")
                .passwordType(PasswordType.PLAIN)
                .password("password123")
                .roles(Set.of(roleCustomer))
                .build();
        customerRepository.save(customerUser);

        EmployeeModel employeeUser = EmployeeModel.builder()
                .username("employee_alice")
                .name("Alice Staff")
                .employeeId("EMP-1001")
                .passwordType(PasswordType.PLAIN)
                .password("password123")
                .roles(Set.of(roleEmployee))
                .build();
        employeeRepository.save(employeeUser);

        EmployeeModel employeePm = EmployeeModel.builder()
                .username("employee_pm")
                .name("Bob Product Manager")
                .employeeId("EMP-PM-01")
                .passwordType(PasswordType.PLAIN)
                .password("password123")
                .roles(Set.of(roleProductManager))
                .build();
        employeeRepository.save(employeePm);

        EmployeeModel employeeViewer = EmployeeModel.builder()
                .username("employee_viewer")
                .name("Clara Product Viewer")
                .employeeId("EMP-VW-01")
                .passwordType(PasswordType.PLAIN)
                .password("password123")
                .roles(Set.of(roleProductViewer))
                .build();
        employeeRepository.save(employeeViewer);

        log.info("Seeding demo products, articles, and events...");
        productRepository.save(ProductModel.builder()
                .code("PRD-001")
                .name("Pro Laptop 15")
                .description("High performance workstation laptop")
                .price(new BigDecimal("1899.99"))
                .imageUrl("https://example.com/laptop.png")
                .build());
        productRepository.save(ProductModel.builder()
                .code("PRD-002")
                .name("Wireless Ergonomic Mouse")
                .description("Comfortable rechargeable mouse")
                .price(new BigDecimal("49.99"))
                .imageUrl("https://example.com/mouse.png")
                .build());

        articleRepository.save(ArticleModel.builder()
                .title("Welcome to PBAC Spring Boot Demo")
                .slug("welcome-pbac-demo")
                .content("This demo illustrates granular permission-based access control with a single CRUD controller.")
                .author("Admin")
                .build());
        articleRepository.save(ArticleModel.builder()
                .title("Role vs Permission Based Security")
                .slug("role-vs-permission-security")
                .content("Explore how roles aggregate permissions to offer flexible access policies.")
                .author("Admin")
                .build());

        eventRepository.save(EventModel.builder()
                .title("Developer Summit 2026")
                .description("Annual conference on modern cloud and security patterns")
                .location("Jakarta Convention Center")
                .eventDate(LocalDateTime.now().plusDays(15))
                .build());

        log.info("PBAC Demo initialization complete.");
    }

    /**
     * Helper method to save a permission entity.
     *
     * @param code The permission code.
     * @param description The permission description.
     * @return The saved PermissionModel.
     */
    private PermissionModel savePermission(String code, String description) {
        return permissionRepository.save(PermissionModel.builder()
                .code(code)
                .description(description)
                .build());
    }
}
