package clonetrello.apiauth.auth.grpc;

import io.grpc.Context;
import io.grpc.Metadata;

public final class GrpcAuthMetadata {

    public static final Metadata.Key<String> AUTHORIZATION_METADATA_KEY =
            Metadata.Key.of("authorization", Metadata.ASCII_STRING_MARSHALLER);

    public static final Context.Key<String> AUTHORIZATION_CONTEXT_KEY =
            Context.key("authorization");

    private GrpcAuthMetadata() {
    }
}
