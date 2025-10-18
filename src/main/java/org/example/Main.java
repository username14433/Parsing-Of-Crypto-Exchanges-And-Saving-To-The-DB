package org.example;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.CryptocurrencyAPIClasses.BinanceBitcoinInfo;
import org.example.CryptocurrencyAPIClasses.KucoinBitcoinInfo;
import org.example.config.Config;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.Constructor;


import java.io.*;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import static org.example.workWithDB.getBitcoinInfo;

public class Main {
    private static final String BITCOIN_API_URL = "https://api.binance.com/api/v3/ticker/price?symbol=BTCUSDT";
    private static final String KUCOIN_API_URL = "https://www.kucoin.com/_api/currency/prices?base=USD&targets=BTC&lang=en_US";

    public static void main(String[] args) {
        OffsetDateTime currentDateTime = OffsetDateTime.now();
        String JSONResponse;
        Connection connection = workWithDB.getDBConnection();
        String cryptoExchangeChoice;

        Scanner scanner = new Scanner(System.in);

        System.out.printf("Would you like to put or to get data?\n");
        String ioChoice = scanner.nextLine();

        if (ioChoice.equalsIgnoreCase("get")) {
            System.out.println("Select the crypto exchange from which you want to receive the data");
            cryptoExchangeChoice = scanner.nextLine();
            List<List<Object>> data = getBitcoinInfo(connection, cryptoExchangeChoice);

            for (List<Object> row : data) {
                System.out.println("Symbol: " + row.get(0) + "\nPrice: $" + row.get(1) + "\nDate: " + row.get(2));
                System.out.printf("-".repeat(100) + "\n");
            }
        }else if (ioChoice.equalsIgnoreCase("put")) {
            System.out.println("Select the crypto exchange from which you want to receive the data");
            cryptoExchangeChoice = scanner.nextLine();
            switch (cryptoExchangeChoice) {
                case "binance":
                    JSONResponse = getAPIData(BITCOIN_API_URL);

                    BinanceBitcoinInfo binanceBitcoinInfo = deserializeBinanceAPIResponse(JSONResponse);
                    if (binanceBitcoinInfo != null) {
                        String binanceBitcoinSymbol = binanceBitcoinInfo.getSymbol();
                        double binanceBitcoinPrice = binanceBitcoinInfo.getPrice();
                        System.out.printf("Символ: " + binanceBitcoinSymbol + "\nЦена: " +
                                binanceBitcoinInfo.getPrice() + "\nДата: " + currentDateTime + "\n");

                        workWithDB.dumpBitcoinInfo(
                                connection,
                                binanceBitcoinSymbol,
                                binanceBitcoinPrice,
                                currentDateTime,
                                "Binance"
                        );

                    }else {
                        System.out.println("binanceBitcoinInfo is null. Check errors");
                    }
                    break;

                case "kucoin":
                    JSONResponse = getAPIData(KUCOIN_API_URL);

                    KucoinBitcoinInfo kucoinBitcoinInfo = deserializeKukoinAPIResponse(JSONResponse);
                    if (kucoinBitcoinInfo != null) {
                        String kucoinBitcoinSymbol = new ArrayList<>(kucoinBitcoinInfo.getData().keySet()).getFirst();
                        System.out.printf("Символ: " + kucoinBitcoinSymbol + "\nЦена: " +
                                kucoinBitcoinInfo.getData().get(kucoinBitcoinSymbol) + "\nДата: " + currentDateTime + "\n");


                        workWithDB.dumpBitcoinInfo(
                                connection,
                                kucoinBitcoinSymbol,
                                kucoinBitcoinInfo.getData().get(kucoinBitcoinSymbol),
                                currentDateTime,
                                "Kuсoin"
                        );
                    }else {
                        System.out.println("kucoinBitcoinInfo is null. Check errors");
                    }
                    break;
            }

        }


    }


    public static String getAPIData(String url) {
        try {
            Document doc = Jsoup.connect(url)
                    .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                    .timeout(10000).ignoreContentType(true)
                    .get();
            return doc.text();
        } catch (IOException ex){
            System.out.println("Failed to get response content");
            System.out.println(ex.getMessage());
            return "";
        }
    }

    public static KucoinBitcoinInfo deserializeKukoinAPIResponse(String JSONResponse){
        ObjectMapper mapper = new ObjectMapper();
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        try {
            KucoinBitcoinInfo bitcoinInfo = mapper.readValue(JSONResponse, KucoinBitcoinInfo.class);
            return bitcoinInfo;
        } catch (JsonProcessingException e) {
            System.out.println(e.getMessage());
            return null;
        }
    }

    public static BinanceBitcoinInfo deserializeBinanceAPIResponse(String JSONResponse){
        ObjectMapper mapper = new ObjectMapper();
        try {
            BinanceBitcoinInfo binanceBitcoinInfo = mapper.readValue(JSONResponse, BinanceBitcoinInfo.class);
            return binanceBitcoinInfo;
        } catch (JsonProcessingException e) {
            System.out.println(e.getMessage());
        }
        return null;
    }

    public static Config getConfigData() {
        try (InputStream inputStream = new FileInputStream("src/main/java/org/example/config/config.yaml")) {
            Yaml yaml = new Yaml(new Constructor(Config.class, new LoaderOptions()));
            Config config = yaml.loadAs(inputStream, Config.class);
            return config;
        }catch (IOException ex){
            System.out.println(ex.getMessage());
            throw new RuntimeException(ex);
        }
    }
}