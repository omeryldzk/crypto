package com.example.trading.service;

import com.example.marketdata.grpc.MarketDataServiceGrpc;
import com.example.marketdata.grpc.MarketRequest;
import com.example.marketdata.grpc.MarketUpdate;
import io.grpc.stub.ClientCallStreamObserver;
import io.grpc.stub.ClientResponseObserver;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.FluxSink;
import reactor.core.publisher.Sinks;

@Service
public class TradeEventBroadcaster {

    // 1. The bridge between imperative and reactive
    private final Sinks.Many<MarketUpdate> sink =
            Sinks.many().multicast().onBackpressureBuffer(256, false);

    // 2. We keep a reference to the active gRPC stream so we can cancel it
    private ClientCallStreamObserver<MarketRequest> activeStream;

    // 3. Dependencies needed to start the stream
    private final MarketDataServiceGrpc.MarketDataServiceStub stub;


    public TradeEventBroadcaster(MarketDataServiceGrpc.MarketDataServiceStub stub) {
        this.stub = stub;
    }

    // 4. Expose the Flux. When this is subscribed to, we manage the lifecycle.
    public Flux<MarketUpdate> getMarketUpdates() {
        return sink.asFlux()
                .doOnSubscribe(subscription -> {
                    // Check if we need to start the gRPC stream
                    if (sink.currentSubscriberCount() == 0) { // logic depends on multicast type
                        startGrpcStream();
                    }
                })
                .doFinally(signalType -> {
                    // If no one is listening anymore, kill the stream
                    if (sink.currentSubscriberCount() == 0) {
                        stopGrpcStream();
                    }
                });
    }

    private synchronized void startGrpcStream() {
        MarketRequest request = MarketRequest.newBuilder().build();

        stub.subscribeToMarketUpdates(request, new ClientResponseObserver<MarketRequest, MarketUpdate>() {
            @Override
            public void beforeStart(ClientCallStreamObserver<MarketRequest> requestStream) {
                activeStream = requestStream; // Capture the stream reference
            }

            @Override
            public void onNext(MarketUpdate value) {
                // Pour data into the Sink
                sink.tryEmitNext(value);
            }

            @Override
            public void onError(Throwable t) {
                // Propagate error to all Flux subscribers
                sink.tryEmitError(t);
            }

            @Override
            public void onCompleted() {
                // Propagate completion to all Flux subscribers
                sink.tryEmitComplete();
            }
        });
    }

    private synchronized void stopGrpcStream() {
        if (activeStream != null) {
            activeStream.cancel("No more subscribers", null);
            activeStream = null;
        }
    }

    public Flux<MarketUpdate> startGrpcStream(String coinSymbol){


        return Flux.create(sink -> {
            MarketRequest request = MarketRequest.newBuilder()
                    .setCoinSymbol(coinSymbol)
                    .build();

            MarketUpdateListener listener = new MarketUpdateListener(sink);

            stub.subscribeToMarketUpdates(request, listener);

        }, FluxSink.OverflowStrategy.BUFFER);
        // BUFFER is default, but you can choose DROP or LATEST if data is too fast)

    }
}