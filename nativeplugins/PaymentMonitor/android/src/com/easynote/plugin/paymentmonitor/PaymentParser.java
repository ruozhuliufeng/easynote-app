package com.easynote.plugin.paymentmonitor;

import android.util.Log;
import android.view.accessibility.AccessibilityNodeInfo;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Payment page parser for different payment apps
 * Parses payment success pages to extract payment amount
 */
public class PaymentParser {

    private static final String TAG = "PaymentParser";

    // Amount regex pattern: matches numbers like "12.34" or "¥12.34"
    private static final Pattern AMOUNT_PATTERN = Pattern.compile("[¥￥]?\\s*([0-9]+\\.?[0-9]*)");

    // Large amount pattern for amounts displayed separately
    private static final Pattern LARGE_AMOUNT_PATTERN = Pattern.compile("^([0-9]+\\.?[0-9]*)$");

    /**
     * Parse Alipay payment success page
     * Keywords: "付款成功", "支付成功", "交易成功"
     */
    public static PaymentInfo parseAlipay(AccessibilityNodeInfo root) {
        if (root == null) return null;

        // Look for payment success indicators
        boolean isPaymentSuccess = false;
        String[] successKeywords = {"付款成功", "支付成功", "交易成功", "付款完成"};

        for (String keyword : successKeywords) {
            List<AccessibilityNodeInfo> nodes = root.findAccessibilityNodeInfosByText(keyword);
            if (nodes != null && !nodes.isEmpty()) {
                isPaymentSuccess = true;
                recycleNodes(nodes);
                break;
            }
        }

        if (!isPaymentSuccess) {
            return null;
        }

        // Find the payment amount
        String amount = findAmountInTree(root);
        if (amount != null) {
            Log.d(TAG, "Alipay payment detected: " + amount);
            PaymentInfo info = new PaymentInfo();
            info.setAmount(amount);
            info.setSource("支付宝");
            return info;
        }

        return null;
    }

    /**
     * Parse WeChat Pay payment success page
     * Keywords: "支付成功", "微信支付"
     */
    public static PaymentInfo parseWechat(AccessibilityNodeInfo root) {
        if (root == null) return null;

        // Look for payment success indicators
        boolean isPaymentSuccess = false;
        String[] successKeywords = {"支付成功", "付款成功"};

        for (String keyword : successKeywords) {
            List<AccessibilityNodeInfo> nodes = root.findAccessibilityNodeInfosByText(keyword);
            if (nodes != null && !nodes.isEmpty()) {
                isPaymentSuccess = true;
                recycleNodes(nodes);
                break;
            }
        }

        if (!isPaymentSuccess) {
            return null;
        }

        // Find the payment amount
        String amount = findAmountInTree(root);
        if (amount != null) {
            Log.d(TAG, "WeChat payment detected: " + amount);
            PaymentInfo info = new PaymentInfo();
            info.setAmount(amount);
            info.setSource("微信支付");
            return info;
        }

        return null;
    }

    /**
     * Parse UnionPay QuickPass payment success page
     * Keywords: "支付成功", "交易成功"
     */
    public static PaymentInfo parseUnionPay(AccessibilityNodeInfo root) {
        if (root == null) return null;

        // Look for payment success indicators
        boolean isPaymentSuccess = false;
        String[] successKeywords = {"支付成功", "交易成功", "付款成功"};

        for (String keyword : successKeywords) {
            List<AccessibilityNodeInfo> nodes = root.findAccessibilityNodeInfosByText(keyword);
            if (nodes != null && !nodes.isEmpty()) {
                isPaymentSuccess = true;
                recycleNodes(nodes);
                break;
            }
        }

        if (!isPaymentSuccess) {
            return null;
        }

        // Find the payment amount
        String amount = findAmountInTree(root);
        if (amount != null) {
            Log.d(TAG, "UnionPay payment detected: " + amount);
            PaymentInfo info = new PaymentInfo();
            info.setAmount(amount);
            info.setSource("云闪付");
            return info;
        }

        return null;
    }

    /**
     * Traverse the node tree to find payment amount
     * Returns the first valid amount found
     */
    private static String findAmountInTree(AccessibilityNodeInfo node) {
        if (node == null) return null;

        String bestAmount = null;
        double maxAmount = 0;

        // Check current node text
        CharSequence text = node.getText();
        if (text != null) {
            String textStr = text.toString().trim();
            String amount = extractAmount(textStr);
            if (amount != null) {
                try {
                    double value = Double.parseDouble(amount);
                    // Keep track of the largest reasonable amount
                    if (value >= 0.01 && value < 1000000 && value > maxAmount) {
                        maxAmount = value;
                        bestAmount = amount;
                    }
                } catch (NumberFormatException e) {
                    // Ignore
                }
            }
        }

        // Check content description
        CharSequence contentDesc = node.getContentDescription();
        if (contentDesc != null) {
            String descStr = contentDesc.toString().trim();
            String amount = extractAmount(descStr);
            if (amount != null) {
                try {
                    double value = Double.parseDouble(amount);
                    if (value >= 0.01 && value < 1000000 && value > maxAmount) {
                        maxAmount = value;
                        bestAmount = amount;
                    }
                } catch (NumberFormatException e) {
                    // Ignore
                }
            }
        }

        // Recursively check child nodes
        for (int i = 0; i < node.getChildCount(); i++) {
            AccessibilityNodeInfo child = node.getChild(i);
            if (child != null) {
                String childAmount = findAmountInTree(child);
                if (childAmount != null) {
                    try {
                        double childValue = Double.parseDouble(childAmount);
                        if (childValue > maxAmount) {
                            maxAmount = childValue;
                            bestAmount = childAmount;
                        }
                    } catch (NumberFormatException e) {
                        // Ignore
                    }
                }
                child.recycle();
            }
        }

        return bestAmount;
    }

    /**
     * Extract amount from text string
     */
    private static String extractAmount(String text) {
        if (text == null || text.isEmpty()) {
            return null;
        }

        // First try to match standalone numbers (often the main amount)
        Matcher largeMatcher = LARGE_AMOUNT_PATTERN.matcher(text);
        if (largeMatcher.find()) {
            return largeMatcher.group(1);
        }

        // Then try to match amounts with currency symbol
        Matcher amountMatcher = AMOUNT_PATTERN.matcher(text);
        if (amountMatcher.find()) {
            String amount = amountMatcher.group(1);
            // Validate it's a reasonable amount
            try {
                double value = Double.parseDouble(amount);
                if (value >= 0.01 && value < 1000000) {
                    return amount;
                }
            } catch (NumberFormatException e) {
                // Ignore
            }
        }

        return null;
    }

    /**
     * Helper method to recycle a list of nodes
     */
    private static void recycleNodes(List<AccessibilityNodeInfo> nodes) {
        if (nodes != null) {
            for (AccessibilityNodeInfo node : nodes) {
                if (node != null) {
                    node.recycle();
                }
            }
        }
    }
}
