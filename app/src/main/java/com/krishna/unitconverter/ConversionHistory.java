package com.krishna.unitconverter;

public class ConversionHistory {
    public String category;
    public String conversion;
    public long timestamp;

    public ConversionHistory(String category, String conversion, long timestamp) {
        this.category = category;
        this.conversion = conversion;
        this.timestamp = timestamp;
    }
}