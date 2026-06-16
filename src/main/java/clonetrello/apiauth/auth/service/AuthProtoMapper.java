package clonetrello.apiauth.auth.service;

import clonetrello.apiauth.auth.entity.PermissionEntity;
import clonetrello.apiauth.auth.entity.RoleEntity;
import clonetrello.apiauth.auth.entity.UserEntity;
import com.google.protobuf.Timestamp;
import com.trizo1104.auth.proto.Permission;
import com.trizo1104.auth.proto.Role;
import com.trizo1104.auth.proto.User;
import com.trizo1104.auth.proto.UserStatus;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
public class AuthProtoMapper {

    public User toUser(UserEntity entity) {
        List<Permission> permissions = new ArrayList<>();
        Set<String> permissionCodes = new HashSet<>();

        for (RoleEntity role : entity.getRoles()) {
            for (PermissionEntity permissionEntity : role.getPermissions()) {
                String code = permissionEntity.getCode();

                if (!permissionCodes.contains(code)) {
                    permissionCodes.add(code);

                    Permission permission = toPermission(permissionEntity);
                    permissions.add(permission);
                }
            }
        }

        User.Builder builder = User.newBuilder();

        builder.setId(entity.getId().toString());
        builder.setUsername(valueOrEmpty(entity.getUsername()));
        builder.setEmail(valueOrEmpty(entity.getEmail()));
        builder.setFullName(valueOrEmpty(entity.getFullName()));
        builder.setPhone(valueOrEmpty(entity.getPhone()));
        builder.setStatus(toProtoStatus(entity.getStatus()));
        builder.addAllPermissions(permissions);

        for (RoleEntity role : entity.getRoles()) {
            Role roleProto = toRole(role);
            builder.addRoles(roleProto);
        }

        if (entity.getCreatedAt() != null) {
            builder.setCreatedAt(toTimestamp(entity.getCreatedAt()));
        }

        if (entity.getUpdatedAt() != null) {
            builder.setUpdatedAt(toTimestamp(entity.getUpdatedAt()));
        }

        return builder.build();
    }

    public Role toRole(RoleEntity entity) {
        Role.Builder builder = Role.newBuilder()
                .setId(entity.getId().toString())
                .setCode(valueOrEmpty(entity.getCode()))
                .setName(valueOrEmpty(entity.getName()))
                .setDescription(valueOrEmpty(entity.getDescription()));

        entity.getPermissions().stream()
                .map(this::toPermission)
                .forEach(builder::addPermissions);

        return builder.build();
    }

    public Permission toPermission(PermissionEntity entity) {
        return Permission.newBuilder()
                .setId(entity.getId().toString())
                .setCode(valueOrEmpty(entity.getCode()))
                .setModule(valueOrEmpty(entity.getModule()))
                .setDescription(valueOrEmpty(entity.getDescription()))
                .build();
    }

    public String toEntityStatus(UserStatus status) {
        if (status == null || status == UserStatus.USER_STATUS_UNSPECIFIED || status == UserStatus.UNRECOGNIZED) {
            throw new IllegalArgumentException("User status is invalid");
        }

        return status.name();
    }

    private UserStatus toProtoStatus(String status) {
        if (status == null || status.isBlank()) {
            return UserStatus.USER_STATUS_UNSPECIFIED;
        }

        try {
            return UserStatus.valueOf(status);
        } catch (IllegalArgumentException ex) {
            return UserStatus.USER_STATUS_UNSPECIFIED;
        }
    }

    private Timestamp toTimestamp(LocalDateTime value) {
        return Timestamp.newBuilder()
                .setSeconds(value.toEpochSecond(ZoneOffset.UTC))
                .setNanos(value.getNano())
                .build();
    }

    private String valueOrEmpty(String value) {
        return value == null ? "" : value;
    }
}
