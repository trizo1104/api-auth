package clonetrello.apiauth.auth.grpc;

import clonetrello.apiauth.auth.usecase.LoginUseCase;
import clonetrello.apiauth.system.exception.GrpcExceptionHandler;
import com.trizo1104.auth.proto.AuthServiceGrpc;
import com.trizo1104.auth.proto.LoginRequest;
import com.trizo1104.auth.proto.LoginResponse;
import io.grpc.stub.StreamObserver;
import org.springframework.grpc.server.service.GrpcService;

@GrpcService
public class AuthGrpcService extends AuthServiceGrpc.AuthServiceImplBase {

    private final LoginUseCase loginUseCase;

    public AuthGrpcService(LoginUseCase loginUseCase) {
        this.loginUseCase = loginUseCase;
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
}