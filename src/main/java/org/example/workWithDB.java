package org.example;
import org.example.config.Config;

import java.sql.*;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.example.Main.getConfigData;

public class workWithDB {
    private static final Config config = getConfigData();
    private static final String CONNECTION_URL = config.getDbConnectionString();
    private static final String DB_USER = config.getDbUsername();
    private static final String DB_PASSWORD = config.getDbPassword();


    public static Connection getDBConnection() {
//        System.out.println(CONNECTION_URL);
//        System.out.println(DB_USER);
//        System.out.println(DB_PASSWORD);
        Connection connection = null;
        try {
            if (CONNECTION_URL.isBlank() || DB_USER.isBlank() || DB_PASSWORD.isBlank()) {
                System.out.println("Failed to read data from config.yaml");
            }else {
                connection = DriverManager.getConnection(CONNECTION_URL, DB_USER, DB_PASSWORD);
            }
            System.out.println("Connection to the database has been successfully established");
        } catch (SQLException ex) {
            System.out.println("Failed to connect to database");
            System.out.println(ex.getMessage());
            return connection;
        }
        return connection;
    }

    public static void dumpBitcoinInfo(Connection connection, String symbol, double price, OffsetDateTime dateTime, String cryptoExchange) {
        String query;
        if (cryptoExchange.equals("Binance")) {
            query = "INSERT INTO binance_bitcoin_info (symbol, price, datetime) VALUES (?, ?, ?);";
        } else if (cryptoExchange.equals("Kuсoin")) {
            query = "INSERT INTO kucoin_bitcoin_info (symbol, price, datetime) VALUES (?, ?, ?);";
        } else {
            System.out.println("There is no information about such a crypto exchange in the database yet");
            return;
        }

        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, symbol);
            statement.setDouble(2, price);
            statement.setObject(3, dateTime, 2014);
            int rowsAdded = statement.executeUpdate();
            System.out.printf("Успешно добавлено %d строк\n", rowsAdded);
        } catch (SQLException ex) {
            System.out.println("Failed to make a request to the database");
            System.out.println(ex.getMessage());
        }
    }

    public static List<List<Object>> getBitcoinInfo(Connection connection, String cryptoExchange) {
        String query;
        if (cryptoExchange.equalsIgnoreCase("Binance")) {
            query = "SELECT symbol, price, datetime FROM binance_bitcoin_info";
        } else if (cryptoExchange.equalsIgnoreCase("Kucoin")) {
            query = "SELECT symbol, price, datetime FROM kucoin_bitcoin_info";
        } else {
            System.out.println("There is no information about such a crypto exchange in the database yet");
            return null;
        }
        try (Statement statement = connection.createStatement()) {
            ResultSet result = statement.executeQuery(query);
            List<List<Object>> rows = new ArrayList<>();

            while (result.next()) {
                List<Object> row = new ArrayList<>();
                row.add(result.getString(1));
                row.add(result.getDouble(2));
                row.add(result.getObject(3));
                rows.add(row);
            }
            return rows;
        } catch (SQLException ex) {
            System.out.println("Failed to make a request to the database");
            System.out.println(ex.getMessage());
            return null;
        }
    }


}
