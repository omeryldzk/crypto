package com.example.trading.service;

import com.example.marketdata.grpc.MarketRequest;
import com.example.marketdata.grpc.MarketUpdate;
import io.grpc.stub.ClientCallStreamObserver;
import io.grpc.stub.ClientResponseObserver;
import reactor.core.publisher.FluxSink;

public class MarketUpdateListener implements ClientResponseObserver<MarketRequest, MarketUpdate> {

    private final FluxSink<MarketUpdate> fluxSink;
    private ClientCallStreamObserver<MarketRequest> requestStream;

    // Constructor accepts the FluxSink from Flux.create
    public MarketUpdateListener(FluxSink<MarketUpdate> fluxSink) {
        this.fluxSink = fluxSink;
    }

    @Override
    public void beforeStart(ClientCallStreamObserver<MarketRequest> requestStream) {
        this.requestStream = requestStream;

        // CRITICAL: Connect Flux cancellation to gRPC cancellation.
        // If the subscriber calls .dispose() or cancels the Flux, this runs:
        fluxSink.onDispose(() -> {
            requestStream.cancel("Flux observer cancelled", null);
        });
    }

    @Override
    public void onNext(MarketUpdate value) {
        // Push data into the Flux
        fluxSink.next(value);
    }

    @Override
    public void onError(Throwable t) {
        // Propagate error to Flux
        fluxSink.error(t);
    }

    @Override
    public void onCompleted() {
        // Complete the Flux
        fluxSink.complete();
    }
}
