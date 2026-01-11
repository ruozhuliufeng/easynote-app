/**
 * Payment monitoring plugin wrapper for uni-app
 * Provides TypeScript interface for the native Android plugin
 */

// Get the native plugin reference
// @ts-ignore - uni.requireNativePlugin is a uni-app specific API
const PaymentMonitor = typeof uni !== 'undefined' && uni.requireNativePlugin
  ? uni.requireNativePlugin('PaymentMonitor')
  : null

/**
 * Payment information from detected payment
 */
export interface PaymentInfo {
  amount: string       // Payment amount as string
  source: string       // Payment source: 支付宝, 微信支付, 云闪付
  timestamp: number    // Detection timestamp in milliseconds
}

/**
 * Plugin status information
 */
export interface PluginStatus {
  accessibilityEnabled: boolean
  overlayEnabled: boolean
  allPermissionsGranted: boolean
  callbackRegistered: boolean
}

/**
 * Check if the payment monitoring feature is supported
 * Only available on Android platform
 */
export function isSupported(): boolean {
  // #ifdef APP-PLUS
  const systemInfo = uni.getSystemInfoSync()
  return systemInfo.platform === 'android' && !!PaymentMonitor
  // #endif
  // #ifndef APP-PLUS
  return false
  // #endif
}

/**
 * Check if the accessibility service is enabled
 * @returns true if the accessibility service is enabled
 */
export function isAccessibilityEnabled(): boolean {
  if (!PaymentMonitor) return false
  try {
    return PaymentMonitor.isAccessibilityEnabled()
  } catch (e) {
    console.error('Error checking accessibility status:', e)
    return false
  }
}

/**
 * Open the accessibility settings page
 * Users need to manually enable the accessibility service
 */
export function openAccessibilitySettings(): void {
  if (!PaymentMonitor) {
    console.warn('PaymentMonitor plugin not available')
    return
  }
  try {
    PaymentMonitor.openAccessibilitySettings()
  } catch (e) {
    console.error('Error opening accessibility settings:', e)
  }
}

/**
 * Check if the app has overlay (floating window) permission
 * @returns true if overlay permission is granted
 */
export function canDrawOverlays(): boolean {
  if (!PaymentMonitor) return false
  try {
    return PaymentMonitor.canDrawOverlays()
  } catch (e) {
    console.error('Error checking overlay permission:', e)
    return false
  }
}

/**
 * Open the overlay permission settings page
 * Users need to manually grant the overlay permission
 */
export function openOverlaySettings(): void {
  if (!PaymentMonitor) {
    console.warn('PaymentMonitor plugin not available')
    return
  }
  try {
    PaymentMonitor.openOverlaySettings()
  } catch (e) {
    console.error('Error opening overlay settings:', e)
  }
}

/**
 * Check if all required permissions are granted
 * @returns true if both accessibility and overlay permissions are granted
 */
export function hasAllPermissions(): boolean {
  if (!PaymentMonitor) return false
  try {
    return PaymentMonitor.hasAllPermissions()
  } catch (e) {
    console.error('Error checking permissions:', e)
    return false
  }
}

/**
 * Get the current status of the plugin
 * @returns Plugin status object
 */
export function getStatus(): PluginStatus {
  if (!PaymentMonitor) {
    return {
      accessibilityEnabled: false,
      overlayEnabled: false,
      allPermissionsGranted: false,
      callbackRegistered: false
    }
  }
  try {
    return PaymentMonitor.getStatus()
  } catch (e) {
    console.error('Error getting status:', e)
    return {
      accessibilityEnabled: false,
      overlayEnabled: false,
      allPermissionsGranted: false,
      callbackRegistered: false
    }
  }
}

/**
 * Set callback for payment detection
 * The callback will be invoked whenever a payment is detected
 * @param callback Function to be called with payment info
 */
export function onPaymentDetected(callback: (info: PaymentInfo) => void): void {
  if (!PaymentMonitor) {
    console.warn('PaymentMonitor plugin not available')
    return
  }
  try {
    PaymentMonitor.setPaymentCallback((info: PaymentInfo) => {
      console.log('Payment detected:', info)
      callback(info)
    })
  } catch (e) {
    console.error('Error setting payment callback:', e)
  }
}

/**
 * Remove the payment detection callback
 */
export function removePaymentCallback(): void {
  if (!PaymentMonitor) return
  try {
    PaymentMonitor.removePaymentCallback()
  } catch (e) {
    console.error('Error removing payment callback:', e)
  }
}

export default {
  isSupported,
  isAccessibilityEnabled,
  openAccessibilitySettings,
  canDrawOverlays,
  openOverlaySettings,
  hasAllPermissions,
  getStatus,
  onPaymentDetected,
  removePaymentCallback
}
