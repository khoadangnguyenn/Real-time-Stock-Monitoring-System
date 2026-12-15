
## Information

-   **Project**: Real-time Stock Monitoring System
-   **Objective**: Track stock prices in real-time and receive alerts based on predefined conditions.

---

## Getting Started

### Prerequisites

Ensure you have **Java and Maven** installed. Check your versions using:

```sh
java -version
mvn -version
```

<i>**Note**: **Java 8+** and **Maven 3+** are required.</i>

### Compile the Project

Use Maven to clean, compile, and package the project:

```sh
mvn clean package
```

This will generate a `.jar` file in `target/`.

### Run the Program

To start real-time stock monitoring:

```sh
mvn exec:java -Dexec.mainClass=com.myproject.Main
```

Maven automatically handles dependencies and execution.

---

## **📌 📂 Project Structure**

This project follows **Maven's standard structure**:

```
Initial Code/
 ├── src/
 │   ├── main/
 │   │   ├── java/com/myproject/  # Java source files
 │   │   │   ├── Main.java
 │   │   │   ├── Stock.java
 │   │   │   ├── StockPrice.java
 │   │   │   ├── StockFeeder.java               
 │   │   │   ├── StockViewer.java
 │   │   │   ├── StockAlertView.java            
 │   │   │   ├── StockRealtimePriceView.java    
 │   │   │   ├── StockTickerView.java
 │   │   │   ├── Logger.java
 │   │   │   ├── PriceFetchManager.java
 │   │   │   ├── PriceFetcher.java
 │   │   │   ├── HosePriceFetchLib.java
 │   │   │   ├── HoseAdapter.java               
 │   │   │   ├── HoseData.java
 │   │   │   ├── HnxPriceFetchLib.java
 │   │   │   ├── HnxAdapter.java
 │   │   │   ├── HnxData.java
 │   ├── resources/
 │   │   ├── stocks.json          # Stock price data
 ├── target/                      # Compiled files
 ├── pom.xml                       # Maven configuration
 ├── README.md                     # Documentation
```

<i>**Note**: The stock price data is now in `stocks.json` instead of hardcoded values.</i>

---

## Features

-   📊 Real-time stock price updates (from `stocks.json`).
-   🔔 Customizable stock alerts based on price thresholds.
-   📡 Fetches stock data dynamically from both **HOSE** and **HNX** exchanges.
-   🕒 Runs on an automated schedule (updates every 10 seconds).
-   🔄 Supports different stock viewers (`Realtime`, `Ticker`, `Alert`).

---

## TARGET

-   `HoseAdapter.java`
    -   Fetches stock data from `HosePriceFetchLib`.
    -   Implements the `PriceFetcher` interface.
    -   Converts raw data into `StockPrice` objects.
-   `StockFeeder.java`
    -   Manages stock price updates.
    -   Implements the Observer pattern to notify viewers (`StockAlertView`, `StockRealtimePriceView`, `StockTickerView`).
    -   Supports registering and unregistering stock viewers.
-   `StockAlertView.java`
    -   Alerts when stock prices go above or below a defined threshold.
    -   Implements the `StockViewer` interface.
    -   Uses `Logger.logAlert()` to notify price changes.
-   `StockRealtimePriceView.java`
    -   Displays real-time stock prices as they update.
    -   Implements the `StockViewer` interface.
    -   Uses `Logger.logRealtime()` to print the latest stock price.

## Demo UI

A small web view shows live price cards, a line chart, the VIC alerts and the real-time changes. It is a new observer (`StockWebView`) plus a tiny embedded HTTP server (`WebDashboard`, `com.sun.net.httpserver`) that pushes every price update, alert and ticker line to the page with Server-Sent Events. The feed is simulated (random rows from `src/resources/stocks.json`), and the page says so. The console viewers work as before.

```sh
javac -cp json-20240303.jar -d classes src/main/java/com/myproject/*.java
java -cp classes:json-20240303.jar -Ddashboard.port=8099 -Dfetch.interval.seconds=3 com.myproject.Main
# open http://127.0.0.1:8099/  (run from the repo root so demo-ui/ and src/resources are found)
```

Without `-Ddashboard.port` nothing changes. `-Dfetch.interval.seconds` lowers the fetch schedule from the default 60 s; I used 3 s for the demo so the page fills quickly. In dashboard mode the other stock codes also get the real-time and ticker viewers, so every card updates.
