package com.example.marketdata.service;

import com.example.marketdata.grpc.MarketDataServiceGrpc;
import com.example.marketdata.grpc.MarketUpdate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Random;

@Component
public class MarketDataGenerator {
    private final Random random = new Random();

    // This runs every 1 second, FOREVER.
    // It has NO knowledge of HTTP requests.
   // @Scheduled(fixedRate = 100)
    public MarketUpdate generateData() {
        // List of coin symbols
        String[] coins = {"BTC", "ETH", "SOL", "DGY", "XYZ", "THY", "ATY"};

        // Randomly select a coin
        String coinSymbol = coins[random.nextInt(coins.length)];

        // Generate a random price between 10,000 and 50,000
        double price = 10000 + (50000 - 10000) * random.nextDouble();

        MarketUpdate update = MarketUpdate.newBuilder()
                .setCoinSymbol(coinSymbol)
                .setDecimalPrice(price)
                .setTimestamp(Instant.now().toEpochMilli())
                .build();

        // Log or process the generated data
        System.out.println("Generated data: " + coinSymbol + " - $" + price);

        return update;
    }


}
