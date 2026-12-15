package com.myproject;

import org.json.JSONObject;

/** Observer that forwards every price update of its stock to the web dashboard. */
public class StockWebView implements StockViewer {
    @Override
    public void onUpdate(StockPrice stockPrice) {
        JSONObject e = new JSONObject();
        e.put("code", stockPrice.getCode());
        e.put("price", stockPrice.getAvgPrice());
        e.put("volume", stockPrice.getVolume());
        e.put("dataTs", stockPrice.getTimestamp());
        WebDashboard.publish("price", e);
    }
}
