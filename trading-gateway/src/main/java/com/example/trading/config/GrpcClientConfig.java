package com.example.trading.config;

import com.example.marketdata.grpc.MarketDataServiceGrpc;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GrpcClientConfig {

    // TODO: Configuration properties for host/port
    private static final String MARKET_DATA_HOST = "localhost";
    private static final int MARKET_DATA_PORT = 9090; // Default gRPC port

    @Bean
    public ManagedChannel marketDataChannel() {
        return ManagedChannelBuilder.forAddress(MARKET_DATA_HOST, MARKET_DATA_PORT)
                .usePlaintext()
                .build();
    }

    @Bean
    public MarketDataServiceGrpc.MarketDataServiceStub marketDataServiceStub(ManagedChannel channel) {
        return MarketDataServiceGrpc.newStub(channel);
    }
}
