package com.easynote.plugin.paymentmonitor;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.Log;

import org.json.JSONObject;

import io.dcloud.feature.uniapp.annotation.UniJSMethod;
import io.dcloud.feature.uniapp.bridge.UniJSCallback;
import io.dcloud.feature.uniapp.common.UniModule;

/**
 * uni-app native plugin for payment monitoring
 * Exposes methods to JavaScript for managing accessibility service and overlay permissions
 */
public class PaymentMonitorPlugin extends UniModule {

    private static final String TAG = "PaymentMonitorPlugin";

    // Static callback reference for payment detection
    private static UniJSCallback sPaymentCallback;

    /**
     * Check if the accessibility service is enabled
     * @return true if enabled
     */
    @UniJSMethod(uiThread = false)
    public boolean isAccessibilityEnabled() {
        Context context = mUniSDKInstance.getContext();
        if (context == null) return false;

        String serviceName = context.getPackageName() + "/"
                + PaymentAccessibilityService.class.getCanonicalName();

        String enabledServices = Settings.Secure.getString(
                context.getContentResolver(),
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        );

        if (TextUtils.isEmpty(enabledServices)) {
            return false;
        }

        // Check if our service is in the enabled list
        String[] services = enabledServices.split(":");
        for (String service : services) {
            if (service.equalsIgnoreCase(serviceName)) {
                return true;
            }
        }

        return false;
    }

    /**
     * Open accessibility settings page
     */
    @UniJSMethod(uiThread = true)
    public void openAccessibilitySettings() {
        Context context = mUniSDKInstance.getContext();
        if (context == null) return;

        try {
            Intent intent = new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        } catch (Exception e) {
            Log.e(TAG, "Failed to open accessibility settings", e);
        }
    }

    /**
     * Check if the app can draw overlays (floating window permission)
     * @return true if can draw overlays
     */
    @UniJSMethod(uiThread = false)
    public boolean canDrawOverlays() {
        Context context = mUniSDKInstance.getContext();
        if (context == null) return false;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            return Settings.canDrawOverlays(context);
        }
        // Below Android 6.0, permission is granted at install time
        return true;
    }

    /**
     * Open overlay permission settings page
     */
    @UniJSMethod(uiThread = true)
    public void openOverlaySettings() {
        Context context = mUniSDKInstance.getContext();
        if (context == null) return;

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                Intent intent = new Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:" + context.getPackageName())
                );
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(intent);
            }
        } catch (Exception e) {
            Log.e(TAG, "Failed to open overlay settings", e);
        }
    }

    /**
     * Check if both required permissions are granted
     * @return true if all permissions are granted
     */
    @UniJSMethod(uiThread = false)
    public boolean hasAllPermissions() {
        return isAccessibilityEnabled() && canDrawOverlays();
    }

    /**
     * Set callback for payment detection
     * This callback will be invoked when a payment is detected
     */
    @UniJSMethod(uiThread = false)
    public void setPaymentCallback(UniJSCallback callback) {
        sPaymentCallback = callback;

        // Register with the accessibility service
        PaymentAccessibilityService.setCallback(new PaymentAccessibilityService.PaymentCallback() {
            @Override
            public void onPaymentDetected(JSONObject paymentInfo) {
                if (sPaymentCallback != null) {
                    // Keep callback alive for future calls
                    sPaymentCallback.invokeAndKeepAlive(paymentInfo);
                }
            }
        });

        Log.i(TAG, "Payment callback registered");
    }

    /**
     * Remove the payment callback
     */
    @UniJSMethod(uiThread = false)
    public void removePaymentCallback() {
        sPaymentCallback = null;
        PaymentAccessibilityService.setCallback(null);
        Log.i(TAG, "Payment callback removed");
    }

    /**
     * Check if the device supports this feature (Android only)
     * @return true if supported
     */
    @UniJSMethod(uiThread = false)
    public boolean isSupported() {
        // Only supported on Android
        return true;
    }

    /**
     * Get the service status info
     * @return JSON object with status information
     */
    @UniJSMethod(uiThread = false)
    public JSONObject getStatus() {
        JSONObject status = new JSONObject();
        try {
            status.put("accessibilityEnabled", isAccessibilityEnabled());
            status.put("overlayEnabled", canDrawOverlays());
            status.put("allPermissionsGranted", hasAllPermissions());
            status.put("callbackRegistered", sPaymentCallback != null);
        } catch (Exception e) {
            Log.e(TAG, "Error creating status object", e);
        }
        return status;
    }
}
