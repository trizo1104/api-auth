package clonetrello.apiauth.auth.usecase;

import clonetrello.apiauth.auth.entity.PermissionEntity;
import clonetrello.apiauth.auth.entity.RoleEntity;
import clonetrello.apiauth.auth.entity.UserEntity;
import clonetrello.apiauth.auth.repository.RoleRepository;
import clonetrello.apiauth.auth.repository.UserRepository;
import clonetrello.apiauth.auth.service.AuthProtoMapper;
import clonetrello.apiauth.auth.service.JwtService;
import clonetrello.apiauth.system.exception.DuplicateResourceException;
import clonetrello.apiauth.system.exception.ResourceNotFoundException;
import com.trizo1104.auth.proto.AssignRoleToUserRequest;
import com.trizo1104.auth.proto.AssignRoleToUserResponse;
import com.trizo1104.auth.proto.CreateUserRequest;
import com.trizo1104.auth.proto.DeleteUserResponse;
import com.trizo1104.auth.proto.GetUserPermissionsResponse;
import com.trizo1104.auth.proto.ListRolesResponse;
import com.trizo1104.auth.proto.ListUsersRequest;
import com.trizo1104.auth.proto.ListUsersResponse;
import com.trizo1104.auth.proto.MeResponse;
import com.trizo1104.auth.proto.RemoveRoleFromUserRequest;
import com.trizo1104.auth.proto.RemoveRoleFromUserResponse;
import com.trizo1104.auth.proto.UpdateUserRequest;
import com.trizo1104.auth.proto.UserResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.UUID;

@Service
public class AuthManagementUseCase {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthProtoMapper mapper;
    private final JwtService jwtService;

    public AuthManagementUseCase(
            UserRepository userRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder,
            AuthProtoMapper mapper,
            JwtService jwtService
    ) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.mapper = mapper;
        this.jwtService = jwtService;
    }

    @Transactional(readOnly = true)
    public MeResponse me(String token) {
        requireText(token, "Authentication token is required");
        UserEntity user = findUser(jwtService.extractSubject(token));

        return MeResponse.newBuilder()
                .setUser(mapper.toUser(user))
                .build();
    }

    @Transactional
    public UserResponse createUser(CreateUserRequest request) {
        requireText(request.getUsername(), "Username is required");
        requireText(request.getEmail(), "Email is required");
        requireText(request.getPassword(), "Password is required");

        if (userRepository.existsByUsername(request.getUsername())) {
            throw new DuplicateResourceException("Username already exists");
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email already exists");
        }

        UserEntity user = new UserEntity();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setFullName(request.getFullName());
        user.setPhone(request.getPhone());
        user.setStatus("ACTIVE");

        return UserResponse.newBuilder()
                .setUser(mapper.toUser(userRepository.save(user)))
                .build();
    }

    @Transactional(readOnly = true)
    public UserResponse getUserById(String id) {
        return UserResponse.newBuilder()
                .setUser(mapper.toUser(findUser(id)))
                .build();
    }

    @Transactional
    public UserResponse updateUser(UpdateUserRequest request) {
        UserEntity user = findUser(request.getId());

        if (!request.getEmail().isBlank() && !request.getEmail().equals(user.getEmail())) {
            userRepository.findByEmail(request.getEmail()).ifPresent(existing -> {
                throw new DuplicateResourceException("Email already exists");
            });
            user.setEmail(request.getEmail());
        }

        user.setFullName(request.getFullName());
        user.setPhone(request.getPhone());
        user.setStatus(mapper.toEntityStatus(request.getStatus()));
        user.setUpdatedAt(LocalDateTime.now());

        return UserResponse.newBuilder()
                .setUser(mapper.toUser(userRepository.save(user)))
                .build();
    }

    @Transactional
    public DeleteUserResponse deleteUser(String id) {
        UserEntity user = findUser(id);
        userRepository.delete(user);

        return DeleteUserResponse.newBuilder()
                .setSuccess(true)
                .setMessage("User deleted")
                .build();
    }

    @Transactional(readOnly = true)
    public ListUsersResponse listUsers(ListUsersRequest request) {
        int page = Math.max(request.getPage(), 0);
        int size = request.getSize() <= 0 ? 20 : Math.min(request.getSize(), 100);
        Pageable pageable = PageRequest.of(page, size);
        String keyword = request.getKeyword() == null ? "" : request.getKeyword().trim();

        Page<UserEntity> users = keyword.isBlank()
                ? userRepository.findAll(pageable)
                : userRepository.findByUsernameContainingIgnoreCaseOrEmailContainingIgnoreCase(keyword, keyword, pageable);

        ListUsersResponse.Builder builder = ListUsersResponse.newBuilder()
                .setTotal(users.getTotalElements());

        users.getContent().stream()
                .map(mapper::toUser)
                .forEach(builder::addUsers);

        return builder.build();
    }

    @Transactional(readOnly = true)
    public ListRolesResponse listRoles() {
        ListRolesResponse.Builder builder = ListRolesResponse.newBuilder();

        roleRepository.findAll().stream()
                .sorted(Comparator.comparing(RoleEntity::getCode))
                .map(mapper::toRole)
                .forEach(builder::addRoles);

        return builder.build();
    }

    @Transactional
    public AssignRoleToUserResponse assignRoleToUser(AssignRoleToUserRequest request) {
        UserEntity user = findUser(request.getUserId());
        RoleEntity role = findRole(request.getRoleId());
        user.getRoles().add(role);
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);

        return AssignRoleToUserResponse.newBuilder()
                .setSuccess(true)
                .setMessage("Role assigned to user")
                .build();
    }

    @Transactional
    public RemoveRoleFromUserResponse removeRoleFromUser(RemoveRoleFromUserRequest request) {
        UserEntity user = findUser(request.getUserId());
        RoleEntity role = findRole(request.getRoleId());
        user.getRoles().remove(role);
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);

        return RemoveRoleFromUserResponse.newBuilder()
                .setSuccess(true)
                .setMessage("Role removed from user")
                .build();
    }

    @Transactional(readOnly = true)
    public GetUserPermissionsResponse getUserPermissions(String userId) {
        UserEntity user = findUser(userId);
        GetUserPermissionsResponse.Builder builder = GetUserPermissionsResponse.newBuilder();

        user.getRoles().stream()
                .flatMap(role -> role.getPermissions().stream())
                .collect(java.util.stream.Collectors.toMap(
                        PermissionEntity::getCode,
                        permission -> permission,
                        (left, right) -> left
                ))
                .values()
                .stream()
                .sorted(Comparator.comparing(PermissionEntity::getCode))
                .map(mapper::toPermission)
                .forEach(builder::addPermissions);

        return builder.build();
    }

    private UserEntity findUser(String id) {
        return userRepository.findById(parseUuid(id, "User id is invalid"))
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private RoleEntity findRole(String id) {
        return roleRepository.findById(parseUuid(id, "Role id is invalid"))
                .orElseThrow(() -> new ResourceNotFoundException("Role not found"));
    }

    private UUID parseUuid(String value, String message) {
        try {
            return UUID.fromString(value);
        } catch (Exception ex) {
            throw new IllegalArgumentException(message);
        }
    }

    private void requireText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
    }
}
