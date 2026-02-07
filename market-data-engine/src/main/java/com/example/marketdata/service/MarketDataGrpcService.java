package com.example.marketdata.service;

import com.example.marketdata.grpc.MarketDataServiceGrpc;
import com.example.marketdata.grpc.MarketRequest;
import com.example.marketdata.grpc.MarketUpdate;
import io.grpc.stub.ServerCallStreamObserver;
import io.grpc.stub.StreamObserver;
import org.springframework.stereotype.Service;
import reactor.core.Disposable;
import reactor.core.publisher.Flux;
import reactor.core.scheduler.Schedulers;

import java.time.Duration;


@Service
public class MarketDataGrpcService extends MarketDataServiceGrpc.MarketDataServiceImplBase {

    private final MarketDataGenerator marketDataGenerator;

    public MarketDataGrpcService(MarketDataGenerator marketDataGenerator){
        this.marketDataGenerator = marketDataGenerator;
    }

    private Flux<MarketUpdate> marketUpdateFlux() {
        return Flux.interval(Duration.ofMillis(200))              // control frequency
                .map(tick -> marketDataGenerator.generateData())      // generate each tick
                .publish().refCount(1)
                .subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public void subscribeToMarketUpdates(MarketRequest request,
                                         StreamObserver<MarketUpdate> responseObserver) {

        ServerCallStreamObserver<MarketUpdate> serverObs =
                (ServerCallStreamObserver<MarketUpdate>) responseObserver;

        Disposable disposable = marketUpdateFlux()
                .filter(u -> u.getCoinSymbol().equals(request.getCoinSymbol())
                || request.getCoinSymbol().isEmpty())
                .doOnNext(serverObs::onNext)
                .doOnError(serverObs::onError)
                .doOnCancel(() -> { /* optional logging */ })
                .subscribe();

        // stop producing when client cancels
        serverObs.setOnCancelHandler(disposable::dispose);
    }
}
