package com.myproject;

import java.util.*;
import java.util.concurrent.*;

public class PriceFetchManager {
    private final ScheduledExecutorService executor;
    private final StockFeeder stockFeeder;
    private final List<PriceFetcher> fetchers; // List of fetchers

    public PriceFetchManager(StockFeeder stockFeeder) {
        this.stockFeeder = stockFeeder;
        this.fetchers = new ArrayList<>();
        this.executor = Executors.newScheduledThreadPool(1);
    }

    public void addFetcher(PriceFetcher fetcher) {
        fetchers.add(fetcher);
    }

    public void run() {
        List<StockPrice> allPrices = new ArrayList<>();
        
        for (PriceFetcher fetcher : fetchers) {
            List<StockPrice> prices = fetcher.fetch();
            allPrices.addAll(prices);
        }

        if (!allPrices.isEmpty()) {
            for (StockPrice stockPrice : allPrices) {
                stockFeeder.notify(stockPrice);
            }
        }
    }

    public void start() {
        // Default: every 60 s. -Dfetch.interval.seconds=N shortens it (used for the web demo).
        long seconds = Long.getLong("fetch.interval.seconds", 60L);
        executor.scheduleAtFixedRate(this::run, 0, seconds, TimeUnit.SECONDS);
    }

    public void stop() {
        executor.shutdown();
    }
}

