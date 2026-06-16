package clonetrello.apiauth.config;

import clonetrello.apiauth.auth.entity.PermissionEntity;
import clonetrello.apiauth.auth.entity.RoleEntity;
import clonetrello.apiauth.auth.entity.UserEntity;
import clonetrello.apiauth.auth.repository.PermissionRepository;
import clonetrello.apiauth.auth.repository.RoleRepository;
import clonetrello.apiauth.auth.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Component
public class DataInitializer implements CommandLineRunner {

    private final PermissionRepository permissionRepository;
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(
            PermissionRepository permissionRepository,
            RoleRepository roleRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.permissionRepository = permissionRepository;
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        PermissionEntity userRead = createPermissionIfNotExists(
                "USER_READ",
                "Read users",
                "USER",
                "Permission to view users"
        );

        PermissionEntity userCreate = createPermissionIfNotExists(
                "USER_CREATE",
                "Create users",
                "USER",
                "Permission to create users"
        );

        PermissionEntity userUpdate = createPermissionIfNotExists(
                "USER_UPDATE",
                "Update users",
                "USER",
                "Permission to update users"
        );

        PermissionEntity userDelete = createPermissionIfNotExists(
                "USER_DELETE",
                "Delete users",
                "USER",
                "Permission to delete users"
        );

        PermissionEntity roleRead = createPermissionIfNotExists(
                "ROLE_READ",
                "Read roles",
                "ROLE",
                "Permission to view roles"
        );

        PermissionEntity roleCreate = createPermissionIfNotExists(
                "ROLE_CREATE",
                "Create roles",
                "ROLE",
                "Permission to create roles"
        );

        PermissionEntity roleAssign = createPermissionIfNotExists(
                "ROLE_ASSIGN",
                "Assign roles",
                "ROLE",
                "Permission to assign roles to users"
        );

        PermissionEntity roleRemove = createPermissionIfNotExists(
                "ROLE_REMOVE",
                "Remove roles",
                "ROLE",
                "Permission to remove roles from users"
        );

        PermissionEntity permissionRead = createPermissionIfNotExists(
                "PERMISSION_READ",
                "Read permissions",
                "PERMISSION",
                "Permission to view user permissions"
        );

        RoleEntity adminRole = createRoleIfNotExists(
                "ADMIN",
                "Administrator",
                "System administrator",
                Set.of(
                        userRead,
                        userCreate,
                        userUpdate,
                        userDelete,
                        roleRead,
                        roleCreate,
                        roleAssign,
                        roleRemove,
                        permissionRead
                )
        );

        createAdminUserIfNotExists(adminRole);
    }

    private PermissionEntity createPermissionIfNotExists(
            String code,
            String name,
            String module,
            String description
    ) {
        return permissionRepository.findByCode(code)
                .orElseGet(() -> {
                    PermissionEntity permission = new PermissionEntity();
                    permission.setCode(code);
                    permission.setName(name);
                    permission.setModule(module);
                    permission.setDescription(description);
                    return permissionRepository.save(permission);
                });
    }

    private RoleEntity createRoleIfNotExists(
            String code,
            String name,
            String description,
            Set<PermissionEntity> permissions
    ) {
        return roleRepository.findByCode(code)
                .map(role -> {
                    role.getPermissions().addAll(permissions);
                    return roleRepository.save(role);
                })
                .orElseGet(() -> {
                    RoleEntity role = new RoleEntity();
                    role.setCode(code);
                    role.setName(name);
                    role.setDescription(description);
                    role.setPermissions(permissions);
                    return roleRepository.save(role);
                });
    }

    private void createAdminUserIfNotExists(RoleEntity adminRole) {
        if (userRepository.existsByUsername("admin")) {
            return;
        }

        UserEntity admin = new UserEntity();
        admin.setUsername("admin");
        admin.setEmail("admin@gmail.com");
        admin.setFullName("Administrator");
        admin.setPasswordHash(passwordEncoder.encode("123456"));
        admin.setPhone("0123456789");
        admin.setStatus("ACTIVE");
        admin.setRoles(Set.of(adminRole));

        userRepository.save(admin);
    }
}
