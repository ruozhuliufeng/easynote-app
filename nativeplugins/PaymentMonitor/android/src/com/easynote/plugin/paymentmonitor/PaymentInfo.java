package com.easynote.plugin.paymentmonitor;

import org.json.JSONException;
import org.json.JSONObject;

/**
 * Payment information entity class
 * Holds the parsed payment details from payment apps
 */
public class PaymentInfo {

    private String amount;      // Payment amount
    private String source;      // Payment source (Alipay, WeChat, UnionPay)
    private long timestamp;     // Detection timestamp

    public PaymentInfo() {
        this.timestamp = System.currentTimeMillis();
    }

    public PaymentInfo(String amount, String source) {
        this.amount = amount;
        this.source = source;
        this.timestamp = System.currentTimeMillis();
    }

    public String getAmount() {
        return amount;
    }

    public void setAmount(String amount) {
        this.amount = amount;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    /**
     * Check if the payment info is valid
     * @return true if amount is not empty and is a valid number
     */
    public boolean isValid() {
        if (amount == null || amount.isEmpty()) {
            return false;
        }
        try {
            double value = Double.parseDouble(amount);
            return value > 0 && value < 1000000;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Convert to JSON object for callback
     */
    public JSONObject toJSON() {
        JSONObject json = new JSONObject();
        try {
            json.put("amount", amount);
            json.put("source", source);
            json.put("timestamp", timestamp);
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return json;
    }

    @Override
    public String toString() {
        return "PaymentInfo{" +
                "amount='" + amount + '\'' +
                ", source='" + source + '\'' +
                ", timestamp=" + timestamp +
                '}';
    }
}
