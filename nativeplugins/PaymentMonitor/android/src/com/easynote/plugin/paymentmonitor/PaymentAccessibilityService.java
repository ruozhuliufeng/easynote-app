package com.easynote.plugin.paymentmonitor;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.AccessibilityServiceInfo;
import android.content.Intent;
import android.util.Log;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;

import org.json.JSONObject;

/**
 * Accessibility Service for monitoring payment app activities
 * Detects payment success pages and extracts payment information
 */
public class PaymentAccessibilityService extends AccessibilityService {

    private static final String TAG = "PaymentMonitorService";

    // Payment app package names
    public static final String PKG_ALIPAY = "com.eg.android.AlipayGphone";
    public static final String PKG_WECHAT = "com.tencent.mm";
    public static final String PKG_UNIONPAY = "com.unionpay";

    // Static callback for communicating with the plugin
    private static PaymentCallback sCallback;

    // Debounce: prevent duplicate notifications for the same payment
    private long lastNotifyTime = 0;
    private String lastNotifyAmount = "";
    private static final long NOTIFY_DEBOUNCE_MS = 5000; // 5 seconds

    /**
     * Interface for payment detection callback
     */
    public interface PaymentCallback {
        void onPaymentDetected(JSONObject paymentInfo);
    }

    /**
     * Set the callback for payment detection
     */
    public static void setCallback(PaymentCallback callback) {
        sCallback = callback;
    }

    @Override
    public void onServiceConnected() {
        super.onServiceConnected();
        Log.i(TAG, "PaymentMonitor Accessibility Service connected");

        // Configure the service
        AccessibilityServiceInfo info = getServiceInfo();
        if (info != null) {
            info.eventTypes = AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED
                    | AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED;
            info.feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC;
            info.flags = AccessibilityServiceInfo.FLAG_REPORT_VIEW_IDS
                    | AccessibilityServiceInfo.FLAG_INCLUDE_NOT_IMPORTANT_VIEWS;
            info.notificationTimeout = 100;
            // Only monitor payment apps
            info.packageNames = new String[]{PKG_ALIPAY, PKG_WECHAT, PKG_UNIONPAY};
            setServiceInfo(info);
        }
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event == null) return;

        // Get the package name
        CharSequence packageNameSeq = event.getPackageName();
        if (packageNameSeq == null) return;
        String packageName = packageNameSeq.toString();

        // Only process events from payment apps
        if (!isPaymentApp(packageName)) {
            return;
        }

        // Get the root node
        AccessibilityNodeInfo rootNode = getRootInActiveWindow();
        if (rootNode == null) {
            return;
        }

        try {
            // Parse payment info based on the app
            PaymentInfo paymentInfo = null;

            switch (packageName) {
                case PKG_ALIPAY:
                    paymentInfo = PaymentParser.parseAlipay(rootNode);
                    break;
                case PKG_WECHAT:
                    paymentInfo = PaymentParser.parseWechat(rootNode);
                    break;
                case PKG_UNIONPAY:
                    paymentInfo = PaymentParser.parseUnionPay(rootNode);
                    break;
            }

            // Notify if valid payment detected
            if (paymentInfo != null && paymentInfo.isValid()) {
                notifyPaymentDetected(paymentInfo);
            }

        } catch (Exception e) {
            Log.e(TAG, "Error processing accessibility event", e);
        } finally {
            rootNode.recycle();
        }
    }

    /**
     * Check if the package is a payment app
     */
    private boolean isPaymentApp(String packageName) {
        return PKG_ALIPAY.equals(packageName)
                || PKG_WECHAT.equals(packageName)
                || PKG_UNIONPAY.equals(packageName);
    }

    /**
     * Notify the plugin about detected payment
     * Includes debounce logic to prevent duplicate notifications
     */
    private void notifyPaymentDetected(PaymentInfo info) {
        long currentTime = System.currentTimeMillis();
        String currentAmount = info.getAmount();

        // Debounce: skip if same amount within 5 seconds
        if (currentAmount.equals(lastNotifyAmount)
                && (currentTime - lastNotifyTime) < NOTIFY_DEBOUNCE_MS) {
            Log.d(TAG, "Skipping duplicate payment notification: " + currentAmount);
            return;
        }

        // Update debounce state
        lastNotifyTime = currentTime;
        lastNotifyAmount = currentAmount;

        Log.i(TAG, "Payment detected: " + info.toString());

        // Invoke callback
        if (sCallback != null) {
            try {
                sCallback.onPaymentDetected(info.toJSON());
            } catch (Exception e) {
                Log.e(TAG, "Error invoking payment callback", e);
            }
        }

        // Also broadcast for other components
        Intent intent = new Intent("com.easynote.PAYMENT_DETECTED");
        intent.putExtra("amount", info.getAmount());
        intent.putExtra("source", info.getSource());
        intent.putExtra("timestamp", info.getTimestamp());
        sendBroadcast(intent);
    }

    @Override
    public void onInterrupt() {
        Log.w(TAG, "PaymentMonitor Accessibility Service interrupted");
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        Log.i(TAG, "PaymentMonitor Accessibility Service destroyed");
    }
}
