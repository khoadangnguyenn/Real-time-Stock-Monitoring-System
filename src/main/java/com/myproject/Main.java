package com.myproject;

import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import org.json.JSONObject;

public class Main {
    private static StockFeeder stockFeeder;
    private static PriceFetchManager priceFetchManager;
    private static final double VIC_HIGH = 60000;
    private static final double VIC_LOW = 55000;

    public static void main(String[] args) {
        init();
        run();
    }
    
    private static void init() {
        stockFeeder = StockFeeder.getInstance();

        String filePath = "src/resources/stocks.json";

        HosePriceFetchLib hoseLib = new HosePriceFetchLib(filePath);
        List<String> hoseStockCodes = Arrays.asList("VIC", "VNM", "HPG", "FPT");
        HoseAdapter hoseAdapter = new HoseAdapter(hoseLib, hoseStockCodes);

        HnxPriceFetchLib hnxLib = new HnxPriceFetchLib(filePath);
        List<String> hnxStockCodes = Arrays.asList("SHB", "ACB", "PVS");
        HnxAdapter hnxAdapter = new HnxAdapter(hnxLib, hnxStockCodes);

        priceFetchManager = new PriceFetchManager(stockFeeder);
        priceFetchManager.addFetcher(hoseAdapter);
        priceFetchManager.addFetcher(hnxAdapter);

        Stock VICstock = new Stock("VIC", "Vingroup");
        stockFeeder.addStock(VICstock); 

        stockFeeder.registerViewer("VIC", new StockAlertView(VIC_HIGH, VIC_LOW));
        stockFeeder.registerViewer("VIC", new StockRealtimePriceView());
        stockFeeder.registerViewer("VIC", new StockTickerView());

        startDashboard(hoseStockCodes, hnxStockCodes);

        priceFetchManager.start(); // Start fetching stock prices
    }

    // Optional web view: only started with -Ddashboard.port=<port>; console viewers are unchanged.
    private static void startDashboard(List<String> hoseCodes, List<String> hnxCodes) {
        Integer port = Integer.getInteger("dashboard.port");
        if (port == null) return;
        JSONObject codes = new JSONObject();
        for (String c : hoseCodes) codes.put(c, "HOSE");
        for (String c : hnxCodes) codes.put(c, "HNX");
        JSONObject thresholds = new JSONObject().put("VIC", new JSONObject().put("high", VIC_HIGH).put("low", VIC_LOW));
        JSONObject cfg = new JSONObject().put("exchanges", codes).put("thresholds", thresholds)
            .put("intervalSeconds", Long.getLong("fetch.interval.seconds", 60L));
        try {
            WebDashboard.start(port, Paths.get("demo-ui").toAbsolutePath().normalize(), cfg);
        } catch (java.io.IOException e) {
            System.out.println("[ERROR] Could not start dashboard: " + e.getMessage());
            return;
        }
        for (String c : codes.keySet()) {
            if (!c.equals("VIC")) {
                stockFeeder.addStock(new Stock(c, c));
                stockFeeder.registerViewer(c, new StockRealtimePriceView());
                stockFeeder.registerViewer(c, new StockTickerView());
            }
            stockFeeder.registerViewer(c, new StockWebView());
        }
    }

    private static void run() {
        try {
            Thread.sleep(Long.MAX_VALUE); // Keeps the program running
        } catch (InterruptedException e) {
            priceFetchManager.stop();
            System.out.println("[ERROR] Stock monitoring service interrupted.");
        }
    }
}
