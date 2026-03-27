package org.acme.client;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import org.acme.model.HelloGrpcGrpc;
import org.acme.model.HelloRequest;
import org.acme.model.HelloReply;

public class Client {
    public static void main(String[] args) {
        // 1. Create a channel to the server
        ManagedChannel channel = ManagedChannelBuilder.forAddress("localhost", 9000)
                .usePlaintext() // Use only for development; use SSL/TLS for production
                .build();

        try {
            // 2. Create a synchronous (blocking) stub
            HelloGrpcGrpc.HelloGrpcBlockingStub blockingStub = HelloGrpcGrpc.newBlockingStub(channel);

            // 3. Construct the request
            HelloRequest request = HelloRequest.newBuilder()
                    .setName("Me")
                    .build();

            // 4. Call the service and get the response
            HelloReply response = blockingStub.sayHello(request);

            System.out.println("Response from server: " + response.getMessage());
            
        } finally {
            // 5. Shutdown the channel gracefully
            channel.shutdown();
        }
    }
}
