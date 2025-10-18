package org.example.CryptocurrencyAPIClasses;

import com.fasterxml.jackson.annotation.JsonIgnore;

public class BinanceBitcoinInfo {
    private String symbol;
    private double price;


    public String getSymbol() {
        return symbol;
    }

    public double getPrice() {
        return price;
    }

}
