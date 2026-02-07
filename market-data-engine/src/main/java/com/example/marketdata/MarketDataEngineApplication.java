package com.example.marketdata;

import com.example.marketdata.service.MarketDataGrpcService;
import io.grpc.Server;
import io.grpc.ServerBuilder;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.io.IOException;

@SpringBootApplication
public class MarketDataEngineApplication {

	public static void main(String[] args) {
		SpringApplication.run(MarketDataEngineApplication.class, args);
	}


}
