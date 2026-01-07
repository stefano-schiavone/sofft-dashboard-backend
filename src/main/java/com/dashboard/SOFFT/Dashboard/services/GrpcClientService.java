package com.dashboard.SOFFT.Dashboard.services;

import org.springframework.stereotype.Service;
import com.dashboard.grpc.ai.AiAgentGrpc;
import com.dashboard.grpc.ai.Request;
import com.dashboard.grpc.ai.Response;

import net.devh.boot.grpc.client.inject.GrpcClient;

@Service
public class GrpcClientService {

    @GrpcClient("aiGrpcService")
    private AiAgentGrpc.AiAgentBlockingStub aiAgentBlockingStub;

    public String askAi(String message) {
        Request request = Request.newBuilder().setMessage(message).build();
        Response response = aiAgentBlockingStub.askAi(request);

        if (response.getStatus() != 200) {
            throw new IllegalArgumentException();
        }

        return response.getMessage();
    }

}
