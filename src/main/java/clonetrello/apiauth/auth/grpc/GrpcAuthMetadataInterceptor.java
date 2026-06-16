package clonetrello.apiauth.auth.grpc;

import io.grpc.Context;
import io.grpc.Contexts;
import io.grpc.Metadata;
import io.grpc.ServerCall;
import io.grpc.ServerCallHandler;
import io.grpc.ServerInterceptor;
import org.springframework.grpc.server.GlobalServerInterceptor;
import org.springframework.stereotype.Component;

@Component
@GlobalServerInterceptor
public class GrpcAuthMetadataInterceptor implements ServerInterceptor {

    @Override
    public <ReqT, RespT> ServerCall.Listener<ReqT> interceptCall(
            ServerCall<ReqT, RespT> call,
            Metadata headers,
            ServerCallHandler<ReqT, RespT> next
    ) {
        String authorization = headers.get(GrpcAuthMetadata.AUTHORIZATION_METADATA_KEY);
        Context context = Context.current()
                .withValue(GrpcAuthMetadata.AUTHORIZATION_CONTEXT_KEY, authorization);

        return Contexts.interceptCall(context, call, headers, next);
    }
}
