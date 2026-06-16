package clonetrello.apiauth.system.exception;

import io.grpc.Status;
import io.jsonwebtoken.JwtException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AccountStatusException;
import org.springframework.security.authentication.BadCredentialsException;

public class GrpcExceptionHandler {

    public static RuntimeException handle(Exception ex) {
        if (ex instanceof BadCredentialsException) {
            return Status.UNAUTHENTICATED
                    .withDescription("Email or password is incorrect")
                    .asRuntimeException();
        }

        if (ex instanceof AccountStatusException) {
            return Status.UNAUTHENTICATED
                    .withDescription("User account is abnormal")
                    .asRuntimeException();
        }

        if (ex instanceof JwtException) {
            return Status.UNAUTHENTICATED
                    .withDescription("Authentication token is invalid or expired")
                    .asRuntimeException();
        }

        if (ex instanceof AccessDeniedException) {
            return Status.PERMISSION_DENIED
                    .withDescription("No permission")
                    .asRuntimeException();
        }

        if (ex instanceof IllegalArgumentException) {
            return Status.INVALID_ARGUMENT
                    .withDescription(ex.getMessage())
                    .asRuntimeException();
        }

        if (ex instanceof ResourceNotFoundException) {
            return Status.NOT_FOUND
                    .withDescription(ex.getMessage())
                    .asRuntimeException();
        }

        if (ex instanceof DuplicateResourceException) {
            return Status.ALREADY_EXISTS
                    .withDescription(ex.getMessage())
                    .asRuntimeException();
        }

        return Status.INTERNAL
                .withDescription("Internal server error")
                .asRuntimeException();
    }
}
