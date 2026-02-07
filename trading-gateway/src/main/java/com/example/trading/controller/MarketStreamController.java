package com.example.trading.controller;

import com.example.marketdata.grpc.MarketUpdate;
import com.example.trading.dto.MarketUpdateDto;
import com.example.trading.service.TradeEventBroadcaster;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

@RestController
public class MarketStreamController {

    private final TradeEventBroadcaster broadcaster;

    public MarketStreamController(TradeEventBroadcaster broadcaster) {
        this.broadcaster = broadcaster;
    }


    @GetMapping(value = "/stream/prices/v1", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<MarketUpdateDto>> streamPrices() {
        return broadcaster.getMarketUpdates()
                .map(x -> new MarketUpdateDto(
                        x.getCoinSymbol(),
                        x.getDecimalPrice(),
                        x.getTimestamp()
                ))
                .map(dto -> ServerSentEvent.builder(dto)
                        .event("price")
                        .id(String.valueOf(dto.ts()))
                        .build())
                .doOnSubscribe(s -> System.out.println("SSE subscribed: " ))
                .doOnCancel(() -> System.out.println("SSE cancelled: "));
    }

    @GetMapping(value = "/stream/prices/v2", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<MarketUpdateDto>> streamTradingFloor(@RequestParam String coinSymbol) {
        return broadcaster.startGrpcStream(coinSymbol)
                .map(x -> new MarketUpdateDto(
                        x.getCoinSymbol(),
                        x.getDecimalPrice(),
                        x.getTimestamp()
                ))
                .map(dto -> ServerSentEvent.builder(dto)
                        .event("price")
                        .id(String.valueOf(dto.ts()))
                        .build())
                .doOnSubscribe(s -> System.out.println("SSE subscribed: " + coinSymbol))
                .doOnCancel(() -> System.out.println("SSE cancelled: " + coinSymbol));
    }


    // If we want per-user symbol filtering but still SAME grpc connection:
    @GetMapping(value = "/stream/prices/v3", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<MarketUpdateDto>> streamBySymbol(@RequestParam String coinSymbol) {
        String symbol = coinSymbol.trim();
        return broadcaster.getMarketUpdates()
                .filter(u -> u.getCoinSymbol().equals(symbol))
                .map(x -> new MarketUpdateDto(
                        x.getCoinSymbol(),
                        x.getDecimalPrice(),
                        x.getTimestamp()
                ))
                .map(dto -> ServerSentEvent.builder(dto)
                        .event("price")
                        .id(String.valueOf(dto.ts()))
                        .build())
                .doOnSubscribe(s -> System.out.println("SSE subscribed: " + coinSymbol))
                .doOnCancel(() -> System.out.println("SSE cancelled: " + coinSymbol));
    }
}
