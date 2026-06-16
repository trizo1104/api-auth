package clonetrello.apiauth.auth.grpc;

import clonetrello.apiauth.auth.usecase.AuthManagementUseCase;
import clonetrello.apiauth.auth.usecase.LoginUseCase;
import clonetrello.apiauth.system.exception.GrpcExceptionHandler;
import com.trizo1104.auth.proto.AssignRoleToUserRequest;
import com.trizo1104.auth.proto.AssignRoleToUserResponse;
import com.trizo1104.auth.proto.AuthServiceGrpc;
import com.trizo1104.auth.proto.CreateUserRequest;
import com.trizo1104.auth.proto.DeleteUserRequest;
import com.trizo1104.auth.proto.DeleteUserResponse;
import com.trizo1104.auth.proto.GetUserByIdRequest;
import com.trizo1104.auth.proto.GetUserPermissionsRequest;
import com.trizo1104.auth.proto.GetUserPermissionsResponse;
import com.trizo1104.auth.proto.ListRolesRequest;
import com.trizo1104.auth.proto.ListRolesResponse;
import com.trizo1104.auth.proto.ListUsersRequest;
import com.trizo1104.auth.proto.ListUsersResponse;
import com.trizo1104.auth.proto.LoginRequest;
import com.trizo1104.auth.proto.LoginResponse;
import com.trizo1104.auth.proto.MeRequest;
import com.trizo1104.auth.proto.MeResponse;
import com.trizo1104.auth.proto.RemoveRoleFromUserRequest;
import com.trizo1104.auth.proto.RemoveRoleFromUserResponse;
import com.trizo1104.auth.proto.UpdateUserRequest;
import com.trizo1104.auth.proto.UserResponse;
import io.grpc.stub.StreamObserver;
import org.springframework.grpc.server.service.GrpcService;

@GrpcService
public class AuthGrpcService extends AuthServiceGrpc.AuthServiceImplBase {

    private final LoginUseCase loginUseCase;
    private final AuthManagementUseCase authManagementUseCase;

    public AuthGrpcService(LoginUseCase loginUseCase, AuthManagementUseCase authManagementUseCase) {
        this.loginUseCase = loginUseCase;
        this.authManagementUseCase = authManagementUseCase;
    }

    @Override
    public void login(LoginRequest request, StreamObserver<LoginResponse> responseObserver) {
        try {
            LoginResponse response = loginUseCase.login(
                    request.getEmail(),
                    request.getPassword()
            );

            responseObserver.onNext(response);
            responseObserver.onCompleted();

        } catch (Exception ex) {
            responseObserver.onError(GrpcExceptionHandler.handle(ex));
        }
    }

    @Override
    public void me(MeRequest request, StreamObserver<MeResponse> responseObserver) {
        handle(responseObserver, () -> authManagementUseCase.me(extractBearerToken()));
    }

    @Override
    public void createUser(CreateUserRequest request, StreamObserver<UserResponse> responseObserver) {
        handle(responseObserver, () -> authManagementUseCase.createUser(request));
    }

    @Override
    public void getUserById(GetUserByIdRequest request, StreamObserver<UserResponse> responseObserver) {
        handle(responseObserver, () -> authManagementUseCase.getUserById(request.getId()));
    }

    @Override
    public void updateUser(UpdateUserRequest request, StreamObserver<UserResponse> responseObserver) {
        handle(responseObserver, () -> authManagementUseCase.updateUser(request));
    }

    @Override
    public void deleteUser(DeleteUserRequest request, StreamObserver<DeleteUserResponse> responseObserver) {
        handle(responseObserver, () -> authManagementUseCase.deleteUser(request.getId()));
    }

    @Override
    public void listUsers(ListUsersRequest request, StreamObserver<ListUsersResponse> responseObserver) {
        handle(responseObserver, () -> authManagementUseCase.listUsers(request));
    }

    @Override
    public void listRoles(ListRolesRequest request, StreamObserver<ListRolesResponse> responseObserver) {
        handle(responseObserver, authManagementUseCase::listRoles);
    }

    @Override
    public void assignRoleToUser(AssignRoleToUserRequest request, StreamObserver<AssignRoleToUserResponse> responseObserver) {
        handle(responseObserver, () -> authManagementUseCase.assignRoleToUser(request));
    }

    @Override
    public void removeRoleFromUser(RemoveRoleFromUserRequest request, StreamObserver<RemoveRoleFromUserResponse> responseObserver) {
        handle(responseObserver, () -> authManagementUseCase.removeRoleFromUser(request));
    }

    @Override
    public void getUserPermissions(GetUserPermissionsRequest request, StreamObserver<GetUserPermissionsResponse> responseObserver) {
        handle(responseObserver, () -> authManagementUseCase.getUserPermissions(request.getUserId()));
    }

    private <T> void handle(StreamObserver<T> responseObserver, GrpcCall<T> call) {
        try {
            responseObserver.onNext(call.execute());
            responseObserver.onCompleted();
        } catch (Exception ex) {
            responseObserver.onError(GrpcExceptionHandler.handle(ex));
        }
    }

    private String extractBearerToken() {
        String authorization = GrpcAuthMetadata.AUTHORIZATION_CONTEXT_KEY.get();
        if (authorization == null || authorization.isBlank()) {
            throw new IllegalArgumentException("Authentication token is required");
        }

        String[] parts = authorization.split(" ", 2);
        if (parts.length != 2 || !"bearer".equalsIgnoreCase(parts[0]) || parts[1].isBlank()) {
            throw new IllegalArgumentException("Authentication token is invalid");
        }

        return parts[1];
    }

    @FunctionalInterface
    private interface GrpcCall<T> {
        T execute();
    }
}
