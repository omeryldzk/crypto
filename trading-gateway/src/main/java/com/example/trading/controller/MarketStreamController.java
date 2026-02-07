package com.example.trading.controller;

import com.example.marketdata.grpc.MarketUpdate;
import com.example.trading.service.TradeEventBroadcaster;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
public class MarketStreamController {

    private final TradeEventBroadcaster broadcaster;

    public MarketStreamController(TradeEventBroadcaster broadcaster) {
        this.broadcaster = broadcaster;
    }

    @GetMapping(value = "/stream/prices", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<MarketUpdate> streamPrices() {
        return broadcaster.getMarketUpdates();
    }

    @PostMapping(value = "/stream/prices", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<MarketUpdate> streamTradingFloor(@RequestBody String coinSymbol) {
        return broadcaster.startGrpcStream(coinSymbol);
    }

    // If we want per-user symbol filtering but still SAME grpc connection:
    @PostMapping(value = "/stream/prices/v2", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<MarketUpdate> streamBySymbol(@RequestBody String coinSymbol) {
        String symbol = coinSymbol.trim();
        return broadcaster.getMarketUpdates()
                .filter(u -> u.getCoinSymbol().equals(symbol));
    }
}
