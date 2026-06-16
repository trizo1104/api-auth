package clonetrello.apiauth.auth.service;

import clonetrello.apiauth.auth.entity.PermissionEntity;
import clonetrello.apiauth.auth.entity.RoleEntity;
import clonetrello.apiauth.auth.entity.UserEntity;
import com.trizo1104.auth.proto.Permission;
import com.trizo1104.auth.proto.Role;
import com.trizo1104.auth.proto.User;
import com.trizo1104.auth.proto.UserStatus;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

@Component
public class AuthProtoMapper {

    public User toUser(UserEntity entity) {
        User.Builder builder = User.newBuilder()
                .setId(entity.getId().toString())
                .setUsername(valueOrEmpty(entity.getUsername()))
                .setEmail(valueOrEmpty(entity.getEmail()))
                .setPhone(valueOrEmpty(entity.getPhone()))
                .setStatus(valueOrEmpty(entity.getStatus()));

        Set<String> permissionCodes = new HashSet<>();

        for (RoleEntity role : entity.getRoles()) {
            builder.addRoles(valueOrEmpty(role.getCode()));

            for (PermissionEntity permission : role.getPermissions()) {
                String code = permission.getCode();

                if (permissionCodes.add(code)) {
                    builder.addPermissions(valueOrEmpty(code));
                }
            }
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
        if (status == null
                || status == UserStatus.USER_STATUS_UNSPECIFIED
                || status == UserStatus.UNRECOGNIZED) {
            throw new IllegalArgumentException("User status is invalid");
        }

        return status.name();
    }

    private String valueOrEmpty(String value) {
        return value == null ? "" : value;
    }
}